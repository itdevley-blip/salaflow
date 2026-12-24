# Engineering instructions for SalaFlow

These rules cover the entire repository. The Project Manager assigns scope and reviews delivery. The project owner approves architectural decisions and milestones. A proposal or roadmap entry alone grants no permission to implement it.

## Communication and Response Language

- For all current and future SalaFlow tasks and conversations governed by these instructions, communicate with the project owner in natural, clear, professional Khmer, even when the owner or Project Manager writes in English. Respond entirely in English only when the project owner explicitly requests it.
- Use Khmer for conversation, implementation reports, progress updates, technical explanations, error explanations, questions, warnings, recommendations and approval requests.
- Keep technical terms such as Next.js, Spring Boot, PostgreSQL, Docker, Kubernetes, API, Git, Keycloak and CI/CD in English.
- Keep source code, programming syntax, terminal commands, file names, paths, identifiers, code comments and Git commit messages in English. Write repository technical documentation in professional English.
- Preserve original command output and error logs when quoting them. Explain their meaning in Khmer and never disclose secrets or personal data.

## Before changing anything

1. At task startup, read [PROJECT_STATUS.md](PROJECT_STATUS.md) and [tasks/CURRENT_TASK.md](tasks/CURRENT_TASK.md) alongside the assigned brief. Repository documents are the persistent project context. Check task identity, scope, authorization and directory-specific instructions. A planned task is not authorization to begin.
2. Stop if instructions conflict or a decision required for the task is unresolved. Ask the Project Manager for clarification or an owner decision before proceeding.
3. Confirm the repository root, branch, HEAD, tracked changes and untracked files. Treat an unborn branch as having no baseline commit. Load only relevant specifications, [decisions](docs/DECISIONS.md), conventions, manifests, lockfiles, source files, callers and tests. Reuse available context for unchanged files and avoid unnecessary full-repository scans. Never skip required security or verification checks to save tokens.
4. State the intended change and how to verify it. Work only in the authorized phase and paths. Preserve unrelated edits, working behavior and public contracts. Prefer the smallest coherent change and avoid unnecessary rewrites.

## Implementation standards

- Follow approved boundaries. Keep frontend presentation separate from backend policy. Keep domain rules independent of web, persistence and identity adapters. Use another module's public operations instead of reaching into its storage. Keep contracts and error behavior aligned with [API guidance](docs/API.md).
- Use clear domain names, small cohesive functions, explicit types at boundaries and the repository's formatting rules. Handle failures explicitly. Avoid unchecked casts, suppressed diagnostics and broad exception handling that hides errors. Explain non-obvious constraints in comments.
- Keep user-facing text localizable in Khmer and English. Check keyboard use, focus, small screens and real empty/error states against the [UI guidelines](docs/UI_UX_GUIDELINES.md).
- Reuse existing libraries. Justify new dependencies by need, compatibility, license, security and maintenance cost. Use the approved package manager, pinned tools, wrappers and lockfiles. Review dependency changes and vulnerability findings. Avoid unrelated upgrades or changes to integrity checks.
- For schema changes, use ordered, versioned Flyway migrations once adopted. Never edit applied migrations. Document compatibility, backfill, recovery and rollout order. Verify fresh and upgrade paths with synthetic data. See [database guidance](docs/DATABASE.md).

## Trust boundaries

- Authenticate and authorize every protected backend operation. Deny by default. Check the action, active school membership, target resource and relevant relationship. A UI control, role label, client-supplied school identifier or token alone cannot authorize access.
- Scope tenant reads and writes, joins, exports, reports, background work and any cache keys to the authorized school. Enforce tenant ownership in database constraints. Include negative tests involving a second school and same-school users without the required relationship.
- Validate types, lengths, ranges, identifiers and writable fields on the server. Use parameterized queries. Keep sensitive data out of errors, logs, examples and fixtures. Follow [security requirements](docs/SECURITY.md).
- Never print, commit or embed credentials or real student records. Use secure environment bindings for secrets and keep examples value-free. Report suspected exposure through the authorized channel without repeating the value.

## Git workflow

- Within an authorized task, you may stage task-related changes, commit verified work, push the task's feature branch and open a pull request for review. Respect narrower task restrictions, including read-only requests. Leave unrelated changes out of the commit.
- Check the branch, destination, working tree and index before staging. Review the entire staged diff, check for secrets and run the required verification before committing. Stop on unexpected changes, failed checks or publication blockers.
- Obtain explicit owner approval for each direct push to `main`, merge or deployment. Approval for one action does not grant another. Never force push, including with a lease. Never discard others' changes, rewrite history or bypass checks. Destructive operations and architecture changes require explicit authorization.

## Verification and handoff

- Follow [testing guidance](docs/TESTING.md). Add or update tests for changed behavior, regressions and denial paths. Run relevant available checks and inspect actual results. Distinguish failed, skipped, blocked and unrun checks. Never claim a pass without successful execution.
- Update affected specifications, decisions and project status in the same task. Label proposals and unresolved questions accurately. Record approvals only with explicit evidence.
- Inspect the final diff, untracked files and Git status. After a push, verify the intended remote branch points to the reviewed commit.
- Keep the current task and project status concise. On completion, summarize verified outcomes, blockers and approval status in [task history](tasks/HISTORY.md). Keep the next planned task separate from authorization to execute it.
- For routine reports, aim for 150–300 words in Khmer. Use Khmer headings for Status, Changes, Verification, Blockers, Git status and Next action, in that order. Include scope, affected paths, relevant test results, limitations, pending decisions and the next review point. Omit standing instructions. Include full file contents or extensive logs only when explicitly requested or needed to investigate a failure. Stop at the assigned phase boundary.
