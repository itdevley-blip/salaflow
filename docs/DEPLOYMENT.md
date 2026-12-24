# Deployment and recovery plan

**Proposed only.** No images, Compose services, Jenkins jobs, cloud resources or deployments exist. This plan does not authorize provisioning or release.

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
