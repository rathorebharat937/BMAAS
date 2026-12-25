#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BACKEND_DIR="$ROOT_DIR/bmaas-backend"
LOG_DIR="$ROOT_DIR/logs"

mkdir -p "$LOG_DIR"

if [[ ! -f "$BACKEND_DIR/src/main/resources/application.yml" ]]; then
  echo "Error: Missing $BACKEND_DIR/src/main/resources/application.yml" >&2
  echo "Copy exampleApplication.yml to application.yml and configure your database credentials." >&2
  exit 1
fi

cd "$BACKEND_DIR"
mvn spring-boot:run 2>&1 | tee "$LOG_DIR/backend-startup.log"
