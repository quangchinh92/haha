# API Test Requests

Ready-to-run `curl` requests for every controller: restaurant, table, menu, customer, booking, contact, app, role and membership.
Run the sections **in order**: later requests use the ids created by earlier ones.

## 0. Setup

```bash
BASE="http://localhost:8080"
JSON="Content-Type: application/json"

# If your JWT filter protects the API, log in first and put the token here:
#   TOKEN="eyJhbGciOi..."   AUTH="Authorization: Bearer $TOKEN"
# Without authentication this harmless header keeps every command below unchanged:
AUTH="Accept: application/json"
```

Notes

- Ids in the examples (`1`, `2`, `3` ...) assume an **empty database**. If you loaded the seed data, replace them with the ids returned by your `POST` calls.
- Add `| jq` to pretty-print, or `-i` to see the status line and the `Location` header.
- Dates are ISO-8601. The booking examples use **Monday 2026-12-07**; change them to a future date.
- Errors come back as `{"timestamp": "...", "status": 400, "error": "message"}`.
- Members (section 9) need existing users. The examples use user ids `10` and `11`; replace them with ids from your `users` table.

---

## 1. Apps  (`AppController`)

App id **1 is the system app**: it cannot be deactivated or deleted. The examples assume the sample data of `app_role_schema_mysql.sql` (app 1 = `ADMIN_PORTAL`, app 2 = `BOOKING_WEB`).

```bash
# Create → 201 (app 3). The code is upper-cased and cannot be changed later.
curl -s -X POST "$BASE/api/apps" -H "$AUTH" -H "$JSON" -d '{"code": "kitchen_display", "name": "Kitchen Display", "description": "Screens in the kitchen"}'

# Read → 200
curl -s "$BASE/api/apps/3" -H "$AUTH"
curl -s "$BASE/api/apps/code/KITCHEN_DISPLAY" -H "$AUTH"
curl -s "$BASE/api/apps" -H "$AUTH"
curl -s "$BASE/api/apps?activeOnly=true" -H "$AUTH"
curl -s "$BASE/api/apps?keyword=kitchen" -H "$AUTH"
curl -s "$BASE/api/apps/page?page=0&size=10" -H "$AUTH"

# Update name / description → 200
curl -s -X PUT "$BASE/api/apps/3" -H "$AUTH" -H "$JSON" -d '{"name": "Kitchen Display System", "description": "Updated"}'

# Deactivate / activate → 200
curl -s -X POST "$BASE/api/apps/3/deactivate" -H "$AUTH"
curl -s -X POST "$BASE/api/apps/3/activate" -H "$AUTH"

# Errors → 400
curl -s -X POST "$BASE/api/apps" -H "$AUTH" -H "$JSON" -d '{"code": "KITCHEN_DISPLAY", "name": "Duplicate"}'   # code already exists
curl -s -X POST "$BASE/api/apps" -H "$AUTH" -H "$JSON" -d '{"code": "1BAD", "name": "Bad code"}'              # code must start with a letter
curl -s -X POST "$BASE/api/apps" -H "$AUTH" -H "$JSON" -d '{"code": "NO_NAME", "name": ""}'                  # name is required

# Error: unknown app → 404
curl -s "$BASE/api/apps/9999" -H "$AUTH"

# ---------------- system app rules (app 1) → 400 ----------------
curl -s -X POST "$BASE/api/apps/1/deactivate" -H "$AUTH"        # System app (id 1) cannot be deactivated
curl -s -X DELETE "$BASE/api/apps/1" -H "$AUTH"                 # System app (id 1) cannot be deleted

# Delete a normal app → 204 (refused with 400 while users still have access)
curl -s -X DELETE "$BASE/api/apps/3" -H "$AUTH"
```

---

## 2. Roles  (`RoleController`)

Roles belong to one app; the code is unique inside the app. With the sample data, roles 1-3 (`ADMIN`, `MANAGER`, `STAFF`) belong to app 1 and role 4 (`CUSTOMER`) to app 2. Re-create app 3 first if you deleted it above.

```bash
# Create → 201 (code is upper-cased)
curl -s -X POST "$BASE/api/apps/3/roles" -H "$AUTH" -H "$JSON" -d '{"code": "chef", "name": "Chef", "description": "Kitchen staff"}'

# Read → 200
curl -s "$BASE/api/apps/1/roles" -H "$AUTH"
curl -s "$BASE/api/apps/1/roles/ADMIN" -H "$AUTH"
curl -s "$BASE/api/roles/1" -H "$AUTH"

# Update name / description (the code cannot be changed) → 200
curl -s -X PUT "$BASE/api/roles/5" -H "$AUTH" -H "$JSON" -d '{"name": "Head Chef", "description": "Updated"}'

# Errors → 400
curl -s -X POST "$BASE/api/apps/3/roles" -H "$AUTH" -H "$JSON" -d '{"code": "CHEF", "name": "Duplicate"}'   # role already exists in the app
curl -s -X DELETE "$BASE/api/roles/1" -H "$AUTH"                                                            # system role cannot be deleted

# Error: unknown app → 404
curl -s "$BASE/api/apps/9999/roles" -H "$AUTH"

# Delete a normal role → 204 (refused with 400 while it is assigned to users)
curl -s -X DELETE "$BASE/api/roles/5" -H "$AUTH"
```

