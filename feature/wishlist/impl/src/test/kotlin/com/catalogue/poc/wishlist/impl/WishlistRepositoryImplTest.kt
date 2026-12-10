package com.catalogue.poc.wishlist.impl

import com.catalogue.poc.database.WishlistStore
import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WishlistRepositoryImplTest {
    @Test
    fun toggleSavesThenRemovesAProduct() = runTest {
        val repository = WishlistRepositoryImpl(MemoryWishlistStore())
        val jacket = sample(3)

        repository.toggle(jacket)
        assertTrue(repository.isSaved(3).first())
        assertEquals(listOf(jacket), repository.items.first())

        repository.toggle(jacket)
        assertFalse(repository.isSaved(3).first())
        assertTrue(repository.items.first().isEmpty())
    }

    @Test
    fun removeOnlyDropsThatProduct() = runTest {
        val repository = WishlistRepositoryImpl(MemoryWishlistStore())
        repository.toggle(sample(3))
        repository.toggle(sample(11))
        repository.remove(3)
        assertEquals(listOf(11), repository.items.first().map { it.id })
    }
}

private class MemoryWishlistStore : WishlistStore {
    private val rows = MutableStateFlow<List<Product>>(emptyList())

    override fun observe(): Flow<List<Product>> = rows

    override fun observeIds(): Flow<Set<Int>> = rows.map { list -> list.map { it.id }.toSet() }

    override suspend fun save(product: Product) {
        rows.value = listOf(product) + rows.value.filterNot { it.id == product.id }
    }

    override suspend fun remove(productId: Int) {
        rows.value = rows.value.filterNot { it.id == productId }
    }
}

private fun sample(id: Int) = Product(id, "Item $id", 10.0, "Desc", "electronics", "", 4.0, 1)
