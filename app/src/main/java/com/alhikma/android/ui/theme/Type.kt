package com.alhikma.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.alhikma.android.R

internal val appFontFamily = FontFamily(
    Font(R.font.google_sans_regular, weight = FontWeight.Normal),
    Font(R.font.google_sans_medium, weight = FontWeight.Medium),
    Font(R.font.google_sans_bold, weight = FontWeight.Bold),
)

internal val translationFontFamily = FontFamily(
    Font(R.font.lora_regular, weight = FontWeight.Normal),
    Font(R.font.lora_italic, weight = FontWeight.Normal, style = FontStyle.Italic),
    Font(R.font.lora_bold, weight = FontWeight.Bold),
    Font(R.font.lora_bold_italic, weight = FontWeight.Bold, style = FontStyle.Italic),
)

val fontUrdu by lazy {
    FontFamily(
        Font(
            R.font.noto_nastaliq_urdu_regular,
            weight = FontWeight.Normal,
        ),
    )
}

val fontBengali by lazy {
    FontFamily(
        Font(
            R.font.noto_serif_bengali_regular,
            weight = FontWeight.Normal,
        ),
        Font(
            R.font.noto_serif_bengali_bold,
            weight = FontWeight.Bold,
        ),
    )
}

val fontUthmani by lazy {
    FontFamily(
        Font(
            R.font.kfgqpc_uthman_taha_naskh,
            weight = FontWeight.Normal,
        ),
        Font(
            R.font.kfgqpc_uthman_taha_naskh_bold,
            weight = FontWeight.Bold,
        ),
    )
}

val tightTextStyle = TextStyle(
    lineHeightStyle = LineHeightStyle.Default.copy(
        mode = LineHeightStyle.Mode.Tight,
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
    platformStyle = PlatformTextStyle(
        includeFontPadding = true,
    )
)


private val platformTextStyle = PlatformTextStyle(false)

@Composable
fun getAppTypography(): Typography {
    val defaults = Typography()

    return Typography(
        headlineLarge = defaults.headlineLarge.copy(fontFamily = appFontFamily),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = appFontFamily),
        headlineSmall = defaults.headlineSmall.copy(fontFamily = appFontFamily),
        bodyLarge = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        bodySmall = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        labelLarge = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        labelSmall = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp
        ),
        displayLarge = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = 0.sp
        ),
        displayMedium = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        displaySmall = TextStyle(
            platformStyle = platformTextStyle,
            fontFamily = appFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp
        ),
    )
}

val type @Composable get() = MaterialTheme.typography
