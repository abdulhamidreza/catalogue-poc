package com.catalogue.poc.wishlist.api

import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow

object WishlistRoute {
    const val pattern = "saved"
}

interface WishlistRepository {
    val items: Flow<List<Product>>

    fun isSaved(productId: Int): Flow<Boolean>

    suspend fun toggle(product: Product)

    suspend fun remove(productId: Int)
}
