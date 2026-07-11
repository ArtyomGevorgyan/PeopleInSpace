//
//  IssPositionPage.swift
//  PeopleInSpaceSwiftUIUITests
//
//  The coordinate card is shared Compose Multiplatform UI (common/.../ui/ISSPositionContent.kt),
//  hosted on iOS via ComposeUIViewController -- the same CommonTestTags.ISS_LATITUDE_VALUE /
//  ISS_LONGITUDE_VALUE testTags used on Android are expected to surface as accessibility identifiers
//  through Compose Multiplatform's iOS accessibility bridge.
//

import XCTest
import common

class IssPositionPage: BasePage {
    var tabBar: TabBar { TabBar(app: app) }

    var latitudeValue: XCUIElement {
        app.staticTexts[CommonTestTags.shared.ISS_LATITUDE_VALUE]
    }

    var longitudeValue: XCUIElement {
        app.staticTexts[CommonTestTags.shared.ISS_LONGITUDE_VALUE]
    }
}
