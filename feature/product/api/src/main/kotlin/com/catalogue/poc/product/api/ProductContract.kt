package com.catalogue.poc.product.api

import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow

object ProductRoute {
    const val pattern = "product/{productId}"

    fun of(id: Int): String = "product/$id"
}

sealed interface ProductContent {
    data object Loading : ProductContent

    data class Ready(val product: Product) : ProductContent

    data class Failed(val message: String) : ProductContent
}

interface ProductRepository {
    fun product(id: Int): Flow<ProductContent>
}
