package com.alhikma.android.ui.utils.reader

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.alhikma.android.R
import com.alhikma.android.db.entities.v2.HadithBlockType
import com.alhikma.android.db.relations.ChapterWithTranslation
import com.alhikma.android.db.relations.HadithWithContents
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.repository.hadith.HadithRepository
import com.alhikma.android.ui.models.HadithChapterUi
import com.alhikma.android.ui.models.ReaderLayoutItem
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.theme.tightTextStyle
import com.alhikma.android.ui.utils.StringUtils
import com.alhikma.android.ui.utils.app.appLocale
import com.alhikma.android.ui.utils.preferences.HadithTextOption
import com.alhikma.android.ui.utils.text.ArabicTextStyleParams
import com.alhikma.android.ui.utils.text.TextBuilderParams
import com.alhikma.android.ui.utils.text.TranslationTextStyleParams
import com.alhikma.android.ui.utils.text.buildHadithAnnotatedString
import com.alhikma.android.ui.utils.text.getArabicTextStyle
import com.alhikma.android.ui.utils.text.getTranslationTextStyle
import com.alhikma.android.ui.utils.text.parseHadithText
import com.alhikma.android.ui.utils.text.textDirectionForLang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

data class ReaderPreparedData(
    val bookId: String,
    val items: List<ReaderLayoutItem>,
    val totalHadithCount: Int = items.count { it is ReaderLayoutItem.HadithUI },
    val isComplete: Boolean = items.count { it is ReaderLayoutItem.HadithUI } >= totalHadithCount,
)

data class ReaderPreparedPage(
    val items: List<ReaderLayoutItem>,
    val totalHadithCount: Int,
    val nextOffset: Int,
)

private data class BuilderSessionStyle(
    val arParagraphStyle: ParagraphStyle,
    val arSpanStyle: SpanStyle,
    val trParagraphStyle: ParagraphStyle,
    val trSpanStyle: SpanStyle,
)

object ReaderItemsBuilder {
    private var sessionStyle: BuilderSessionStyle? = null

    fun initializeStyles(params: TextBuilderParams) {
        val arabicTextStyle = getArabicTextStyle(
            ArabicTextStyleParams(
                sizePercent = params.arabicSizePercent,
            )
        )

        val translationTextStyle = getTranslationTextStyle(
            TranslationTextStyleParams(
                translationId = params.translationId,
                sizePercent = params.translationSizePercent,
            )
        )

        sessionStyle = BuilderSessionStyle(
            arParagraphStyle = arabicTextStyle.toParagraphStyle(),
            arSpanStyle = arabicTextStyle.toSpanStyle(),
            trParagraphStyle = translationTextStyle.toParagraphStyle(),
            trSpanStyle = translationTextStyle.toSpanStyle(),
        )
    }

    suspend fun buildPage(
        repo: HadithRepository,
        bookId: String,
        params: TextBuilderParams,
        offset: Int,
        limit: Int,
        emittedChapterIds: Set<String>,
    ): ReaderPreparedPage? = withContext(Dispatchers.IO) {
        initializeStyles(params)

        val hadithsDeferred = async {
            repo.getHadithsForBookPage(bookId, limit, offset, params.translationId)
        }

        val totalDeferred = async {
            repo.dao.getHadithCountForBook(bookId)
        }

        val chaptersDeferred = async {
            repo
                .getChaptersForBook(bookId, params.translationId)
                .associateBy { it.chapter.id }
        }

        val hadiths = hadithsDeferred.await()
        val totalHadithCount = totalDeferred.await()
        val chapters = chaptersDeferred.await()
        val cwt = repo.getCollectionByBookId(bookId, params.translationId) ?: return@withContext null

        if (hadiths.isEmpty()) {
            return@withContext ReaderPreparedPage(
                items = emptyList(),
                totalHadithCount = totalHadithCount,
                nextOffset = offset,
            )
        }

        val hadithIds = hadiths.map { it.hadithId }
        val hadithIdsWithNarrators = repo.dao
            .getHadithIdsWithNarrators(hadithIds)
            .toSet()

        val items = ArrayList<ReaderLayoutItem>()
        val pageChapterIds = HashSet(emittedChapterIds)
        val collectionName = cwt.getTitle(params.translationId)

        hadiths.forEach { hwc ->
            val chapterId = hwc.hadith.chapterId

            val chapter = if (chapterId != null && pageChapterIds.add(chapterId)) {
                chapters[chapterId]
            } else null

            items.add(
                buildHadithUi(
                    repo = repo,
                    hwc = hwc,
                    params = params,
                    chapterUi = buildChapter(chapter, params),
                    numbering = buildNumbering(
                        collectionName = collectionName,
                        hwc.hadith.number,
                        params.translationId,
                    ),
                    showDivider = true,
                    hasNarratorsChain = hwc.hadithId in hadithIdsWithNarrators,
                )
            )
        }

        return@withContext ReaderPreparedPage(
            items = items,
            totalHadithCount = totalHadithCount,
            nextOffset = offset + hadiths.size,
        )
    }

