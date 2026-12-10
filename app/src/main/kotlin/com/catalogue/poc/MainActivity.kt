package com.catalogue.poc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.catalogue.poc.catalog.api.CatalogRoute
import com.catalogue.poc.catalog.impl.CategoryScreen
import com.catalogue.poc.catalog.impl.SearchScreen
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.ScreenTitle
import com.catalogue.poc.enquiry.api.EnquiryRoute
import com.catalogue.poc.enquiry.impl.EnquiryScreen
import com.catalogue.poc.home.api.HomeRoute
import com.catalogue.poc.home.impl.HomeScreen
import com.catalogue.poc.product.api.ProductRoute
import com.catalogue.poc.product.impl.ProductScreen
import dagger.hilt.android.AndroidEntryPoint

private const val StoresRoute = "stores"
private const val AccountRoute = "account"

private data class Tab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val Tabs = listOf(
    Tab(HomeRoute.pattern, "Home", Icons.Filled.Home),
    Tab(CatalogRoute.search, "Search", Icons.Filled.Search),
    Tab(StoresRoute, "Stores", Icons.Filled.Place),
    Tab(AccountRoute, "Account", Icons.Filled.Person),
)

@OptIn(ExperimentalComposeUiApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CatalogueTheme {
                Surface(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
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
    val showBar = Tabs.any { it.route == current }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    Tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = HomeRoute.pattern,
            modifier = Modifier.padding(padding),
        ) {
            composable(HomeRoute.pattern) {
                HomeScreen(
                    onProduct = { nav.navigate(ProductRoute.of(it)) },
                    onCategory = { nav.navigate(CatalogRoute.category(it)) },
                    onSearch = { nav.navigate(CatalogRoute.search) },
                )
            }
            composable(
                route = CatalogRoute.categoryPattern,
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) {
                CategoryScreen(onProduct = { id -> nav.navigate(ProductRoute.of(id)) })
            }
            composable(CatalogRoute.search) {
                SearchScreen(onProduct = { id -> nav.navigate(ProductRoute.of(id)) })
            }
            composable(StoresRoute) { PlaceholderScreen("Stores", "Store finder is not part of this proof of concept.") }
            composable(AccountRoute) { PlaceholderScreen("Account", "Sign-in is not part of this proof of concept.") }
            composable(
                route = ProductRoute.pattern,
                arguments = listOf(navArgument("productId") { type = NavType.IntType }),
            ) {
                ProductScreen(onEnquire = { id -> nav.navigate(EnquiryRoute.of(id)) })
            }
            composable(
                route = EnquiryRoute.pattern,
                arguments = listOf(navArgument("productId") { type = NavType.IntType }),
            ) {
                EnquiryScreen()
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, body: String) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
        ScreenTitle(title)
        Text(text = body, modifier = Modifier.padding(horizontal = 16.dp))
    }
}
