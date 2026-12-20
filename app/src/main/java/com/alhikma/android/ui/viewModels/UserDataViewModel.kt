package com.alhikma.android.ui.viewModels

import android.app.Application
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.core.text.parseAsHtml
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.alhikma.android.db.entities.userdata.v2.ReadHistory
import com.alhikma.android.db.entities.userdata.v2.UserBookmark
import com.alhikma.android.db.entities.userdata.v2.UserCollection
import com.alhikma.android.db.entities.userdata.v2.UserCollectionItem
import com.alhikma.android.db.entities.userdata.v2.UserCollectionWithCount
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.repository.hadith.HadithRepository
import com.alhikma.android.repository.userdata.UserRepository
import com.alhikma.android.ui.models.userdata.ReadHistoryNormalized
import com.alhikma.android.ui.models.userdata.UserBookmarkNormalized
import com.alhikma.android.ui.models.userdata.UserCollectionItemNormalized
import com.alhikma.android.ui.models.userdata.UserDataUserItem
import com.alhikma.android.ui.utils.StringUtils
import com.alhikma.android.ui.utils.preferences.HadithPin
import com.alhikma.android.ui.utils.preferences.HadithPinPreferences
import com.alhikma.android.ui.utils.preferences.HadithTextOption
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.reader.ReaderItemsBuilder
import com.alhikma.android.ui.utils.reader.TranslationUtils
import com.alhikma.android.ui.utils.text.textStyleForLang
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal data class LibraryPin(val pin: HadithPin, val hadith: UserDataUserItem?)

internal data class LibraryPreview(
    val readHistory: List<ReadHistoryNormalized>,
    val bookmarks: List<UserBookmarkNormalized>,
    val collections: List<UserCollectionWithCount>,
    val pins: List<LibraryPin>,
)

