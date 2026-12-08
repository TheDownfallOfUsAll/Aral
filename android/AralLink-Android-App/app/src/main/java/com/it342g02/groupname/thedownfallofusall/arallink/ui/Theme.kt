package com.it342g02.groupname.thedownfallofusall.arallink.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// The same palette as the AralLink website: lilac, soft green, warm paper.
val Purple = Color(0xFF7358DB)
val Green = Color(0xFF81AD89)
private val Ink = Color(0xFF252B33)
private val Muted = Color(0xFF6B727A)

private val AralColors = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFEAFC),
    onPrimaryContainer = Color(0xFF3B2C86),
    secondary = Green,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7F2EA),
    onSecondaryContainer = Color(0xFF2F5A3B),
    tertiary = Color(0xFFB57D12),
    tertiaryContainer = Color(0xFFFBF0CF),
    onTertiaryContainer = Color(0xFF6B4A08),
    background = Color(0xFFF7F8F5),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1F2EF),
    onSurfaceVariant = Muted,
    outline = Color(0xFFDDE0DB),
    error = Color(0xFFC0493C),
    errorContainer = Color(0xFFFBEAE7),
    onErrorContainer = Color(0xFF8A2E24),
)

private val AralTypography = Typography(
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun AralLinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AralColors, typography = AralTypography, content = content)
}
