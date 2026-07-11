package dev.johnoreilly.peopleinspace.pages

import androidx.compose.ui.test.junit4.ComposeTestRule
import dev.johnoreilly.common.testtags.CommonTestTags
import io.github.kakaocup.compose.node.element.KNode

class PersonDetailPage(private val composeTestRule: ComposeTestRule) : BasePage<PersonDetailPage>(composeTestRule) {

    val name = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_NAME) }
    val craft = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_CRAFT) }
    val backButton = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_BACK_BUTTON) }
    val imagePlaceholder = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_IMAGE_PLACEHOLDER) }
    val nationalitySection = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_NATIONALITY_SECTION) }
    val bioText = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_BIO_TEXT) }
    val bioEmpty = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_BIO_EMPTY) }
    val craftIcon = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_CRAFT_ICON) }
    val nationalityIcon = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_DETAIL_NATIONALITY_ICON) }
}
