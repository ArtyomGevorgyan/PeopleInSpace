package dev.johnoreilly.peopleinspace.tests

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.pages.PersonDetailPage
import dev.johnoreilly.peopleinspace.pages.PersonListPage
import dev.johnoreilly.peopleinspace.pages.textOf
import dev.johnoreilly.peopleinspace.personlist.PersonListTag
import dev.johnoreilly.peopleinspace.tests.fixtures.PeopleFixtures
import io.github.kakaocup.compose.node.element.KNode
import org.junit.Assert.assertEquals
import org.junit.Test

/** Person Detail screen -- see docs/testing/test-cases/person-detail.md */
class PersonDetailTests : BaseTest() {

    private val listPage get() = PersonListPage(composeTestRule)
    private val detailPage get() = PersonDetailPage(composeTestRule)

    private fun waitForListAndTapFirstRow() {
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
            // one match and throws immediately (rather than letting waitUntil retry) if the tag
            // doesn't exist yet, e.g. while still in the Loading state.
            composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
        }
        listPage.row(0).performClick()
    }

    // Covers: PD-BOTH-001
    @Test
    fun detailScreenShowsSelectedNameAndCraft() = run {
        // Live repository -- Preconditions only require having navigated from the list.
        launchApp()
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
            // one match and throws immediately (rather than letting waitUntil retry) if the tag
            // doesn't exist yet, e.g. while still in the Loading state.
            composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
        }
        val rowName = composeTestRule.textOf("person0")
        val rowCraft = composeTestRule.textOf(CommonTestTags.personCraft(0))
        step("tap the first row") {
            listPage.row(0).performClick()
        }
        step("assert the detail screen shows the same name and craft") {
            detailPage.name.assertIsDisplayed()
            assertEquals(rowName, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_NAME))
            assertEquals(rowCraft, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_CRAFT))
        }
    }

    // Covers: PD-AND-001
    @Test
    fun backButtonShownOnCompactWidthAndReturnsToList() = run {
        // Live repository -- Preconditions only describe a compact-width window (the default for a
        // phone emulator/device) and a normal row tap.
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert a back button is shown and returns to the list") {
            detailPage.backButton.assertIsDisplayed()
            detailPage.backButton.performClick()
            composeTestRule.waitUntil(timeoutMillis = 15_000) {
                // Guard with the non-throwing onAllNodesWithTag first -- onNodeWithTag asserts exactly
                // one match and throws immediately (rather than letting waitUntil retry) if the tag
                // doesn't exist yet, e.g. while still in the Loading state.
                composeTestRule.onAllNodesWithTag(PersonListTag).fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onNodeWithTag(PersonListTag).onChildren().fetchSemanticsNodes().isNotEmpty()
            }
            listPage.list.assertIsDisplayed()
        }
    }

    // Covers: PD-BOTH-002
    @Test
    fun personWithoutImageShowsPlaceholder() = run {
        useFixture(PeopleFixtures.noImagePerson)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert the image placeholder is shown") {
            detailPage.imagePlaceholder.assertIsDisplayed()
        }
    }

    // Covers: PD-BOTH-003
    @Test
    fun blankNationalityHidesNationalitySection() = run {
        useFixture(PeopleFixtures.blankNationalityPerson)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert no nationality section is rendered") {
            detailPage.nationalitySection.assertDoesNotExist()
        }
    }

    // Covers: PD-BOTH-004
    @Test
    fun missingBiographyShowsFallbackMessage() = run {
        useFixture(PeopleFixtures.blankBioPerson)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert the fallback 'No biography available' message is shown") {
            detailPage.bioEmpty.assertIsDisplayed()
        }
    }

    // Covers: PD-BOTH-005
    @Test
    fun biographyDisplayedInFullWhenPresent() = run {
        useFixture(PeopleFixtures.longBioPerson)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert the full (untruncated) bio text is shown") {
            detailPage.bioText.assertIsDisplayed()
            assertEquals(PeopleFixtures.longBioText, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_BIO_TEXT))
        }
    }

    // Covers: PD-BOTH-006
    // Android half of this platform-divergence case: proves Android's detail screen has no
    // "Additional Information" section by asserting the shared CommonTestTags constants iOS uses
    // for that section are never present on Android's composable tree. The iOS half (asserting
    // these elements *do* exist there) is covered by PD-IOS-002 / the iOS PersonDetailTests.
    @Test
    fun androidDetailScreenHasNoAdditionalInformationSection() = run {
        // Live repository -- this only checks for the absence of an iOS-only section.
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert no Additional Information section exists on Android") {
            KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_ADDITIONAL_INFO_SPACECRAFT) }
                .assertDoesNotExist()
            KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_ADDITIONAL_INFO_MISSION) }
                .assertDoesNotExist()
        }
    }

    // Covers: PD-BOTH-007
    // Android half: with a non-blank (but never-resolving) image URL, Android shows neither the
    // null-image placeholder nor any explicit loading indicator/message (there is none on Android --
    // PERSON_DETAIL_IMAGE_LOADING is an iOS-only tag). The iOS half (asserting the loading spinner +
    // caption *do* appear) is covered by PD-IOS-003 / the iOS PersonDetailTests.
    @Test
    fun androidImageLoadingStateHasNoExplicitIndicator() = run {
        useFixture(PeopleFixtures.unresolvableImagePerson)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert no placeholder icon and no explicit loading indicator are shown") {
            detailPage.imagePlaceholder.assertDoesNotExist()
            KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_IMAGE_LOADING) }.assertDoesNotExist()
        }
    }

    // Covers: PD-BOTH-008
    @Test
    fun detailScreenDisplaysUnicodeNameCorrectly() = run {
        useFixture(PeopleFixtures.unicodeNames)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert the full unicode name is shown in the header") {
            assertEquals(PeopleFixtures.UNICODE_NAME, composeTestRule.textOf(CommonTestTags.PERSON_DETAIL_NAME))
        }
    }

    // Covers: PD-BOTH-009
    // Android half of this platform-divergence case: proves Android renders a leading icon in both
    // the craft card and the nationality card. The iOS half (asserting neither section has a leading
    // icon there) is covered by PersonDetailTests.testCraftAndNationalitySectionsHaveNoLeadingIcon on
    // iOS. Uses the `default` fixture (rather than live data) only to guarantee non-blank
    // nationality, as this case's Preconditions require.
    @Test
    fun craftAndNationalityCardsShowLeadingIcon() = run {
        useFixture(PeopleFixtures.default)
        launchApp()
        step("navigate to the detail screen") {
            waitForListAndTapFirstRow()
        }
        step("assert both the craft card and nationality card show a leading icon") {
            detailPage.craftIcon.assertIsDisplayed()
            detailPage.nationalityIcon.assertIsDisplayed()
        }
    }
}
