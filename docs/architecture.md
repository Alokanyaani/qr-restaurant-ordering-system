# Architecture
- **frontend/**: React 18 + Vite + Tailwind. Owner app under `/owner`, customer app under `/r/:slug/t/:tableQr`.
- **backend/**: Spring Boot 3.3.5, Java 17, layered: controller → service → repository → entity; DTOs as records.
- **Auth**: stateless JWT access token (15 min) carrying `ownerId`, `role`, `rid` (restaurant id). Opaque rotating refresh token, stored hashed.
- **Isolation**: owner services take `restaurantId` only from the JWT principal and always query by `(id, restaurantId)`.
- **Customer sessions**: random token per scan, hash stored, no accounts. See README.
- **Money**: `DECIMAL(12,2)` in MySQL, `BigDecimal` in Java. The browser's cart totals are estimates only; the server must re-price orders (Checkpoint 2).
- **Versions**: Spring Boot 3.3.5, jjwt 0.12.6, ZXing 3.5.3, MySQL 8.4, React 18.3, Vite 5, Tailwind 3.4, Vitest 2.
