package app.zaki.pet.feature.game.data.billing

import android.app.Activity
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gives the Play Billing gateway access to the foreground Activity without leaking it.
 * Updated by [app.zaki.pet.MainActivity] on resume/pause.
 */
@Singleton
class BillingActivityProvider @Inject constructor() {
    @Volatile
    private var activityReference: WeakReference<Activity>? = null

    fun attach(activity: Activity) {
        activityReference = WeakReference(activity)
    }

    fun detach(activity: Activity) {
        if (activityReference?.get() === activity) {
            activityReference = null
        }
    }

    fun current(): Activity? {
        val activity = activityReference?.get() ?: return null
        return activity.takeUnless { it.isFinishing || it.isDestroyed }
    }
}
