package com.catalogue.poc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.catalogue.poc.catalog.api.CatalogRoute
import com.catalogue.poc.catalog.impl.CategoryScreen
import com.catalogue.poc.catalog.impl.SearchScreen
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.enquiry.api.EnquiryRoute
import com.catalogue.poc.enquiry.impl.EnquiryScreen
import com.catalogue.poc.home.api.HomeRoute
import com.catalogue.poc.home.impl.HomeScreen
import com.catalogue.poc.product.api.ProductRoute
import com.catalogue.poc.product.impl.ProductScreen
import dagger.hilt.android.AndroidEntryPoint

@OptIn(ExperimentalComposeUiApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CatalogueTheme {
                Surface(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                    val nav = rememberNavController()
                    NavHost(navController = nav, startDestination = HomeRoute.pattern) {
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
        }
    }
}