---

## 3. Memberships: users in apps  (`UserAppController`)

Needs two existing users (ids `10` and `11` below).

```bash
# Grant access with roles → 201 + Location: /api/users/10/apps/1
curl -s -X POST "$BASE/api/apps/1/members" -H "$AUTH" -H "$JSON" -d '{"userId": 10, "roleIds": [1, 3]}'      # ADMIN + STAFF
curl -s -X POST "$BASE/api/apps/2/members" -H "$AUTH" -H "$JSON" -d '{"userId": 10, "roleIds": [4]}'         # CUSTOMER
curl -s -X POST "$BASE/api/apps/1/members" -H "$AUTH" -H "$JSON" -d '{"userId": 11, "roleIds": []}'          # no roles yet

# Read → 200
curl -s "$BASE/api/apps/1/members" -H "$AUTH"
curl -s "$BASE/api/apps/1/members?roleCode=ADMIN" -H "$AUTH"
curl -s "$BASE/api/users/10/apps" -H "$AUTH"
curl -s "$BASE/api/users/10/apps?usableOnly=true" -H "$AUTH"
curl -s "$BASE/api/users/10/apps/1" -H "$AUTH"

# Authorization checks (what the JWT claims are built from) → 200
curl -s "$BASE/api/users/10/apps/code/ADMIN_PORTAL/access" -H "$AUTH"      # {"hasAccess": true}
curl -s "$BASE/api/users/10/apps/code/ADMIN_PORTAL/roles" -H "$AUTH"       # ["ADMIN","STAFF"]

# Roles → 200
curl -s -X PUT "$BASE/api/users/10/apps/1/roles" -H "$AUTH" -H "$JSON" -d '{"roleIds": [2]}'                # replace all roles with MANAGER
curl -s -X POST "$BASE/api/users/10/apps/1/roles/3" -H "$AUTH"                                              # add STAFF
curl -s -X DELETE "$BASE/api/users/10/apps/1/roles/2" -H "$AUTH"                                            # remove MANAGER

# Status → 200
curl -s -X POST "$BASE/api/users/10/apps/2/suspend" -H "$AUTH"             # suspended
curl -s "$BASE/api/users/10/apps/code/BOOKING_WEB/access" -H "$AUTH"       # {"hasAccess": false}
curl -s -X POST "$BASE/api/users/10/apps/2/activate" -H "$AUTH"
curl -s -X POST "$BASE/api/users/10/suspend-all" -H "$AUTH"                # {"suspended": 1}  (the system app is skipped)

# ---------------- expected errors → 400 ----------------
curl -s -X POST "$BASE/api/users/10/apps/1/suspend" -H "$AUTH"                                              # membership in the system app cannot be suspended
curl -s -X POST "$BASE/api/apps/1/members" -H "$AUTH" -H "$JSON" -d '{"userId": 10, "roleIds": []}'         # user already has access
curl -s -X POST "$BASE/api/apps/2/members" -H "$AUTH" -H "$JSON" -d '{"userId": 11, "roleIds": [1]}'        # role 1 belongs to app 1, not app 2
curl -s -X DELETE "$BASE/api/apps/2" -H "$AUTH"                                                             # app still has users
curl -s -X DELETE "$BASE/api/roles/3" -H "$AUTH"                                                            # role still assigned to users

# Errors → 404
curl -s "$BASE/api/users/10/apps/3" -H "$AUTH"                              # user has no access to app 3
curl -s -X POST "$BASE/api/apps/1/members" -H "$AUTH" -H "$JSON" -d '{"userId": 99999, "roleIds": []}'      # unknown user

# Revoke access → 204 (revoking from the system app is allowed)
curl -s -X DELETE "$BASE/api/apps/2/members/10" -H "$AUTH"
curl -s -X DELETE "$BASE/api/apps/1/members/11" -H "$AUTH"
```

---

## 10. Expected status codes

| Code | Meaning in this API |
|---|---|
| 200 | Read or update succeeded |
| 201 | Created; the `Location` header points to the new resource |
| 204 | Deleted, no body |
| 400 | Business rule or validation failed (`BusinessException`), unreadable value such as an unknown enum, or a bad date format |
| 404 | Id, code or phone not found (`ResourceNotFoundException`) |
| 409 | Optimistic-lock conflict (the row was changed by someone else) |
| 500 | Unexpected database error |

If your JWT filter is active, requests without a valid token are answered by that filter (typically 401 or 403) before reaching these controllers.
