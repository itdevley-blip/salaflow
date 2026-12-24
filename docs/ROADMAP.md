# Development roadmap

This is the proposed sequence for the [product scope](PRD.md). Phase 00 is approved. Phase 01.1 is implemented and passed report-level review. Phase 01.1.1 prepares the documentation for independent review and a future Git baseline. Independent documentation, architecture and project owner approvals remain pending. Phase 01.2 has not started. The table describes expected evidence for review, without granting implementation or release authority.

| Phase | Milestone | Review evidence |
| --- | --- | --- |
| 00 | Discovery and Workspace Verification | Read-only inventory of checkout, tools and constraints. |
| 01.1 | Documentation and Engineering Standards | Sixteen files, scope and decision review, link checks, ignore checks and Git inventory. |
| 01.1.1 | Khmer Communication Policy, Documentation Review and Git Baseline Preparation | Durable language rules, content review findings and a proposed Git workflow. Staging, commit and publication remain outside this phase. |
| 01.2 | Development Environment Verification | Verify toolchain compatibility, JDK and wrapper prerequisites, registry access and remaining blockers. |
| 01.3 | Frontend Foundation | Reproducible Next.js and TypeScript setup with documented checks. |
| 01.4 | Backend Foundation | Reproducible Java 21 and Spring Boot build with Maven Wrapper and module boundaries. |
| 01.5 | Git Baseline and Integration Review | Review initial history, branch strategy and combined foundation checks before authorized Git operations. |
| 02 | Docker and Local Infrastructure | Reproducible local services, readiness checks and documented persistence behavior. |
| 03 | Authentication and Keycloak | Evaluate Auth.js and verify sign-in, expiry, logout and invalid token handling. |
| 04 | RBAC and Multi-tenancy | Review membership rules and RLS. Verify cross-school denial and same-school resource permissions. |
| 05 | Design System and Dashboard Shell | Accessible, responsive Khmer and English navigation and dashboard states. |
| 06 | School and Academic Settings | School settings, academic years and semesters with valid boundaries. |
| 07 | Teacher Management | School-scoped teacher records and permission checks. |
| 08 | Student Management | Protected student profiles and reviewed guardian relationships. |
| 09 | Classrooms, Subjects and Enrollment | Class rosters, teacher assignments and enrollment eligibility. |
| 10 | Attendance | Authorized recording, correction and duplicate prevention. |
| 11 | Examination and Gradebook | Examination setup, mark validation and change history. |
| 12 | Report Cards and Basic Analytics | Student report cards and a basic dashboard reconciled with recorded data. |
| 13 | MVP Integration and Security Review | End-to-end workflows, tenant isolation, bilingual accessibility, security and recovery evidence. |
| 14 | MVP Deployment and Pilot Testing | Explicit release approval, monitored pilot, feedback and recovery plan. |
| 15–19 | Product Expansion and Advanced DevOps | Separately prioritize LMS, advanced timetable, interactive teaching tools, AI, mobile applications, billing and measured infrastructure improvements. |

Apply localization, privacy and access checks throughout each relevant phase. Resolve [open decisions](DECISIONS.md) before dependent implementation. The Project Manager must authorize Phase 01.2 before work resumes.
