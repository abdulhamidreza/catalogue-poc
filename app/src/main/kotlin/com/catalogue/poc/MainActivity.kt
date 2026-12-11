package com.catalogue.poc

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.catalogue.poc.catalog.api.CatalogRoute
import com.catalogue.poc.catalog.impl.CategoryScreen
import com.catalogue.poc.catalog.impl.SearchScreen
import com.catalogue.poc.design.BrandNavy
import com.catalogue.poc.design.CardWhite
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.InkMuted
import com.catalogue.poc.design.Mist
import com.catalogue.poc.design.NavyTint
import com.catalogue.poc.enquiry.api.EnquiryRoute
import com.catalogue.poc.enquiry.impl.EnquiryScreen
import com.catalogue.poc.home.api.HomeRoute
import com.catalogue.poc.home.impl.HomeScreen
import com.catalogue.poc.product.api.ProductRoute
import com.catalogue.poc.product.impl.ProductScreen
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import com.catalogue.poc.design.CenteredMessage
import com.catalogue.poc.design.isWideLayout
import com.catalogue.poc.wishlist.api.WishlistRoute
import com.catalogue.poc.wishlist.impl.WishlistScreen
import dagger.hilt.android.AndroidEntryPoint

private const val StoresRoute = "stores"
private const val AccountRoute = "account"

private data class Tab(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
)

private val Tabs = listOf(
    Tab(HomeRoute.pattern, R.string.tab_home, Icons.Outlined.Home),
    Tab(CatalogRoute.search, R.string.tab_search, Icons.Outlined.Search),
    Tab(WishlistRoute.pattern, R.string.tab_saved, Icons.Outlined.FavoriteBorder),
    Tab(StoresRoute, R.string.tab_stores, Icons.Outlined.Place),
    Tab(AccountRoute, R.string.tab_account, Icons.Outlined.Person),
)

@OptIn(ExperimentalComposeUiApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            CatalogueTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
                    color = MaterialTheme.colorScheme.background,
                ) {
                    CatalogueShell()
                }
            }
        }
    }
}

@Composable
private fun CatalogueShell() {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    val onTab = Tabs.any { it.route == current }
    val wide = isWideLayout()
    val rail = onTab && wide
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (onTab && !wide) {
                CatalogueBottomBar(current = current, onTab = nav::openTab)
            }
        },
    ) { padding ->
        Row(modifier = Modifier.padding(padding).consumeWindowInsets(padding)) {
            if (rail) {
                CatalogueRail(current = current, onTab = nav::openTab)
            }
            Box(modifier = Modifier.weight(1f)) {
                // Fills the display cutout gap beside each screen's navy top bar in landscape.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(BrandNavy)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(64.dp),
                )
                CatalogueNavHost(
                    nav = nav,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (rail) Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start)) else Modifier)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
                )
            }
        }
    }
}

@Composable
private fun CatalogueNavHost(nav: NavHostController, modifier: Modifier = Modifier) {
    val browse = { nav.openTab(HomeRoute.pattern) }
    NavHost(
        navController = nav,
        startDestination = HomeRoute.pattern,
        modifier = modifier,
    ) {
        composable(HomeRoute.pattern) {
            HomeScreen(
                onProduct = { nav.navigate(ProductRoute.of(it)) },
                onCategory = { nav.navigate(CatalogRoute.category(it)) },
                onSearch = { nav.openTab(CatalogRoute.search) },
            )
        }
        composable(
            route = CatalogRoute.categoryPattern,
            arguments = listOf(navArgument("category") { type = NavType.StringType }),
        ) {
            CategoryScreen(
                onProduct = { id -> nav.navigate(ProductRoute.of(id)) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(CatalogRoute.search) {
            SearchScreen(onProduct = { id -> nav.navigate(ProductRoute.of(id)) })
        }
        composable(WishlistRoute.pattern) {
            WishlistScreen(onProduct = { id -> nav.navigate(ProductRoute.of(id)) }, onBrowse = browse)
        }
        composable(StoresRoute) {
            PlaceholderScreen(R.string.stores_title, R.string.stores_body, Icons.Outlined.Place, onBrowse = browse)
        }
        composable(AccountRoute) {
            PlaceholderScreen(R.string.account_title, R.string.account_body, Icons.Outlined.Person, onBrowse = browse)
        }
        composable(
            route = ProductRoute.pattern,
            arguments = listOf(navArgument("productId") { type = NavType.IntType }),
        ) {
            ProductScreen(
                onEnquire = { product -> nav.navigate(EnquiryRoute.of(product.id, product.title)) },
                onCategory = { nav.navigate(CatalogRoute.category(it)) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(
            route = EnquiryRoute.pattern,
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) {
            EnquiryScreen(
                onBack = { nav.popBackStack() },
                onContinueShopping = { nav.popBackStack(HomeRoute.pattern, inclusive = false) },
            )
        }
    }
}

private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun CatalogueBottomBar(current: String?, onTab: (String) -> Unit) {
    Column {
        HorizontalDivider(color = Mist)
        NavigationBar(containerColor = CardWhite, tonalElevation = 0.dp) {
            Tabs.forEach { tab ->
                NavigationBarItem(
                    selected = current == tab.route,
                    onClick = { onTab(tab.route) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                    modifier = Modifier.testTag("tab_${tab.route}"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandNavy,
                        selectedTextColor = BrandNavy,
                        indicatorColor = NavyTint,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CatalogueRail(current: String?, onTab: (String) -> Unit) {
    NavigationRail(
        containerColor = BrandNavy,
        contentColor = CardWhite,
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Spacer(Modifier.height(8.dp))
        Tabs.forEach { tab ->
            NavigationRailItem(
                selected = current == tab.route,
                onClick = { onTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                modifier = Modifier.testTag("tab_${tab.route}"),
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = BrandNavy,
                    selectedTextColor = CardWhite,
                    indicatorColor = CardWhite,
                    unselectedIconColor = NavyTint,
                    unselectedTextColor = NavyTint,
                ),
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    @StringRes title: Int,
    @StringRes body: Int,
    icon: ImageVector,
    onBrowse: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = stringResource(title))
        CenteredMessage(
            icon = icon,
            title = stringResource(R.string.placeholder_heading),
            body = stringResource(body),
            actionLabel = stringResource(R.string.placeholder_action),
            onAction = onBrowse,
        )
    }
}

@Preview(showBackground = true, name = "Bottom bar")
@Composable
private fun BottomBarPreview() {
    CatalogueTheme { CatalogueBottomBar(current = HomeRoute.pattern, onTab = {}) }
}

@Preview(showBackground = true, name = "Navigation rail", heightDp = 600)
@Composable
private fun RailPreview() {
    CatalogueTheme { CatalogueRail(current = HomeRoute.pattern, onTab = {}) }
}

@Preview(showBackground = true, name = "Placeholder tab")
@Composable
private fun PlaceholderPreview() {
    CatalogueTheme { PlaceholderScreen(R.string.stores_title, R.string.stores_body, Icons.Outlined.Place, onBrowse = {}) }
}
