package dev.johnoreilly.peopleinspace.pages

import androidx.compose.ui.test.junit4.ComposeTestRule
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.pages.components.BottomNavBar
import io.github.kakaocup.compose.node.element.KNode

class IssPositionPage(private val composeTestRule: ComposeTestRule) : BasePage<IssPositionPage>(composeTestRule) {

    val navBar = BottomNavBar(composeTestRule)

    val latitudeValue = KNode(composeTestRule) { hasTestTag(CommonTestTags.ISS_LATITUDE_VALUE) }
    val longitudeValue = KNode(composeTestRule) { hasTestTag(CommonTestTags.ISS_LONGITUDE_VALUE) }
}
