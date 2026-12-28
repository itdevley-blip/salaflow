#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
umask 077
mkdir -p .secrets
set -C
for file in .secrets/keycloak-api-secret .secrets/keycloak-test-password; do
  if [ ! -e "$file" ]; then
    openssl rand -hex 32 > "$file"
  fi
  test -s "$file" || { echo "Empty secret file: $file" >&2; exit 1; }
done
docker compose up -d --wait --wait-timeout 180 keycloak
