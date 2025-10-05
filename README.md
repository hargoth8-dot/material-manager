# Material Manager (Monorepo Starter)

## Quick Start (DEV)
1) Start DB: `docker compose -f infra/docker-compose.dev.yml up -d`
2) Run API Catalog: `mvn spring-boot:run -pl api-catalog`
3) Run API Messaging: `mvn spring-boot:run -pl api-messaging`
4) Frontend: `cd frontend && npm i && npm run dev` (or pnpm)

Services:
- Catalog API: http://localhost:8080
- Messaging API: http://localhost:8081
- MySQL: localhost:3307 (user: app / pass: app)
