# Deployment and recovery plan

**Local PostgreSQL is implemented.** SF-020 provides one [Compose service](../compose.yaml). CI, cloud resources and releases remain proposed. This plan does not authorize provisioning or release.

## Local PostgreSQL

Follow the [setup instructions](../README.md#run-postgresql-locally). The service publishes only on IPv4 loopback. The health check authenticates over TCP and runs `SELECT 1` in `salaflow` every five seconds. The container uses a read-only root filesystem with writable temporary directories and a named data volume. Docker administrators can access local secrets and data. Use a trusted machine and synthetic records.

- The default project is `salaflow`. Its `salaflow_postgres_data` volume mounts at `/var/lib/postgresql/data` for PostgreSQL 17. Keep the same Compose project name to reuse it. `docker compose stop` retains the container. `docker compose down` removes the container and network while retaining the volume. Repeat the documented startup to reconnect it.
- Docker mounts the ignored password file read-only. The official image sets the administrator password only on first initialization. Replacing the file alone leaves the stored password unchanged and causes an unhealthy service. Restore the matching file and recreate the container. For planned rotation, change the role password securely in an authenticated session and update the file to match. Never log the password or put it in a command argument.
- A persistent volume is not a backup. Keep a tested backup before changing versions or storage. Review the pinned digest and scan the replacement image before upgrading. A major version change requires an explicit migration and recovery plan. Never delete a volume to troubleshoot startup.

### Image review

SF-020 pins the official PostgreSQL 17.12 Alpine 3.25 image by digest. On 2026-12-26, Trivy 0.70.0 scanned the running image's exact Linux amd64 build with an updated vulnerability database. The result matched the initial scan across 71 distinct CVEs and 79 package findings (1 critical, 32 high, 38 medium, 7 low, 1 unknown). Trivy lacked end-of-life metadata for Alpine 3.25.

- The critical TLS finding (CVE-2025-68121) and 29 high findings concern the Go runtime bundled with `gosu`. The entrypoint uses this helper to switch users. The service does not use it for TLS.
- Three high entries refer to the same BusyBox FTP download issue (CVE-2026-124747). Startup and health checks perform no FTP downloads. Trivy lists Alpine package version `1.38.0-r12` as the fix for the installed `1.38.0-r9` packages.

These findings remain open. Loopback binding and a read-only root filesystem limit exposure. Keep this setup local with synthetic data. Review an updated upstream digest, rescan it and repeat the [persistence checks](TESTING.md#local-postgresql) before any broader use.

## Environment boundaries

| Environment | Proposed use and controls |
| --- | --- |
| Local | Docker and Docker Compose for required services using pinned images, health checks, isolated volumes and synthetic records. Document startup and safe shutdown once services exist. |
| Integration | GitHub source and reviewed changes feed Jenkins checks. Use isolated test data, short-lived access and trusted build environments. Keep production credentials unavailable to untrusted changes. |
| Pilot and production | Google Cloud is the candidate host. Separate identities, secrets, data stores and access policies by environment. Review region, cost, retention and recovery under [U6](DECISIONS.md). |

## Proposed release sequence

1. Identify an approved revision. Verify dependencies, compile, run the [test plan](TESTING.md) and review vulnerability findings. Record the revision and immutable artifact identifiers.
2. Test those artifacts against an isolated environment. Check database migration compatibility, service readiness, sign-in, tenant denial and a representative school workflow. Review HTTPS, secret delivery and log redaction.
3. Confirm a restorable backup, recovery owner, release criteria and explicit deployment authorization. Promote the reviewed artifacts with least-privilege credentials. Apply reviewed migrations once under controlled access.
4. Verify readiness and critical workflows. Monitor request failures, latency, authorization denials and database health without collecting student details. Pause rollout on isolation failures, suspected data corruption or significant service degradation.

## Recovery and scaling

Agree acceptable downtime and data loss with the owner. Encrypt backups, restrict access, set retention and rehearse restoration into an isolated environment. Record elapsed recovery time and verify tenant counts, relationships and access controls before accepting a restore.

On release failure, stop rollout and protect affected data. Revert to a previously verified application artifact only if the schema remains compatible. Otherwise use an approved forward repair or recovery plan. Require explicit authorization for destructive restoration and document the outcome.

Consider Terraform for repeatable provisioning and Ansible for configuration management only when justified. Kubernetes is a future scaling option subject to operational evidence and approval. The pilot does not depend on Kubernetes, microservices, Kafka or Redis.
