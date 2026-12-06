# Dashboard fixes and verification

## Corrected behavior

- Dark tables use Bootstrap table variables for base, striped and hover backgrounds, with readable text, placeholders, modal fields and close controls.
- Add dialogs clear fields on opening and after closing. Successful saves close the dialog; failed saves retain values and show server validation details.
- Dialogs support Escape, an explicit close button and the existing backdrop dismissal. Inputs have required/type/range constraints. Save buttons are disabled while their request is pending.
- Product filtering responds to the input event, including paste. Refreshing or sorting reapplies the current filter.
- API requests use the page origin. Error responses are checked and field validation messages are displayed instead of only generic failure text.
- BST insertion checks HTTP success. The displayed count is read from server inorder results at load and after successful additions/traversal; failed requests cannot increment a local counter. It is a snapshot, not a live subscription to changes from other clients.
- A local SVG favicon is linked explicitly to avoid the missing default favicon request.
- Table content is inserted as text. CSV fields are quoted and embedded quotes escaped.

## Browser verification performed

Headless Chromium with Playwright exercised the actual HTML, JavaScript and Bootstrap 5.3.3. API responses were intercepted with deterministic test data; these browser checks do not claim a connection to the student's local MySQL database.

Verified: typing/input filtering; server-derived BST count; dark table and placeholder computed colors; Escape and close button on all three dialogs; empty fields on reopen; successful save closing and resetting the dialog; duplicate submission suppression; preserving input and showing validation details after HTTP 400; failed BST insertion leaving the count unchanged; count fetched again after reload; favicon HTTP 200; and no browser JavaScript exceptions during these scenarios.

Backend and real MySQL API behavior are checked separately by the existing Maven and Postman/Newman GitHub Actions steps. Their result must be checked for the commit containing these fixes. The student's earlier manual checks covered product creation/search/sorting/refresh/CSV, customer creation, order creation and BST operations before these fixes.

## Local recheck after syncing

1. Restart the application and hard-refresh the dashboard with Ctrl+F5.
2. Toggle dark mode and inspect tables, placeholders and Add dialogs.
3. Open each Add dialog, enter data, close with Escape, and reopen. Fields should be empty.
4. Save valid data once: the dialog should close and the table/count should refresh.
5. Test invalid fields; browser validation or a server message should explain the issue. After a server rejection, the dialog and values remain available for correction.
6. Paste a product name using the mouse and confirm immediate filtering.
7. Add a nonexistent order to BST and confirm an error without increasing the counter. Reload and compare the count with the inorder result.

Restarting the application empties its in-memory tree. Existing SQL records are retained. The SVG link fixes normal page icon loading; this change does not alter the global exception handler for arbitrary missing resource URLs.
