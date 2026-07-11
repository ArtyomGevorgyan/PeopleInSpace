---
description: Run only the automation-generation phase — implement Kaspresso/XCUITest code for any documented test cases not yet automated, independent of whether test-case docs were just updated.
---

# Generate Automation

Invoke the `qa-automation-writer` sub-agent directly.

Use this when you want to (re-)run automation generation on its own — for example, to backfill automation for older documented cases that were never automated, without re-running test case generation first.

`qa-automation-writer` is idempotent: it skips any case already covered by an existing automated test (identified via `// Covers: <ID>` comments), adds any missing locator itself as it goes, and runs and verifies each test before moving to the next case.

Present its final summary to the user as-is.
