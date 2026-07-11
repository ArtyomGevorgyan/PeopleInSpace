//
//  IssPositionTests.swift
//  PeopleInSpaceSwiftUIUITests
//
//  See docs/testing/test-cases/iss-position.md
//

import XCTest

final class IssPositionTests: BaseTest {

    private var page: IssPositionPage { IssPositionPage(app: app) }

    private func navigateToIssTab() {
        page.tabBar.issPositionTab.tap()
    }

    // Covers: ISS-BOTH-001
    func testCoordinateCardShowsDefaultZeroBeforeFirstPoll() {
        // Fixture: a flow that never emits, to deterministically hold the IssPosition(0.0, 0.0) default.
        useFixture(PeopleFixtures.issNeverPolls)
        launchApp()
        XCTContext.runActivity(named: "navigate to the ISS Position tab") { _ in
            navigateToIssTab()
        }
        XCTContext.runActivity(named: "assert the coordinate card shows the 0.0/0.0 default") { _ in
            XCTAssertTrue(page.latitudeValue.waitForExistence(timeout: 5))
            XCTAssertEqual(page.latitudeValue.label, "0.0")
            XCTAssertEqual(page.longitudeValue.label, "0.0")
        }
    }

    // Covers: ISS-BOTH-002
    func testCoordinateValuesUpdateAsPositionIsPolled() {
        // Live repository -- Preconditions only require network availability, and this case is
        // specifically about observing real poll-driven updates over time.
        launchApp()
        XCTContext.runActivity(named: "navigate to the ISS Position tab") { _ in
            navigateToIssTab()
            XCTAssertTrue(page.latitudeValue.waitForExistence(timeout: 10))
        }

        let initialLatitude = page.latitudeValue.label
        let initialLongitude = page.longitudeValue.label

        var result: XCTWaiter.Result = .incorrectOrder
        XCTContext.runActivity(named: "wait through more than one poll interval (~10s)") { _ in
            // Poll interval is 10s, but a single fetch can take a few seconds on a slow connection, so
            // don't gate on a single fixed sleep -- wait up to 2.5 poll cycles for a change to land.
            let predicate = NSPredicate { _, _ in
                self.page.latitudeValue.label != initialLatitude || self.page.longitudeValue.label != initialLongitude
            }
            let expectation = XCTNSPredicateExpectation(predicate: predicate, object: nil)
            result = XCTWaiter().wait(for: [expectation], timeout: 25)
        }

        XCTContext.runActivity(named: "assert the displayed coordinates updated") { _ in
            XCTAssertEqual(
                result, .completed,
                "expected latitude or longitude to change after a poll interval"
            )
        }
    }

    // Covers: ISS-BOTH-003
    // XCUITest runs as a separate process with no access to the app's Swift/Kotlin objects, and
    // MapKit's legacy MapPin annotation has no accessibility hook to query even if it did -- unlike
    // Android, there's no in-process ViewModel-state bypass available here (see
    // qa-automation-writer Step 2.5).
    func testMapMarkerTracksSameCoordinatesAsCard() throws {
        throw XCTSkip("MapKit's MapPin annotation has no accessibility identifier, and XCUITest can't access the app's in-process ViewModel state the way the Android Kaspresso test does -- see ISS-BOTH-003 in iss-position.md.")
    }

    // Covers: ISS-BOTH-004
    func testPollFailuresRetainLastKnownPositionWithoutError() {
        // Fixture: emits once, then hangs forever without erroring -- a deterministic stand-in for
        // "network lost mid-session" that avoids a flaky Network Link Conditioner dependency.
        useFixture(PeopleFixtures.issSinglePollThenSilence)
        launchApp()
        XCTContext.runActivity(named: "navigate to the ISS Position tab and confirm the initial position is shown") { _ in
            navigateToIssTab()
            XCTAssertTrue(page.latitudeValue.waitForExistence(timeout: 5))
            XCTAssertEqual(page.latitudeValue.label, PeopleFixtures.defaultIssLatitude)
        }

        XCTContext.runActivity(named: "wait through at least one more poll interval") { _ in
            Thread.sleep(forTimeInterval: 12)
        }

        XCTContext.runActivity(named: "assert the last known coordinates are still shown, with no error/blank state") { _ in
            XCTAssertEqual(page.latitudeValue.label, PeopleFixtures.defaultIssLatitude)
            XCTAssertEqual(page.longitudeValue.label, PeopleFixtures.defaultIssLongitude)
        }
    }

    // Covers: ISS-BOTH-005
    func testReturningToTabPreservesLastKnownCoordinates() {
        useFixture(PeopleFixtures.issDefault)
        launchApp()
        XCTContext.runActivity(named: "open the ISS Position tab and confirm a resolved position is shown") { _ in
            navigateToIssTab()
            XCTAssertTrue(page.latitudeValue.waitForExistence(timeout: 5))
            XCTAssertEqual(page.latitudeValue.label, PeopleFixtures.defaultIssLatitude)
        }

        XCTContext.runActivity(named: "switch to the People tab, then back to ISS Position") { _ in
            page.tabBar.peopleTab.tap()
            page.tabBar.issPositionTab.tap()
        }

        XCTContext.runActivity(named: "assert the previously observed coordinates are shown immediately, not reset to 0.0") { _ in
            XCTAssertEqual(page.latitudeValue.label, PeopleFixtures.defaultIssLatitude)
            XCTAssertEqual(page.longitudeValue.label, PeopleFixtures.defaultIssLongitude)
        }
    }

    // Covers: ISS-BOTH-006
    func testNegativeCoordinatesRenderCorrectly() {
        useFixture(PeopleFixtures.issNegative)
        launchApp()
        XCTContext.runActivity(named: "navigate to the ISS Position tab") { _ in
            navigateToIssTab()
        }
        XCTContext.runActivity(named: "assert the negative coordinates are fully shown with a leading minus sign") { _ in
            XCTAssertTrue(page.latitudeValue.waitForExistence(timeout: 5))
            XCTAssertEqual(page.latitudeValue.label, PeopleFixtures.negativeIssLatitude)
            XCTAssertEqual(page.longitudeValue.label, PeopleFixtures.negativeIssLongitude)
        }
    }

    // Covers: ISS-IOS-001
    // MapKit's MapPin annotation and the Map's region/showsUserLocation configuration
    // (NativeISSMapView.swift) have no accessibility identifiers, and XCUITest can't access the app's
    // in-process view state -- same accepted-gap category as ISS-BOTH-003 above (see
    // qa-automation-writer Step 2.5).
    func testMapRendersViaMapKitWithUserLocationEnabled() throws {
        throw XCTSkip("MapKit's MapPin annotation and region/showsUserLocation configuration have no accessibility identifiers queryable from XCUITest -- see ISS-IOS-001 in iss-position.md.")
    }

    // Covers: ISS-BOTH-007
    // iOS half of this platform-divergence case: comparing map rendering technology (osmdroid vs
    // MapKit) is a source-level fact with no runtime UI hook to assert against. The Android half is
    // assumeTrue-skipped in IssPositionTests.kt.
    func testMapRenderingTechnologyComparisonHasNoRuntimeAssertion() throws {
        throw XCTSkip("Map rendering technology (osmdroid vs MapKit) is a source-level fact, not something queryable via XCUITest's accessibility tree -- see ISS-BOTH-007 in iss-position.md.")
    }
}
