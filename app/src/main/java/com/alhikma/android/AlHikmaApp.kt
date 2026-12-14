package com.alhikma.android

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.alhikma.android.api.DownloadSourceUtils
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

        DownloadSourceUtils.resetDownloadSourceBaseUrl()
        NotificationUtils.createNotificationChannels(this)

        updateTheme()

        // Handler for uncaught exceptions
        Thread.setDefaultUncaughtExceptionHandler(ExceptionHandler(this))


        runBlocking {
            readerPreferencesRepairer.repairIfNeeded()
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration
            .Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
