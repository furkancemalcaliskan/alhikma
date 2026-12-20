package com.alhikma.android.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alhikma.android.db.relations.NarratorDisplay
import com.alhikma.android.repository.hadith.HadithRepository
import com.alhikma.android.ui.utils.app.appLocaleFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NarratorsViewModel @Inject constructor(
    private val repo: HadithRepository,
) : ViewModel() {
    private val _hadithId = MutableStateFlow<String?>(null)
    private val nameLanguageTag = appLocaleFlow
        .map { Locale.Builder().setLocale(it.platformLocale).clearExtensions().build().toLanguageTag() }
        .distinctUntilChanged()

    val narrators: StateFlow<List<NarratorDisplay>> = combine(_hadithId, nameLanguageTag, ::Pair)
        .mapLatest { (hadithId, languageTag) ->
            if (hadithId == null) emptyList() else repo.getNarratorsOfHadith(hadithId, languageTag)
        }
        .flowOn(Dispatchers.IO)
        .stateIn(
            viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList(),
        )

    fun setHadithId(hadithId: String) {
        _hadithId.value = hadithId
    }
}
