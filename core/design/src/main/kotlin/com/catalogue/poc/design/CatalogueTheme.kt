package com.catalogue.poc.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

const val BRAND_NAME = "officeworks"

val BrandNavy = Color(0xFF001080)
val BrandRed = Color(0xFFD7122D)
val ActionGreen = Color(0xFF108600)
val StarAmber = Color(0xFFF5B301)
val Ink = Color(0xFF1A1A1A)
val InkMuted = Color(0xFF5C5F6B)
val Paper = Color(0xFFF7F7F7)
val CardWhite = Color(0xFFFFFFFF)
val Mist = Color(0xFFE9EAF0)
val NavyTint = Color(0xFFE6E8F5)
val NoticeAmber = Color(0xFFFFF3CD)

private val Colors = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Color.White,
    primaryContainer = NavyTint,
    onPrimaryContainer = BrandNavy,
    secondary = BrandRed,
    onSecondary = Color.White,
    tertiary = ActionGreen,
    onTertiary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = InkMuted,
    surfaceContainer = CardWhite,
    outline = Color(0xFFB9BCC8),
    error = BrandRed,
    onError = Color.White,
)

private val Base = Typography()

private val Type = Typography(
    headlineSmall = Base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun CatalogueTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
