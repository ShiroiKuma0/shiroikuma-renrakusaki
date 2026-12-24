package org.fossify.contacts.helpers

import android.app.Activity
import android.app.Application
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Bundle
import org.fossify.contacts.extensions.config

/**
 * The app's screen orientation (白い熊, 2026-12-24: “The app should not rotate, it should be in portrait in
 * every fold state - settable in UI.”). With `Config.portraitOnly` on — the default — every activity stands
 * upright, whichever way the phone is held and however it is folded. Off: each activity does what the
 * manifest declares for it.
 *
 * One switch, “Portrait only”, in the Screen section of the UI page. Applied by one set of activity
 * callbacks, registered in `App.onCreate`: when an activity is created, and again whenever one comes to the
 * front, so that a change made on the UI page reaches the activities behind it when they are next shown.
 * The same model as 白い熊 臨電話's `SkOrientation`.
 */
object ScreenOrientation {
    fun install(application: Application) {
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = apply(activity)

            override fun onActivityResumed(activity: Activity) = apply(activity)

            override fun onActivityStarted(activity: Activity) = Unit

            override fun onActivityPaused(activity: Activity) = Unit

            override fun onActivityStopped(activity: Activity) = Unit

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    /** Portrait while the switch is on; otherwise what the manifest declared for [activity]. */
    fun apply(activity: Activity) {
        val wanted = if (activity.config.portraitOnly) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else declared(activity)
        if (activity.requestedOrientation != wanted) {
            activity.requestedOrientation = wanted
        }
    }

    // Read back from the manifest, so that switching off restores the activity's own choice rather than
    // forcing "unspecified" onto one that declared something else.
    private fun declared(activity: Activity): Int = try {
        activity.packageManager.getActivityInfo(activity.componentName, 0).screenOrientation
    } catch (_: PackageManager.NameNotFoundException) {
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
}
