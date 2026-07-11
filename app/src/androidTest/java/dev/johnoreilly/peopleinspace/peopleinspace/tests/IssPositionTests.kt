package dev.johnoreilly.peopleinspace.tests

import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.pages.IssPositionPage
import dev.johnoreilly.peopleinspace.pages.textOf
import dev.johnoreilly.peopleinspace.tests.fixtures.PeopleFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** ISS Position screen -- see docs/testing/test-cases/iss-position.md */
class IssPositionTests : BaseTest() {

    private val page get() = IssPositionPage(composeTestRule)

    private fun navigateToIssTab() {
        page.navBar.issPositionTab.performClick()
    }

    // Covers: ISS-BOTH-001
    @Test
    fun coordinateCardShowsDefaultZeroBeforeFirstPoll() = run {
        // Fixture: a flow that never emits, to deterministically hold the IssPosition(0.0, 0.0)
        // default -- the real poll can resolve almost immediately, making this too transient to
        // reliably assert against live data.
        useFixture(PeopleFixtures.issNeverPolls)
        launchApp()
        step("navigate to the ISS Position tab") {
            navigateToIssTab()
        }
        step("assert the coordinate card shows the 0.0/0.0 default") {
            page.latitudeValue.assertTextEquals("0.0")
            page.longitudeValue.assertTextEquals("0.0")
        }
    }

    // Covers: ISS-BOTH-002
    @Test
    fun coordinateValuesUpdateAsPositionIsPolled() = run {
        // Live repository -- Preconditions only require network availability, and this case is
        // specifically about observing real poll-driven updates over time.
        launchApp()
        step("navigate to the ISS Position tab") {
            navigateToIssTab()
        }
        val initialLatitude = composeTestRule.textOf(CommonTestTags.ISS_LATITUDE_VALUE)
        val initialLongitude = composeTestRule.textOf(CommonTestTags.ISS_LONGITUDE_VALUE)
        step("wait through more than one poll interval (~10s)") {
            Thread.sleep(12_000)
        }
        step("assert the displayed coordinates updated") {
            val updatedLatitude = composeTestRule.textOf(CommonTestTags.ISS_LATITUDE_VALUE)
            val updatedLongitude = composeTestRule.textOf(CommonTestTags.ISS_LONGITUDE_VALUE)
            assertTrue(
                "expected latitude or longitude to change after a poll interval",
                initialLatitude != updatedLatitude || initialLongitude != updatedLongitude
            )
        }
    }

    // Covers: ISS-BOTH-003
    // osmdroid's Marker has no accessibility/testTag hook, so the map marker's rendered geographic
    // position can't be inspected directly. This was previously worked around by resolving
    // ISSPositionViewModel in-process via `ViewModelProvider(activity)[ISSPositionViewModel::class.java]`
    // and comparing its `position` state to the coordinate card -- but that resolves a *different*
    // ViewModel instance than the one `koinViewModel<ISSPositionViewModel>()` created for the actual
    // Compose UI (verified empirically: it always read back the StateFlow's initial
    // `IssPosition(0.0, 0.0)`, never the fixture's position). Since `position` uses
    // `SharingStarted.WhileSubscribed(5000)`, and nothing collects this second instance's flow, it
    // can never update -- so this isn't a timing race that a longer wait would fix, it's a genuinely
    // separate, uncollected object. Same accepted gap as iOS's `ISS-BOTH-003` (XCTSkip'd in
    // IssPositionTests.swift) -- recorded as a skip so the gap stays visible rather than silently
    // passing or flakily failing.
    @Test
    fun mapMarkerTracksSameCoordinatesAsCard() {
        assumeTrue(
            "No reliable way to inspect the osmdroid map marker's rendered position from an " +
                "instrumented test -- see this test's kdoc and ISS-BOTH-003 in iss-position.md.",
            false
        )
    }

    // Covers: ISS-BOTH-004
    @Test
    fun pollFailuresRetainLastKnownPositionWithoutError() = run {
        // Fixture: emits once, then hangs forever without erroring -- a deterministic stand-in for
        // "network lost mid-session" (the real repository swallows poll failures silently the same
        // way: it just stops emitting), avoiding a flaky airplane-mode/adb toggle.
        useFixture(PeopleFixtures.issSinglePollThenSilence)
        launchApp()
        step("navigate to the ISS Position tab and confirm the initial position is shown") {
            navigateToIssTab()
            page.latitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.latitude.toString())
        }
        step("wait through at least one more poll interval") {
            Thread.sleep(12_000)
        }
        step("assert the last known coordinates are still shown, with no error/blank state") {
            page.latitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.latitude.toString())
            page.longitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.longitude.toString())
        }
    }

    // Covers: ISS-BOTH-005
    @Test
    fun returningToTabPreservesLastKnownCoordinates() = run {
        useFixture(PeopleFixtures.issDefault)
        launchApp()
        step("open the ISS Position tab and confirm a resolved position is shown") {
            navigateToIssTab()
            page.latitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.latitude.toString())
        }
        step("switch to the People tab, then back to ISS Position") {
            page.navBar.peopleTab.performClick()
            page.navBar.issPositionTab.performClick()
        }
        step("assert the previously observed coordinates are shown immediately, not reset to 0.0") {
            page.latitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.latitude.toString())
            page.longitudeValue.assertTextEquals(PeopleFixtures.defaultIssPosition.longitude.toString())
        }
    }

    // Covers: ISS-BOTH-006
    @Test
    fun negativeCoordinatesRenderCorrectly() = run {
        useFixture(PeopleFixtures.issNegative)
        launchApp()
        step("navigate to the ISS Position tab") {
            navigateToIssTab()
        }
        step("assert the negative coordinates are fully shown with a leading minus sign") {
            page.latitudeValue.assertTextEquals("-33.8688")
            page.longitudeValue.assertTextEquals("-70.6693")
        }
    }

    // Covers: ISS-AND-001
    // osmdroid's Marker/zoom level/DefaultMapProperties (ISSMapView.android.kt) are internal map
    // configuration with no semantics/testTag hook -- osmdroid's Marker composable exposes nothing to
    // Compose's semantics tree, and there is no ISSPositionViewModel-exposed state for zoom level,
    // marker count/title, or "which map technology is active" the way ISS-BOTH-003's marker
    // *position* could (in principle) be bypassed through. Same accepted-gap category as
    // ISS-BOTH-003 above (see qa-automation-writer Step 2.5); recorded as a skip so the gap stays
    // visible rather than silently absent or asserted against a guessed locator.
    @Test
    fun androidMapRendersOsmdroidWithFixedZoomAndSingleMarker() {
        assumeTrue(
            "No accessibility/semantics hook exists for osmdroid's zoom level, marker count, or " +
                "marker title from an instrumented test -- see ISS-AND-001 in iss-position.md.",
            false
        )
    }

    // Covers: ISS-BOTH-007
    // Android half of this platform-divergence case: comparing map rendering technology (osmdroid vs
    // MapKit) is a source-level fact, not something expressible via the Compose semantics tree or
    // ISSPositionViewModel state. The iOS half is XCTSkip'd in IssPositionTests.swift.
    @Test
    fun androidMapRenderingTechnologyComparisonHasNoRuntimeAssertion() {
        assumeTrue(
            "Map rendering technology (osmdroid vs MapKit) is a source-level fact, not something " +
                "expressible via the Compose semantics tree or ISSPositionViewModel state -- see " +
                "ISS-BOTH-007 in iss-position.md.",
            false
        )
    }
}
