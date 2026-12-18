package com.alhikma.android.ui.utils.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ForegroundInfo
import com.alhikma.android.R
import com.alhikma.android.ui.utils.app.withAppLocale
import com.alhikma.android.ui.utils.receivers.CrashReceiver

object NotificationUtils {
    const val CHANNEL_ID_DEFAULT = "default"
    const val CHANNEL_ID_DOWNLOADS = "downloads"


    fun createNotificationChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localizedContext = ctx.withAppLocale()
            ctx.getSystemService(NotificationManager::class.java).apply {
                createNotificationChannel(createDefaultChannel(localizedContext))
                createNotificationChannel(createDownloadsChannel(localizedContext))
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private fun createDownloadsChannel(context: Context): NotificationChannel {
        return NotificationChannel(
            CHANNEL_ID_DOWNLOADS,
            context.getString(R.string.notifications_downloads),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notifications_downloads_description)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createDefaultChannel(context: Context): NotificationChannel {
        return NotificationChannel(
            CHANNEL_ID_DEFAULT,
            context.getString(R.string.notifications_default),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notifications_default_description)
            lightColor = Color.GREEN
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            vibrationPattern = longArrayOf(500, 500)

            enableLights(true)
            setShowBadge(true)
            enableVibration(true)

            setSound(
                Settings.System.DEFAULT_NOTIFICATION_URI,
                     AudioAttributes
                         .Builder()
                         .apply {
                             setUsage(AudioAttributes.USAGE_NOTIFICATION)
                             setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                         }
                         .build())
        }
    }

    fun createEmptyNotification(ctx: Context, channelId: String): Notification {
        return NotificationCompat
            .Builder(ctx, channelId)
            .apply {
                setContentTitle("")
                setSmallIcon(R.drawable.ic_book)
                setContentText("")
            }
            .build()
    }

    fun createForegroundInfoFallback(
        context: Context,
    ): ForegroundInfo {
        return ForegroundInfo(1, createEmptyNotification(context, CHANNEL_ID_DEFAULT))
    }

    fun showCrashNotification(ctx: Context, stackTraceString: String) {
        var flag = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val copyIntent = Intent(ctx, CrashReceiver::class.java).apply {
            action = CrashReceiver.CRASH_ACTION_COPY_LOG
            putExtra(Intent.EXTRA_TEXT, stackTraceString)
        }

        val notification = NotificationCompat
            .Builder(ctx, CHANNEL_ID_DEFAULT)
            .apply {
                setContentTitle(ctx.getString(R.string.last_crash_log))
                setSmallIcon(R.drawable.ic_book)
                setContentText(stackTraceString)
                setStyle(
                    NotificationCompat
                        .BigTextStyle()
                        .bigText(stackTraceString)
                )
                addAction(
                    NotificationCompat.Action
                        .Builder(
                            R.drawable.ic_clipboard, ctx.getString(R.string.copy), PendingIntent.getBroadcast(ctx, 0, copyIntent, flag)
                        )
                        .build()
                )
            }
            .build()

        ContextCompat
            .getSystemService(ctx, NotificationManager::class.java)
            ?.notify(CrashReceiver.NOTIFICATION_ID_CRASH, notification)
    }
}