@HiltViewModel
class UserDataViewModel @Inject constructor(
    application: Application,
    val repo: UserRepository,
    private val hadithRepo: HadithRepository,
) : AndroidViewModel(application) {
    private val ctx get() = application.applicationContext
    private val bookmarkCache = mutableMapOf<String, StateFlow<Boolean>>()

    val allReadHistory: StateFlow<List<ReadHistoryNormalized>?> = repo.dao
        .observeReadHistory()
        .distinctUntilChanged()
        .map {
            normalizeReadHistory(it, true)
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val userCollections: StateFlow<List<UserCollection>?> = repo.dao
        .observeUserCollections()
        .distinctUntilChanged()
        .map {
            normalizeCollections(it)
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val allUserBookmarks: StateFlow<List<UserBookmarkNormalized>?> = repo.dao
        .observeUserBookmarks()
        .distinctUntilChanged()
        .map {
            normalizeBookmarks(it, true)
        }
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    // The main destination requests this once, before the Library tab is visited.
    internal val libraryPreview: StateFlow<LibraryPreview?> by lazy {
        val language = combine(
            ReaderPreferences.hadithTextOptionFlow(),
            ReaderPreferences.hadithTranslationFlow(),
        ) { option, translation ->
            if (option == HadithTextOption.ONLY_ARABIC) "ar" else translation
        }.distinctUntilChanged()

        val recentEntries = combine(
            repo.dao.observeRecentReadHistory().distinctUntilChanged(),
            repo.dao.observeRecentUserBookmarks().distinctUntilChanged(),
            language,
        ) { history, bookmarks, langCode ->
            coroutineScope {
                val normalizedHistory = async { normalizeReadHistory(history, false, langCode) }
                val normalizedBookmarks = async { normalizeBookmarks(bookmarks, false, langCode) }
                normalizedHistory.await() to normalizedBookmarks.await()
            }
        }

        val pins = combine(HadithPinPreferences.pins, language) { pins, langCode ->
            val ids = pins.mapNotNull { it.hadithId }.distinct()
            val hadiths = normalizeItems(ids, false, langCode) { index, ui -> ids[index] to ui }.toMap()
            pins.map { LibraryPin(it, hadiths[it.hadithId]) }
        }

        combine(recentEntries, repo.dao.observeUserCollectionsWithCounts(), pins) { (history, bookmarks), collections, libraryPins ->
            LibraryPreview(history, bookmarks, collections, libraryPins)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    }

    private val _collectionItems = MutableStateFlow<List<UserCollectionItemNormalized>>(emptyList())
    val collectionItems: StateFlow<List<UserCollectionItemNormalized>> = _collectionItems

    fun isBookmarked(hadithId: String): StateFlow<Boolean> {
        return bookmarkCache.getOrPut(hadithId) {
            repo
                .observeUserBookmark(hadithId)
                .map { it != null }
                .stateIn(
                    viewModelScope,
                    started = SharingStarted.Eagerly,
                    initialValue = false,
                )
        }
    }

    fun loadCollectionItems(collectionId: Long) {
        viewModelScope.launch {
            repo.dao
                .observeUserCollectionItems(collectionId)
                .distinctUntilChanged()
                .collect { items ->
                    _collectionItems.value = normalizeCollectionItems(items)
                }
        }
    }

    private suspend fun normalizeCollections(items: List<UserCollection>): List<UserCollection> = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext emptyList()

        val itemCounts = repo.dao
            .getUserCollectionItemCounts(
                items
                    .map { it.id }
                    .distinct())
            .associateBy { it.collectionId }

        items.map {
            it.apply {
                itemsCount = itemCounts[it.id]?.itemsCount ?: 0
            }
        }
    }

    private suspend fun normalizeReadHistory(
        items: List<ReadHistory>,
        withText: Boolean,
        language: String? = null,
    ): List<ReadHistoryNormalized> {
        return normalizeItems(
            items
                .map { it.hadithId }
                .distinct(),
            withText,
            language,
        ) { index, ui ->
            ReadHistoryNormalized(
                items[index], ui
            )
        }
    }

    private suspend fun normalizeBookmarks(
        items: List<UserBookmark>,
        withText: Boolean,
        language: String? = null,
    ): List<UserBookmarkNormalized> {
        return normalizeItems(
            items
                .map { it.hadithId }
                .distinct(),
            withText,
            language,
        ) { index, ui ->
            UserBookmarkNormalized(
                items[index], ui
            )
        }
    }

    private suspend fun normalizeCollectionItems(items: List<UserCollectionItem>): List<UserCollectionItemNormalized> {
        return normalizeItems(
            items
                .map { it.hadithId }
                .distinct(),
            true,
        ) { index, ui ->
            UserCollectionItemNormalized(
                items[index], ui
            )
        }
    }

    private suspend fun <RESULT : Any> normalizeItems(
        hadithIds: List<String>,
        withText: Boolean,
        language: String? = null,
        transform: (Int, UserDataUserItem) -> RESULT,
    ): List<RESULT> = withContext(Dispatchers.IO) {
        if (hadithIds.isEmpty()) return@withContext emptyList()

        val langCode = language ?: if (ReaderPreferences.getHadithTextOption() == HadithTextOption.ONLY_ARABIC) {
            "ar"
        } else {
            ReaderPreferences.getHadithTranslation()
        }

        val hadiths = hadithRepo.getHadithsByIds(
            hadithIds,
            langCode,
        )

        val collectionsDeferred = async {
            hadithRepo.getCollectionsByIds(
                hadiths
                    .map { it.collectionId }
                    .distinct(),
                langCode,
            )
        }

        val booksDeferred = async {
            hadithRepo.getBooksByIds(
                hadiths
                    .map { it.bookId }
                    .distinct(),
                langCode,
            )
        }

        val hadithsMap = hadiths.associateBy { it.hadithId }

        val collectionNamesMap = collectionsDeferred
            .await()
            .associate { it.collection.id to (it.getTitle(langCode) ?: it.getTitle("ar")) }

        val bookNamesMap = booksDeferred
            .await()
            .associate { it.book.id to (it.getTitle(langCode) ?: it.getTitle("ar")) }


        val trTextStyle = textStyleForLang(langCode)
        val trParagraphStyle = trTextStyle.toParagraphStyle();
        val trSpanStyle = trTextStyle.toSpanStyle();

        return@withContext hadithIds.mapIndexedNotNull { index, hadithId ->
            val hwc = hadithsMap[hadithId]
            // Keep saved data for retired compilations without displaying a dead reader entry.
            if (hwc == null && hadithId.startsWith("${HadithHelper.FORTY_COLLECTION_ID}_")) {
                return@mapIndexedNotNull null
            }
            if (hwc == null) return@mapIndexedNotNull transform(
                index, UserDataUserItem(
                    hwc = null,
                    numbering = AnnotatedString("?"),
                    bookTitle = "?",
                    langCode = langCode,
                    translationText = null,
                )
            )

            val collectionName = collectionNamesMap[hwc.collectionId]

            val hadithText = if (withText) {
                val content = hwc.contents.firstOrNull { content -> content.lang == langCode }

                content?.let { content ->
                    val text = buildString {
                        val blocks = content.blocks

                        blocks.forEachIndexed { index, block ->
                            if (!block.text.isNullOrEmpty()) {
                                append(block.text.parseAsHtml())

                                if (index < blocks.lastIndex) {
                                    append(" ")
                                }
                            }
                        }
                    }.let { raw ->
                        if (raw.length > 250) raw.take(300) + StringUtils.ELLIPSIS else raw
                    }

                    buildAnnotatedString {
                        withStyle(trParagraphStyle) {
                            withStyle(trSpanStyle) {
                                append(text)
                            }
                        }
                    }
                } ?: TranslationUtils.getNoTranslationMessage(ctx, langCode)
            } else null

            transform(
                index, UserDataUserItem(
                    hwc = hwc,
                    numbering = ReaderItemsBuilder.buildNumbering(
                        collectionName,
                        hwc.hadith.number,
                        langCode,
                    ),
                    bookTitle = bookNamesMap[hwc.bookId] ?: "?",
                    langCode = langCode,
                    translationText = hadithText,
                )
            )
        }
    }
}
