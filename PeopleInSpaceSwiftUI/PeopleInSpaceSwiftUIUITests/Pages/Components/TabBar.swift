//
//  TabBar.swift
//  PeopleInSpaceSwiftUIUITests
//
//  The People / ISS Position tab items, present on every top-level screen (TabView in
//  ContentView.swift). Shared across Pages instead of being redeclared on each one.
//

import XCTest

struct TabBar {
    let app: XCUIApplication

    // SwiftUI's TabView does not propagate an `.accessibilityIdentifier` set anywhere on a
    // `.tabItem`'s content to the resulting native tab bar button (confirmed: the button's
    // `identifier` stays empty regardless of where the modifier is attached), so these are matched
    // by their visible label text -- the one thing XCUITest reliably exposes for tab bar buttons.

    var peopleTab: XCUIElement {
        app.tabBars.buttons["People"]
    }

    var issPositionTab: XCUIElement {
        app.tabBars.buttons["ISS Position"]
    }
}
