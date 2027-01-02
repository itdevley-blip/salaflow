# Current task

## Task ID and phase

SF-050 — Phase 05, Design System & Dashboard.

## Objective

Prepare a reusable visual foundation and accessible Khmer and English dashboard shell for SalaFlow.

## Scope

Frontend design tokens, shared controls used by the shell, responsive navigation, school and account context, language selection and dashboard states. Keep business workflows in their respective later phases.

## Relevant references

- [Project status and open risks](../PROJECT_STATUS.md), [roadmap](../docs/ROADMAP.md) and [frontend instructions](../frontend/AGENTS.md)
- [UI guidelines](../docs/UI_UX_GUIDELINES.md), [testing](../docs/TESTING.md) and [frontend setup](../README.md)
- [U3 permissions](../docs/DECISIONS.md#u3-school-permissions), [U4 isolation](../docs/DECISIONS.md#u4-school-isolation) and [security](../docs/SECURITY.md#school-isolation)

## Acceptance criteria

- Reuse typography, spacing, colors and focus styles. Verify Khmer shaping, mixed-language wrapping and legibility at mobile and desktop widths.
- Verify sidebar and drawer navigation with keyboard, touch and a screen reader. Check focus restoration, contrast, zoom and language switching.
- Demonstrate loading, empty, error and available states in both languages. Distinguish zero from unavailable data. Clear stale school context on a school change.
- Run frontend lint, typecheck and production build. Record browser and accessibility results, including any unverified checks.

## Task-specific constraints

Use synthetic fixtures for state checks. Never present sample analytics as real school data. Keep authorization on the backend and preserve the SF-040 isolation controls. No new academic workflows, production data or deployment.

## Authorization status

Planning only. Implementation requires explicit owner authorization for SF-050.

## Execution status

Not started. Phase 04 completion and verification are recorded in [task history](HISTORY.md).
