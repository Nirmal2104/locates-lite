# UAT test cases

15 role-based acceptance scenarios for the local portfolio system. Run sequentially using the linked [Postman collection](../../postman/Locates%20Lite%20-%20UAT%20Acceptance%20Suite.postman_collection.json). The scenarios are designed as simulated UAT, not signed off by external business users. See the [execution report](Test-Execution-Report.md) for observed results.

| ID | Requirement | Scenario | Priority | Type | Precondition | Steps | Expected result |
|---|---|---|---|---|---|---|---|
| UAT-01 | BR-01 | Admin authentication | High | Positive | Both services UP; admin password configured | POST login with admin credentials; store token | 200; JWT with 3 parts; Bearer; 1800 s expiry |
| UAT-02 | BR-01 | Incorrect credentials | High | Negative | Services UP | POST login with known incorrect password | 401; no successful login |
| UAT-03 | BR-02 | Unauthenticated access | High | Negative | Services UP | GET shipment list and tracking history with no token | 401 from each service |
| UAT-04 | BR-02 | Malformed JWT | High | Negative | Services UP | GET shipment list with invalid bearer string | 401 |
| UAT-05 | BR-02 | Viewer read-only access | High | Mixed | Viewer password configured | Login viewer; GET list; POST shipment; POST tracking event | 200 login and read; both writes return 403 |
| UAT-06 | BR-03 | Validate invalid shipment input | High | Negative | Admin JWT | POST blank sender; POST malformed JSON | 400 for each input |
| UAT-07 | BR-03 | Create valid shipment | High | Positive | Admin JWT | POST valid data; save generated tracking number | 201; LOC- plus 12 hex chars; CREATED; correct fields and ID |
| UAT-08 | BR-04 | Retrieve persisted shipment | High | Positive | UAT-07 completed; viewer JWT | GET by generated number; GET shipment list | 200; matching CREATED shipment in detail and list |
| UAT-09 | BR-04, BR-07 | Unknown records | Medium | Negative | Viewer JWT | GET missing shipment and missing tracking history/latest | 404 for all three requests |
| UAT-10 | BR-05 | Reject invalid lifecycle operations | High | Negative | Shipment in CREATED; admin JWT | PATCH directly to DELIVERED; PATCH empty object; GET shipment | 409 then 400; status remains CREATED |
| UAT-11 | BR-05 | Complete delivery lifecycle | High | Positive | UAT-10; shipment in CREATED | PATCH PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED in order | 200 each; matching tracking number and requested status |
| UAT-12 | BR-05 | Delivered terminal state | High | Negative | UAT-11; shipment DELIVERED | PATCH CANCELLED; GET shipment | 409; subsequent GET remains DELIVERED |
| UAT-13 | BR-06 | Cancel before pickup | High | Mixed | Admin JWT | Create separate shipment; PATCH CANCELLED; PATCH PICKED_UP; GET cancelled shipment | 201; 200 CANCELLED; 409; GET remains CANCELLED; tracking reference differs |
| UAT-14 | BR-07, BR-08 | Kafka tracking history and latest event | High | Positive | UAT-11 complete; viewer JWT; Kafka consumer running | GET latest and history; bounded retry while events arrive; no manual event for delivery shipment | 200; latest DELIVERED; exactly 5 chronological lifecycle events for the same number |
| UAT-15 | BR-07, BR-09 | Manual tracking override | Medium | Positive | Admin and viewer JWT | Create a tracking event for isolated synthetic number; GET latest and history as viewer | 201; 200 latest and history with exact test number and status |
