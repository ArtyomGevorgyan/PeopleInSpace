//
//  PersonListPage.swift
//  PeopleInSpaceSwiftUIUITests
//

import XCTest
import common

class PersonListPage: BasePage {
    var tabBar: TabBar { TabBar(app: app) }

    // A `.accessibilityElement(children: .combine)` group in ContentView.swift -- matched by
    // identifier across any element type since SwiftUI's chosen type for a combined element isn't
    // something app code controls (see PersonDetailPage's similar groups for the full rationale).
    var loadingIndicator: XCUIElement {
        app.descendants(matching: .any)[CommonTestTags.shared.PERSON_LIST_LOADING]
    }

    var errorMessage: XCUIElement {
        app.staticTexts[CommonTestTags.shared.PERSON_LIST_ERROR_MESSAGE]
    }

    var errorRetryButton: XCUIElement {
        app.buttons[CommonTestTags.shared.PERSON_LIST_ERROR_RETRY_BUTTON]
    }

    var refreshButton: XCUIElement {
        app.buttons[CommonTestTags.shared.PERSON_LIST_REFRESH_BUTTON]
    }

    /// The list itself has no stable container identifier on iOS (see qa-automation-writer summary);
    /// the first row is queried structurally as the first tappable element in the list's scroll view.
    var firstRow: XCUIElement {
        app.scrollViews.buttons.firstMatch
    }

    /// All list-row name elements currently on screen. `PERSON_LIST_ROW_NAME` is applied uniformly to
    /// every row rather than indexed (see CommonTestTags doc comment), so callers distinguish specific
    /// rows by reading `.label` off the matched elements, or simply by count, rather than by index.
    var rowNames: XCUIElementQuery {
        app.staticTexts.matching(identifier: CommonTestTags.shared.PERSON_LIST_ROW_NAME)
    }

    /// All list-row craft elements currently on screen -- see `rowNames` for the uniform-identifier note.
    var rowCrafts: XCUIElementQuery {
        app.staticTexts.matching(identifier: CommonTestTags.shared.PERSON_LIST_ROW_CRAFT)
    }

    /// All list-row nationality elements currently on screen (only rendered for rows with a
    /// non-blank nationality) -- see `rowNames` for the uniform-identifier note.
    var rowNationalities: XCUIElementQuery {
        app.staticTexts.matching(identifier: CommonTestTags.shared.PERSON_LIST_ROW_NATIONALITY)
    }

    /// All list-row bio preview elements currently on screen (only rendered for rows with a
    /// non-empty bio) -- see `rowNames` for the uniform-identifier note.
    var rowBioPreviews: XCUIElementQuery {
        app.staticTexts.matching(identifier: CommonTestTags.shared.PERSON_LIST_ROW_BIO_PREVIEW)
    }

    /// All list-row image placeholder elements currently on screen (shown while a row's photo is
    /// still loading) -- see `rowNames` for the uniform-identifier note.
    var rowImagePlaceholders: XCUIElementQuery {
        app.descendants(matching: .any).matching(identifier: CommonTestTags.shared.PERSON_LIST_ROW_IMAGE_PLACEHOLDER)
    }
}
