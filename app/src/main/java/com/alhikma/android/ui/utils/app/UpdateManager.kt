/*
 * Copyright (c) Faisal Khan (https://github.com/faisalcodes)
 * Created on 1/3/2022.
 * All rights reserved.
 */
package com.alhikma.android.ui.utils.app

import com.alhikma.android.BuildConfig
import com.alhikma.android.Logger
import com.alhikma.android.api.RetrofitInstance
import com.alhikma.android.ui.utils.createFile
import com.alhikma.android.ui.utils.getOtherDirectory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.io.File

object UpdateManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshLock = Mutex()
    private val _updateAvailable = MutableStateFlow(false)
    val updateAvailable = _updateAvailable.asStateFlow()

    fun ensureAppUpdatesRefreshed() {
        scope.launch {
            if (!refreshLock.tryLock()) return@launch
            try {
                if (!BuildConfig.DEBUG) {
                    _updateAvailable.value = isNewerAppRelease(
                        installedVersion = BuildConfig.VERSION_NAME,
                        releaseTag = fetchReleaseTag(),
                    )
                }
                ResourceUpdateManager.ensureUpdatesChecked()
            } finally {
                refreshLock.unlock()
            }
        }
    }

    private suspend fun fetchReleaseTag(): String {
        val cache = File(getOtherDirectory(), "alhikma_release_tag.txt")
        val cachedTag = runCatching { cache.readText() }.getOrDefault("")
        val tag = try {
            val response = RetrofitInstance.github.getLatestAppRelease()
            when {
                response.isSuccessful -> response.body()?.tagName.orEmpty()
                response.code() == 404 -> ""
                else -> return cachedTag
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.saveError(exception, "fetchReleaseTag")
            return cachedTag
        }

        if (tag != cachedTag) {
            runCatching {
                if (cache.createFile()) cache.writeText(tag)
            }.onFailure { Logger.saveError(it, "cacheReleaseTag") }
        }
        return tag
    }
}

private val releaseVersionPattern = Regex("""v?(\d+)\.(\d+)\.(\d+)""")

internal fun isNewerAppRelease(installedVersion: String, releaseTag: String): Boolean {
    val installed = parseReleaseVersion(installedVersion) ?: return false
    val release = parseReleaseVersion(releaseTag) ?: return false

    for (index in installed.indices) {
        if (installed[index] != release[index]) return release[index] > installed[index]
    }
    return false
}

private fun parseReleaseVersion(value: String): List<Int>? {
    val match = releaseVersionPattern.matchEntire(value) ?: return null
    return match.groupValues.drop(1).map { it.toIntOrNull() ?: return null }
}
