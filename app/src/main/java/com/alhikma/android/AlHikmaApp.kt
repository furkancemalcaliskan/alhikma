package com.alhikma.android

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.app.refreshAppLocale
import com.alhikma.android.ui.utils.extended.ExceptionHandler
import com.alhikma.android.ui.utils.notification.NotificationUtils
import com.alhikma.android.ui.utils.preferences.ReaderPreferencesRepairer
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import java.io.File
import javax.inject.Inject


@HiltAndroidApp
class AlHikmaApp : Application(), Configuration.Provider {
    companion object {
        lateinit var appFilesDir: File
    }

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var readerPreferencesRepairer: ReaderPreferencesRepairer

    override fun attachBaseContext(base: Context) {
        beforeAttachBaseContext(base)
        super.attachBaseContext(base)
    }

    private fun beforeAttachBaseContext(base: Context) {
        appFilesDir = base.filesDir
    }

    private fun updateTheme() {
        AppCompatDelegate.setDefaultNightMode(ThemeUtils.resolveThemeModeForDelegate())
    }

    override fun onCreate() {
        super.onCreate()

        DataStoreManager.init(this)

        refreshAppLocale(applicationContext)

        NotificationUtils.createNotificationChannels(this)
        removeLegacyDailyReminder()

        updateTheme()

        // Handler for uncaught exceptions
        Thread.setDefaultUncaughtExceptionHandler(ExceptionHandler(this))


        runBlocking {
            readerPreferencesRepairer.repairIfNeeded()
        }
    }

    private fun removeLegacyDailyReminder() {
        WorkManager.getInstance(this).cancelUniqueWork("hotd_reminder")

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.cancel(10)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.deleteNotificationChannel("hotd")
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration
            .Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
