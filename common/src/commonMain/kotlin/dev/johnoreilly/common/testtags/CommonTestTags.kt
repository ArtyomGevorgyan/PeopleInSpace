package dev.johnoreilly.common.testtags

/**
 * Single source of truth for stable UI test locators used by both the Android (Kaspresso) and
 * iOS (XCUITest) test suites.
 *
 * Android call sites reference these directly, e.g. `Modifier.testTag(CommonTestTags.PERSON_DETAIL_NAME)`.
 * iOS/SwiftUI call sites reference these via the Kotlin/Native interop singleton accessor, e.g.
 * `.accessibilityIdentifier(CommonTestTags.shared.PERSON_DETAIL_NAME)`.
 *
 * Note: `PersonListTag` and the per-row `"person$index"` tags in
 * `app/src/main/java/dev/johnoreilly/peopleinspace/peopleinspace/personlist/PersonListScreen.kt`
 * pre-date this convention and are intentionally left as-is (see project test-locator convention).
 */
object CommonTestTags {

    // Person List screen (app/.../personlist/PersonListScreen.kt, iOS ContentView.swift PeopleListScreen)
    const val PERSON_LIST_LOADING = "person_list_loading"
    const val PERSON_LIST_EMPTY = "person_list_empty"
    const val PERSON_LIST_REFRESH_INDICATOR = "person_list_refresh_indicator"
    const val PERSON_LIST_REFRESH_BUTTON = "person_list_refresh_button"
    const val PERSON_LIST_ERROR_MESSAGE = "person_list_error_message"
    const val PERSON_LIST_ERROR_RETRY_BUTTON = "person_list_error_retry_button"

    /** Placeholder icon shown in a person row's avatar when that person has no image. */
    fun personAvatarPlaceholder(index: Int) = "person_avatar_placeholder_$index"

    /** Nationality line within a person row, only rendered when nationality is non-blank. */
    fun personNationality(index: Int) = "person_nationality_$index"

    /** Craft line within a person row (Android `PersonView`, indexed like `personNationality`/`person$index`). */
    fun personCraft(index: Int) = "person_craft_$index"

    /**
     * iOS-only list-row locators for `PersonView` in ContentView.swift. Unlike Android's `itemsIndexed`-based
     * per-row tags, iOS's `ForEach(success.result, id: \.name)` has no index available at the call site without
     * restructuring the loop (out of scope for a locator-only change), so these identifiers are applied
     * uniformly to every row rather than indexed per row. Callers distinguish rows by reading `.label` off the
     * matched elements (e.g. filtering the `PERSON_LIST_ROW_CRAFT` matches to confirm two rows sharing a name
     * still show distinct craft values) rather than by locator index.
     */
    const val PERSON_LIST_CONTAINER = "person_list_container"
    const val PERSON_LIST_ROW_NAME = "person_list_row_name"
    const val PERSON_LIST_ROW_CRAFT = "person_list_row_craft"
    const val PERSON_LIST_ROW_NATIONALITY = "person_list_row_nationality"
    const val PERSON_LIST_ROW_BIO_PREVIEW = "person_list_row_bio_preview"
    const val PERSON_LIST_ROW_IMAGE_PLACEHOLDER = "person_list_row_image_placeholder"

    // Person Detail screen (app/.../persondetails/PersonDetailsScreen.kt, iOS ContentView.swift PersonDetailsScreen)
    const val PERSON_DETAIL_NAME = "person_detail_name"
    const val PERSON_DETAIL_CRAFT = "person_detail_craft"
    const val PERSON_DETAIL_BACK_BUTTON = "person_detail_back_button"
    const val PERSON_DETAIL_IMAGE_PLACEHOLDER = "person_detail_image_placeholder"
    const val PERSON_DETAIL_NATIONALITY_SECTION = "person_detail_nationality_section"
    const val PERSON_DETAIL_BIO_TEXT = "person_detail_bio_text"
    const val PERSON_DETAIL_BIO_EMPTY = "person_detail_bio_empty"
    const val PERSON_DETAIL_SHARE_BUTTON = "person_detail_share_button"
    const val PERSON_DETAIL_ADDITIONAL_INFO_SPACECRAFT = "person_detail_additional_info_spacecraft"
    const val PERSON_DETAIL_ADDITIONAL_INFO_MISSION = "person_detail_additional_info_mission"
    const val PERSON_DETAIL_IMAGE_LOADING = "person_detail_image_loading"

    /**
     * Leading icons in Android's craft/nationality cards (`PersonDetailsContent`). iOS's equivalent
     * sections have no leading icon at all (see PD-BOTH-009), so these are Android-only in practice --
     * the iOS test asserts their absence to prove the platform divergence, the same way
     * `PERSON_DETAIL_ADDITIONAL_INFO_SPACECRAFT`/`_MISSION` are used in reverse for PD-BOTH-006.
     */
    const val PERSON_DETAIL_CRAFT_ICON = "person_detail_craft_icon"
    const val PERSON_DETAIL_NATIONALITY_ICON = "person_detail_nationality_icon"

    // ISS Position screen (common/.../ui/ISSPositionContent.kt, shared Compose UI used by both platforms)
    const val ISS_LATITUDE_VALUE = "iss_latitude_value"
    const val ISS_LONGITUDE_VALUE = "iss_longitude_value"

    // App Navigation (app/.../ui/PeopleInSpaceApp.kt, iOS ContentView.swift TabView)
    const val NAV_TAB_PEOPLE = "nav_tab_people"
    const val NAV_TAB_ISS_POSITION = "nav_tab_iss_position"
}
