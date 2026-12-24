# UI and UX guidelines

The proposed design is a modern, professional SaaS interface for everyday school work. Start in light mode and use semantic color tokens to support future dark mode. The current frontend has only a static placeholder.

## Layout and reusable patterns

- Use a persistent sidebar on wide screens and a keyboard-accessible navigation drawer on narrow screens. Keep the current school, page title and account controls clear in the header. Restore focus when a drawer closes.
- Define consistent design tokens for text styles, colors, spacing, borders, radii and focus indicators. Reuse buttons, form fields, tables, dialogs and status messages. Keep animation minimal and respect reduced motion preferences.
- Show actions appropriate to the user's school and role. On school change, remove the previous school's roster and counts before loading new data. [Backend authorization](SECURITY.md) remains mandatory.

## Accessible forms and tables

Give inputs persistent labels, required indicators, help text and actionable inline errors. Associate messages with their fields, preserve valid entries and focus the first invalid field or an error summary. Support a logical tab order, visible focus, keyboard submission and Escape where appropriate.

Use table captions, proper header associations and accessible sort controls. Keep names and row actions unambiguous on narrow screens. Preserve table relationships when scrolling or switching to a compact view. Pair color with text or icons and check contrast and zoom.

## Khmer and English

Propose Inter for Latin text and Kantumruy Pro for Khmer, with suitable system fallbacks. Test mixed-script names, combining marks, line height and wrapping with native readers. Avoid fixed text heights and truncation of essential labels. Set page and passage languages, translate complete messages and format dates and numbers by locale. Switching language should preserve the selected school and unsaved work.

## Attendance screen review

| State | What the user should experience |
| --- | --- |
| Loading | Announce progress and prevent edits until the authorized roster arrives. |
| Empty | Explain that no eligible students were found and offer an appropriate next step. |
| Error | Explain what failed, retain safe unsaved changes within the same context and offer retry or conflict review. |
| Success | Confirm the saved class and period without moving keyboard focus unexpectedly. |

Show dashboard counts only from authorized, recorded data. Distinguish zero from unavailable data. Never present sample analytics as real school results. Check each state in both languages with keyboard, touch and a screen reader.
