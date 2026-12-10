package com.catalogue.poc.home.api

import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow

object HomeRoute {
    const val pattern = "home"
}

data class HomeSnapshot(
    val products: List<Product>,
    val categories: List<String>,
    val offline: Boolean,
    val refreshing: Boolean = false,
)

sealed interface HomeContent {
    data object Loading : HomeContent

    data class Ready(val snapshot: HomeSnapshot) : HomeContent

    data class Failed(val message: String) : HomeContent
}

interface HomeRepository {
    fun featured(): Flow<HomeContent>
}
