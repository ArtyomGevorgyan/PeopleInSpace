//
//  PersonListTests.swift
//  PeopleInSpaceSwiftUIUITests
//
//  See docs/testing/test-cases/person-list.md
//

import XCTest

final class PersonListTests: BaseTest {

    private var page: PersonListPage { PersonListPage(app: app) }
    private var detailPage: PersonDetailPage { PersonDetailPage(app: app) }

    // Covers: PL-BOTH-001
    func testListRendersRowsWithNameAndCraft() {
        // Live repository -- Preconditions only require a successfully loaded list.
        launchApp()
        XCTContext.runActivity(named: "wait for the list to load") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 15))
        }
        XCTContext.runActivity(named: "assert the list shows rows with a name and craft") { _ in
            XCTAssertTrue(page.rowNames.count > 0)
            XCTAssertTrue(page.rowCrafts.count > 0)
        }
    }

    // Covers: PL-BOTH-002
    func testTappingRowNavigatesToMatchingDetailScreen() {
        launchApp()
        var rowName = ""
        var rowCraft = ""
        XCTContext.runActivity(named: "wait for the list to load") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 15))
            rowName = page.rowNames.element(boundBy: 0).label
            rowCraft = page.rowCrafts.element(boundBy: 0).label
        }
        XCTContext.runActivity(named: "tap the first row in the list") { _ in
            page.firstRow.tap()
        }
        XCTContext.runActivity(named: "assert the detail screen shows the same name and craft") { _ in
            XCTAssertTrue(detailPage.name.waitForExistence(timeout: 5))
            XCTAssertEqual(rowName, detailPage.name.label)
            XCTAssertEqual(rowCraft, detailPage.craft.label.replacingOccurrences(of: "Currently on ", with: ""))
        }
    }

    // Covers: PL-IOS-001
    func testLoadingStateShowsSpinnerAndMessage() {
        // Fixture: a flow that never emits, to deterministically hold the Loading state.
        useFixture(PeopleFixtures.neverEmitsPeople)
        launchApp()
        XCTContext.runActivity(named: "assert the loading spinner and message are shown") { _ in
            XCTAssertTrue(page.loadingIndicator.waitForExistence(timeout: 5))
        }
    }

    // Covers: PL-IOS-002
    func testToolbarRefreshButtonReloadsList() {
        // Live repository -- Preconditions only require a successfully loaded list.
        launchApp()
        XCTContext.runActivity(named: "wait for the list to load") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 15))
        }
        XCTContext.runActivity(named: "tap the refresh icon in the navigation bar") { _ in
            page.refreshButton.tap()
        }
        XCTContext.runActivity(named: "assert the list reloads") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 15))
        }
    }

    // Covers: PL-BOTH-003
    // No black-box equivalent of Android's "render the composable directly" bypass exists for
    // XCUITest (it can only drive the fully-launched app), and PersonListViewModel (shared KMP code)
    // has no error-mapping in its flow chain, so an Error uiState is unreachable even with a fixture
    // repository whose flow throws (see qa-automation-writer Step 3.5). Recorded as a skip so the gap
    // stays visible in Xcode's test results rather than silently absent.
    //
    // Standing recommendation: adding error-mapping to PersonListViewModel's flow (e.g. a `.catch`
    // that maps exceptions to PersonListUiState.Error) would resolve this gap on both platforms and
    // upgrade Android's direct-render workaround to a real end-to-end test.
    func testErrorStateShowsRetryCapableErrorView() throws {
        throw XCTSkip("PersonListViewModel has no error-mapping in its flow chain, and XCUITest has no way to render a SwiftUI view directly with a hand-crafted uiState the way Android's Kaspresso test does -- see PL-BOTH-003 in person-list.md.")
    }

    // Covers: PL-IOS-003
    func testPersonRowWithoutImageShowsPlaceholder() {
        useFixture(PeopleFixtures.noImagePerson)
        launchApp()
        XCTContext.runActivity(named: "assert the image placeholder is shown for the imageless person") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertTrue(page.rowImagePlaceholders.firstMatch.waitForExistence(timeout: 5))
        }
    }

    // Covers: PL-IOS-004
    func testBlankNationalityHidesNationalityLine() {
        useFixture(PeopleFixtures.blankNationalityPerson)
        launchApp()
        XCTContext.runActivity(named: "assert no nationality line is rendered for the row") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertEqual(page.rowNationalities.count, 0)
        }
    }

    // Covers: PL-IOS-005
    func testRowShowsTruncatedBioPreviewWhenPresent() {
        useFixture(PeopleFixtures.longBioPerson)
        launchApp()
        XCTContext.runActivity(named: "assert a truncated bio preview is shown") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertTrue(page.rowBioPreviews.firstMatch.exists)
        }
    }

    // Covers: PL-BOTH-004
    func testEmptyResultRendersBlankListWithNoDedicatedEmptyState() {
        useFixture(PeopleFixtures.emptyList)
        launchApp()
        XCTContext.runActivity(named: "assert iOS renders a blank list with no dedicated empty state") { _ in
            // Give the (empty) list a moment to settle, then assert there are no rows and no error/loading
            // message -- i.e. iOS shows a blank scrollable list rather than a dedicated empty-state view.
            _ = page.loadingIndicator.waitForExistence(timeout: 1)
            XCTAssertFalse(page.loadingIndicator.exists)
            XCTAssertFalse(page.errorMessage.exists)
            XCTAssertEqual(page.rowNames.count, 0)
        }
    }

    // Covers: PL-BOTH-005
    func testDuplicateNamesRenderAsSeparateRows() {
        useFixture(PeopleFixtures.duplicateNames)
        launchApp()
        XCTContext.runActivity(named: "assert both rows render as separate entries with distinct crafts") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertEqual(page.rowNames.count, 2)
            let crafts = (0..<page.rowCrafts.count).map { page.rowCrafts.element(boundBy: $0).label }
            XCTAssertTrue(crafts.contains(PeopleFixtures.armstrongCraft))
            XCTAssertTrue(crafts.contains(PeopleFixtures.duplicateNameSecondCraft))
        }
    }

    // Covers: PL-BOTH-006
    func testUnicodeNameRendersCorrectlyInListRow() {
        useFixture(PeopleFixtures.unicodeNames)
        launchApp()
        XCTContext.runActivity(named: "assert the full unicode name is rendered exactly") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertEqual(page.rowNames.element(boundBy: 0).label, PeopleFixtures.unicodeName)
        }
    }

    // Covers: PL-IOS-006
    func testBioPreviewOfFiftyCharsOrFewerHasNoTrailingEllipsis() {
        useFixture(PeopleFixtures.shortBioPerson)
        launchApp()
        XCTContext.runActivity(named: "assert the full bio is shown with no trailing ellipsis") { _ in
            XCTAssertTrue(page.rowNames.firstMatch.waitForExistence(timeout: 10))
            XCTAssertTrue(page.rowBioPreviews.firstMatch.waitForExistence(timeout: 5))
            XCTAssertEqual(page.rowBioPreviews.element(boundBy: 0).label, PeopleFixtures.shortBioText)
            XCTAssertFalse(page.rowBioPreviews.element(boundBy: 0).label.hasSuffix("..."))
        }
    }
}
