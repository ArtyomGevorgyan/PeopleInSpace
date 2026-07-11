package dev.johnoreilly.peopleinspace.pages

import androidx.compose.ui.test.junit4.ComposeTestRule
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.pages.components.BottomNavBar
import dev.johnoreilly.peopleinspace.personlist.PersonListTag
import io.github.kakaocup.compose.node.element.KNode

class PersonListPage(private val composeTestRule: ComposeTestRule) : BasePage<PersonListPage>(composeTestRule) {

    val navBar = BottomNavBar(composeTestRule)

    val loadingIndicator = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_LIST_LOADING) }
    val emptyState = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_LIST_EMPTY) }
    val errorMessage = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_LIST_ERROR_MESSAGE) }
    val refreshIndicator = KNode(composeTestRule) { hasTestTag(CommonTestTags.PERSON_LIST_REFRESH_INDICATOR) }
    val list = KNode(composeTestRule) { hasTestTag(PersonListTag) }

    // useUnmergedTree = true: each row is a clickable Card, which merges all of its descendants'
    // semantics (including testTag) into the Card's own merged node. Querying the default merged
    // tree would resolve "person$index" etc. against that single merged Card node rather than the
    // specific Text leaf, so these must target the unmerged tree to reliably find the right node.
    fun row(index: Int) = KNode(composeTestRule) {
        hasTestTag("person$index")
        useUnmergedTree = true
    }
    fun craft(index: Int) = KNode(composeTestRule) {
        hasTestTag(CommonTestTags.personCraft(index))
        useUnmergedTree = true
    }
    fun avatarPlaceholder(index: Int) = KNode(composeTestRule) {
        hasTestTag(CommonTestTags.personAvatarPlaceholder(index))
        useUnmergedTree = true
    }
    fun nationality(index: Int) = KNode(composeTestRule) {
        hasTestTag(CommonTestTags.personNationality(index))
        useUnmergedTree = true
    }
}
