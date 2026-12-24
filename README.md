# SalaFlow

SalaFlow is a planned Khmer and English educational SaaS platform for Cambodian schools. It brings school operations, student records, learning management and interactive classroom tools into one product vision.

The frontend foundation in [frontend/](frontend/package.json) serves a static Khmer and English placeholder. It requires no credentials, external services or backend. The Project Manager's Phase 01.1 report-level review passed. Final documentation approval remains pending.

## Run the frontend

Use Node.js 24 and pnpm 11.25.0. From the repository root, run the following commands.

```sh
cd frontend
pnpm install --frozen-lockfile
pnpm dev
```

Open the local address printed by Next.js (port 3000 by default). The root route should show SalaFlow and the development notice in both languages. Stop the server with Ctrl+C.

## Verify the frontend

From `frontend/`, run each check before starting the production server.

```sh
pnpm lint
pnpm typecheck
pnpm build
pnpm start
```

Check that `/` returns HTTP 200 with the bilingual notice and loads the compiled Tailwind stylesheet. The App Router entry points are in `src/app/`. Next.js generates `next-env.d.ts` and `.next/` locally. Commit the pnpm lockfile when dependencies change.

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
