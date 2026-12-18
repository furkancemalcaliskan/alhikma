package com.alhikma.android.ui.utils.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import com.alhikma.android.ui.utils.shared_preference.PrefKey

object AppPreferences {
    private val KEY_ASSET_HADITHS_IMPORTED_VERSION = PrefKey(intPreferencesKey("asset_hadiths_imported_version"), 0)
    private val KEY_USER_DATA_MIGRATED = PrefKey(booleanPreferencesKey("user_data_v2_migrated"), false)
    private val KEY_TURKISH_CATALOG_VERSION = PrefKey(intPreferencesKey("turkish_catalog_version"), 0)

    suspend fun getAssetHadithsImportedVersion(): Int {
        return DataStoreManager.readFirst(KEY_ASSET_HADITHS_IMPORTED_VERSION)
    }

    suspend fun setAssetHadithsImportedVersion(imported: Int) {
        DataStoreManager.write(KEY_ASSET_HADITHS_IMPORTED_VERSION, imported)
    }

    suspend fun getTurkishCatalogVersion(): Int =
        DataStoreManager.readFirst(KEY_TURKISH_CATALOG_VERSION)

    suspend fun setTurkishCatalogVersion(version: Int) {
        DataStoreManager.write(KEY_TURKISH_CATALOG_VERSION, version)
    }

    suspend fun getUserDataV2MigratedVersion(): Boolean {
        return DataStoreManager.readFirst(KEY_USER_DATA_MIGRATED)
    }

    suspend fun setUserDataV2MigratedVersion(migrated: Boolean) {
        DataStoreManager.write(KEY_USER_DATA_MIGRATED, migrated)
    }

}
