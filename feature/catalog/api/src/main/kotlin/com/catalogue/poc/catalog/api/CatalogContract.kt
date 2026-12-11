package com.catalogue.poc.catalog.api

import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow

object CatalogRoute {
    const val categoryPattern = "category/{category}"
    const val search = "search"

    fun category(name: String): String {
        val encoded = java.net.URLEncoder.encode(name, Charsets.UTF_8.name()).replace("+", "%20")
        return "category/$encoded"
    }
}

data class ProductSection(
    val title: String,
    val products: List<Product>,
)

sealed interface ListContent {
    data object Loading : ListContent

    data class Ready(val sections: List<ProductSection>) : ListContent

    data class Failed(val message: String) : ListContent
}

interface CatalogRepository {
    fun category(name: String): Flow<ListContent>

    fun search(query: String): Flow<ListContent>
}
