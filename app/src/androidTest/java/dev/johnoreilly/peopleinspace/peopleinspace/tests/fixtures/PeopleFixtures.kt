package dev.johnoreilly.peopleinspace.tests.fixtures

import dev.johnoreilly.common.remote.Assignment
import dev.johnoreilly.common.remote.IssPosition
import dev.johnoreilly.common.remote.OrbitPoint
import dev.johnoreilly.common.repository.PeopleInSpaceRepositoryInterface
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/**
 * Named, deterministic [PeopleInSpaceRepositoryInterface] fixtures for Kaspresso tests whose
 * documented Preconditions require specific/controlled data that the real live API can't
 * reliably guarantee at test time (a null/blank field, duplicate values, a specific count
 * including zero, unicode content, or a forced error/timing state -- see qa-automation-writer
 * Step 3). Kept in parity with iOS's `dev.johnoreilly.common.testsupport.UITestFixtures`
 * (common/src/iOSMain/kotlin/dev/johnoreilly/common/testsupport/UITestSupport.kt).
 *
 * Each test calls `BaseTest.useFixture(PeopleFixtures.<name>)` *before* `BaseTest.launchApp()` --
 * see BaseTest.useFixture's kdoc for why ordering matters.
 */
internal object PeopleFixtures {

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

    /** Craft of the second person in [duplicateNames], kept in parity with iOS. */
    const val DUPLICATE_NAME_SECOND_CRAFT = "Soyuz MS-99"

    /** Name used by [unicodeNames], kept in parity with iOS. */
    const val UNICODE_NAME = "Léa Ångström 张伟"

    val defaultIssPosition = IssPosition(53.2743394, -9.0514163)

    val default = FixtureRepository(people = listOf(armstrong, aldrin))
    val emptyList = FixtureRepository(people = kotlin.collections.emptyList())

    /** Flow that never emits -- keeps `PersonListUiState` at `Loading` indefinitely and deterministically. */
    val neverEmitsPeople = FixtureRepository(peopleFlow = flow { delay(Long.MAX_VALUE) })

    val longBioPerson = FixtureRepository(people = listOf(armstrong.copy(personBio = longBioText)))
    val blankBioPerson = FixtureRepository(people = listOf(armstrong.copy(personBio = "")))
    val blankNationalityPerson = FixtureRepository(people = listOf(armstrong.copy(nationality = "")))
    val noImagePerson = FixtureRepository(people = listOf(armstrong.copy(personImageUrl = "")))

    /** A non-blank but never-resolving image URL, to deterministically hold the "loading image" state. */
    val unresolvableImagePerson = FixtureRepository(
        people = listOf(armstrong.copy(personImageUrl = "https://unresolvable.example.invalid/photo.jpg"))
    )

    val duplicateNames = FixtureRepository(people = listOf(armstrong, armstrong.copy(craft = DUPLICATE_NAME_SECOND_CRAFT)))
    val unicodeNames = FixtureRepository(people = listOf(armstrong.copy(name = UNICODE_NAME)))

    val issDefault = FixtureRepository(issPosition = defaultIssPosition)

    /** Flow that never emits -- keeps ISS position at its IssPosition(0.0, 0.0) default indefinitely. */
    val issNeverPolls = FixtureRepository(issFlow = flow { delay(Long.MAX_VALUE) })

    /**
     * Emits once, then hangs forever without erroring -- a deterministic stand-in for "a poll
     * succeeded once, then subsequent polls silently fail" (the real repository's pollISSPosition()
     * swallows failures the same way: it simply doesn't emit again), without needing an actual
     * airplane-mode/network toggle.
     */
    val issSinglePollThenSilence = FixtureRepository(issFlow = flow {
        emit(defaultIssPosition)
        delay(Long.MAX_VALUE)
    })

    val issNegative = FixtureRepository(issPosition = IssPosition(-33.8688, -70.6693))
}

internal class FixtureRepository(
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
