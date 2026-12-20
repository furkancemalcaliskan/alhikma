package com.alhikma.android.ui.screens.settings


import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.SearchTextField
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.utils.app.LocalAppLocale
import com.alhikma.android.ui.utils.app.NumeralSystem
import com.alhikma.android.ui.utils.app.appLocaleForLanguageChange
import com.alhikma.android.ui.utils.app.normalizedLanguageTag
import com.alhikma.android.ui.utils.app.setAppLocale
import com.alhikma.android.ui.utils.shared_preference.SPAppConfigs
import java.util.Locale

data class LanguageModel(
    val rawLanguageTag: String,
    val language: String,
    val localizedName: String,
    val nativeName: String,
)

@Composable
fun availableAppLocales(): Set<Pair<String, String>> {
    return setOf(
        SPAppConfigs.LOCALE_DEFAULT to stringResource(R.string.system_default),
        "en" to "English",
        "ar" to "العربية",
        "bn" to "বাংলা",
        "fr" to "Français",
        "tr" to "Türkçe",
        "ur" to "اردو",
    )
}

@Composable
fun SettingsLanguageScreen(embedded: Boolean = false) {
    val context = LocalContext.current
    val platformLocale = LocalAppLocale.current.platformLocale
    val availableLocales = availableAppLocales()

    val languages = remember(platformLocale, availableLocales) {
        availableLocales.map { (rawLanguageTag, nativeName) ->
            val locale = if (rawLanguageTag == SPAppConfigs.LOCALE_DEFAULT) {
                null
            } else {
                Locale.forLanguageTag(rawLanguageTag.normalizedLanguageTag())
            }

            val localizedName = locale
                ?.getDisplayName(platformLocale)
                ?.replaceFirstChar { it.uppercase() } ?: nativeName

            LanguageModel(
                rawLanguageTag,
                locale?.language ?: "",
                localizedName,
                nativeName,
            )
        }
    }


    val selectedTag = LocalAppLocale.current.rawLanguageTag

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredLanguages = remember(searchQuery, languages) {
        val query = searchQuery.trim()
        languages.filter {
            it.localizedName.contains(query, ignoreCase = true) ||
                it.nativeName.contains(query, ignoreCase = true) ||
                it.rawLanguageTag.contains(query, ignoreCase = true)
        }
    }

    fun save(languageTag: String) {
        setAppLocale(context, appLocaleForLanguageChange(context, languageTag, NumeralSystem.LATN))
    }

    Scaffold(
        contentWindowInsets = if (embedded) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
        topBar = { if (!embedded) AppBar(title = stringResource(R.string.app_langauge)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            SearchTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f).selectableGroup(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(filteredLanguages, key = { it.rawLanguageTag }) { model ->
                    LanguageItem(
                        language = model,
                        isSelected = model.rawLanguageTag == selectedTag,
                        onSelect = { save(model.rawLanguageTag) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageItem(
    language: LanguageModel,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RadioButton(
            selected = isSelected, onClick = null, colors = RadioButtonDefaults.colors(
                selectedColor = colorScheme.primary, unselectedColor = colorScheme.onSurfaceVariant.alpha(0.4f)
            ), modifier = Modifier.size(20.dp)
        )

        Column(
            modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = language.localizedName, style = typography.labelLarge, color = if (isSelected) colorScheme.primary else colorScheme.onSurface
            )

            if (language.nativeName != language.localizedName) {
                Text(
                    text = language.nativeName,
                    style = typography.bodyMedium,
                    color = (if (isSelected) colorScheme.primary else colorScheme.onSurface).alpha(0.7f),
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
