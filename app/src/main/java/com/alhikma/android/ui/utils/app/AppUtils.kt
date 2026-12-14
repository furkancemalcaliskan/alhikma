package com.alhikma.android.ui.utils.app

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.alhikma.android.R
import com.alhikma.android.ui.utils.createPath
import com.alhikma.android.ui.utils.keys.Keys
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager

object AppUtils {
    @JvmField
    val BASE_APP_DOWNLOADED_SAVED_DATA_DIR: String = createPath(
        "saved_data"
    )

    @Composable
    fun observeDailyReminderEnabled(): Int {
        val enabled = DataStoreManager.observe(booleanPreferencesKey(Keys.DAILY_REMINDER), false)

        return when (enabled) {
            true -> R.string.enabled
            false -> R.string.disabled
        }
    }
}
