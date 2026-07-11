package dev.johnoreilly.peopleinspace.tests

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.pages.IssPositionPage
import dev.johnoreilly.peopleinspace.pages.PersonDetailPage
import dev.johnoreilly.peopleinspace.pages.PersonListPage
import dev.johnoreilly.peopleinspace.pages.textOf
import dev.johnoreilly.peopleinspace.personlist.PersonListTag
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Cross-cutting navigation cases -- see docs/testing/test-cases/app-navigation.md */
class AppNavigationTests : BaseTest() {

    private val listPage get() = PersonListPage(composeTestRule)
    private val detailPage get() = PersonDetailPage(composeTestRule)
    private val issPage get() = IssPositionPage(composeTestRule)

    private fun waitForListLoaded() {
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            // `onNodeWithTag` asserts exactly one match, throwing immediately (rather than letting
            // `waitUntil` retry) if the tag doesn't exist yet -- e.g. while still in the Loading state,
            // before PersonListTag exists in the tree at all. Guard with the non-throwing
            // `onAllNodesWithTag` first so a slow-to-load list gets the full timeout instead of an
            // instant failure.
            composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Covers: NAV-BOTH-001
    @Test
    fun switchingTabsPreservesEachScreensState() = run {
        // Live repository -- Preconditions only require the People list already being loaded.
        launchApp()
        step("wait for the People list to load") {
            waitForListLoaded()
        }
        step("switch to ISS Position, then back to People") {
            listPage.navBar.issPositionTab.performClick()
            listPage.navBar.peopleTab.performClick()
        }
        step("assert the People tab shows the previously loaded list, not a loading state") {
            listPage.loadingIndicator.assertDoesNotExist()
            listPage.list.assertIsDisplayed()
        }
    }

    // Covers: NAV-AND-001
    // Requires running on a large-screen/tablet emulator or an expanded window size class, per this
    // case's own documented Preconditions -- on a standard phone-width emulator this assertion won't
    // hold (see NAV-AND-002, which covers the compact-width behavior instead). Self-skips (rather than
    // hard-failing) on a narrower device/emulator so this passes in CI on a phone while still running
    // for real on a tablet-class emulator or window.
    @Test
    fun expandedWindowShowsListAndDetailPanesSideBySide() = run {
        val screenWidthDp = InstrumentationRegistry.getInstrumentation().targetContext.resources
            .configuration.screenWidthDp
        assumeTrue(
            "Requires a Medium/Expanded window size class (>= 600dp wide) to show list and detail " +
                "panes side by side; this device/emulator is $screenWidthDp dp wide.",
            screenWidthDp >= 600
        )
        launchApp()
        step("wait for the list and tap the first row") {
            waitForListLoaded()
            listPage.row(0).performClick()
        }
        step("assert both the list and detail panes are visible, with no back button") {
            listPage.list.assertIsDisplayed()
            detailPage.name.assertIsDisplayed()
            detailPage.backButton.assertDoesNotExist()
        }
    }

    // Covers: NAV-AND-002
    @Test
    fun compactWindowNavigatesToFullScreenDetail() = run {
        launchApp()
        step("wait for the list and tap the first row") {
            waitForListLoaded()
            listPage.row(0).performClick()
        }
        step("assert the detail screen is full-screen with a back arrow, and the list is hidden") {
            detailPage.name.assertIsDisplayed()
            detailPage.backButton.assertIsDisplayed()
            // Material3 Adaptive's ListDetailPaneScaffold keeps the list pane composed at zero size
            // in compact width rather than removing it from the tree (verified via a semantics dump:
            // PersonList's node is still present at (0,0,0,0)px), so `assertDoesNotExist` is the wrong
            // check here -- it must be `assertIsNotDisplayed` instead.
            listPage.list.assertIsNotDisplayed()
        }
    }

    // Covers: NAV-AND-003
    @Test
    fun systemBackGestureFromDetailReturnsToList() = run {
        launchApp()
        step("navigate to the detail pane") {
            waitForListLoaded()
            listPage.row(0).performClick()
            detailPage.name.assertIsDisplayed()
        }
        step("trigger the system back gesture") {
            pressBack()
        }
        step("assert the app navigated back to the list, not exited") {
            listPage.list.assertIsDisplayed()
        }
    }

    // Covers: NAV-BOTH-002
    @Test
    fun backgroundingAndResumingPreservesCurrentTab() = run {
        launchApp()
        step("navigate to the ISS Position tab") {
            waitForListLoaded()
            listPage.navBar.issPositionTab.performClick()
            issPage.latitudeValue.assertIsDisplayed()
        }
        step("background and resume the app") {
            activityScenario().moveToState(Lifecycle.State.CREATED)
            activityScenario().moveToState(Lifecycle.State.RESUMED)
        }
        step("assert the app returns to the ISS Position tab, not the default People tab") {
            issPage.latitudeValue.assertIsDisplayed()
        }
    }

    // Covers: NAV-AND-004
    // The androidx.core.splashscreen splash screen itself is OS-rendered chrome outside the app's
    // own Compose view hierarchy -- no locator is possible for it. Verified indirectly instead: cold
    // launch the app and confirm the main content (the People list's loading or loaded state) becomes
    // visible within an expected time window, which implicitly confirms the splash screen displayed
    // and dismissed correctly without a blank/black frame hanging indefinitely.
    @Test
    fun coldLaunchShowsMainContentWithinExpectedTime() = run {
        step("cold-launch the app") {
            launchApp()
        }
        step("assert the People list screen's content appears within an expected time window") {
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag(CommonTestTags.PERSON_LIST_LOADING).fetchSemanticsNodes().isNotEmpty() ||
                    (composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                        composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty())
            }
        }
    }

    // Covers: NAV-AND-005
    // ActivityScenario.recreate() destroys and recreates MainActivity via the same
    // onSaveInstanceState/onCreate(Bundle) path a real device rotation or "Don't keep activities"
    // process-death recreation goes through, exercising exactly the PersonNavKey round-trip this
    // case's Expected Result documents. If PersonNavKey were missing/broken (e.g. a field added to
    // Assignment but not mirrored), this would crash with a non-serializable Bundle entry instead of
    // silently passing.
    @Test
    fun rotationWhileDetailShowingPreservesSelectedPersonWithoutCrashing() = run {
        // Live repository -- Preconditions only require the detail pane currently showing a selected person.
        launchApp()
        var rowName = ""
        var rowCraft = ""
        step("navigate to the detail pane") {
            waitForListLoaded()
            rowName = composeTestRule.textOf("person0")
            rowCraft = composeTestRule.textOf(CommonTestTags.personCraft(0))
            listPage.row(0).performClick()
            detailPage.name.assertIsDisplayed()
        }
        step("simulate a configuration change / process-death recreation") {
            activityScenario().recreate()
        }
        step("assert the app did not crash and still shows the same selected person's details") {
            detailPage.name.assertIsDisplayed()
            org.junit.Assert.assertEquals(rowName, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_NAME))
            org.junit.Assert.assertEquals(rowCraft, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_CRAFT))
        }
    }
}
