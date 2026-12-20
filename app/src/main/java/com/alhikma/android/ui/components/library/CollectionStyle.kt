package com.alhikma.android.ui.components.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.alhikma.android.R

private val COLOR_PRESETS = listOf(
    "#000000",
    "#2D2F3A",
    "#2F3B3B",
    "#003F2F",
    "#3B1C32",
    "#3D1E6D",
    "#0f4d8f",
    "#7a422c",
    "#5e2e5e",
    "#75692e",
    "#6e2b2b",
)

private val ICON_PRESETS = listOf(
    "reading",
    "growth",
    "day",
    "devotion",
    "saved",
    "reflection",
    "night",
    "protection",
    "favorite",
    "learning",
    "recitation",
)

internal fun collectionColor(hex: String?): Color {
    val default = Color(80, 84, 71)
    if (hex.isNullOrBlank()) return default

    return try {
        Color(hex.toColorInt())
    } catch (_: IllegalArgumentException) {
        default
    }
}

internal fun collectionIcon(iconKey: String?): Int {
    return when (iconKey) {
        "reading" -> R.drawable.col_book_open
        "growth" -> R.drawable.col_sprout
        "day" -> R.drawable.col_sun
        "devotion" -> R.drawable.col_heart
        "saved" -> R.drawable.col_bookmark
        "reflection" -> R.drawable.col_brain
        "night" -> R.drawable.col_moon_star
        "protection" -> R.drawable.col_shield_check
        "favorite" -> R.drawable.col_star
        "learning" -> R.drawable.col_graduation
        "recitation" -> R.drawable.col_mic_vocal
        else -> R.drawable.col_folder_open
    }
}

@Composable
internal fun CollectionStylePickers(
    color: String?,
    iconKey: String?,
    onColorChange: (String?) -> Unit,
    onIconChange: (String?) -> Unit,
) {
    ColorSelector(
        selectedColor = color,
        onColorSelected = onColorChange,
        onReset = { onColorChange(null) },
    )
    IconSelector(
        selectedIcon = iconKey,
        onIconSelected = onIconChange,
        onReset = { onIconChange(null) },
    )
}

@Composable
private fun IconSelector(
    selectedIcon: String?,
    onIconSelected: (String) -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.select_icon),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.primary,
        )

        val cells = listOf<String?>(null) + ICON_PRESETS
        cells.chunked(6).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    val selected = selectedIcon == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .border(
                                1.dp,
                                if (selected) colorScheme.primary else Color.Transparent,
                                MaterialTheme.shapes.medium,
                            )
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                if (key == null) onReset() else onIconSelected(key)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(collectionIcon(key)),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                repeat(6 - row.size) {
                    Box(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorSelector(
    selectedColor: String?,
    onColorSelected: (String) -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.select_color),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.primary,
        )

        val cells = listOf<String?>(null) + COLOR_PRESETS
        cells.chunked(6).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { colorHex ->
                    if (colorHex == null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .border(
                                    1.dp,
                                    if (selectedColor == null) colorScheme.primary else Color.Transparent,
                                    MaterialTheme.shapes.medium,
                                )
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onReset() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.circle_minus),
                                contentDescription = null,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onColorSelected(colorHex) }
                                .background(Color(colorHex.toColorInt())),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selectedColor == colorHex) {
                                Icon(
                                    painter = painterResource(R.drawable.check),
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
