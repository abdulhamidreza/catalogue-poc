package com.catalogue.poc.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CatalogueRed = Color(0xFFE10600)
val CatalogueYellow = Color(0xFFFFD100)
val CatalogueInk = Color(0xFF1A1A1A)
val CataloguePaper = Color(0xFFFFFFFF)
val CatalogueMist = Color(0xFFF4F4F4)

private val Colors = lightColorScheme(
    primary = CatalogueRed,
    onPrimary = Color.White,
    secondary = CatalogueYellow,
    onSecondary = CatalogueInk,
    background = CataloguePaper,
    onBackground = CatalogueInk,
    surface = CataloguePaper,
    onSurface = CatalogueInk,
    surfaceVariant = CatalogueMist,
    error = CatalogueRed,
)

@Composable
fun CatalogueTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
