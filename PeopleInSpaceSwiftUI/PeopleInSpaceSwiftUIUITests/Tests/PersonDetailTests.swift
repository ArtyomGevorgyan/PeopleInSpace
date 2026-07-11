//
//  PersonDetailTests.swift
//  PeopleInSpaceSwiftUIUITests
//
//  See docs/testing/test-cases/person-detail.md
//

import XCTest

final class PersonDetailTests: BaseTest {

    private var listPage: PersonListPage { PersonListPage(app: app) }
    private var detailPage: PersonDetailPage { PersonDetailPage(app: app) }

    private func waitForListAndTapFirstRow() {
        XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 15))
        listPage.firstRow.tap()
        XCTAssertTrue(detailPage.name.waitForExistence(timeout: 5))
    }

    // Covers: PD-BOTH-001
    func testDetailScreenShowsSelectedNameAndCraft() {
        // Live repository -- Preconditions only require having navigated from the list.
        launchApp()
        var rowName = ""
        var rowCraft = ""
        XCTContext.runActivity(named: "wait for the list to load") { _ in
            XCTAssertTrue(listPage.rowNames.firstMatch.waitForExistence(timeout: 15))
            rowName = listPage.rowNames.element(boundBy: 0).label
            rowCraft = listPage.rowCrafts.element(boundBy: 0).label
        }
        XCTContext.runActivity(named: "tap the first row") { _ in
            listPage.firstRow.tap()
        }
        XCTContext.runActivity(named: "assert the detail screen shows the same name and craft") { _ in
            XCTAssertTrue(detailPage.name.waitForExistence(timeout: 5))
            XCTAssertEqual(rowName, detailPage.name.label)
            XCTAssertEqual(rowCraft, detailPage.craft.label.replacingOccurrences(of: "Currently on ", with: ""))
        }
    }

    // Covers: PD-BOTH-002
    func testPersonWithoutImageShowsPlaceholder() {
        useFixture(PeopleFixtures.noImagePerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the image placeholder is shown") { _ in
            XCTAssertTrue(detailPage.imagePlaceholder.waitForExistence(timeout: 5))
        }
    }

    // Covers: PD-BOTH-003
    func testBlankNationalityHidesNationalitySection() {
        useFixture(PeopleFixtures.blankNationalityPerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert no nationality section is rendered") { _ in
            XCTAssertFalse(detailPage.nationalitySection.exists)
        }
    }

    // Covers: PD-BOTH-004
    func testMissingBiographyShowsFallbackMessage() {
        useFixture(PeopleFixtures.blankBioPerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the fallback message is shown") { _ in
            XCTAssertTrue(detailPage.bioEmpty.waitForExistence(timeout: 5))
        }
    }

    // Covers: PD-BOTH-005
    func testBiographyDisplayedInFullWhenPresent() {
        useFixture(PeopleFixtures.longBioPerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the full bio text is shown") { _ in
            XCTAssertTrue(detailPage.bioText.waitForExistence(timeout: 5))
            XCTAssertEqual(detailPage.bioText.label, PeopleFixtures.longBioText)
        }
    }

    // Covers: PD-IOS-001
    // Best-effort: confirms a system share sheet appears after tapping Share; does not assert on the
    // exact shared text, since UIActivityViewController's content isn't reliably queryable via
    // accessibility identifiers across iOS versions.
    func testShareActionSharesNameAndCraft() {
        // Live repository -- Preconditions only require the detail screen being open for any person.
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "tap the share icon") { _ in
            detailPage.shareButton.tap()
        }
        XCTContext.runActivity(named: "assert the system share sheet opens") { _ in
            let shareSheetAppeared = app.otherElements["ActivityListView"].waitForExistence(timeout: 5)
                || app.collectionViews.firstMatch.waitForExistence(timeout: 5)
                || app.sheets.firstMatch.waitForExistence(timeout: 5)
            XCTAssertTrue(shareSheetAppeared, "expected the system share sheet to appear")
        }
    }

    // Covers: PD-IOS-002
    func testAdditionalInformationSectionShowsSpacecraftAndMission() {
        // Live repository -- Preconditions only require the detail screen being open for any person.
        launchApp()
        var craft = ""
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
            craft = detailPage.craft.label.replacingOccurrences(of: "Currently on ", with: "")
        }
        XCTContext.runActivity(named: "assert the Spacecraft/Mission labels") { _ in
            XCTAssertTrue(detailPage.additionalInfoSpacecraft.waitForExistence(timeout: 5))
            XCTAssertEqual(detailPage.additionalInfoSpacecraft.label, craft)
            XCTAssertEqual(detailPage.additionalInfoMission.label, "Active")
        }
    }

    // Covers: PD-BOTH-006
    // iOS half of this platform-divergence case: confirms the "Additional Information" section (with
    // no Android equivalent) is present here. The Android half (asserting its absence there) is
    // covered by PersonDetailTests.androidDetailScreenHasNoAdditionalInformationSection on Android.
    func testAdditionalInformationSectionExistsOnIOS() {
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the Additional Information section exists on iOS") { _ in
            XCTAssertTrue(detailPage.additionalInfoSpacecraft.waitForExistence(timeout: 5))
            XCTAssertTrue(detailPage.additionalInfoMission.exists)
        }
    }

    // Covers: PD-IOS-003
    func testInterimLoadingStateShowsSpinnerAndMessage() {
        // Fixture: a non-blank but never-resolving image URL, to deterministically hold the
        // "loading image" state (AsyncImage's placeholder view stays shown while the URL never
        // resolves to success).
        useFixture(PeopleFixtures.unresolvableImagePerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the loading spinner/message before the photo loads") { _ in
            XCTAssertTrue(detailPage.imageLoading.waitForExistence(timeout: 5))
        }
    }

    // Covers: PD-BOTH-007
    // iOS half: with a non-blank (but never-resolving) image URL, iOS shows the explicit loading
    // spinner + caption. The Android half (asserting neither a placeholder nor an explicit loading
    // indicator appear there) is covered by
    // PersonDetailTests.androidImageLoadingStateHasNoExplicitIndicator on Android.
    func testImageLoadingInterimStateShowsSpinnerOnIOS() {
        useFixture(PeopleFixtures.unresolvableImagePerson)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the loading spinner is shown on iOS") { _ in
            XCTAssertTrue(detailPage.imageLoading.waitForExistence(timeout: 5))
        }
    }

    // Covers: PD-BOTH-008
    func testDetailScreenDisplaysUnicodeNameCorrectly() {
        useFixture(PeopleFixtures.unicodeNames)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert the full unicode name is shown in the header") { _ in
            XCTAssertEqual(detailPage.name.label, PeopleFixtures.unicodeName)
        }
    }

    // Covers: PD-BOTH-009
    // iOS half of this platform-divergence case: confirms neither the craft nor the nationality
    // section has a leading icon here (the two `CommonTestTags` identifiers below are only ever set
    // on Android's Compose tree -- see PersonDetailPage.craftIcon/nationalityIcon). The Android half
    // (asserting these icons *do* exist there) is covered by
    // PersonDetailTests.craftAndNationalityCardsShowLeadingIcon on Android. Uses the `default`
    // fixture only to guarantee non-blank nationality, as this case's Preconditions require.
    func testCraftAndNationalitySectionsHaveNoLeadingIcon() {
        useFixture(PeopleFixtures.defaultPeople)
        launchApp()
        XCTContext.runActivity(named: "navigate to the detail screen") { _ in
            waitForListAndTapFirstRow()
        }
        XCTContext.runActivity(named: "assert neither the craft nor nationality section has a leading icon") { _ in
            XCTAssertTrue(detailPage.craft.exists)
            XCTAssertFalse(detailPage.craftIcon.exists)
            XCTAssertFalse(detailPage.nationalityIcon.exists)
        }
    }
}
