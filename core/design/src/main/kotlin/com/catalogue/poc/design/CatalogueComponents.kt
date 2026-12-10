package com.catalogue.poc.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = CatalogueRed)
    }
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
        color = CatalogueMist,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.title,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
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
