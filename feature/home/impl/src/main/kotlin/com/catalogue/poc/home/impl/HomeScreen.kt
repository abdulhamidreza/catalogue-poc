package com.catalogue.poc.home.impl

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.design.BrandNavy
import com.catalogue.poc.design.BrandRed
import com.catalogue.poc.design.CardWhite
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.Mist
import com.catalogue.poc.design.NavyTint
import com.catalogue.poc.design.OfflineBanner
import com.catalogue.poc.design.ProductGridCells
import com.catalogue.poc.design.ProductTile
import com.catalogue.poc.design.SearchEntry
import com.catalogue.poc.design.SearchStrip
import com.catalogue.poc.design.SectionHeader
import com.catalogue.poc.design.displayCategory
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
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }
    HomeContent(
        state = state,
        onProduct = onProduct,
        onCategory = onCategory,
        onSearch = onSearch,
        onRetry = viewModel::retry,
    )
}

@Composable
fun HomeContent(
    state: HomeContent,
    onProduct: (Int) -> Unit,
    onCategory: (String) -> Unit,
    onSearch: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = null)
        SearchStrip { SearchEntry(onClick = onSearch, modifier = Modifier.testTag("search_open")) }
        when (state) {
            HomeContent.Loading -> LoadingPane()
            is HomeContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
            is HomeContent.Ready -> HomeGrid(state.snapshot, onProduct, onCategory, onRetry)
        }
    }
}

@Composable
private fun HomeGrid(
    snapshot: HomeSnapshot,
    onProduct: (Int) -> Unit,
    onCategory: (String) -> Unit,
    onRetry: () -> Unit,
) {
    if (snapshot.refreshing && !snapshot.offline) {
        val label = stringResource(R.string.home_refreshing)
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().height(2.dp).semantics { contentDescription = label },
            color = BrandRed,
            trackColor = NavyTint,
        )
    }
    val gridState = rememberLazyGridState()
    val hasCategories = snapshot.categories.isNotEmpty()
    LaunchedEffect(snapshot.offline, hasCategories) {
        // Items added above the first visible one would otherwise appear off screen.
        if (gridState.firstVisibleItemIndex <= HEADER_ITEMS) gridState.scrollToItem(0)
    }
    LazyVerticalGrid(
        columns = ProductGridCells,
        state = gridState,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (snapshot.offline) {
            fullWidth("offline") { OfflineBanner(onRetry = onRetry, retrying = snapshot.refreshing) }
        }
        if (hasCategories) {
            fullWidth("categories-title") { SectionHeader(stringResource(R.string.home_shop_by_category)) }
            fullWidth("categories") { CategoryRow(snapshot.categories, onCategory) }
        }
        fullWidth("featured-title") { SectionHeader(stringResource(R.string.home_featured)) }
        items(snapshot.products, key = { it.id }) { product ->
            ProductTile(product = product, onClick = { onProduct(product.id) })
        }
    }
}

private const val HEADER_ITEMS = 3

private fun LazyGridScope.fullWidth(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun CategoryRow(categories: List<String>, onCategory: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories, key = { it }) { category ->
            AssistChip(
                onClick = { onCategory(category) },
                label = { Text(displayCategory(category)) },
                modifier = Modifier.testTag("category_$category"),
                colors = AssistChipDefaults.assistChipColors(containerColor = CardWhite, labelColor = BrandNavy),
                border = BorderStroke(1.dp, Mist),
            )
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
                    products = listOf(sampleProduct(3), sampleProduct(4)),
                    categories = listOf("electronics", "men's clothing"),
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

@Preview(showBackground = true, name = "Home refreshing saved data")
@Composable
private fun HomeRefreshingPreview() {
    CatalogueTheme {
        HomeContent(
            state = HomeContent.Ready(
                HomeSnapshot(products = listOf(sampleProduct(3)), categories = emptyList(), offline = false, refreshing = true),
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
                HomeSnapshot(products = listOf(sampleProduct(3)), categories = emptyList(), offline = true),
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

private fun sampleProduct(id: Int) = Product(
    id = id,
    title = "Mens Cotton Jacket",
    price = 55.99,
    description = "Outerwear",
    category = "men's clothing",
    imageUrl = "",
    rating = 4.7,
    ratingCount = 500,
)
