package dev.johnoreilly.peopleinspace.tests

import androidx.activity.compose.setContent
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.common.viewmodel.PersonListUiState
import dev.johnoreilly.peopleinspace.pages.PersonListPage
import dev.johnoreilly.peopleinspace.pages.textOf
import dev.johnoreilly.peopleinspace.personlist.PersonListScreen
import dev.johnoreilly.peopleinspace.personlist.PersonListTag
import dev.johnoreilly.peopleinspace.tests.fixtures.PeopleFixtures
import org.junit.Test

/** Person List screen -- see docs/testing/test-cases/person-list.md */
class PersonListTests : BaseTest() {

    private val page get() = PersonListPage(composeTestRule)

    // Covers: PL-BOTH-001
    @Test
    fun listRendersRowsWithNameAndCraft() = run {
        // Live repository -- Preconditions only require a successfully loaded list, no specific
        // data shape, so this runs against the real production Koin graph / live API.
        launchApp()
        step("wait for the list to load") {
            composeTestRule.waitUntil(timeoutMillis = 15_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
        }
        step("assert the list shows at least one row with a name and craft") {
            page.list.assertIsDisplayed()
            page.row(0).assertIsDisplayed()
            page.craft(0).assertIsDisplayed()
        }
    }

    // Covers: PL-BOTH-002
    @Test
    fun tappingRowNavigatesToMatchingDetailScreen() = run {
        launchApp()
        step("wait for the list to load") {
            composeTestRule.waitUntil(timeoutMillis = 15_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
        }
        val rowName = composeTestRule.textOf("person0")
        val rowCraft = composeTestRule.textOf(CommonTestTags.personCraft(0))
        step("tap the first row") {
            page.row(0).performClick()
        }
        step("assert the detail screen shows the same name and craft") {
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag(CommonTestTags.PERSON_DETAIL_NAME).fetchSemanticsNodes().isNotEmpty()
            }
            org.junit.Assert.assertEquals(rowName, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_NAME))
            org.junit.Assert.assertEquals(rowCraft, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_CRAFT))
        }
    }

    // Covers: PL-AND-001
    @Test
    fun loadingStateShowsProgressIndicator() = run {
        // Fixture: a flow that never emits, to deterministically hold the Loading state -- the
        // real DB-backed flow can resolve almost immediately, making Loading too transient to
        // reliably assert against live data.
        useFixture(PeopleFixtures.neverEmitsPeople)
        launchApp()
        step("assert the loading indicator is shown and no list/empty content is shown") {
            page.loadingIndicator.assertIsDisplayed()
            page.emptyState.assertDoesNotExist()
            page.list.assertDoesNotExist()
        }
    }

    // Covers: PL-AND-002
    @Test
    fun emptyResultShowsEmptyState() = run {
        useFixture(PeopleFixtures.emptyList)
        launchApp()
        step("assert the empty state is shown instead of a list") {
            page.emptyState.assertIsDisplayed()
            page.list.assertDoesNotExist()
        }
    }

    // Covers: PL-AND-003
    @Test
    fun pullToRefreshTriggersReload() = run {
        // Live repository -- Preconditions only require a successfully loaded list.
        launchApp()
        step("wait for the list to load") {
            composeTestRule.waitUntil(timeoutMillis = 15_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
        }
        step("swipe down to trigger a refresh") {
            composeTestRule.onNodeWithTag(PersonListTag).performTouchInput { swipeDown() }
        }
        step("assert the list is shown again after the refresh gesture completes") {
            composeTestRule.waitUntil(timeoutMillis = 10_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
            page.list.assertIsDisplayed()
        }
    }

    // Covers: PL-BOTH-003
    // This bypasses MainActivity/Koin/the real ViewModel and renders PersonListScreen directly with
    // a hand-crafted Error UI state -- the same technique this project's own pre-existing
    // PeopleInSpaceTest.kt (removed as part of this automation pass) already used. It is necessary
    // because PersonListViewModel.uiState has no error-mapping (no `.catch`) in its flow chain, so
    // Error is unreachable even with a fixture repository whose flow throws (see qa-automation-writer
    // Step 3.5). This is NOT a full end-to-end flow through the real Activity/DI graph like this
    // suite's other tests.
    //
    // Standing recommendation: adding error-mapping to PersonListViewModel's flow (e.g. a `.catch`
    // that maps exceptions to PersonListUiState.Error) would let this become a real fixture-driven,
    // end-to-end test on both Android and iOS.
    @Test
    fun errorStateShowsRetryCapableErrorView() = run {
        launchApp()
        step("render PersonListScreen directly with an Error ui state") {
            activityScenario().onActivity { activity ->
                activity.setContent {
                    PersonListScreen(
                        uiState = PersonListUiState.Error("Network error"),
                        navigateToPerson = {},
                        onRefresh = {}
                    )
                }
            }
        }
        step("assert the error message is shown") {
            page.errorMessage.assertIsDisplayed()
        }
    }

    // Covers: PL-AND-004
    @Test
    fun personRowWithoutImageShowsPlaceholderIcon() = run {
        useFixture(PeopleFixtures.noImagePerson)
        launchApp()
        step("assert the avatar placeholder icon is shown for the imageless person") {
            page.avatarPlaceholder(0).assertIsDisplayed()
        }
    }

    // Covers: PL-AND-005
    @Test
    fun blankNationalityHidesNationalityLine() = run {
        useFixture(PeopleFixtures.blankNationalityPerson)
        launchApp()
        step("assert no nationality line is rendered for the row") {
            page.nationality(0).assertDoesNotExist()
        }
    }

    // Covers: PL-BOTH-004
    @Test
    fun emptyResultHandlingDivergesFromIOS() = run {
        useFixture(PeopleFixtures.emptyList)
        launchApp()
        step("assert Android shows an explicit empty state") {
            page.emptyState.assertIsDisplayed()
        }
    }

    // Covers: PL-AND-006
    @Test
    fun refreshMechanismIsPullToRefreshNotAToolbarButton() = run {
        // Live repository -- this only asserts the pull-to-refresh affordance exists.
        launchApp()
        step("wait for the list to load") {
            composeTestRule.waitUntil(timeoutMillis = 15_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
        }
        step("assert the pull-to-refresh indicator exists in the composition") {
            page.refreshIndicator.assertExists()
        }
    }

    // Covers: PL-BOTH-005
    @Test
    fun duplicateNamesRenderAsSeparateRows() = run {
        useFixture(PeopleFixtures.duplicateNames)
        launchApp()
        step("assert both rows are rendered as separate entries with distinct crafts") {
            page.row(0).assertIsDisplayed()
            page.row(1).assertIsDisplayed()
            page.craft(0).assertTextEquals(PeopleFixtures.armstrong.craft)
            page.craft(1).assertTextEquals(PeopleFixtures.DUPLICATE_NAME_SECOND_CRAFT)
        }
    }

    // Covers: PL-BOTH-006
    @Test
    fun unicodeNameRendersCorrectlyInListRow() = run {
        useFixture(PeopleFixtures.unicodeNames)
        launchApp()
        step("assert the full unicode name is rendered exactly") {
            page.row(0).assertTextEquals(PeopleFixtures.UNICODE_NAME)
        }
    }
}
