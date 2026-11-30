package io.github.supermonster003.autojs6.plugin.r8compiler

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

abstract class AppearanceActivity : AppCompatActivity() {
    internal lateinit var resolvedAppearance: ResolvedAppearance
        private set
    internal val settingsPalette get() = SettingsPalette(resolvedAppearance)
    private var generation = 0
    private var userInteracted = false
    protected open val hasUnconfirmedDialog: Boolean get() = false

    override fun onUserInteraction() { userInteracted=true; super.onUserInteraction() }
    protected open val recreateForHostChanges = true
    private val processConfiguration = object : ComponentCallbacks {
        /**
         * The process can get its new night mode after a screen was recreated for it, with no further
         * callback to the screen.
         */
        override fun onConfigurationChanged(newConfig: Configuration) {
            val resumed = lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
            if (resumed && !hasUnconfirmedDialog && appearanceChanged()) recreate()
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }

    override fun attachBaseContext(newBase: Context) {
        ApplicationNightModeSync.sync(newBase)
        resolvedAppearance = AppearanceSource.resolve(newBase)
        delegate.localNightMode = if (resolvedAppearance.night) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        super.attachBaseContext(resolvedAppearance.wrap(newBase))
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val palette = settingsPalette
        val decor = window.decorView
        if (Build.VERSION.SDK_INT >= 29) decor.isForceDarkAllowed = false
        window.setBackgroundDrawable(ColorDrawable(palette.background))
        window.statusBarColor = palette.background
        window.navigationBarColor = if (Build.VERSION.SDK_INT >= 26) palette.background else 0xff121212.toInt()
        if (Build.VERSION.SDK_INT >= 30) window.insetsController?.setSystemBarsAppearance(
            if (resolvedAppearance.night) 0 else WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS)
        else decor.systemUiVisibility = if (resolvedAppearance.night) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            if (Build.VERSION.SDK_INT >= 26) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
    }

    override fun onStart() {
        super.onStart()
        userInteracted=false
        applicationContext.registerComponentCallbacks(processConfiguration)
        if (!recreateForHostChanges) return
        val expected = ++generation
        AppearanceSource.worker.execute {
            val snapshot = AppearanceSource.reader(applicationContext)
            runOnUiThread {
                if (expected != generation || isFinishing || isDestroyed) return@runOnUiThread
                AppearanceSource.accept(applicationContext, snapshot)
                if (!userInteracted && !hasUnconfirmedDialog && appearanceChanged()) recreate()
            }
        }
    }

    override fun onStop() {
        applicationContext.unregisterComponentCallbacks(processConfiguration)
        generation++
        super.onStop()
    }

    /**
     * A process started under a recorded night mode sees that mode as the system's, so AutoJs6
     * beginning to follow the system looks like no change until the new mode is recorded.
     */
    private fun appearanceChanged() =
        AppearanceSource.resolve(applicationContext) != resolvedAppearance || ApplicationNightModeSync.pending(this)

    /** A changed appearance reaches the system before the relaunch, so both land together. */
    override fun recreate() {
        ApplicationNightModeSync.sync(this)
        super.recreate()
    }
}