    suspend fun buildQuickReferenceItems(
        repo: HadithRepository,
        hadithIds: List<String>,
        params: TextBuilderParams,
    ): List<ReaderLayoutItem.HadithUI> = withContext(Dispatchers.IO) {
        initializeStyles(params)

        val ids = hadithIds.distinct()
        val hadiths = repo.getHadithsByIds(ids, params.translationId)

        val hadithMap = hadiths.associateBy { it.hadithId }

        val collectionsIds = hadiths
            .map { it.collectionId }
            .distinct()

        val collectionNameMap = repo
            .getCollectionsByIds(collectionsIds, params.translationId)
            .associateBy {
                it.collection.id
            }

        ids
            .distinct()
            .mapNotNull { id ->
                val hwc = hadithMap[id] ?: return@mapNotNull null
                val collectionName = collectionNameMap[hwc.collectionId]?.getTitle(params.translationId) ?: ""

                buildHadithUi(
                    repo = repo,
                    hwc = hwc,
                    params = params,
                    chapterUi = null,
                    numbering = buildNumbering(
                        collectionName = collectionName,
                        hwc.hadith.number,
                        params.translationId,
                    ),
                    showDivider = true,
                )
            }
    }

    private suspend fun buildHadithUi(
        repo: HadithRepository,
        hwc: HadithWithContents,
        params: TextBuilderParams,
        chapterUi: HadithChapterUi?,
        numbering: AnnotatedString,
        showDivider: Boolean,
        hasNarratorsChain: Boolean? = null,
    ): ReaderLayoutItem.HadithUI {
        val resolvedHasNarratorsChain = hasNarratorsChain ?: (repo.dao.countNarratorsForHadith(hwc.hadithId) > 0)

        val gradeText = hwc.grades
            .firstOrNull { it.lang == params.translationId }
            ?.let { HadithHelper.getHadithGradeText(params.uiConfig.context, it) } ?: hwc.grades
            .firstOrNull()
            ?.let { HadithHelper.getHadithGradeText(params.uiConfig.context, it) }

        return ReaderLayoutItem.HadithUI(
            hwc = hwc,
            chapterUi = chapterUi,
            parsedArabicText = parseArabic(hwc, params),
            parsedTranslationText = parseTranslation(hwc, params),
            hasNarratorsChain = resolvedHasNarratorsChain,
            visibleNumbering = numbering,
            gradeText = gradeText,
            showDivider = showDivider,
            key = "hadith-${hwc.hadith.id}",
        )
    }

    fun buildNumbering(
        collectionName: String?,
        number: String?,
        langCode: String,
    ): AnnotatedString {
        return buildAnnotatedString {
            withStyle(
                tightTextStyle
                    .merge(
                        textDirection = textDirectionForLang(langCode)
                    )
                    .toParagraphStyle()
            ) {
                append(
                    StringUtils.formatCollectionNumbering(
                        collectionName,
                        number,
                        langCode,
                    )
                )
            }
        }
    }

