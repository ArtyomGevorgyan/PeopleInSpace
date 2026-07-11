package dev.johnoreilly.peopleinspace.pages

import androidx.compose.ui.test.junit4.ComposeTestRule
import io.github.kakaocup.compose.node.element.ComposeScreen

/**
 * Common superclass for Kaspresso/Kakao-Compose page objects in this suite.
 *
 * Each screen has its own concrete Page under [dev.johnoreilly.peopleinspace.pages]; shared UI
 * fragments (e.g. the People/ISS Position tab bar present on every top-level screen) live under
 * [dev.johnoreilly.peopleinspace.pages.components] and are composed into each Page rather than
 * duplicated.
 */
abstract class BasePage<T : ComposeScreen<T>>(composeTestRule: ComposeTestRule) :
    ComposeScreen<T>(semanticsProvider = composeTestRule)
