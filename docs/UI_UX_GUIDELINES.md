# UI and UX guidelines

## Approved visual direction

The owner approved the school dashboard mockups as the SF-050A visual reference. The [component preview](../frontend/src/app/components/preview.tsx) demonstrates the light theme with synthetic values. The illustration comes from the approved school scene. The [navigation preview](../frontend/src/app/app/layout.tsx) reuses these tokens and controls. Dashboard integration remains pending.

- Use the [Tailwind tokens](../frontend/src/app/globals.css) for surfaces, borders, type, focus and states. Pair Deep Teal `#006B60` with white. Always use dark ink `#142F32` on Golden Yellow `#FFBE47`.
- Space content in 4 px increments with an 8 px base rhythm. Use 10 px control corners, 20 px panel corners and at least 44 px touch targets. Allow controls to grow with text. Keep the 3 px focus outline visible.
- Reuse [Button, TextLink and Field](../frontend/src/components/ui/controls.tsx) and [Panel and Notice](../frontend/src/components/ui/feedback.tsx). Supply a visible loading label. Give live feedback a status or alert role only when appropriate.
- Use [typed messages](../frontend/src/i18n/components.ts) for complete phrases in both [locales](../frontend/src/i18n/locales.ts). The preview defaults to Khmer, updates the document language and preserves form edits in memory. It stores no preferences.

### Dependency review

The [pinned frontend packages](../frontend/package.json) include Fontsource variable fonts (OFL-1.1) for self-hosted Inter and Kantumruy Pro, Lucide React (ISC) for consistent icons compatible with React 19 and development-only axe-core (MPL-2.0) for browser checks. These add font assets, imported icons and lockfile maintenance. Review licenses and repeat the audit on upgrades. Native controls and typed catalogs cover this scope without shadcn/ui or next-intl.

## Layout and reusable patterns

- Use a persistent sidebar on wide screens and a keyboard-accessible navigation drawer on narrow screens. Keep the current school, page title and account controls clear in the header. Restore focus when a drawer closes.
- Define consistent design tokens for text styles, colors, spacing, borders, radii and focus indicators. Reuse buttons, form fields, tables, dialogs and status messages. Keep animation minimal and respect reduced motion preferences.
- Show actions appropriate to the user's school and role. On school change, remove the previous school's roster and counts before loading new data. [Backend authorization](SECURITY.md) remains mandatory.

### Navigation preview

The [shared layout](../frontend/src/components/navigation/shell.tsx) uses a persistent sidebar at 64 rem and above. On narrower screens a modal drawer presents the same links, school choice and language control. Escape restores the opener. Widening the screen while the drawer is open moves focus to the main region. The header account dialog selects a synthetic membership scenario.

Language and school selection last for the mounted layout. Changing schools immediately replaces the previous content subtree. A single school is selected automatically. Without membership, the page explains how to change the example and renders no school content. Navigation links and sample account labels confer no permissions. The section pages contain no academic workflows.

## Accessible forms and tables

Give inputs persistent labels, required indicators, help text and actionable inline errors. Associate messages with their fields, preserve valid entries and focus the first invalid field or an error summary. Support a logical tab order, visible focus, keyboard submission and Escape where appropriate.

Use table captions, proper header associations and accessible sort controls. Keep names and row actions unambiguous on narrow screens. Preserve table relationships when scrolling or switching to a compact view. Pair color with text or icons and check contrast and zoom.

## Khmer and English

Use Inter for Latin text and Kantumruy Pro for Khmer, with suitable system fallbacks. Test mixed-script names, combining marks, line height and wrapping with native readers. Avoid fixed text heights and truncation of essential labels. Set page and passage languages, translate complete messages and format dates and numbers by locale. Switching language should preserve the selected school and unsaved work.

## Attendance screen review

| State | What the user should experience |
| --- | --- |
| Loading | Announce progress and prevent edits until the authorized roster arrives. |
| Empty | Explain that no eligible students were found and offer an appropriate next step. |
| Error | Explain what failed, retain safe unsaved changes within the same context and offer retry or conflict review. |
| Success | Confirm the saved class and period without moving keyboard focus unexpectedly. |

Show dashboard counts only from authorized, recorded data. Distinguish zero from unavailable data. Never present sample analytics as real school results. Check each state in both languages with keyboard, touch and a screen reader.
