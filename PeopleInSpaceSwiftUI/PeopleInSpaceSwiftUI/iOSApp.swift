import SwiftUI
import common

@main
struct iOSApp: App {
    init() {
        // TEST-ONLY INFRASTRUCTURE ---------------------------------------------------------------
        // Only PeopleInSpaceSwiftUIUITests sets the "UI_TESTING" launch argument (see
        // PeopleInSpaceSwiftUIUITests/Tests/BaseTest.swift), and only when a documented test case's
        // Preconditions require controlled/fixture data. A real user launch never sets this argument,
        // so this branch is unreachable in a real production run and always falls through to the
        // normal KoinKt.doInitKoin() production Koin graph below.
        //
        // The named fixture to activate is passed via the "UI_TEST_FIXTURE" launch environment
        // variable (see Tests/Fixtures/PeopleFixtures.swift for the available names, mirroring
        // Android's tests/fixtures/PeopleFixtures.kt); Koin itself is re-initialized with that
        // fixture's repository from Kotlin (see common's iosMain UITestSupport.kt) rather than from
        // Swift, since implementing the Kotlin Flow-returning repository methods directly in Swift
        // would rely on unverified SKIE Kotlin-coroutines-interop behavior.
        // ------------------------------------------------------------------------------------------
        if ProcessInfo.processInfo.arguments.contains("UI_TESTING") {
            let fixtureName = ProcessInfo.processInfo.environment["UI_TEST_FIXTURE"] ?? "default"
            // Kotlin/Native's Objective-C exporter prepends "do" to any exported function whose name
            // starts with "init" (to avoid colliding with Objective-C's `init...` initializer naming
            // convention) -- same reason `KoinKt.doInitKoin()` below isn't just `initKoin()`.
            UITestSupportKt.doInitKoinForUITesting(fixtureName: fixtureName)
        } else {
            KoinKt.doInitKoin()
        }
    }

	var body: some Scene {
		WindowGroup {
			ContentView()
		}
	}
}
