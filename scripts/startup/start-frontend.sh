#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
FRONTEND_DIR="$ROOT_DIR/bmaas-frontend"
LOG_DIR="$ROOT_DIR/logs"

mkdir -p "$LOG_DIR"

cd "$FRONTEND_DIR"
if [[ ! -d "node_modules" ]]; then
  npm install
fi

npm run dev 2>&1 | tee "$LOG_DIR/frontend-startup.log"
