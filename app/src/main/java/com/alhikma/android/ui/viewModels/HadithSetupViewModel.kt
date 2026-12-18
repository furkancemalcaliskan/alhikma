package com.alhikma.android.ui.viewModels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.alhikma.android.Logger
import com.alhikma.android.R
import com.alhikma.android.db.databases.HadithDatabase
import com.alhikma.android.db.databases.HadithDatabaseLegacy
import com.alhikma.android.db.databases.UserDatabase
import com.alhikma.android.db.databases.UserDatabaseLegacy
import com.alhikma.android.helpers.DatabaseHelper
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.helpers.UserDataMigrator
import com.alhikma.android.ui.search.SearchIndexScheduler
import com.alhikma.android.ui.utils.managers.ResourceDownloadStatus
import com.alhikma.android.ui.utils.managers.TranslationDownloadManager
import com.alhikma.android.ui.utils.message.MessageUtils
import com.alhikma.android.ui.utils.network.NetworkStateMonitor
import com.alhikma.android.ui.utils.preferences.AppPreferences
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.reader.TranslationUtils
import com.alhikma.android.ui.utils.shared_preference.SPAppActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

@HiltViewModel
class HadithSetupViewModel @Inject constructor(
    private val database: HadithDatabase,
    private val legacy: HadithDatabaseLegacy,
    private val legacyUserDatabase: UserDatabaseLegacy,
    private val userDatabaseV2: UserDatabase,
) : ViewModel() {
    private val _isSetUp = MutableStateFlow(false)
    private val _isSettingUp = MutableStateFlow(false)
    val isSettingUp = _isSettingUp.asStateFlow()

    private val _setupOverlay = MutableStateFlow<SetupOverlayState?>(null)
    val setupOverlay = _setupOverlay.asStateFlow()

    private val initMutex = Mutex()
    private var pendingTranslationApplied = false

    suspend fun initializeHadiths(context: Context) {
        initMutex.withLock {
            if (_isSetUp.value && pendingTranslationApplied) {
                return
            }

            val currentVersion = HadithHelper.PREBUILT_HADITHS_VERSION
            val storedVersion = AppPreferences.getAssetHadithsImportedVersion()
            val userDataMigrated = AppPreferences.getUserDataV2MigratedVersion()

            Logger.d("Hadith database: current=$currentVersion, stored=$storedVersion")

            val needsHadithImport = storedVersion != currentVersion
            val needsUserDataMigration = !userDataMigrated
            val needsTurkishCatalog = needsHadithImport ||
                AppPreferences.getTurkishCatalogVersion() != DatabaseHelper.TURKISH_CATALOG_VERSION

            if (needsHadithImport || needsUserDataMigration || needsTurkishCatalog) {
                updateSetupProgress(0)
                _isSettingUp.value = true

                try {
                    if (needsHadithImport) {
                        if (storedVersion == 1 && currentVersion == 2) {
                            DatabaseHelper.upgradeFortyHadithCollection(context, database)
                        } else {
                            DatabaseHelper.populateHadithDataFromAssets(
                                context = context,
                                database = database,
                                onProgress = ::updateSetupProgress,
                            )
                        }
                    }

                    if (needsTurkishCatalog) {
                        DatabaseHelper.populateTurkishCatalog(context, database)
                    }

                    if (needsUserDataMigration) {
                        UserDataMigrator.migrate(
                            legacyUserDao = legacyUserDatabase.dao,
                            legacyHadithDao = legacy.hadithDao,
                            hadithDaoV2 = database.hadithDao,
                            userDatabaseV2 = userDatabaseV2,
                        )

                        AppPreferences.setUserDataV2MigratedVersion(true)
                    }
                } finally {
                    _isSettingUp.value = false
                    _setupOverlay.value = null
                }
            }

            if (!pendingTranslationApplied) {
                applyPendingOnboardingTranslation(context)
                pendingTranslationApplied = SPAppActions.getPendingHadithTranslation(context).isNullOrBlank()
            }

            SearchIndexScheduler.scheduleSearchIndexIfNeeded(
                context,
                AppPreferences.getAssetHadithsImportedVersion(),
            )

            _isSetUp.value = true
        }
    }

    private suspend fun applyPendingOnboardingTranslation(context: Context) {
        val pendingId = SPAppActions.getPendingHadithTranslation(context)

        if (pendingId.isNullOrBlank()) {
            return
        }

        val isValid = TranslationUtils.AVAILABLE_TRANSLATIONS.any {
            it.langCode == pendingId && !it.isComingSoon
        }

        if (!isValid) {
            SPAppActions.clearPendingHadithTranslation(context)
            return
        }

        if (TranslationUtils.isBuiltInTranslation(pendingId)) {
            ReaderPreferences.setHadithTranslation(pendingId)
            SPAppActions.clearPendingHadithTranslation(context)
            return
        }

        if (!NetworkStateMonitor.isNetworkConnected(context)) {
            ReaderPreferences.setHadithTranslation(TranslationUtils.DEFAULT_TRANSLATION.langCode)
            MessageUtils.showToast(context, R.string.noInternetConnection, Toast.LENGTH_LONG)
            return
        }

        _setupOverlay.value = SetupOverlayState(
            messageRes = R.string.downloadingTranslationProgress,
            progress = 0,
        )
        _isSettingUp.value = true

        try {
            val status = TranslationDownloadManager.awaitDownload(
                context = context,
                translationId = pendingId,
                onProgress = { progress ->
                    _setupOverlay.value = SetupOverlayState(
                        messageRes = R.string.downloadingTranslationProgress,
                        progress = progress,
                    )
                },
            )
            if (status is ResourceDownloadStatus.Completed) {
                ReaderPreferences.setHadithTranslation(pendingId)
                SPAppActions.clearPendingHadithTranslation(context)
            } else {
                Logger.d("Onboarding translation download failed for $pendingId: $status")
                ReaderPreferences.setHadithTranslation(TranslationUtils.DEFAULT_TRANSLATION.langCode)
                SPAppActions.clearPendingHadithTranslation(context)
            }
        } finally {
            _isSettingUp.value = false
            _setupOverlay.value = null
        }
    }

    private fun updateSetupProgress(progress: Int) {
        _setupOverlay.value = SetupOverlayState(
            messageRes = R.string.setting_up,
            progress = progress.coerceIn(0, 100),
        )
    }
}
