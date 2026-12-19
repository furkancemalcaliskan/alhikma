package com.alhikma.android.ui.components.reader.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.db.entities.scholars.Scholar
import com.alhikma.android.helpers.ScholarsHelper
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.dialogs.BottomSheet
import com.alhikma.android.ui.safeNavigate
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.utils.app.LocalAppLocale
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.viewModels.NarratorsViewModel


@Composable
fun NarratorsChainSheet(
    hadithId: String?,
    onClose: () -> Unit,
) {

    BottomSheet(
        isOpen = hadithId != null,
        onDismiss = onClose,
        title = stringResource(R.string.narrators_chain),
    ) {
        if (hadithId != null) {
            Content(hadithId)
        }
    }
}

@Composable
private fun Content(
    hadithId: String,
    vm: NarratorsViewModel = hiltViewModel(),
) {
    LaunchedEffect(hadithId) {
        if (hadithId.isNotBlank()) {
            vm.setHadithId(hadithId)
        }
    }

    val narrators by vm.narrators.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (narrators.isEmpty()) {
            Text(
                text = stringResource(R.string.no_results_found),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp),
            )
        } else {
            NarratorsList(narrators)
        }
    }
}


@Composable
private fun NarratorsList(narrators: List<Scholar>) {
    val resources = LocalResources.current
    val appLocale = LocalAppLocale.current
    val localizedNames = remember(resources, appLocale) {
        resources.getStringArray(R.array.localized_narrator_names).associateBy(
            keySelector = { it.substringBefore('|').toInt() },
            valueTransform = { it.substringAfter('|') },
        )
    }
    val totalNarrators = narrators.size

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 50.dp,
            bottom = 50.dp,
        ),
    ) {
        items(
            count = narrators.size,
            key = { "${narrators[it].id}_idx_$it" },
        ) { i ->
            val narrator = narrators[i]
            NarratorCard(narrator, localizedNames[narrator.id])

            if (i < totalNarrators - 1) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_top),
                    contentDescription = null,
                    modifier = Modifier
                        .rotate(180f)
                        .padding(vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun NarratorCard(
    narrator: Scholar,
    localizedName: String?,
) {
    val shortName = localizedName ?: narrator.shortName?.takeUnless { it.isBlank() }
    val arabicName = narrator.arabic?.takeUnless { it.isBlank() }
    val displayName = listOfNotNull(shortName, arabicName).joinToString("\n")
    val navController = LocalNavHostController.current
    val rankColor = ScholarsHelper.getScholarRankColor(narrator.rank)

    Card(
        colors = CardDefaults.outlinedCardColors(
            containerColor = rankColor.alpha(0.15f),

            ),
        border = BorderStroke(
            color = rankColor.alpha(0.5f), width = 1.dp
        ),
        onClick = {
            navController.safeNavigate(route = Routes.SCHOLAR_INFO.arg(narrator.id))
        },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 15.dp, horizontal = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                modifier = Modifier.alpha(0.8f),
                text = ScholarsHelper.getScholarRankName(narrator.rank) ?: "",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
