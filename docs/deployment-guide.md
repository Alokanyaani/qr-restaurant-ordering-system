# Deployment (not yet tested)
- Frontend on Vercel: root `frontend`, build `npm run build`, output `dist`, env `VITE_API_BASE_URL=<backend URL>`. `vercel.json` rewrites routes to `index.html`.
- Backend on Render/Railway: build `mvn -DskipTests package`, start `java -jar target/*.jar`, set `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `FRONTEND_BASE_URL`, `CORS_ALLOWED_ORIGINS`.
- MySQL: any managed MySQL 8 (Railway, PlanetScale-compatible, Aiven). Flyway migrates on start.
- Razorpay keys are only needed from Checkpoint 3.
