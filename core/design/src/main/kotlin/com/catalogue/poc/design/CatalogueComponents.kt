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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest
import com.catalogue.poc.model.Product
import java.util.Locale

const val OFFLINE_BANNER = "offline, showing saved data"

val ProductGridCells = GridCells.Adaptive(minSize = 160.dp)

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { heading() },
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(top = 12.dp, bottom = 4.dp).semantics(mergeDescendants = true) { heading() }) {
        Text(text = text, style = MaterialTheme.typography.titleMedium)
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(28.dp)
                .height(3.dp)
                .background(BrandRed),
        )
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    Text(
        text = BRAND_NAME,
        color = MaterialTheme.colorScheme.onPrimary,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        letterSpacing = (-0.5).sp,
        modifier = modifier.semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogueTopBar(
    title: String?,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            if (title == null) {
                Wordmark()
            } else {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.design_back))
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BrandNavy,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
fun SearchStrip(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Box(modifier = modifier.fillMaxWidth().background(BrandNavy)) {
        Row(
            modifier = Modifier
                .readableWidth(720.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun SearchEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.design_search_open)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics {
                contentDescription = label
                role = Role.Button
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = InkMuted)
            Text(
                text = stringResource(R.string.design_search_hint),
                color = InkMuted,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.design_search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.design_clear_search))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
fun OfflineBanner(onRetry: () -> Unit, retrying: Boolean, modifier: Modifier = Modifier) {
    Surface(color = NoticeAmber, shape = MaterialTheme.shapes.medium, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = OFFLINE_BANNER,
                color = Ink,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRetry, enabled = !retrying) {
                Text(
                    text = stringResource(if (retrying) R.string.design_retrying else R.string.design_retry),
                    color = BrandNavy,
                )
            }
        }
    }
}

@Composable
fun LoadingPane(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.design_loading)
    LazyVerticalGrid(
        columns = ProductGridCells,
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { contentDescription = label },
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(12) { ShimmerCard() }
    }
}

@Composable
private fun ShimmerCard(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Surface(color = CardWhite, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.9f).height(14.dp).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.6f).height(14.dp).background(brush))
            Box(modifier = Modifier.fillMaxWidth(0.4f).height(18.dp).background(brush))
        }
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(4.dp)) {
    Box(modifier = modifier.clip(shape).background(shimmerBrush()))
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
        colors = listOf(Mist, CardWhite, Mist),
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
            Text(stringResource(R.string.design_retry))
        }
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(text = body, color = InkMuted, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}

@Composable
fun CenteredMessage(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(NavyTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(44.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp).semantics { heading() },
            )
            Text(text = body, color = InkMuted, textAlign = TextAlign.Center)
            if (actionLabel != null) {
                ActionButton(text = actionLabel, onClick = onAction, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** True on tablets and landscape phones, where a navigation rail and two-pane layouts fit. */
@Composable
fun isWideLayout(): Boolean = LocalConfiguration.current.screenWidthDp >= 600

/** Caps content width on wide screens and centres it, so forms and text stay readable. */
fun Modifier.readableWidth(max: Dp = 640.dp): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max).fillMaxWidth()

@Composable
fun ActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = CardWhite),
    ) {
        Text(text)
    }
}

@Composable
fun ProductImage(url: String, modifier: Modifier = Modifier) {
    var state by remember(url) { mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty) }
    val background = when (state) {
        is AsyncImagePainter.State.Success -> Modifier.background(CardWhite)
        is AsyncImagePainter.State.Error -> Modifier.background(Mist)
        else -> Modifier.background(shimmerBrush())
    }
    Box(
        modifier = modifier.then(background),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(true).build(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onState = { state = it },
            modifier = Modifier.fillMaxSize().padding(8.dp),
        )
        if (state is AsyncImagePainter.State.Error) {
            Text(
                text = stringResource(R.string.design_image_unavailable),
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
            )
        }
    }
}

@Composable
fun RatingRow(rating: Double, count: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.design_rating_description, rating, count)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.size(16.dp))
        Text(
            text = stringResource(R.string.design_rating, rating, count),
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
fun ProductTile(product: Product, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = CardWhite,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProductImage(url = product.imageUrl, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
            Text(
                text = product.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            RatingRow(rating = product.rating, count = product.ratingCount)
            Text(
                text = formatPrice(product.price),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

fun formatPrice(price: Double): String = "$" + String.format(Locale.US, "%.2f", price)

fun displayCategory(raw: String): String = raw.split(" ").joinToString(" ") { word ->
    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
}

@Preview(showBackground = true)
@Composable
private fun TopBarPreview() {
    CatalogueTheme {
        Column {
            CatalogueTopBar(title = null)
            SearchStrip { SearchEntry(onClick = {}) }
            CatalogueTopBar(title = "Electronics", onBack = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OfflineBannerPreview() {
    CatalogueTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OfflineBanner(onRetry = {}, retrying = false)
            OfflineBanner(onRetry = {}, retrying = true)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingPanePreview() {
    CatalogueTheme { LoadingPane() }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPanePreview() {
    CatalogueTheme { ErrorPane(message = "We couldn't load this page.", onRetry = {}) }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    CatalogueTheme { EmptyState(title = "No results for \"kettle\"", body = "Try a shorter or different word.") }
}

@Preview(showBackground = true, widthDp = 200)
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
            modifier = Modifier.padding(PaddingValues(8.dp)),
        )
    }
}
