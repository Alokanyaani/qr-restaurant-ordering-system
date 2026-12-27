# API (Checkpoint 1)
Errors: `{ "error": "message" }`; validation errors add `"fields": {"field": "message"}`.

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | /api/auth/register | none | `fullName,email,password,phone?,restaurantName` → tokens + restaurant |
| POST | /api/auth/login | none | `email,password` |
| POST | /api/auth/refresh | none | `refreshToken` (single use, rotated) |
| POST | /api/auth/logout | none | `refreshToken` |
| GET | /api/public/{slug}/menu | none | restaurant, categories, items |
| POST | /api/public/sessions | none | `slug,tableQr`; header `X-Session-Token` to recover own session |
| GET | /api/public/sessions/{id} | `X-Session-Token` | 404 if token does not match |
| GET/POST/PUT/DELETE | /api/owner/menu[/{id}] | owner/manager | items |
| GET/POST/PUT/DELETE | /api/owner/categories[/{id}] | owner/manager | |
| GET/POST/PUT/DELETE | /api/owner/tables[/{id}] | owner/manager | |
| GET | /api/owner/tables/{id}/qr?size=512 | owner/manager | PNG |
| GET | /actuator/health | none | |
