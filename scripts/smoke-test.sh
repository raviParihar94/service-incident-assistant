#!/usr/bin/env bash
# Image ko khaali database ke saath chalakar dekhta hai ki app sach mein chalu hota hai aur login maangta hai.
# Chalana: scripts/smoke-test.sh <image>
set -euo pipefail

image="$1"
name="smoke-$$"
db_password="$(openssl rand -hex 16)"

cleanup() {
  docker rm -f "$name-app" "$name-db" >/dev/null 2>&1 || true
  docker network rm "$name" >/dev/null 2>&1 || true
}
trap cleanup EXIT

fail() {
  echo "FAILED: $1"
  docker logs --tail 40 "$name-app" || true
  exit 1
}

status() { curl -s -o /dev/null -m 3 -w '%{http_code}' "$url$1" || true; }

docker network create "$name" >/dev/null
docker run -d --name "$name-db" --network "$name" \
  -e POSTGRES_DB=incidents -e POSTGRES_USER=incidents -e POSTGRES_PASSWORD="$db_password" pgvector/pgvector:pg17 >/dev/null
for _ in $(seq 30); do docker exec "$name-db" pg_isready -q -h 127.0.0.1 -U incidents && break; sleep 1; done

docker run -d --name "$name-app" --network "$name" -p 127.0.0.1::8080 \
  -e DB_URL="jdbc:postgresql://$name-db:5432/incidents" -e DB_PASSWORD="$db_password" -e AI_ENABLED=false \
  -e DEALER_PASSWORD="$(openssl rand -hex 16)" -e TEAM_PASSWORD="$(openssl rand -hex 16)" \
  -e APPROVER_PASSWORD="$(openssl rand -hex 16)" "$image" >/dev/null
url="http://$(docker port "$name-app" 8080)"

for _ in $(seq 60); do [ "$(status /login)" = 200 ] && break; sleep 1; done
[ "$(status /login)" = 200 ] || fail "login page nahi khula"
[ "$(status /api/stats)" = 401 ] || fail "bina login ke API khul gayi"
echo "OK: app chalu hua, login page khula, bina login API band hai"
