# QR Restaurant & Hotel Ordering System: Checkpoint 1

A multi-restaurant QR ordering platform (Spring Boot 3 + React + MySQL). **This ZIP is Checkpoint 1 of 3, not the finished product.**

## Status: what is and is not done

| Area | Status |
|---|---|
| Full MySQL schema, all 15 tables, keys, indexes, DB-level rule that an order is in at most one active combined bill | Written (Flyway `V1__schema.sql`), **not run against MySQL** |
| Owner register / login / refresh (rotating) / logout, BCrypt, JWT, roles | Written, **backend not compiled** |
| Restaurant isolation (every owner query is scoped to the restaurant in the JWT) | Written, **not integration-tested** |
| Menu categories and items CRUD (soft delete keeps history) | Written, not compiled |
| Tables CRUD + ZXing QR PNG, unpredictable QR identifiers | Written, not compiled |
| **Independent customer session per scan** + own-browser recovery | Written + unit tests (Mockito), **tests not run** |
| React: login, register, protected routes, menu management, tables and QR download/print, customer menu with per-session cart | **Built and tested** |
| Orders, kitchen view, WebSocket, billing, combined billing, Razorpay, invoices/PDF, analytics, staff accounts, password reset, image upload, super-admin | **Not built yet** (Checkpoints 2-3) |
| Docker / Docker Compose | Written, **never run** |
| Deployment (Vercel, Render/Railway) | Config only, nothing deployed |

### What was actually verified
- Frontend: `npm install`, `npm run build` succeeded; `npm test` passed 11/11 (cart reducer, money maths, login form).
- Backend: **nothing was compiled or run.** The build sandbox had no Maven, no `javac` and no access to Maven Central. Expect possible compile errors on first build. Run `./verify.sh` and send me the output.

## Run locally (VS Code)

Prerequisites: JDK 17+, Maven 3.9+, Node 20+, MySQL 8 (or Docker).

1. Database: `docker run -d --name qr-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=qr_restaurant -p 3306:3306 mysql:8.4`
2. Backend:
   ```bash
   cd backend
   export JWT_SECRET="$(openssl rand -base64 48)"
   export DB_PASSWORD=root
   mvn spring-boot:run          # http://localhost:8080/actuator/health
   ```
   Flyway creates the tables on first start.
3. Frontend:
   ```bash
   cd frontend
   cp ../.env.example .env      # keep VITE_API_BASE_URL=http://localhost:8080
   npm install && npm run dev   # http://localhost:5173
   ```
4. Open http://localhost:5173/register, create a restaurant, add a category, items, then table "5".
5. On **Tables & QR**, click **View QR**. Open the URL (or scan with a phone on the same Wi-Fi: set `FRONTEND_BASE_URL` to `http://<your-LAN-IP>:5173` and add that origin to `CORS_ALLOWED_ORIGINS`).
6. Open the same table URL in two different browsers (or one normal and one private window). Each gets its own session and its own cart. The table card shows the active session count.

Run all checks: `./verify.sh`. Docker: copy `.env.example` to `.env`, set `JWT_SECRET`, then `docker compose up --build`.

## How customer sessions work
Every scan of a table QR calls `POST /api/public/sessions`, which **creates a new session** with a 256-bit random token. Only its SHA-256 hash is stored. The browser keeps the token. If the same browser reloads, it sends `X-Session-Token`; the server recovers that session only if the token is valid, unexpired and for the same table. Nobody else's token or table ID can reach it. Reads of a session with the wrong token return 404.

The QR URL is `/r/{restaurant-slug}/t/{qrIdentifier}`. This deliberately uses a random identifier, not the table number from the original spec, so tables cannot be guessed.

## API available now
`POST /api/auth/register|login|refresh|logout`, `GET /api/public/{slug}/menu`, `POST /api/public/sessions`, `GET /api/public/sessions/{id}` (needs `X-Session-Token`), `GET|POST|PUT|DELETE /api/owner/menu`, `/api/owner/categories`, `/api/owner/tables`, `GET /api/owner/tables/{id}/qr`. See `docs/api-documentation.md`.

## Known gaps to fix before any real use
- No rate limiting on login or session creation yet.
- Registration is open to anyone; no email verification or password reset.
- Staff and manager login is not implemented (the `staff` table exists).
- Image upload is a URL field only.
- JWT access token is kept in `localStorage`, which is exposed to any XSS; consider httpOnly cookies later.

Do not treat this as production-ready.