    private fun buildChapter(chapter: ChapterWithTranslation?, params: TextBuilderParams): HadithChapterUi? {
        if (chapter == null) return null

        val colors = params.uiConfig.colors
        val styles = sessionStyle!!

        val catalogLanguage = TranslationUtils.metadataDisplayLangCode(params.translationId)
        val showTurkishHeadings = appLocale().platformLocale.language == TranslationUtils.TURKISH_LANG
        val arabicStyle = Triple("ar", styles.arParagraphStyle, styles.arSpanStyle)
        val translationStyle = Triple(params.translationId, styles.trParagraphStyle, styles.trSpanStyle)
        val titleParts = buildList {
            val needsArabicFallback = showTurkishHeadings && chapter.getTitle(catalogLanguage).isNullOrBlank()
            if (params.hadithTextOption != HadithTextOption.ONLY_TRANSLATION || needsArabicFallback) {
                add(arabicStyle)
            }

            if (params.hadithTextOption != HadithTextOption.ONLY_ARABIC || showTurkishHeadings) {
                if (catalogLanguage == params.translationId) {
                    add(translationStyle)
                } else {
                    val headingStyle = getTranslationTextStyle(
                        TranslationTextStyleParams(
                            translationId = catalogLanguage,
                            sizePercent = params.translationSizePercent,
                        ),
                    )
                    add(Triple(catalogLanguage, headingStyle.toParagraphStyle(), headingStyle.toSpanStyle()))
                }
            }
        }

        val titles = titleParts.mapNotNull { (langCode, paragraphStyle, spanStyle) ->
            chapter
                .getTitle(langCode)
                ?.let {
                    buildHadithAnnotatedString(
                        it,
                        linkColor = colors.primary,
                        actions = params.hadithActions,
                    )
                }
                ?.let { raw ->
                    buildAnnotatedString {
                        paragraph(paragraphStyle) {
                            span(spanStyle) {
                                append(raw)
                            }
                        }
                    }
                }
        }

        val introParts = buildList {
            if (params.hadithTextOption != HadithTextOption.ONLY_TRANSLATION) add(arabicStyle)
            if (params.hadithTextOption != HadithTextOption.ONLY_ARABIC) add(translationStyle)
        }
        val intros = introParts.mapNotNull { (langCode, paragraphStyle, spanStyle) ->
            chapter
                .getIntro(langCode)
                ?.let {
                    buildHadithAnnotatedString(
                        it.trim(),
                        linkColor = colors.primary,
                        actions = params.hadithActions,
                    )
                }
                ?.let { raw ->
                    buildAnnotatedString {
                        paragraph(paragraphStyle) {
                            span(spanStyle) {
                                append(raw)
                            }
                        }
                    }
                }
        }

        if (titles.isEmpty() && intros.isEmpty()) {
            return null
        }

        return HadithChapterUi(
            chapter = chapter,
            titles = titles,
            intros = intros,
        )
    }

    private fun parseArabic(hwc: HadithWithContents, params: TextBuilderParams): AnnotatedString? {
        if (params.hadithTextOption == HadithTextOption.ONLY_TRANSLATION) return null

        val content = hwc.contents.firstOrNull { it.lang == "ar" } ?: return null

        val blocks = content.blocks

        if (blocks.isEmpty()) return null

        val colors = params.uiConfig.colors
        val styles = sessionStyle!!

        return buildAnnotatedString {
            paragraph(styles.arParagraphStyle) {
                span(styles.arSpanStyle) {
                    blocks.forEachIndexed { index, block ->
                        if (block.text.isNullOrEmpty()) {
                            return@forEachIndexed
                        }

                        if (!params.isSanadEnabled && block.type == HadithBlockType.SANAD) {
                            return@forEachIndexed
                        }

                        val lineBreak =
                            block.type == HadithBlockType.COMMENTARY || block.type == HadithBlockType.NOTE || block.type == HadithBlockType.UNKNOWN


                        if (lineBreak) {
                            appendLine()
                        }

                        val text = buildHadithAnnotatedString(
                            parts = parseHadithText(block.text.trim()),
                            linkColor = colors.primary,
                            actions = params.hadithActions,
                        )

                        if (block.type == HadithBlockType.SANAD) {
                            span(SpanStyle(color = colors.onBackground.alpha(0.75f))) {
                                append(text)
                            }
                        } else if (block.type == HadithBlockType.MATN) {
                            if (index > 0) append(" ")

                            span(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(text)
                            }

                            if (index < blocks.lastIndex) append(" ")
                        } else {
                            append(text)
                        }

                        if (lineBreak) {
                            appendLine()
                        }
                    }
                }
            }
        }
    }

