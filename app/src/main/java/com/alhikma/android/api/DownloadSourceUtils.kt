package com.alhikma.android.api

import androidx.compose.runtime.Composable
import com.alhikma.android.ui.utils.preferences.AppPreferences

enum class ResourceDownloadProxy(val value: String, val host: String, val baseUrl: String) {
    GITHUB("github", "raw.githubusercontent.com", "https://raw.githubusercontent.com/furkancemalcaliskan/alhikma-content/main/"),
    JSDELIVR("jsdelivr", "cdn.jsdelivr.net", "https://cdn.jsdelivr.net/gh/furkancemalcaliskan/alhikma-content@main/");

    companion object {
        val DEFAULT = GITHUB

        fun fromValue(value: String): ResourceDownloadProxy {
            return entries.firstOrNull { it.value == value } ?: DEFAULT
        }
    }
}

object DownloadSourceUtils {
    @Composable
    fun observeCurrentSourceName(): String = AppPreferences.observeResourceDownloadProxy().host
}
