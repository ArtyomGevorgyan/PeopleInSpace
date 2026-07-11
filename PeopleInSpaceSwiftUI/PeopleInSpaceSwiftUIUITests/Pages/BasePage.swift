//
//  BasePage.swift
//  PeopleInSpaceSwiftUIUITests
//
//  Common superclass for XCUITest page objects in this suite. Each screen has its own concrete Page
//  under Pages/; shared UI fragments (e.g. the People/ISS Position tab bar present on every top-level
//  screen) live under Pages/Components and are composed into each Page rather than duplicated.
//

import XCTest

class BasePage {
    let app: XCUIApplication

    init(app: XCUIApplication) {
        self.app = app
    }
}
