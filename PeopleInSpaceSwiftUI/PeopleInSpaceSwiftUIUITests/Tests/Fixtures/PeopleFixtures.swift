//
//  PeopleFixtures.swift
//  PeopleInSpaceSwiftUIUITests
//
//  Named fixture identifiers and their expected values, mirroring Android's
//  dev.johnoreilly.peopleinspace.tests.fixtures.PeopleFixtures. The actual repository
//  implementations for these names live in Kotlin (dev.johnoreilly.common.testsupport.UITestFixtures,
//  common/src/iOSMain/kotlin/dev/johnoreilly/common/testsupport/UITestSupport.kt) since that's what
//  gets bound into Koin -- this file exists purely so Swift test code has typed, named access to the
//  same fixture names/expected values without duplicating the underlying repository data.
//

import Foundation

enum PeopleFixtures {

    // MARK: - Fixture names (passed via BaseTest.useFixture(_:), which sets the
    // "UI_TEST_FIXTURE" launch environment variable read by UITestSupportKt.doInitKoinForUITesting)

    static let defaultPeople = "default"
    static let emptyList = "emptyList"
    static let neverEmitsPeople = "neverEmitsPeople"
    static let longBioPerson = "longBioPerson"
    static let shortBioPerson = "shortBioPerson"
    static let blankBioPerson = "blankBioPerson"
    static let blankNationalityPerson = "blankNationalityPerson"
    static let noImagePerson = "noImagePerson"
    static let unresolvableImagePerson = "unresolvableImagePerson"
    static let duplicateNames = "duplicateNames"
    static let unicodeNames = "unicodeNames"
    static let issDefault = "issDefault"
    static let issNeverPolls = "issNeverPolls"
    static let issSinglePollThenSilence = "issSinglePollThenSilence"
    static let issNegative = "issNegative"

    // MARK: - Expected values, kept in parity with UITestFixtures.kt / Android's PeopleFixtures.kt

    static let armstrongName = "Neil Armstrong"
    static let armstrongCraft = "ISS"

    static let longBioText: String = {
        let sentence = "Veteran astronaut with an extensive career spanning multiple long-duration " +
            "missions to the International Space Station. "
        return String(repeating: sentence, count: 12).trimmingCharacters(in: .whitespaces)
    }()

    static let shortBioText = "Retired NASA astronaut and engineer."

    static let duplicateNameSecondCraft = "Soyuz MS-99"
    static let unicodeName = "Léa Ångström 张伟"

    static let defaultIssLatitude = "53.2743394"
    static let defaultIssLongitude = "-9.0514163"
    static let negativeIssLatitude = "-33.8688"
    static let negativeIssLongitude = "-70.6693"
}
