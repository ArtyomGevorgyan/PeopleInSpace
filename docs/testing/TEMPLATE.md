# Test Case Template & Schema (shared contract)

This file is the single source of truth for how UI test cases are structured in this project. Both `qa-test-case-writer` (writes/updates this doc) and `qa-automation-writer` (reads this doc to generate Kaspresso/XCUITest code) must follow this schema exactly. If you need to change the schema, edit it here first — do not let the two agents drift into their own conventions.

## File layout

One file per screen in `docs/testing/test-cases/`, named with the screen's kebab-case name only (no app name prefix), e.g. `person-list.md`, `person-detail.md`, `iss-position.md`. Cross-cutting, non-screen-specific cases (tab switching, adaptive layout, backgrounding, back-stack) live in `app-navigation.md`.

## Table schema

Each screen file contains exactly one Markdown table with these columns, in this order:

| ID | Title | Preconditions | Steps | Expected Result | Platform | Priority |

- **ID** — `<SCREEN>-<PLATFORM>-<NUM>`, e.g. `PL-AND-001`, `PL-IOS-004`, `PL-BOTH-002`. Screen prefixes: `PL` (person-list), `PD` (person-detail), `ISS` (iss-position), `NAV` (app-navigation). New screens get a new short uppercase prefix, chosen to be unambiguous, and recorded as a comment at the top of that screen's file the first time it's created.
- **Title** — short one-line description of the scenario.
- **Preconditions** — app/data state required before the steps run.
- **Steps** — numbered, atomic, unambiguous user actions.
- **Expected Result** — one primary observable outcome. Prefer structural/behavioral assertions ("detail screen shows the tapped row's name") over hardcoded live-data values, since data comes from a live public API with no fixed dataset.
- **Platform** — exactly one of `Android`, `iOS`, `Both`.
- **Priority** — `High`, `Med`, or `Low`.

## Test case categories (coverage guidance only — not a table column)

These categories are not displayed in the table. They exist purely as a checklist so case generation covers the right ground for each screen — every case still belongs to one of these conceptually, it's just not recorded as a column:

`Functional`, `Empty/Loading`, `Error/Network`, `Data Edge Case`, `Navigation/State`, `Map Edge Case` (iss-position only), `Platform Divergence`.

## Review-flag convention

When an existing case can no longer be confirmed against current source, do not delete it. Insert directly above the row:

```
> ⚠️ NEEDS REVIEW (as of YYYY-MM-DD) — could not confirm this still applies to current source. Verify before removing.
```

Leave the row itself in place beneath the flag.

## Numbering rule

IDs are append-only and sequential per screen+platform prefix. Never reuse, reorder, or renumber existing IDs, even across many runs over time.

## What does NOT belong in these files

- No accessibility/VoiceOver/TalkBack test cases.
- No locator/identifier notes (`qa-automation-writer` adds locators directly to source as it automates each case, and reports on it conversationally — never written to these files).
- No automation code (that's `qa-automation-writer`'s job, written to the app/test source trees, not here).
