package com.alhikma.android.ui.utils.workers

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.text.parseAsHtml
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.alhikma.android.R
import com.alhikma.android.ui.models.HadithOfTheDay
import com.alhikma.android.db.entities.v2.HadithBlockType
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.repository.hadith.HadithRepository
import com.alhikma.android.ui.activities.MainActivity
import com.alhikma.android.ui.utils.keys.Keys
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.notification.NotificationUtils.CHANNEL_ID_HOTD
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class HadithOfTheDayWorker @AssistedInject constructor(
    @Assisted
    context: Context,
    @Assisted
    params: WorkerParameters,
    private val repo: HadithRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val hotd = HadithHelper.getHadithOfTheDay(repo) ?: return@withContext Result.failure()
        val translationLangCode = ReaderPreferences.getHadithTranslation()

        sendNotification(hotd, translationLangCode)

        return@withContext Result.success()
    }

    private fun sendNotification(hotd: HadithOfTheDay, translationLangCode: String) {
        val notificationId = 10
        val context = applicationContext
        val blocks = hotd.hwc.contents.firstOrNull { it.lang == translationLangCode }?.blocks ?: return

        val manager = ContextCompat.getSystemService(
            context, NotificationManager::class.java
        ) ?: return

        val hadithText = buildString {
            blocks.forEach {
                if ((it.type == HadithBlockType.NARRATOR || it.type == HadithBlockType.MATN) && !it.text.isNullOrEmpty()) {
                    appendLine(it.text.parseAsHtml())
                }
            }
        }

        val hadithReference = "${hotd.collectionName} : ${hotd.hwc.hadith.number}"

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(
                Keys.NAV_DESTINATION,
                Routes.READER.args(
                    hotd.hwc.collectionId,
                    hotd.hwc.hadithId,
                ),
            )
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )


        val notification = NotificationCompat
            .Builder(applicationContext, CHANNEL_ID_HOTD)
            .setContentTitle(context.getString(R.string.hadith_of_the_day))
            .setContentText(hadithText)
            .setStyle(
                NotificationCompat
                    .BigTextStyle()
                    .bigText(hadithText)
            )
            .setSubText(hadithReference)
            .setSmallIcon(R.drawable.ic_book)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(notificationId, notification)
    }
}
