package com.catalogue.poc.catalog.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.catalog.api.ListContent
import com.catalogue.poc.catalog.api.ProductSection
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.ProductTile
import com.catalogue.poc.design.ScreenTitle
import com.catalogue.poc.model.Product

@Composable
fun CategoryScreen(onProduct: (Int) -> Unit, viewModel: CategoryViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ListScreen(
        title = viewModel.categoryName,
        state = state,
        onProduct = onProduct,
        onRetry = viewModel::retry,
    )
}

@Composable
fun SearchScreen(onProduct: (Int) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle("Search")
        Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f).testTag("search_field"),
                label = { Text("Search") },
                singleLine = true,
            )
            Button(onClick = viewModel::search, modifier = Modifier.padding(top = 8.dp).testTag("search_button")) {
                Text("Search")
            }
        }
        ListBody(state = state, onProduct = onProduct, onRetry = viewModel::retry)
    }
}

@Composable
fun ListScreen(
    title: String,
    state: ListContent,
    onProduct: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(title)
        ListBody(state = state, onProduct = onProduct, onRetry = onRetry)
    }
}

@Composable
private fun ListBody(state: ListContent, onProduct: (Int) -> Unit, onRetry: () -> Unit) {
    when (state) {
        ListContent.Loading -> LoadingPane()
        is ListContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
        is ListContent.Ready -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.sections.forEach { section ->
                    item(key = "title-${section.title}") {
                        Text(text = section.title, modifier = Modifier.padding(vertical = 4.dp))
                    }
                    if (section.products.isEmpty()) {
                        item(key = "empty-${section.title}") {
                            Text("Nothing in this section yet.")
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
            title = "electronics",
            state = ListContent.Ready(
                listOf(ProductSection("Top rated", listOf(sample())), ProductSection("Also in this category", emptyList())),
            ),
            onProduct = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Category error")
@Composable
private fun CategoryErrorPreview() {
    CatalogueTheme {
        ListScreen(
            title = "electronics",
            state = ListContent.Failed("We couldn't load this category."),
            onProduct = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true, name = "Search idle")
@Composable
private fun SearchPreview() {
    CatalogueTheme {
        Column(Modifier.fillMaxWidth()) {
            ScreenTitle("Search")
            ListBody(ListContent.Ready(emptyList()), {}, {})
        }
    }
}

private fun sample() = Product(11, "Silicon Power 256GB SSD", 109.0, "Fast", "electronics", "", 4.8, 10)
