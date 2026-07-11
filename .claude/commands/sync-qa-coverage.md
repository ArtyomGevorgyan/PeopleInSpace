---
description: Sync QA coverage end-to-end — update UI test case docs, then implement, verify, and fix Kaspresso/XCUITest for newly covered cases. Fully automatic; nothing requires manual intervention except genuinely ambiguous cases the automation agent can't confidently resolve.
---

# Sync QA Coverage

Run this pipeline in order. Do not skip steps or reorder them.

## Step 1 — Update test case documentation

Invoke the `qa-test-case-writer` sub-agent. Capture its final summary, specifically how many new test cases were added, per screen.

**If zero new test cases were added:** stop here. Tell the user nothing changed since the last run, so there's nothing new to automate.

**If one or more new test cases were added:** proceed to Step 2.

## Step 2 — Generate and verify automation

Invoke the `qa-automation-writer` sub-agent. For each newly-documented case, it adds any missing locator directly to source, writes the test, runs it, and fixes mechanical failures before moving to the next case. It will also automatically skip any case already covered by existing automated tests, so this is safe to run even if earlier cases were already automated in a prior run.

## Step 3 — Final combined report

Present one combined summary to the user covering both agents' results:
- New test cases added, by screen; any cases flagged for review; new screens discovered (from Step 1).
- Tests written and verified per platform, by screen; any cases blocked and why (from Step 2).
