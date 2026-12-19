#!/usr/bin/env bash
# Checks a running instance: health, access control and a real database read.
set -euo pipefail
url="${1:-http://localhost:8080}"

for _ in $(seq 1 60); do
  curl -fs "$url/actuator/health" | grep -q '"UP"' && break
  sleep 2
done
curl -fs "$url/actuator/health" | grep -q '"UP"' || { echo "FAIL: not healthy"; exit 1; }

code=$(curl -s -o /dev/null -w '%{http_code}' "$url/api/rooms")
[ "$code" = 401 ] || { echo "FAIL: anonymous request got $code, expected 401"; exit 1; }

curl -fs -u student1:demo-pass "$url/api/rooms" | grep -q 'Study Room A' \
  || { echo "FAIL: the room list is not readable"; exit 1; }

echo "OK: $url is healthy"
