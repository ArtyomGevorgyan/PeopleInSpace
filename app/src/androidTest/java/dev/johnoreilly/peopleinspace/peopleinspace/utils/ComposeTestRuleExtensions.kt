package dev.johnoreilly.peopleinspace.pages

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag

/**
 * Reads the rendered text of the node identified by [tag]. Used by tests that need to compare
 * live (non-fixture) data shown in one place (e.g. a list row) against another (e.g. the detail
 * screen it navigates to), where the exact value can't be known ahead of time.
 *
 * `useUnmergedTree = true` because several of this app's rows (e.g. `PersonView`'s Card) merge
 * descendant semantics into a single parent node -- see PersonListPage.row()'s comment for why
 * every per-row query in this suite targets the unmerged tree.
 */
fun ComposeTestRule.textOf(tag: String, useUnmergedTree: Boolean = true): String =
    onNodeWithTag(tag, useUnmergedTree = useUnmergedTree)
        .fetchSemanticsNode()
        .config[SemanticsProperties.Text]
        .joinToString(separator = "") { it.text }
