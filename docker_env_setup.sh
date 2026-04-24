#!/usr/bin/env bash

set -e

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Step 0: Check .env
if [ ! -f "$ROOT_DIR/.env" ]; then
  if [ -f "$ROOT_DIR/.env.example" ]; then
    cp "$ROOT_DIR/.env.example" "$ROOT_DIR/.env"
    echo ".env created from .env.example. Edit it before first real run if needed."
  else
    echo ".env is missing and .env.example was not found."
    exit 1
  fi
fi

# Step 1: Stop all Docker containers
docker compose -f "$ROOT_DIR/docker-compose.yml" stop postgres backend frontend || true

# Step 2: Remove old containers if any
docker rm -f party-room-postgres || true
docker rm -f woodenstudio-backend || true
docker rm -f woodenstudio-frontend || true

# Step 3: Docker build
cd "$ROOT_DIR/backend"
docker build -t woodenstudio-backend:0.0.1 -f Dockerfile .
cd ..

cd "$ROOT_DIR/frontend"
docker build -t woodenstudio-frontend:0.0.1 -f Dockerfile .
cd ..

# Step 4: Docker run (using docker-compose)
docker compose up -d

echo "Done. Frontend: http://localhost:4173"
echo "Done. Backend: http://localhost:8080"

