"""Execute the Postman acceptance collection via Newman and retain only safe results."""
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
from datetime import datetime, timezone

ROOT = Path(__file__).resolve().parents[1]
COLLECTION = ROOT / "postman/Locates Lite - UAT Acceptance Suite.postman_collection.json"
CASES = ROOT / "docs/testing/uat-cases.json"
OUT = ROOT / "test-results/uat-summary.json"


def read_passwords():
    values = {}
    env_file = ROOT / ".env"
    if env_file.exists():
        for line in env_file.read_text(encoding="utf-8-sig").splitlines():
            if "=" in line and not line.lstrip().startswith("#"):
                k, v = line.split("=", 1)
                values[k.strip()] = v.strip().strip('"').strip("'")
    return {k: os.environ.get(k, values.get(k, "")) for k in ("ADMIN_PASSWORD", "VIEWER_PASSWORD")}


def main():
    case_ids = [c["id"] for c in json.loads(CASES.read_text(encoding="utf-8"))]
    collection = json.loads(COLLECTION.read_text(encoding="utf-8"))
    expected = {item["name"] for item in collection["item"]}
    by_name = {name: [] for name in expected}
    runner_exit, failure_count = 1, 0
    passwords = read_passwords()
    npx = shutil.which("npx.cmd" if os.name == "nt" else "npx")
    problem = ""
    if not all(passwords.values()):
        problem = "Set ADMIN_PASSWORD and VIEWER_PASSWORD in .env."
    elif not npx:
        problem = "Node.js/npm (npx) is required."
    else:
        with tempfile.TemporaryDirectory(prefix="locates-uat-") as private:
            env_file = Path(private) / "environment.json"
            raw_file = Path(private) / "raw.json"
            env_file.write_text(json.dumps({"name": "Local UAT", "values": [
                {"key": "adminPassword", "value": passwords["ADMIN_PASSWORD"], "enabled": True},
                {"key": "viewerPassword", "value": passwords["VIEWER_PASSWORD"], "enabled": True}
            ]}), encoding="utf-8")
            try:
                completed = subprocess.run(
                    [npx, "--yes", "--package", "newman@6.2.1", "newman", "run", str(COLLECTION),
                     "-e", str(env_file), "--delay-request", "1000", "--timeout-request", "10000",
                     "--timeout", "240000", "-r", "json", "--reporter-json-export", str(raw_file)],
                    cwd=ROOT, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=480)
                runner_exit = completed.returncode
                if raw_file.exists():
                    run = json.loads(raw_file.read_text(encoding="utf-8"))["run"]
                    failure_count = len(run.get("failures", []))
                    for e in run.get("executions", []):
                        name = e.get("item", {}).get("name", "")
                        if name not in by_name:
                            continue
                        assertions = e.get("assertions", [])
                        by_name[name].append({
                            "http_status": e.get("response", {}).get("code"),
                            "assertions": len(assertions),
                            "failed_assertions": sum(bool(a.get("error")) for a in assertions),
                            "request_error": bool(e.get("error"))
                        })
                else:
                    problem = "Newman did not produce a report (installation, connection or runner error)."
            except (OSError, subprocess.TimeoutExpired, ValueError, KeyError):
                problem = "Newman runner could not complete/read the report."
    results = []
    for cid in case_ids:
        requests = []
        for name in sorted(expected):
            if not name.startswith(cid + " | "):
                continue
            attempts = by_name[name]
            final = attempts[-1] if attempts else None
            status = ("NOT_RUN" if not final else "PASS" if
                      final["http_status"] is not None and final["assertions"] > 0
                      and not any(a["failed_assertions"] or a["request_error"] for a in attempts)
                      else "FAIL")
            requests.append({"name": name, "result": status, "attempts": len(attempts),
                             **(final or {})})
        state = ("FAIL" if any(r["result"] == "FAIL" for r in requests)
                 else "NOT_RUN" if not requests or any(r["result"] == "NOT_RUN" for r in requests)
                 else "PASS")
        results.append({"id": cid, "result": state, "requests": requests})
    totals = {s: sum(r["result"] == s for r in results) for s in ("PASS", "FAIL", "NOT_RUN")}
    report = {"executed_at_utc": datetime.now(timezone.utc).isoformat(), "runner": "Newman 6.2.1",
              "git_sha": os.environ.get("GITHUB_SHA", "local"), "github_run_id": os.environ.get("GITHUB_RUN_ID"),
              "newman_exit": runner_exit, "runner_failure_count": failure_count,
              "problem": problem, "totals": totals, "cases": results}
    OUT.parent.mkdir(exist_ok=True)
    OUT.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    for r in results:
        codes = ", ".join(f"{q['name'].split(' | ',1)[1]}={q.get('http_status','not run')}" for q in r["requests"])
        print(f"{r['id']} {r['result']}: {codes}")
    print("UAT TOTAL:", json.dumps(totals), "Newman exit:", runner_exit, "failures:", failure_count)
    if problem:
        print(problem)
    return 0 if runner_exit == 0 and failure_count == 0 and totals["PASS"] == len(case_ids) else 1


if __name__ == "__main__":
    raise SystemExit(main())
