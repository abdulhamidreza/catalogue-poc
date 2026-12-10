package com.catalogue.poc.home.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.OfflineBanner
import com.catalogue.poc.design.ProductTile
import com.catalogue.poc.design.ScreenTitle
import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.home.api.HomeSnapshot
import com.catalogue.poc.model.Product

@Composable
fun HomeScreen(
    onProduct: (Int) -> Unit,
    onCategory: (String) -> Unit,
    onSearch: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.retry()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    HomeContent(
        state = state,
        onProduct = onProduct,
        onCategory = onCategory,
        onSearch = onSearch,
        onRetry = viewModel::retry,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeContent(
    state: HomeContent,
    onProduct: (Int) -> Unit,
    onCategory: (String) -> Unit,
    onSearch: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle("Featured")
        Button(onClick = onSearch, modifier = Modifier.padding(horizontal = 16.dp).testTag("search_open")) {
            Text("Search")
        }
        when (state) {
            HomeContent.Loading -> LoadingPane()
            is HomeContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
            is HomeContent.Ready -> {
                if (state.snapshot.offline) {
                    OfflineBanner()
                    Button(onClick = onRetry, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Retry")
                    }
                }
                if (state.snapshot.categories.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.snapshot.categories.forEach { category ->
                            AssistChip(onClick = { onCategory(category) }, label = { Text(category) })
                        }
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.snapshot.products, key = { it.id }) { product ->
                        ProductTile(product = product, onClick = { onProduct(product.id) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Home content")
@Composable
private fun HomeReadyPreview() {
    CatalogueTheme {
        HomeContent(
            state = HomeContent.Ready(
                HomeSnapshot(
                    products = listOf(sampleProduct()),
                    categories = listOf("electronics"),
                    offline = false,
                ),
            ),
            onProduct = {},
            onCategory = {},
            onSearch = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Home offline")
@Composable
private fun HomeOfflinePreview() {
    CatalogueTheme {
        HomeContent(
            state = HomeContent.Ready(
                HomeSnapshot(products = listOf(sampleProduct()), categories = emptyList(), offline = true),
            ),
            onProduct = {},
            onCategory = {},
            onSearch = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Home error")
@Composable
private fun HomeErrorPreview() {
    CatalogueTheme {
        HomeContent(
            state = HomeContent.Failed("We couldn't load featured products."),
            onProduct = {},
            onCategory = {},
            onSearch = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Home loading")
@Composable
private fun HomeLoadingPreview() {
    CatalogueTheme {
        HomeContent(HomeContent.Loading, {}, {}, {}, {})
    }
}

private fun sampleProduct() = Product(
    id = 3,
    title = "Mens Cotton Jacket",
    price = 55.99,
    description = "Outerwear",
    category = "men's clothing",
    imageUrl = "",
    rating = 4.7,
    ratingCount = 500,
)
