#!/usr/bin/env sh
set -eu
BASE=${BASE_URL:-http://localhost:8080}
curl -fsS "$BASE/actuator/health"
curl -fsS -X POST "$BASE/api/v1/links" -H 'Content-Type: application/json' -H 'X-Owner-Id: smoke' -H 'Idempotency-Key: smoke-1' -d '{"url":"https://example.com","customAlias":"smoke123"}'
curl -sS -o /dev/null -w '%{http_code}' "$BASE/smoke123" | grep 302
