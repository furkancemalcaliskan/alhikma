package com.alhikma.android.ui.components.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.ui.components.dialogs.SimpleTooltip
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.viewModels.ReaderViewModel
import kotlinx.coroutines.launch

@Composable
fun VerticalReaderFooter(
    readerVm: ReaderViewModel,
    onTopClick: () -> Unit,
) {
    val books by readerVm.books.collectAsStateWithLifecycle()
    val currentBookId by readerVm.activeBookId.collectAsStateWithLifecycle()
    val currentIndex = books.indexOfFirst { it.book.id == currentBookId }
    if (currentIndex < 0) return

    val previousBook = books.getOrNull(currentIndex - 1)
    val nextBook = books.getOrNull(currentIndex + 1)
    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val containerColor = if (isDarkTheme) colorScheme.surfaceContainer else colorScheme.background
    val contentColor = if (isDarkTheme) colorScheme.onSurface else colorScheme.onBackground
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (books.size > 1) {
            NavigationButton(
                enabled = previousBook != null,
                isPrevious = true,
                containerColor = containerColor,
                contentColor = contentColor,
            ) {
                previousBook?.let { scope.launch { readerVm.initReader(it.book.id) } }
            }
        }

        val topLabel = stringResource(R.string.back_to_top)
        SimpleTooltip(text = topLabel) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_top),
                contentDescription = topLabel,
                tint = contentColor,
                modifier = Modifier
                    .size(50.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(containerColor)
                    .clickable(role = Role.Button, onClick = onTopClick)
                    .padding(16.dp),
            )
        }

        if (books.size > 1) {
            NavigationButton(
                enabled = nextBook != null,
                isPrevious = false,
                containerColor = containerColor,
                contentColor = contentColor,
            ) {
                nextBook?.let { scope.launch { readerVm.initReader(it.book.id) } }
            }
        }
    }
}

@Composable
private fun RowScope.NavigationButton(
    enabled: Boolean,
    isPrevious: Boolean,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    val label = stringResource(if (isPrevious) R.string.previousBook else R.string.nextBook)
    Row(
        modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isPrevious) {
            ReaderNavigationButtonIcon(icon = R.drawable.ic_arrow_left, label = null)
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = contentColor)
        if (!isPrevious) {
            ReaderNavigationButtonIcon(icon = R.drawable.ic_arrow_right, label = null)
        }
    }
}
