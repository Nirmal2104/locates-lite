"""Run against the full Compose stack. Requires Python 3 (standard library only)."""
import json
from http.client import HTTPException
import os
import subprocess
import time
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen

BASE = "http://localhost:8081"
TRACK = "http://localhost:8082"
for line in Path(".env").read_text().splitlines() if Path(".env").exists() else []:
    if line.strip() and not line.lstrip().startswith("#") and "=" in line:
        key, value = line.split("=", 1)
        os.environ.setdefault(key.strip(), value.strip().strip('"').strip("'"))


def request(method, url, body=None, token=None, expected=200):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = json.dumps(body).encode() if body is not None else None
    try:
        with urlopen(Request(url, data=data, headers=headers, method=method), timeout=10) as r:
            status, raw = r.status, r.read()
    except HTTPError as e:
        status, raw = e.code, e.read()
    assert status == expected, f"{method} {url}: expected {expected}, got {status}"
    return json.loads(raw) if raw and raw.startswith((b"{", b"[")) else None


def wait_for(check, seconds=120):
    deadline = time.monotonic() + seconds
    last_error = None
    while time.monotonic() < deadline:
        try:
            if check():
                return
        except (AssertionError, OSError, HTTPException) as error:
            last_error = error
        time.sleep(2)
    raise AssertionError("Timed out waiting for service/event") from last_error


def login(username, password):
    return request("POST", BASE + "/api/v1/auth/login",
                   {"username": username, "password": password})["accessToken"]


def redis_ttl(number):
    result = subprocess.check_output(
        ["docker", "compose", "exec", "-T", "redis", "redis-cli", "TTL",
         "locates:tracking:latest:" + number], text=True)
    return int(result.strip())


for origin in (BASE, TRACK):
    print(f"Waiting for {origin} health", flush=True)
    wait_for(lambda: request("GET", origin + "/actuator/health")["status"] == "UP", 180)
request("GET", BASE + "/api/v1/shipments", expected=401)
request("POST", BASE + "/api/v1/auth/login",
        {"username": "admin", "password": "incorrect"}, expected=401)
admin = login("admin", os.environ["ADMIN_PASSWORD"])
viewer = login("viewer", os.environ["VIEWER_PASSWORD"])
request("GET", BASE + "/api/v1/shipments", token=viewer)
payload = {"senderName": "Smoke Sender", "receiverName": "Smoke Receiver",
           "origin": "Pune", "destination": "Mumbai"}
request("POST", BASE + "/api/v1/shipments", payload, viewer, 403)
request("POST", BASE + "/api/v1/shipments", {}, admin, 400)
shipment = request("POST", BASE + "/api/v1/shipments", payload, admin, 201)
number = shipment["trackingNumber"]
shipment_url = BASE + "/api/v1/shipments/" + number
latest_url = TRACK + "/api/v1/tracking/" + number + "/latest"
history_url = TRACK + "/api/v1/tracking/" + number + "/history"
request("GET", latest_url, expected=401)
request("GET", BASE + "/api/v1/shipments/does-not-exist", token=admin, expected=404)
request("PATCH", shipment_url + "/status", {"status": "DELIVERED"}, admin, 409)
wait_for(lambda: request("GET", latest_url, token=viewer)["status"] == "CREATED")
request("GET", latest_url, token=viewer)
assert 0 < redis_ttl(number) <= 120, "Redis key missing or TTL incorrect"
for status in ("PICKED_UP", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED"):
    request("PATCH", shipment_url + "/status", {"status": status}, admin)
    wait_for(lambda: request("GET", latest_url, token=viewer)["status"] == status)
history = request("GET", history_url, token=viewer)
assert [item["status"] for item in history] == [
    "CREATED", "PICKED_UP", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED"]
request("PATCH", shipment_url + "/status", {"status": "CANCELLED"}, admin, 409)
request("GET", TRACK + "/api/v1/tracking/does-not-exist/history", token=viewer, expected=404)
print("PASS: authentication, authorization, validation, shipment lifecycle, Kafka history and Redis TTL/invalidation")
