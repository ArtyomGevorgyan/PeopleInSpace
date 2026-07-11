//
//  AppNavigationTests.swift
//  PeopleInSpaceSwiftUIUITests
//
//  Cross-cutting navigation cases -- see docs/testing/test-cases/app-navigation.md
//

import XCTest

final class AppNavigationTests: BaseTest {

    private var listPage: PersonListPage { PersonListPage(app: app) }
    private var detailPage: PersonDetailPage { PersonDetailPage(app: app) }
    private var issPage: IssPositionPage { IssPositionPage(app: app) }

    // Covers: NAV-BOTH-001
    func testSwitchingTabsPreservesEachScreensState() {
        // Live repository -- Preconditions only require the People list already being loaded.
        launchApp()
        XCTContext.runActivity(named: "wait for the People list to load") { _ in
            XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 15))
        }
        XCTContext.runActivity(named: "switch to ISS Position, then back to People") { _ in
            listPage.tabBar.issPositionTab.tap()
            listPage.tabBar.peopleTab.tap()
        }
        XCTContext.runActivity(named: "assert the People tab shows the previously loaded list, not a loading state") { _ in
            XCTAssertFalse(listPage.loadingIndicator.exists)
            XCTAssertTrue(listPage.rowNames.firstMatch.exists)
        }
    }

    // Covers: NAV-IOS-001
    func testTappingRowPushesDetailAndBackChevronPopsToList() {
        launchApp()
        XCTContext.runActivity(named: "wait for the list to load") { _ in
            XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 15))
        }
        XCTContext.runActivity(named: "tap a person row") { _ in
            listPage.firstRow.tap()
            XCTAssertTrue(detailPage.name.waitForExistence(timeout: 5))
        }
        XCTContext.runActivity(named: "tap the navigation bar's back chevron") { _ in
            detailPage.backButton.tap()
        }
        XCTContext.runActivity(named: "assert popped back to the list with prior content/scroll position intact") { _ in
            XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 5))
        }
    }

    // Covers: NAV-BOTH-002
    func testBackgroundingAndResumingPreservesCurrentTab() {
        launchApp()
        XCTContext.runActivity(named: "navigate to the ISS Position tab") { _ in
            XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 15))
            listPage.tabBar.issPositionTab.tap()
            XCTAssertTrue(issPage.latitudeValue.waitForExistence(timeout: 5))
        }
        XCTContext.runActivity(named: "background and resume the app") { _ in
            XCUIDevice.shared.press(.home)
            app.activate()
        }
        XCTContext.runActivity(named: "assert the app returns to the ISS Position tab, not the default People tab") { _ in
            XCTAssertTrue(issPage.latitudeValue.waitForExistence(timeout: 5))
        }
    }
}
