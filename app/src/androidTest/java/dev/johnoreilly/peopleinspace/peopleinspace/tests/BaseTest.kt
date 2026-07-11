package dev.johnoreilly.peopleinspace.tests

import android.app.Application
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.kaspersky.components.alluresupport.withForcedAllureSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import dev.johnoreilly.common.di.initKoin
import dev.johnoreilly.common.repository.PeopleInSpaceRepositoryInterface
import dev.johnoreilly.peopleinspace.MainActivity
import org.junit.After
import org.junit.Rule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Shared Kaspresso [TestCase] base for all screen test classes.
 *
 * [Kaspresso.Builder.withForcedAllureSupport] wires up Kaspresso's default screenshot-on-failure and
 * step logging interceptors (the same ones `Builder.simple()` provided) *plus* Allure step/screenshot/
 * logcat capture -- every `step { ... }` block called from a subclass test automatically becomes a
 * named, pass/fail Allure step, and a screenshot + logcat dump is attached to the Allure report on
 * failure, with no per-test wiring needed (not previously present -- added by qa-automation-writer).
 *
 * This base class deliberately does NOT auto-launch [MainActivity] the way
 * `createAndroidComposeRule<MainActivity>()` would: that rule launches the Activity as part of
 * applying the JUnit rule chain, which runs *before* the `@Test` method body -- too early for
 * [useFixture] (called from within the test body) to have any effect, since PersonListViewModel /
 * ISSPositionViewModel resolve their repository dependency once, at construction, when
 * MainActivity's Compose content is first set. Instead, each test method calls [useFixture] first
 * (only if its documented Preconditions require controlled/fixture data), then [launchApp] to
 * start MainActivity against whichever Koin graph is active at that point. Tests that never call
 * [useFixture] launch against the untouched production Koin graph -- the real repository, the real
 * live API.
 */
abstract class BaseTest : TestCase(kaspressoBuilder = Kaspresso.Builder.withForcedAllureSupport()) {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private var activeFixtureModule: Module? = null
    private var scenario: ActivityScenario<MainActivity>? = null

    /**
     * Overrides the production [PeopleInSpaceRepositoryInterface] Koin single with [repository] for
     * this test only. Must be called (if at all) *before* [launchApp] -- see this class's kdoc for
     * why. Koin 4.x's `allowOverride` defaults to true, so no explicit override flag is needed.
     * Torn down automatically in [tearDown], so it never leaks into the next test in this
     * instrumentation run.
     *
     * Only call this when a case's documented Preconditions name a specific data condition the real
     * live API can't reliably guarantee -- otherwise don't call this at all, and the test will run
     * against the real production Koin graph.
     */
    fun useFixture(repository: PeopleInSpaceRepositoryInterface) {
        val fixtureModule = module { single<PeopleInSpaceRepositoryInterface> { repository } }
        loadKoinModules(fixtureModule)
        activeFixtureModule = fixtureModule
    }

    /** Launches [MainActivity]. Call after [useFixture] (if used) so its fresh ViewModels see the override. */
    fun launchApp(): ActivityScenario<MainActivity> {
        val launched = ActivityScenario.launch(MainActivity::class.java)
        scenario = launched
        return launched
    }

    /** The [ActivityScenario] started by [launchApp], for tests that need direct Activity access. */
    fun activityScenario(): ActivityScenario<MainActivity> =
        scenario ?: error("launchApp() must be called before activityScenario()")

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
        // Koin's `single<PeopleInSpaceRepositoryInterface>` binding from useFixture() was an
        // *override* of the production definition (registered after startup via loadKoinModules), so
        // `unloadKoinModules` would remove it with no way back to the original -- Koin doesn't keep a
        // stack of overridden definitions. Since the Android instrumentation process (and its
        // Application/Koin instance) is reused across every test in the run, that would permanently
        // break every live-repository test that runs afterwards. Instead, fully reinitialize Koin from
        // the same production entry point PeopleInSpaceApplication.onCreate() uses, so the next test
        // (fixture or live) starts from a clean, real graph.
        if (activeFixtureModule != null) {
            stopKoin()
            initKoin {
                androidContext(ApplicationProvider.getApplicationContext<Application>())
            }
            activeFixtureModule = null
        }
    }
}
