#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if ! command -v pg_isready >/dev/null 2>&1 || ! pg_isready -q -h localhost -p 5432 -U postgres -d railway_db; then
  echo "PostgreSQL must be running on localhost:5432 with database railway_db." >&2
  exit 1
fi

if ! command -v redis-cli >/dev/null 2>&1 || ! redis-cli -h localhost -p 6379 ping >/dev/null 2>&1; then
  echo "Redis must be running on localhost:6379." >&2
  exit 1
fi

cd "$ROOT_DIR/railway_api_spring_boot"
./mvnw spring-boot:run