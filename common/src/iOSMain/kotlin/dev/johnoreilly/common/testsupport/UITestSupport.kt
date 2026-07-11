package dev.johnoreilly.common.testsupport

// TEST-ONLY INFRASTRUCTURE ---------------------------------------------------------------------
// Used exclusively by iOSApp.swift's "UI_TESTING" launch-argument branch (see
// PeopleInSpaceSwiftUIUITests/Tests/BaseTest.swift and Tests/Fixtures/PeopleFixtures.swift) to select
// a deterministic fake PeopleInSpaceRepositoryInterface for a single UI test, mirroring Android's
// tests/fixtures/PeopleFixtures.kt named datasets.
//
// initKoinForUITesting(fixtureName:) is only ever invoked from Swift when the "UI_TESTING" launch
// argument is present, which only the XCUITest target sets, and only on individual tests whose
// documented Preconditions require controlled data -- a real user launch never sets that argument, so
// this file has no effect on, and is never reached by, a real production run. It lives in `common`'s
// iosMain (rather than androidTest-only source, as the Android fixtures do) because it must be part of
// the compiled `common.framework` for the Swift UI test target to call into it; this is the same
// "gated, clearly-commented test-only infrastructure shipped in production source" tradeoff already
// accepted for iOSApp.swift itself.
// -------------------------------------------------------------------------------------------------

import dev.johnoreilly.common.remote.Assignment
import dev.johnoreilly.common.remote.IssPosition
import dev.johnoreilly.common.remote.OrbitPoint
import dev.johnoreilly.common.repository.PeopleInSpaceRepositoryInterface
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** Keep names in parity with dev.johnoreilly.peopleinspace.tests.fixtures.PeopleFixtures on Android. */
object UITestFixtures {

    val armstrong = Assignment(
        craft = "ISS",
        name = "Neil Armstrong",
        personImageUrl = "https://example.com/armstrong.jpg",
        personBio = "Commander of Apollo 11, the first crewed Moon landing.",
        nationality = "U.S.A."
    )

    val aldrin = Assignment(
        craft = "ISS",
        name = "Buzz Aldrin",
        personImageUrl = "https://example.com/aldrin.jpg",
        personBio = "Lunar Module Pilot of Apollo 11.",
        nationality = "U.S.A."
    )

    val longBioText = ("Veteran astronaut with an extensive career spanning multiple long-duration " +
        "missions to the International Space Station. ").repeat(12).trim()

    /** A non-empty bio of 50 characters or fewer, kept in parity with Android (see PL-IOS-006). */
    const val shortBioText = "Retired NASA astronaut and engineer."

    /** Craft of the second person in the "duplicateNames" fixture, kept in parity with Android. */
    const val duplicateNameSecondCraft = "Soyuz MS-99"

    /** Name used by the "unicodeNames" fixture, kept in parity with Android. */
    const val unicodeName = "Léa Ångström 张伟"

    val defaultIssPosition = IssPosition(53.2743394, -9.0514163)

    fun repositoryFor(name: String): PeopleInSpaceRepositoryInterface = when (name) {
        "default" -> FixtureRepository(people = listOf(armstrong, aldrin))
        "emptyList" -> FixtureRepository(people = emptyList())
        "neverEmitsPeople" -> FixtureRepository(peopleFlow = flow { delay(Long.MAX_VALUE) })
        "longBioPerson" -> FixtureRepository(people = listOf(armstrong.copy(personBio = longBioText)))
        "shortBioPerson" -> FixtureRepository(people = listOf(armstrong.copy(personBio = shortBioText)))
        "blankBioPerson" -> FixtureRepository(people = listOf(armstrong.copy(personBio = "")))
        "blankNationalityPerson" -> FixtureRepository(people = listOf(armstrong.copy(nationality = "")))
        "noImagePerson" -> FixtureRepository(people = listOf(armstrong.copy(personImageUrl = "")))
        "unresolvableImagePerson" ->
            FixtureRepository(people = listOf(armstrong.copy(personImageUrl = "https://unresolvable.example.invalid/photo.jpg")))
        "duplicateNames" -> FixtureRepository(people = listOf(armstrong, armstrong.copy(craft = duplicateNameSecondCraft)))
        "unicodeNames" -> FixtureRepository(people = listOf(armstrong.copy(name = unicodeName)))
        "issDefault" -> FixtureRepository(issPosition = defaultIssPosition)
        "issNeverPolls" -> FixtureRepository(issFlow = flow { delay(Long.MAX_VALUE) })
        "issTwoPositions" -> FixtureRepository(issFlow = flow {
            emit(IssPosition(10.0, 20.0))
            delay(1500)
            emit(IssPosition(30.5, -40.25))
        })
        "issSinglePollThenSilence" -> FixtureRepository(issFlow = flow {
            emit(defaultIssPosition)
            delay(Long.MAX_VALUE)
        })
        "issNegative" -> FixtureRepository(issPosition = IssPosition(-33.8688, -70.6693))
        else -> error("Unknown UI test fixture: $name")
    }
}

/** Called from iOSApp.swift only when the "UI_TESTING" launch argument is present. */
fun initKoinForUITesting(fixtureName: String) {
    stopKoin()
    // The generated KoinApp.startKoin() applies `initKoin`'s `appDeclaration` param via
    // `includes(...)` *before* `modules(configurationModules)` (see KoinAppGen...kt), so a fixture
    // module passed that way would be registered first and then immediately overridden by the real
    // PeopleInSpaceRepository single from CommonModule's `@ComponentScan`. Loading the fixture
    // module via `loadKoinModules` *after* `initKoin()` completes instead -- the same ordering
    // Android's BaseTest.useFixture relies on -- guarantees it registers last and wins the override.
    dev.johnoreilly.common.di.initKoin()
    loadKoinModules(module {
        single<PeopleInSpaceRepositoryInterface> { UITestFixtures.repositoryFor(fixtureName) }
    })
}

private class FixtureRepository(
    private val people: List<Assignment> = emptyList(),
    private val peopleFlow: Flow<List<Assignment>>? = null,
    private val issPosition: IssPosition = IssPosition(0.0, 0.0),
    private val issFlow: Flow<IssPosition>? = null,
) : PeopleInSpaceRepositoryInterface {

    override fun fetchPeopleAsFlow(): Flow<List<Assignment>> = peopleFlow ?: flowOf(people)

    override fun pollISSPosition(): Flow<IssPosition> = issFlow ?: flowOf(issPosition)

    override suspend fun fetchISSFuturePosition(): List<OrbitPoint> =
        listOf(OrbitPoint(0L, issPosition.latitude, issPosition.longitude))

    override suspend fun fetchAndStorePeople() {
        // no-op: fixture data is static, there is nothing to (re)fetch
    }
}
