package com.catalogue.poc.wishlist.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.design.BrandRed
import com.catalogue.poc.design.CardWhite
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.CenteredMessage
import com.catalogue.poc.design.LoadingPane
import com.catalogue.poc.design.ProductGridCells
import com.catalogue.poc.design.ProductTile
import com.catalogue.poc.design.SectionHeader
import com.catalogue.poc.model.Product

@Composable
fun WishlistScreen(
    onProduct: (Int) -> Unit,
    onBrowse: () -> Unit,
    viewModel: WishlistViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WishlistContent(state = state, onProduct = onProduct, onRemove = viewModel::remove, onBrowse = onBrowse)
}

@Composable
fun WishlistContent(
    state: WishlistContent,
    onProduct: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onBrowse: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = stringResource(R.string.wishlist_title))
        when (state) {
            WishlistContent.Loading -> LoadingPane()
            is WishlistContent.Ready -> if (state.products.isEmpty()) {
                CenteredMessage(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = stringResource(R.string.wishlist_empty_title),
                    body = stringResource(R.string.wishlist_empty_body),
                    actionLabel = stringResource(R.string.wishlist_browse),
                    onAction = onBrowse,
                )
            } else {
                SavedGrid(state.products, onProduct, onRemove)
            }
        }
    }
}

@Composable
private fun SavedGrid(products: List<Product>, onProduct: (Int) -> Unit, onRemove: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = ProductGridCells,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "count", span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(pluralStringResource(R.plurals.wishlist_count, products.size, products.size))
        }
        items(products, key = { it.id }) { product ->
            Box {
                ProductTile(product = product, onClick = { onProduct(product.id) })
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    shadowElevation = 2.dp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                ) {
                    IconButton(
                        onClick = { onRemove(product.id) },
                        modifier = Modifier.testTag("wishlist_remove_${product.id}"),
                    ) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = stringResource(R.string.wishlist_remove, product.title),
                            tint = BrandRed,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Wish list")
@Composable
private fun WishlistPreview() {
    CatalogueTheme {
        WishlistContent(WishlistContent.Ready(listOf(sample(3), sample(11))), {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Wish list empty")
@Composable
private fun WishlistEmptyPreview() {
    CatalogueTheme {
        WishlistContent(WishlistContent.Ready(emptyList()), {}, {}, {})
    }
}

private fun sample(id: Int) = Product(id, "Mens Cotton Jacket", 55.99, "Warm", "men's clothing", "", 4.7, 500)