    private fun parseTranslation(hwc: HadithWithContents, params: TextBuilderParams): AnnotatedString? {
        if (params.hadithTextOption == HadithTextOption.ONLY_ARABIC) return null

        val content = hwc.contents.firstOrNull { it.lang == params.translationId } ?: return TranslationUtils.getNoTranslationMessage(
            params.uiConfig.context, params.translationId
        )

        val blocks = content.blocks

        if (blocks.isEmpty()) return null

        val colors = params.uiConfig.colors

        val styles = sessionStyle!!

        val mutedSpanStyle = styles.trSpanStyle.merge(
            SpanStyle(color = colors.onBackground.alpha(0.75f))
        )
        val lineBreakTypes = setOf(
            HadithBlockType.COMMENTARY,
            HadithBlockType.NOTE,
            HadithBlockType.TRANSLATION,
            HadithBlockType.TRANSLATION_SOURCE,
            HadithBlockType.TRANSLATION_DRAFT,
            HadithBlockType.UNKNOWN,
        )
        val context = params.uiConfig.context
        val hasMultipleSources = blocks.count { it.type == HadithBlockType.TRANSLATION_SOURCE } > 1

        return buildAnnotatedString {
            var index = 0
            var sourceNumber = 0

            while (index < blocks.size) {
                val block = blocks[index]
                index++

                if (block.type == HadithBlockType.TRANSLATION_DRAFT) {
                    paragraph(styles.trParagraphStyle) {
                        span(mutedSpanStyle) { append(context.getString(R.string.translation_draft)) }
                        appendLine()
                    }
                    continue
                }

                if (block.text.isNullOrEmpty()) continue
                if (block.type == HadithBlockType.TRANSLATION_SOURCE) {
                    sourceNumber++
                    val label = if (hasMultipleSources) {
                        context.getString(R.string.translation_source_variant, sourceNumber)
                    } else {
                        context.getString(R.string.translation_source_sunnetimiz)
                    }
                    paragraph(styles.trParagraphStyle) {
                        span(styles.trSpanStyle) {
                            withLink(
                                LinkAnnotation.Url(
                                    url = block.text,
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = colors.primary,
                                            textDecoration = TextDecoration.Underline,
                                        ),
                                    ),
                                ),
                            ) { append(label) }
                        }
                        appendLine()
                    }
                    continue
                }
                if (!params.isSanadEnabled && block.type == HadithBlockType.SANAD) continue

                val text = buildHadithAnnotatedString(
                    parts = parseHadithText(block.text.trim()),
                    linkColor = colors.primary,
                    actions = params.hadithActions,
                )

                when (block.type) {
                    HadithBlockType.NARRATOR -> {
                        paragraph(styles.trParagraphStyle) {
                            span(mutedSpanStyle) { append(text) }
                            appendLine()
                        }
                    }

                    in lineBreakTypes -> {
                        paragraph(styles.trParagraphStyle) {
                            appendLine()
                            span(styles.trSpanStyle) { append(text) }
                            appendLine()
                        }
                    }

                    else -> {
                        paragraph(styles.trParagraphStyle) {
                            var hasContent = false
                            var blockIndex = index - 1

                            while (blockIndex < blocks.size) {
                                val bodyBlock = blocks[blockIndex]
                                if (bodyBlock.text.isNullOrEmpty()) {
                                    blockIndex++
                                    continue
                                }

                                if (!params.isSanadEnabled && bodyBlock.type == HadithBlockType.SANAD) {
                                    blockIndex++
                                    continue
                                }

                                if (bodyBlock.type == HadithBlockType.NARRATOR || bodyBlock.type in lineBreakTypes) {
                                    break
                                }

                                val bodyText = buildHadithAnnotatedString(
                                    parts = parseHadithText(bodyBlock.text.trim()),
                                    linkColor = colors.primary,
                                    actions = params.hadithActions,
                                )

                                if (hasContent) append(" ")

                                when (bodyBlock.type) {
                                    HadithBlockType.SANAD -> span(mutedSpanStyle) { append(bodyText) }
                                    else -> span(styles.trSpanStyle) { append(bodyText) }
                                }

                                hasContent = true
                                blockIndex++
                            }

                            index = blockIndex
                        }
                    }
                }
            }
        }
    }
}

fun AnnotatedString.Builder.paragraph(style: ParagraphStyle, enabled: Boolean = true, block: () -> Unit) {
    if (enabled) {
        withStyle(style) {
            block()
        }
    } else {
        block()
    }
}

fun AnnotatedString.Builder.span(style: SpanStyle, enabled: Boolean = true, block: () -> Unit) {
    if (enabled) {
        withStyle(style) {
            block()
        }
    } else {
        block()
    }
}
