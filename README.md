# Railway Reservation System

## Run locally

Requirements: Node.js with npm, Java 21, PostgreSQL, and Redis.

Open two terminals in the project root and run:

```bash
bash start-backend.sh
```

```bash
bash start-frontend.sh
```

The frontend is at <http://localhost:5173>. Its `/api` requests are proxied to the backend at <http://localhost:8080>. The backend command checks for PostgreSQL at `localhost:5432` and Redis at `localhost:6379`, applies Flyway migrations, and serves the API. Configure PostgreSQL with database `railway_db`, user `postgres`, and password `0000`, or override the Spring datasource environment variables.

Stop either server with `Ctrl+C`. For an isolated Docker-based backend, run `docker compose up --build backend` from the project root instead; this uses a separate PostgreSQL database and Redis container and requires Docker plus enough free disk space.

## Checks

```bash
npm --prefix frontend run build && npm --prefix frontend run lint
cd railway_api_spring_boot && ./mvnw test
```

The backend tests use PostgreSQL and Redis on the host's default ports. The Compose backend has its own isolated database and cache.