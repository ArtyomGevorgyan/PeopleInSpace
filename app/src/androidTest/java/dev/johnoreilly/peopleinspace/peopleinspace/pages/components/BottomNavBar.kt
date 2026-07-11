package dev.johnoreilly.peopleinspace.pages.components

import androidx.compose.ui.test.junit4.ComposeTestRule
import dev.johnoreilly.common.testtags.CommonTestTags
import io.github.kakaocup.compose.node.element.KNode

/**
 * The People / ISS Position navigation destinations, present on every top-level screen
 * (`NavigationSuiteScaffold` in `PeopleInSpaceApp.kt`). Shared across Pages instead of being
 * redeclared on each one.
 */
class BottomNavBar(private val composeTestRule: ComposeTestRule) {
    val peopleTab = KNode(composeTestRule) { hasTestTag(CommonTestTags.NAV_TAB_PEOPLE) }
    val issPositionTab = KNode(composeTestRule) { hasTestTag(CommonTestTags.NAV_TAB_ISS_POSITION) }
}
