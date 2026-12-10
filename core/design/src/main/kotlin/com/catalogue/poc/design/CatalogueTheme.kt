package com.catalogue.poc.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CatalogueRed = Color(0xFFD12026)
val CatalogueYellow = Color(0xFFFFD200)
val CatalogueInk = Color(0xFF222222)
val CataloguePaper = Color(0xFFF6F6F6)
val CatalogueCard = Color(0xFFFFFFFF)
val CatalogueMist = Color(0xFFE8E8E8)

private val Colors = lightColorScheme(
    primary = CatalogueRed,
    onPrimary = Color.White,
    secondary = CatalogueYellow,
    onSecondary = CatalogueInk,
    background = CataloguePaper,
    onBackground = CatalogueInk,
    surface = CatalogueCard,
    onSurface = CatalogueInk,
    surfaceVariant = CatalogueMist,
    error = CatalogueRed,
)

@Composable
fun CatalogueTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
