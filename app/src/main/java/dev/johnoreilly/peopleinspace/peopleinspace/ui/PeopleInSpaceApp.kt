package dev.johnoreilly.peopleinspace.ui


import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.ThreePaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import dev.johnoreilly.common.remote.Assignment
import dev.johnoreilly.common.testtags.CommonTestTags
import dev.johnoreilly.peopleinspace.R
import dev.johnoreilly.peopleinspace.issposition.ISSPositionRoute
import dev.johnoreilly.peopleinspace.persondetails.PersonDetailsScreen
import dev.johnoreilly.peopleinspace.personlist.PersonListRoute
import kotlinx.coroutines.launch

enum class AppDestinations(
    @StringRes val label: Int,
    val icon: ImageVector,
    @StringRes val contentDescription: Int
) {
    PERSON_LIST(R.string.people, Icons.Default.Person, R.string.people),
    ISS_POSITION(R.string.iss_position, Icons.Default.LocationOn, R.string.iss_position),
}

// The ThreePaneScaffoldNavigator persists its current destination across process death /
// onSaveInstanceState via Compose's Bundle-backed SaveableStateRegistry, which on Android only
// accepts Serializable, Parcelable, String, and a few platform types (see
// DisposableSaveableStateRegistry.android.kt's AcceptableClasses) -- Assignment is a plain KMP
// @Serializable (kotlinx.serialization) data class, not android.os.Parcelable/java.io.Serializable,
// so navigating with it directly crashes the app the next time the OS saves instance state (e.g.
// backgrounding, rotation, low memory). This Android-only key mirrors Assignment's fields so it can
// safely round-trip through the navigator without requiring the shared `common` module to depend on
// java.io.Serializable (unavailable on non-JVM KMP targets).
private data class PersonNavKey(
    val craft: String,
    val name: String,
    val personImageUrl: String?,
    val personBio: String?,
    val nationality: String,
) : java.io.Serializable

private fun Assignment.toNavKey() = PersonNavKey(craft, name, personImageUrl, personBio, nationality)
private fun PersonNavKey.toAssignment() = Assignment(craft, name, personImageUrl, personBio, nationality)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PeopleInSpaceApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.PERSON_LIST) }
    val navigator = rememberListDetailPaneScaffoldNavigator<PersonNavKey>()
    val scope = rememberCoroutineScope()

    BackHandler(navigator.canNavigateBack()) {
        scope.launch {
            navigator.navigateBack()
        }
    }

    PeopleInSpaceTheme {
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach {
                    item(
                        icon = {
                            Icon(
                                it.icon,
                                contentDescription = stringResource(it.contentDescription)
                            )
                        },
                        label = { Text(stringResource(it.label)) },
                        selected = it == currentDestination,
                        onClick = { currentDestination = it },
                        modifier = Modifier.testTag(
                            when (it) {
                                AppDestinations.PERSON_LIST -> CommonTestTags.NAV_TAB_PEOPLE
                                AppDestinations.ISS_POSITION -> CommonTestTags.NAV_TAB_ISS_POSITION
                            }
                        )
                    )
                }
            }
        ) {
            when (currentDestination) {
                AppDestinations.PERSON_LIST -> {
                    ListDetailPaneScaffold(
                        directive = navigator.scaffoldDirective,
                        value = navigator.scaffoldValue,
                        listPane = {
                            PersonListRoute { person ->
                                scope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, person.toNavKey())
                                }
                            }
                        },
                        detailPane = {
                            navigator.currentDestination?.contentKey?.let {
                                PersonDetailsScreen(
                                    person = it.toAssignment(),
                                    showBackButton = !navigator.isListPaneVisible(),
                                    popBack = {
                                        scope.launch { navigator.navigateBack() }
                                    }
                                )
                            }
                        }
                    )
                }
                AppDestinations.ISS_POSITION -> {
                    ISSPositionRoute()
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun <T> ThreePaneScaffoldNavigator<T>.isListPaneVisible(): Boolean =
    scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded


