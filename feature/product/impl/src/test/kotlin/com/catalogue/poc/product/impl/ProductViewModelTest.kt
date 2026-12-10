package com.catalogue.poc.product.impl

import androidx.lifecycle.SavedStateHandle
import com.catalogue.poc.model.Product
import com.catalogue.poc.product.api.ProductContent
import com.catalogue.poc.product.api.ProductRepository
import com.catalogue.poc.wishlist.api.WishlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductViewModelTest {
    @Before fun setUp() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun retryLoadsTheProductAfterAnError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeProductRepository()
        val viewModel = ProductViewModel(repository, MemoryWishlist(), SavedStateHandle(mapOf("productId" to 3)))
        val values = mutableListOf<ProductContent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { values.add(it) }
        }
        advanceUntilIdle()
        assertTrue(values.last() is ProductContent.Failed)
        repository.fail = false
        viewModel.retry()
        advanceUntilIdle()
        assertTrue(values.last() is ProductContent.Ready)
    }

    @Test
    fun saveTogglesTheWishlistState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val wishlist = MemoryWishlist()
        val viewModel = ProductViewModel(FakeProductRepository(), wishlist, SavedStateHandle(mapOf("productId" to 3)))
        val saved = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.saved.collect { saved.add(it) } }
        val jacket = Product(3, "Jacket", 1.0, "Warm", "men's clothing", "", 4.0, 1)
        viewModel.toggleSaved(jacket)
        advanceUntilIdle()
        assertTrue(saved.last())
        viewModel.toggleSaved(jacket)
        advanceUntilIdle()
        assertFalse(saved.last())
    }
}

private class MemoryWishlist : WishlistRepository {
    private val rows = MutableStateFlow<List<Product>>(emptyList())
    override val items: Flow<List<Product>> = rows

    override fun isSaved(productId: Int): Flow<Boolean> = rows.map { list -> list.any { it.id == productId } }

    override suspend fun toggle(product: Product) {
        rows.value = if (rows.value.any { it.id == product.id }) rows.value.filterNot { it.id == product.id } else rows.value + product
    }

    override suspend fun remove(productId: Int) {
        rows.value = rows.value.filterNot { it.id == productId }
    }
}

private class FakeProductRepository : ProductRepository {
    var fail = true

    override fun product(id: Int): Flow<ProductContent> = flow {
        emit(ProductContent.Loading)
        if (fail) {
            emit(ProductContent.Failed("We couldn't load this product."))
        } else {
            emit(ProductContent.Ready(Product(id, "Jacket", 1.0, "Warm", "men's clothing", "", 4.0, 1)))
        }
    }
}
