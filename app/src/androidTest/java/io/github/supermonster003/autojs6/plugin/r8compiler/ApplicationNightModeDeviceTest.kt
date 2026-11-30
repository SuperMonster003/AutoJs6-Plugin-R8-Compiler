package io.github.supermonster003.autojs6.plugin.r8compiler

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/**
 * The night mode recorded with the system on API 31+ and the host copy of the next process. AutoJs6
 * is replaced at the reader; the appearance and the copy are put back afterwards. The cases that end
 * in following the system matter in a process that started under a recorded mode: run
 * `-e held DARK|LIGHT -e class ...#hold` before each of them, in its own process.
 */
class ApplicationNightModeDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private var before: String? = null
    private var initial: ResolvedAppearance? = null
    private lateinit var reader: (Context) -> ResolvedAppearance?

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        before = AppearanceChoice.read(context).night
        reader = AppearanceSource.reader
        initial = HostAppearanceCopy.load(context)
        AppearanceSource.reader = { initial }
    }

    @After
    fun restore() {
        if (!::reader.isInitialized || held != null) return
        AppearanceSource.reader = { initial }
        choose(checkNotNull(before))
        reload()
        open()
        AppearanceSource.reader = reader
    }

    @Test
    fun theChosenModeAndFollowingTheSystemAreRecorded() {
        assumeTrue(held == null)
        choose("dark")
        assertTrue(open())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        choose("light")
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        choose("system")
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun followingAutoJs6RecordsItsAppearanceAndKeepsItWhileItIsNotReadable() {
        assumeTrue(held == null)
        choose("host")
        host(dark = true)
        assertTrue(open())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        assertEquals(true, HostAppearanceCopy.load(context)?.night)

        // The official AutoJs6 of the device is installed, so this one is only not readable for now.
        if (hostInstalled()) {
            AppearanceSource.reader = { null }
            reload()
            assertNull(HostAppearanceCopy.load(context))
            open()
            assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        }

        host(dark = false)
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        hostFollowingTheSystem()
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        choose("host")
        host(dark = true)
        AppearanceSource.reader = { result(dark = false) }
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
        assertEquals(false, HostAppearanceCopy.load(context)?.night)
    }

    @Test
    fun choosingToFollowTheSystemInTheSettingsDrawsTheSystem() {
        assumeTrue(held == null)
        // Starts as the process was left by hold(): drawn in the recorded mode.
        assertSystem(open { choose("system"); it.recreate() })
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
        assertFalse(onMain { ApplicationNightModeSync.pending(context) })
    }

    @Test
    fun aHostThatBeginsToFollowTheSystemDrawsTheSystem() {
        assumeTrue(held == null)
        AppearanceSource.reader = { result(systemNight(), followsSystem = true) }
        choose("host")
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
        assertFalse(onMain { ApplicationNightModeSync.pending(context) })
    }

    /** Records [held] as the appearance of AutoJs6 for the next process (device scripts only). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        choose("host")
        host(dark = held == "DARK")
        assertEquals(held == "DARK", open())
    }

    private fun choose(choice: String) {
        AppearanceChoice.read(context).copy(night = choice).save(context)
    }

    private fun host(dark: Boolean) {
        AppearanceSource.reader = { result(dark) }
        reload()
    }

    private fun hostFollowingTheSystem() {
        AppearanceSource.reader = { result(systemNight(), followsSystem = true) }
        reload()
    }

    private fun result(dark: Boolean, followsSystem: Boolean = false) = ResolvedAppearance("en", dark, -8_531, -8_531, followsSystem)

    private fun reload() = onMain { AppearanceSource.accept(context, AppearanceSource.reader(context)) }

    private fun <T> onMain(block: () -> T): T {
        var value: Result<T>? = null
        instrumentation.runOnMainSync { value = runCatching(block) }
        return checkNotNull(value).getOrThrow()
    }

    private fun hostInstalled() = runCatching { context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled }.getOrDefault(false)

    /** What an AutoJs6 that follows the system reports as its night mode. */
    private fun systemNight() = context.getSystemService(UiModeManager::class.java).nightMode == UiModeManager.MODE_NIGHT_YES

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertTrue("system dark", dark)
            UiModeManager.MODE_NIGHT_NO -> assertFalse("system light", dark)
            else -> Unit
        }
    }

    /** Opens the screen, lets the host refresh settle, runs [change]; whether the screen is drawn dark. */
    private fun open(change: ((AppSettingsActivity) -> Unit)? = null): Boolean {
        var dark = false
        ActivityScenario.launch<AppSettingsActivity>(Intent(context, AppSettingsActivity::class.java)).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            if (change != null) {
                scenario.onActivity(change)
                SystemClock.sleep(2 * SETTLE_MILLIS)
            }
            scenario.onActivity {
                dark = it.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
                assertEquals("the palette follows the configuration", dark, it.resolvedAppearance.night)
            }
        }
        return dark
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}
