package pl.tebestudio.teg

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.*
import java.util.concurrent.TimeUnit

private const val CHANNEL = "teg.activity"
private const val PERIODIC = "teg.local.alerts"

internal fun Context.canNotify(): Boolean {
    val manager = getSystemService(NotificationManager::class.java) ?: return false
    return (Build.VERSION.SDK_INT < 33 ||
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        manager.areNotificationsEnabled() && manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
}

internal fun Context.sendGenericAlert(reminder: Boolean): Boolean {
    if (!canNotify()) return false
    val manager = getSystemService(NotificationManager::class.java) ?: return false
    val channel = NotificationChannel(CHANNEL,getString(R.string.inbox),NotificationManager.IMPORTANCE_DEFAULT)
    channel.lockscreenVisibility = Notification.VISIBILITY_PRIVATE
    manager.createNotificationChannel(channel)
    val intent = PendingIntent.getActivity(this,0,Intent(this, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),PendingIntent.FLAG_IMMUTABLE)
    val message = Notification.Builder(this, CHANNEL)
        .setContentTitle(getString(R.string.app_name))
        .setContentText(getString(if (reminder) R.string.notice_reminder else R.string.notice_generic))
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(intent).setAutoCancel(true).build()
    return try {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        manager.notify(701,message)
        true
    } catch (_: SecurityException) { false }
}

internal fun Context.scheduleAlerts(store: DemoStore) {
    val manager = WorkManager.getInstance(this)
    val enabled = store.readableDatabase.rawQuery("SELECT 1 FROM notice_settings WHERE system=1 LIMIT 1",null)
        .use { it.moveToFirst() }
    if (enabled) manager.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<LocalAlertWorker>(15, TimeUnit.MINUTES).build())
    else manager.cancelUniqueWork(PERIODIC)
}

// One local synthetic family only. No polling of any remote service.
class LocalAlertWorker(context: Context, params: WorkerParameters) : Worker(context,params) {
    override fun doWork(): Result {
        if (!applicationContext.canNotify()) return Result.success()
        return try {
            DemoStore(applicationContext,"local-family.db",false).use { store ->
                if (store.family() != null) {
                    store.deliver(DemoProfile.PARENT,applicationContext::sendGenericAlert)
                    for (child in store.children().filter { it.active }) {
                        store.deliver(DemoProfile.child(child.id),applicationContext::sendGenericAlert)
                    }
                }
            }
            Result.success()
        } catch (_: android.database.sqlite.SQLiteException) { Result.retry() }
        catch (_: IllegalArgumentException) { Result.success() } // Profile revoked during delivery.
    }
}
