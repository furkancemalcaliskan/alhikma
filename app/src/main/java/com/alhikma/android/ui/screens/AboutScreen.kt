package com.alhikma.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.BuildConfig
import com.alhikma.android.R
import com.alhikma.android.ui.components.ListItem
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.settings.SettingsItem
import com.alhikma.android.ui.helpers.NavigationHelper
import com.alhikma.android.ui.utils.extension.copyToClipboard
import com.alhikma.android.ui.utils.message.MessageUtils

@Composable
fun AboutScreen() {
    val context = LocalContext.current

    Scaffold(
        topBar = { AppBar(stringResource(R.string.about_us)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VersionCard()

            SettingsItem(
                title = R.string.source_code,
                icon = R.drawable.ic_github_2,
            ) { NavigationHelper.openGithubRepo(context) }

            SettingsItem(
                title = R.string.privacy_policy,
                icon = R.drawable.ic_lock_keyhole_closed,
            ) { NavigationHelper.openPrivacyPolicy(context) }
        }
    }
}

@Composable
private fun VersionCard() {
    val context = LocalContext.current
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    ListItem(
        title = R.string.app_version,
        subtitleStr = BuildConfig.VERSION_NAME,
        leading = {
            Icon(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified,
            )
        },
        trailing = {
            Icon(
                painter = painterResource(R.drawable.icon_copy),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
    ) {
        context.copyToClipboard(BuildConfig.VERSION_NAME)
        MessageUtils.showClipboardMessage(context, copiedMessage)
    }
}
