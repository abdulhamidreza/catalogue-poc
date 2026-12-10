package com.catalogue.poc.product.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.catalogue.poc.design.CatalogueRed
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.ScreenTitle
import com.catalogue.poc.design.formatPrice
import com.catalogue.poc.model.Product
import com.catalogue.poc.product.api.ProductContent

@Composable
fun ProductScreen(
    onEnquire: (Int) -> Unit,
    viewModel: ProductViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProductContent(state = state, onEnquire = onEnquire, onRetry = viewModel::retry)
}

@Composable
fun ProductContent(
    state: ProductContent,
    onEnquire: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        ProductContent.Loading -> LoadingPane()
        is ProductContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
        is ProductContent.Ready -> ProductDetails(product = state.product, onEnquire = { onEnquire(state.product.id) })
    }
}

@Composable
private fun ProductDetails(product: Product, onEnquire: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        ScreenTitle(product.title)
        AsyncImage(model = product.imageUrl, contentDescription = product.title)
        Text(
            text = formatPrice(product.price),
            color = CatalogueRed,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Text(text = "${product.rating} (${product.ratingCount})")
        Text(text = product.category, modifier = Modifier.padding(vertical = 8.dp))
        Text(text = product.description)
        Button(onClick = onEnquire, modifier = Modifier.padding(top = 16.dp).testTag("enquire_button")) {
            Text("Enquire")
        }
    }
}

@Preview(showBackground = true, name = "Product content")
@Composable
private fun ProductPreview() {
    CatalogueTheme {
        ProductContent(
            state = ProductContent.Ready(
                Product(3, "Mens Cotton Jacket", 55.99, "Great outerwear jacket.", "men's clothing", "", 4.7, 500),
            ),
            onEnquire = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Product error")
@Composable
private fun ProductErrorPreview() {
    CatalogueTheme {
        ProductContent(
            state = ProductContent.Failed("We couldn't load this product."),
            onEnquire = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Product loading")
@Composable
private fun ProductLoadingPreview() {
    CatalogueTheme { ProductContent(ProductContent.Loading, {}, {}) }
}
