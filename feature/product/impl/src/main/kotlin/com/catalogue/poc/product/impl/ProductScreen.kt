package com.catalogue.poc.product.impl

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catalogue.poc.design.ActionButton
import com.catalogue.poc.design.BrandNavy
import com.catalogue.poc.design.BrandRed
import com.catalogue.poc.design.CardWhite
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.ErrorPane
import com.catalogue.poc.design.Mist
import com.catalogue.poc.design.ProductImage
import com.catalogue.poc.design.RatingRow
import com.catalogue.poc.design.SectionHeader
import com.catalogue.poc.design.ShimmerBox
import com.catalogue.poc.design.displayCategory
import com.catalogue.poc.design.formatPrice
import com.catalogue.poc.design.isWideLayout
import com.catalogue.poc.design.readableWidth
import com.catalogue.poc.model.Product
import com.catalogue.poc.product.api.ProductContent

@Composable
fun ProductScreen(
    onEnquire: (Product) -> Unit,
    onCategory: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ProductViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    ProductContent(
        state = state,
        saved = saved,
        onEnquire = onEnquire,
        onToggleSaved = viewModel::toggleSaved,
        onCategory = onCategory,
        onRetry = viewModel::retry,
        onBack = onBack,
    )
}

@Composable
fun ProductContent(
    state: ProductContent,
    saved: Boolean,
    onEnquire: (Product) -> Unit,
    onToggleSaved: (Product) -> Unit,
    onCategory: (String) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    wide: Boolean = isWideLayout(),
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = stringResource(R.string.product_details), onBack = onBack)
        when (state) {
            ProductContent.Loading -> ProductDetailShimmer(wide = wide, modifier = Modifier.weight(1f))
            is ProductContent.Failed -> ErrorPane(message = state.message, onRetry = onRetry)
            is ProductContent.Ready -> {
                val product = state.product
                if (wide) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ProductImage(
                            url = product.imageUrl,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        ProductInfo(
                            product = product,
                            onCategory = { onCategory(product.category) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                } else {
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        ProductImage(url = product.imageUrl, modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                        ProductFacts(product = product, onCategory = { onCategory(product.category) })
                    }
                }
                ActionBar(
                    saved = saved,
                    onToggleSaved = { onToggleSaved(product) },
                    onEnquire = { onEnquire(product) },
                )
            }
        }
    }
}

@Composable
private fun ProductInfo(product: Product, onCategory: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        ProductFacts(product = product, onCategory = onCategory)
    }
}

@Composable
private fun ProductFacts(product: Product, onCategory: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AssistChip(
            onClick = onCategory,
            label = { Text(displayCategory(product.category)) },
            modifier = Modifier.testTag("product_category"),
            colors = AssistChipDefaults.assistChipColors(containerColor = CardWhite, labelColor = BrandNavy),
            border = BorderStroke(1.dp, Mist),
        )
        Text(
            text = product.title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        RatingRow(rating = product.rating, count = product.ratingCount)
        Text(
            text = formatPrice(product.price),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        SectionHeader(stringResource(R.string.product_description))
        Text(text = product.description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ActionBar(saved: Boolean, onToggleSaved: () -> Unit, onEnquire: () -> Unit) {
    val saveDescription = stringResource(if (saved) R.string.product_saved_description else R.string.product_save_description)
    Surface(color = CardWhite) {
        Column {
            HorizontalDivider(color = Mist)
            Row(
                modifier = Modifier.readableWidth(720.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleSaved,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("wishlist_button")
                        .semantics {
                            contentDescription = saveDescription
                            stateDescription = saveDescription
                        },
                    border = BorderStroke(1.dp, if (saved) BrandRed else Mist),
                ) {
                    Icon(
                        imageVector = if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (saved) BrandRed else BrandNavy,
                    )
                    Text(
                        text = stringResource(if (saved) R.string.product_saved else R.string.product_save),
                        color = BrandNavy,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                ActionButton(
                    text = stringResource(R.string.product_enquire),
                    onClick = onEnquire,
                    modifier = Modifier.weight(1f).testTag("enquire_button"),
                )
            }
        }
    }
}

@Composable
private fun ProductDetailShimmer(wide: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        if (wide) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                ShimmerBox(Modifier.weight(1f).fillMaxHeight(), shape = RoundedCornerShape(0.dp))
                ShimmerFacts(Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                ShimmerBox(Modifier.fillMaxWidth().aspectRatio(4f / 3f), shape = RoundedCornerShape(0.dp))
                ShimmerFacts(Modifier.fillMaxWidth())
            }
        }
        Surface(color = CardWhite) {
            Column {
                HorizontalDivider(color = Mist)
                Row(
                    modifier = Modifier.readableWidth(720.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ShimmerBox(Modifier.width(104.dp).height(48.dp), shape = RoundedCornerShape(24.dp))
                    ShimmerBox(Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ShimmerFacts(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ShimmerBox(Modifier.width(120.dp).height(32.dp), shape = RoundedCornerShape(8.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.9f).height(22.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(22.dp))
        ShimmerBox(Modifier.width(140.dp).height(16.dp))
        ShimmerBox(Modifier.width(110.dp).height(30.dp))
        ShimmerBox(Modifier.width(100.dp).height(18.dp))
        repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(14.dp)) }
        ShimmerBox(Modifier.fillMaxWidth(0.7f).height(14.dp))
    }
}

private val previewProduct = Product(3, "Mens Cotton Jacket", 55.99, "Great outerwear jacket.", "men's clothing", "", 4.7, 500)

@Preview(showBackground = true, name = "Product content")
@Composable
private fun ProductPreview() {
    CatalogueTheme {
        ProductContent(ProductContent.Ready(previewProduct), saved = false, {}, {}, {}, {}, {}, wide = false)
    }
}

@Preview(showBackground = true, name = "Product saved, tablet", widthDp = 900, heightDp = 600)
@Composable
private fun ProductTabletPreview() {
    CatalogueTheme {
        ProductContent(ProductContent.Ready(previewProduct), saved = true, {}, {}, {}, {}, {}, wide = true)
    }
}

@Preview(showBackground = true, name = "Product error")
@Composable
private fun ProductErrorPreview() {
    CatalogueTheme {
        ProductContent(ProductContent.Failed("We couldn't load this product."), saved = false, {}, {}, {}, {}, {}, wide = false)
    }
}

@Preview(showBackground = true, name = "Product loading")
@Composable
private fun ProductLoadingPreview() {
    CatalogueTheme { ProductContent(ProductContent.Loading, saved = false, {}, {}, {}, {}, {}, wide = false) }
}

@Preview(showBackground = true, name = "Product loading, tablet", widthDp = 900, heightDp = 600)
@Composable
private fun ProductLoadingTabletPreview() {
    CatalogueTheme { ProductContent(ProductContent.Loading, saved = false, {}, {}, {}, {}, {}, wide = true) }
}
