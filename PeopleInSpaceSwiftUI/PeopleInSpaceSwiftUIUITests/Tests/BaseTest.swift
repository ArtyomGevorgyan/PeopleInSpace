//
//  BaseTest.swift
//  PeopleInSpaceSwiftUIUITests
//
//  Shared XCTestCase base for all screen test classes.
//

import XCTest

class BaseTest: XCTestCase {

    let app = XCUIApplication()

    override func setUpWithError() throws {
        continueAfterFailure = false
        // Disable animations for more reliable waits/assertions.
        app.launchArguments += ["-UIAnimationDragCoefficient", "0.1"]
    }

    override func tearDownWithError() throws {
        app.terminate()
    }

    /// Selects a named fixture (see Fixtures/PeopleFixtures.swift and Kotlin's
    /// dev.johnoreilly.common.testsupport.UITestFixtures) for this test's app launch. Must be called
    /// *before* `launchApp()` -- it sets the "UI_TESTING" launch argument and "UI_TEST_FIXTURE"
    /// launch environment variable that iOSApp.swift's test-mode Koin branch reads.
    ///
    /// Only call this when a case's documented Preconditions name a specific data condition the real
    /// live API can't reliably guarantee -- otherwise call `launchApp()` without a fixture, and the
    /// app launches against the real production Koin module / real live API.
    func useFixture(_ name: String) {
        app.launchArguments += ["UI_TESTING"]
        app.launchEnvironment["UI_TEST_FIXTURE"] = name
    }

    /// Launches the app (with whichever fixture `useFixture` selected, if any).
    func launchApp() {
        app.launch()
    }
}
