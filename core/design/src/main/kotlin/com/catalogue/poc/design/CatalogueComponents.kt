package com.catalogue.poc.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.catalogue.poc.model.Product
import java.util.Locale

const val OFFLINE_BANNER = "offline, showing saved data"

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    Surface(color = CatalogueYellow, modifier = modifier.fillMaxWidth()) {
        Text(
            text = OFFLINE_BANNER,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = CatalogueInk,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun LoadingPane(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(2) {
            ShimmerCard()
        }
    }
}

@Composable
private fun ShimmerCard() {
    val brush = shimmerBrush()
    Surface(color = CatalogueCard, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.72f).height(16.dp).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.28f).height(16.dp).background(brush))
        }
    }
}

@Composable
private fun shimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer-shift",
    )
    return Brush.linearGradient(
        colors = listOf(CatalogueMist, CatalogueCard, CatalogueMist),
        start = Offset(shift, 0f),
        end = Offset(shift + 280f, 0f),
    )
}

@Composable
fun ErrorPane(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text("Retry")
        }
    }
}

@Composable
fun ProductTile(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = CatalogueCard,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(CatalogueMist)
                    .padding(bottom = 8.dp),
            )
            Text(text = product.title, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Text(
                text = formatPrice(product.price),
                color = CatalogueRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

fun formatPrice(price: Double): String = "$" + String.format(Locale.US, "%.2f", price)

@Preview(showBackground = true)
@Composable
private fun OfflineBannerPreview() {
    CatalogueTheme { OfflineBanner() }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPanePreview() {
    CatalogueTheme { ErrorPane(message = "We couldn't load this page.", onRetry = {}) }
}

@Preview(showBackground = true)
@Composable
private fun ProductTilePreview() {
    CatalogueTheme {
        ProductTile(
            product = Product(
                id = 3,
                title = "Mens Cotton Jacket",
                price = 55.99,
                description = "Outerwear",
                category = "men's clothing",
                imageUrl = "",
                rating = 4.7,
                ratingCount = 500,
            ),
            onClick = {},
            modifier = Modifier.padding(PaddingValues(16.dp)),
        )
    }
}
