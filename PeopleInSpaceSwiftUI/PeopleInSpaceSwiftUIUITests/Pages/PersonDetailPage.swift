//
//  PersonDetailPage.swift
//  PeopleInSpaceSwiftUIUITests
//

import XCTest
import common

class PersonDetailPage: BasePage {

    var name: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_DETAIL_NAME]
    }

    var craft: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_DETAIL_CRAFT]
    }

    /// SwiftUI's default NavigationStack back button has no stable custom identifier and doesn't need
    /// one -- queried directly via the system-provided navigation bar back button rather than matching
    /// on its visible title text.
    var backButton: XCUIElement {
        app.navigationBars.buttons.firstMatch
    }

    // These four are `.accessibilityElement(children: .combine)` groups in ContentView.swift -- the
    // type SwiftUI assigns to a combined element (e.g. StaticText vs Other) isn't something app code
    // controls, so they're matched by identifier across any element type rather than a specific query
    // (e.g. `app.otherElements[...]`), which would break if SwiftUI's chosen type ever changes.

    var imagePlaceholder: XCUIElement {
        app.descendants(matching: .any)[CommonTestTags.shared.PERSON_DETAIL_IMAGE_PLACEHOLDER]
    }

    var imageLoading: XCUIElement {
        app.descendants(matching: .any)[CommonTestTags.shared.PERSON_DETAIL_IMAGE_LOADING]
    }

    var nationalitySection: XCUIElement {
        app.descendants(matching: .any)[CommonTestTags.shared.PERSON_DETAIL_NATIONALITY_SECTION]
    }

    var bioText: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_DETAIL_BIO_TEXT]
    }

    var bioEmpty: XCUIElement {
        app.descendants(matching: .any)[CommonTestTags.shared.PERSON_DETAIL_BIO_EMPTY]
    }

    var shareButton: XCUIElement {
        app.buttons[CommonTestTags.shared.PERSON_DETAIL_SHARE_BUTTON]
    }

    var additionalInfoSpacecraft: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_DETAIL_ADDITIONAL_INFO_SPACECRAFT]
    }

    var additionalInfoMission: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_DETAIL_ADDITIONAL_INFO_MISSION]
    }

    /// Android-only leading icons for the craft/nationality cards (see PD-BOTH-009) -- never set on
    /// iOS's SwiftUI tree, so used here only to assert their absence and prove the platform
    /// divergence, mirroring the `additionalInfoSpacecraft`/`additionalInfoMission` reverse-direction
    /// pattern used for PD-BOTH-006.
    var craftIcon: XCUIElement {
        app.images[CommonTestTags.shared.PERSON_DETAIL_CRAFT_ICON]
    }

    var nationalityIcon: XCUIElement {
        app.images[CommonTestTags.shared.PERSON_DETAIL_NATIONALITY_ICON]
    }
}
