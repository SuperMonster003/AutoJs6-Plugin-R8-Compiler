package io.github.supermonster003.autojs6.plugin.r8compiler

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/**
 * The night mode handed to the system on API 31+: the system keeps it per package and draws the
 * starting window of the next cold start with it, so the splash screen looks like the screens
 * instead of the system.
 */
internal object ApplicationNightModePolicy {
    /**
     * A [UiModeManager] `MODE_NIGHT_*` value, or null to keep the recorded one: following AutoJs6
     * whose settings are not known for now ([host] null) must not reset the recorded mode to the
     * system's unless AutoJs6 is gone ([hostAbsent]). AutoJs6 following the system is recorded as
     * automatic: a recorded yes or no hides the system's from the next process.
     */
    fun mode(night: String, host: ResolvedAppearance?, hostAbsent: Boolean): Int? = when (night) {
        "dark" -> UiModeManager.MODE_NIGHT_YES
        "light" -> UiModeManager.MODE_NIGHT_NO
        "system" -> UiModeManager.MODE_NIGHT_AUTO
        else -> following(host, hostAbsent)
    }

    private fun following(host: ResolvedAppearance?, hostAbsent: Boolean): Int? = when {
        host == null -> if (hostAbsent) UiModeManager.MODE_NIGHT_AUTO else null
        host.followsSystem -> UiModeManager.MODE_NIGHT_AUTO
        host.night -> UiModeManager.MODE_NIGHT_YES
        else -> UiModeManager.MODE_NIGHT_NO
    }
}

internal object ApplicationNightModeSync {
    @Volatile
    private var applied: Int? = null

    /** The mode last handed to the system by this process; null before the first one. */
    internal val appliedForTest: Int?
        get() = applied

    /**
     * Records the night mode of the screens with the system, once per process and on every change.
     * An unchanged mode is not sent again; a changed one makes the system relaunch the screens like
     * any other night mode change.
     */
    fun sync(context: Context) {
        val mode = mode(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || mode == null || mode == applied) return
        val manager = context.getSystemService(UiModeManager::class.java) ?: return
        runCatching { manager.setApplicationNightMode(mode) }
        applied = mode
    }

    /** Whether [sync] would record another mode. */
    fun pending(context: Context): Boolean = mode(context).let { it != null && it != applied }

    private fun mode(context: Context): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val night = AppearanceChoice.read(context).night
        val host = AppearanceSource.known(context)
        return ApplicationNightModePolicy.mode(night, host, night == "host" && host == null && hostAbsent(context))
    }

    /** AutoJs6 is not installed or is disabled; any other failure counts as present. */
    private fun hostAbsent(context: Context): Boolean = try {
        !context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled
    } catch (_: PackageManager.NameNotFoundException) {
        true
    } catch (_: RuntimeException) {
        false
    }
}
