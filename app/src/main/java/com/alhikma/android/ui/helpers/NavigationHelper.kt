package com.alhikma.android.ui.helpers

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.alhikma.android.Logger
import com.alhikma.android.R
import com.alhikma.android.api.ApiConfig
import com.alhikma.android.ui.models.QuranReference
import com.alhikma.android.ui.utils.browseLink

object NavigationHelper {
    private const val QURAN_READER_PACKAGE = "com.alkitab.android"

    fun openQuranReference(context: Context, reference: QuranReference): Boolean {
        val popup = Intent("$QURAN_READER_PACKAGE.action.SHOW_POPUP")
            .setPackage(QURAN_READER_PACKAGE)
            .putExtra("chapterNo", reference.chapterNo)
            .putExtra("verses", reference.verseArgument())

        return try {
            context.startActivity(popup)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openQuranReferenceInBrowser(context: Context, chapter: Int, verses: String) {
        browseLink(context, "https://quran.com/$chapter/$verses")
    }

    fun openGithubRepo(context: Context) {
        browseLink(context, ApiConfig.GITHUB_REPOSITORY_URL)
    }

    fun openGithubIssuesHadithReport(context: Context) {
        browseLink(context, ApiConfig.GITHUB_ISSUES_HADITH_REPORT_URL)
    }

    fun openReleases(context: Context) {
        browseLink(context, ApiConfig.GITHUB_RELEASES_URL)
    }

    fun openCredits(context: Context) {
        browseLink(context, ApiConfig.GITHUB_CREDITS_URL)
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Logger.saveError(e, "openAppSettings")
        }
    }

    fun shareApp(context: Context) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                context.getString(R.string.share_app_msg, ApiConfig.GITHUB_RELEASES_URL),
            )
        }

        context.startActivity(
            Intent.createChooser(intent, "Share via")
        )
    }
}
