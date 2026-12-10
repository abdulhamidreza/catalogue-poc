package com.catalogue.poc.catalog.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.catalog.api.ListContent
import com.catalogue.poc.catalog.api.ProductSection
import com.catalogue.poc.design.BrandNavy
import com.catalogue.poc.design.CardWhite
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.EmptyState
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.InkMuted
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.ProductGridCells
import com.catalogue.poc.design.ProductTile
import com.catalogue.poc.design.SearchInput
import com.catalogue.poc.design.SearchStrip
import com.catalogue.poc.design.SectionHeader
import com.catalogue.poc.design.displayCategory
import com.catalogue.poc.model.Product

@Composable
fun CategoryScreen(
    onProduct: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ListScreen(
        title = displayCategory(viewModel.categoryName),
        state = state,
        onProduct = onProduct,
        onRetry = viewModel::retry,
        onBack = onBack,
    )
}

@Composable
fun SearchScreen(onProduct: (Int) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchContent(
        query = viewModel.query,
        submitted = viewModel.submitted,
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::search,
        onProduct = onProduct,
        onRetry = viewModel::retry,
    )
}

@Composable
fun SearchContent(
    query: String,
    submitted: String?,
    state: ListContent,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onProduct: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val runSearch = {
        keyboard?.hide()
        onSearch()
    }
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = stringResource(R.string.catalog_search_title))
        SearchStrip {
            SearchInput(
                value = query,
                onValueChange = onQueryChange,
                onSearch = runSearch,
                modifier = Modifier.weight(1f).testTag("search_field"),
            )
            Button(
                onClick = runSearch,
                modifier = Modifier.heightIn(min = 48.dp).testTag("search_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CardWhite, contentColor = BrandNavy),
            ) {
                Text(stringResource(R.string.catalog_search_button))
            }
        }
        val ready = state as? ListContent.Ready
        when {
            submitted == null -> EmptyState(
                title = stringResource(R.string.catalog_search_idle_title),
                body = stringResource(R.string.catalog_search_idle_body),
            )
            ready != null && ready.sections.isNotEmpty() && ready.sections.all { it.products.isEmpty() } -> EmptyState(
                title = stringResource(R.string.catalog_no_results_title, submitted),
                body = stringResource(R.string.catalog_no_results_body),
            )
            else -> ListBody(state = state, onProduct = onProduct, onRetry = onRetry)
        }
    }
}

@Composable
fun ListScreen(
    title: String,
    state: ListContent,
    onProduct: (Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = title, onBack = onBack)
        ListBody(state = state, onProduct = onProduct, onRetry = onRetry)
    }
}

@Composable
private fun ListBody(state: ListContent, onProduct: (Int) -> Unit, onRetry: () -> Unit) {
    when (state) {
        ListContent.Loading -> LoadingPane()
        is ListContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
        is ListContent.Ready -> {
            LazyVerticalGrid(
                columns = ProductGridCells,
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                state.sections.forEach { section ->
                    item(key = "title-${section.title}", span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(section.title)
                    }
                    if (section.products.isEmpty()) {
                        item(key = "empty-${section.title}", span = { GridItemSpan(maxLineSpan) }) {
                            Text(stringResource(R.string.catalog_section_empty), color = InkMuted)
                        }
                    }
                    items(section.products, key = { "${section.title}-${it.id}" }) { product ->
                        ProductTile(product = product, onClick = { onProduct(product.id) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Category content")
@Composable
private fun CategoryPreview() {
    CatalogueTheme {
        ListScreen(
            title = "Electronics",
            state = ListContent.Ready(
                listOf(ProductSection("Top rated", listOf(sample(11), sample(12))), ProductSection("Also in this category", emptyList())),
            ),
            onProduct = {},
            onRetry = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Category error")
@Composable
private fun CategoryErrorPreview() {
    CatalogueTheme {
        ListScreen(
            title = "Electronics",
            state = ListContent.Failed("We couldn't load this category."),
            onProduct = {},
            onRetry = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "Search idle")
@Composable
private fun SearchIdlePreview() {
    CatalogueTheme {
        SearchContent("", null, ListContent.Ready(emptyList()), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Search no results")
@Composable
private fun SearchEmptyPreview() {
    CatalogueTheme {
        SearchContent("kettle", "kettle", ListContent.Ready(listOf(ProductSection("Results", emptyList()))), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Search results")
@Composable
private fun SearchResultsPreview() {
    CatalogueTheme {
        SearchContent("ssd", "ssd", ListContent.Ready(listOf(ProductSection("Results", listOf(sample(11))))), {}, {}, {}, {})
    }
}

private fun sample(id: Int) = Product(id, "Silicon Power 256GB SSD", 109.0, "Fast", "electronics", "", 4.8, 10)
