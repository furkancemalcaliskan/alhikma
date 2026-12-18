package com.alhikma.android.ui.components.appbars

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alhikma.android.ui.screens.main.MainScreenBase

@Composable
fun MainBottomNavigationBar(
    selectedRoute: String?,
    onTabSelected: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    val items = listOf(
        MainScreenBase.Home,
        MainScreenBase.Library,
        MainScreenBase.Settings,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainer)
            .windowInsetsPadding(NavigationBarDefaults.windowInsets)
            .height(70.dp)
            .selectableGroup(),
    ) {
        items.forEach { screen ->
            val selected = screen.route == selectedRoute
            val tint = if (selected) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.75f)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onTabSelected(screen.route) },
                    )
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(screen.icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = tint,
                )
                Text(
                    text = stringResource(screen.resourceId),
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
