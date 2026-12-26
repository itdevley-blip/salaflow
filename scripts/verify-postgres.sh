#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
if [ ! -s .secrets/postgres_password ]; then
  echo "Create .secrets/postgres_password as described in README.md first." >&2
  exit 1
fi

# Keep the developer's container, port and data out of this test.
run_id=$(openssl rand -hex 12)
project="salaflow-verify-$run_id"
compose() {
  SALAFLOW_POSTGRES_PORT=0 docker compose -f compose.yaml -p "$project" "$@"
}

cleanup() {
  # Only this randomly named test project owns the disposable volume.
  compose down --volumes
}

start_postgres() {
  compose up -d --wait --wait-timeout 90 postgres
  container=$(compose ps -q postgres)
  test "$(docker inspect --format '{{.State.Health.Status}}' "$container")" = healthy
  case "$(compose port postgres 5432)" in
    127.0.0.1:[1-9]*) ;;
    *) echo "Expected a loopback-only PostgreSQL port." >&2; exit 1 ;;
  esac
}

sql() {
  compose exec -T postgres sh -ec '
    export PGPASSWORD="$(cat "$POSTGRES_PASSWORD_FILE")"
    exec psql -X -w -h 127.0.0.1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -v ON_ERROR_STOP=1 -At "$@"
  ' sh "$@"
}

compose config --quiet
trap cleanup EXIT
trap 'exit 1' HUP INT TERM
start_postgres
first_container=$container
if denial=$(compose exec -T postgres sh -ec '
  unset PGPASSWORD
  LC_ALL=C exec psql -X -w -h 127.0.0.1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT 1"
' 2>&1); then
  echo "PostgreSQL accepted a connection without a password." >&2
  exit 1
fi
case "$denial" in
  *"no password supplied"*) ;;
  *) echo "Could not verify password enforcement." >&2; exit 1 ;;
esac

sql -v marker="$run_id" <<'SQL'
CREATE TABLE sf020_probe (marker text PRIMARY KEY);
INSERT INTO sf020_probe VALUES (:'marker');
SQL

compose down
start_postgres
test "$container" != "$first_container"
marker=$(sql -c 'SELECT marker FROM sf020_probe')
if [ "$marker" != "$run_id" ]; then
  echo "Persistence check failed after container recreation." >&2
  exit 1
fi
echo "PostgreSQL passed both health checks, denied passwordless TCP and retained the test row."
