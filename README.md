# SalaFlow

SalaFlow is a planned Khmer and English educational SaaS platform for Cambodian schools. It brings school operations, student records, learning management and interactive classroom tools into one product vision.

**Phase 01.1 is implemented. The Project Manager's report-level review passed.** Independent review and final approval of the documentation remain pending. This repository contains planning documents and engineering standards. It has no application, dependency manifests, migrations or runnable services. There are no installation, build or test commands yet.

## Where to start

| Question | Reference |
| --- | --- |
| What exists and what is authorized next? | [Project status](PROJECT_STATUS.md) and [roadmap](docs/ROADMAP.md) |
| Who uses SalaFlow and what belongs in the MVP? | [Product requirements](docs/PRD.md) |
| Which technical choices are proposals or still open? | [Architecture](docs/ARCHITECTURE.md) and [decision register](docs/DECISIONS.md) |
| How should school records and requests be handled? | [Database](docs/DATABASE.md), [API](docs/API.md) and [security](docs/SECURITY.md) |
| How should the interface work in both languages? | [UI/UX guidelines](docs/UI_UX_GUIDELINES.md) |
| How should changes be verified and released? | [Testing](docs/TESTING.md) and [deployment](docs/DEPLOYMENT.md) |

Read [engineering instructions](AGENTS.md) before editing. The [environment example](.env.example) documents how to handle future settings. It defines no required variables. Keep local values and private data out of Git.
