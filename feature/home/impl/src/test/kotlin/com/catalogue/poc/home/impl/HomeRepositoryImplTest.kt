package com.catalogue.poc.home.impl

import com.catalogue.poc.database.FeaturedStore
import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.model.Product
import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.CategoryListDto
import com.catalogue.poc.network.CategoryPageDto
import com.catalogue.poc.network.EnquiryAcceptedDto
import com.catalogue.poc.network.EnquiryBodyDto
import com.catalogue.poc.network.ProductDetailDto
import com.catalogue.poc.network.ProductDto
import com.catalogue.poc.network.ProductListDto
import com.catalogue.poc.network.RatingDto
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRepositoryImplTest {
    @Test
    fun networkSuccessWritesTheStoreAndStaysOnline() = runTest {
        val store = MemoryFeaturedStore()
        val repository = HomeRepositoryImpl(FakeCatalogueApi(failFeatured = false), store, BASE)
        val ready = repository.featured().toList().last() as HomeContent.Ready
        assertFalse(ready.snapshot.offline)
        assertEquals(listOf(11), ready.snapshot.products.map { it.id })
        assertEquals(listOf("electronics"), ready.snapshot.categories)
        assertEquals(listOf(11), store.read().map { it.id })
    }

    @Test
    fun cachedHomeShowsBeforeTheNetworkReturns() = runTest {
        val saved = sample(11)
        val store = MemoryFeaturedStore(mutableListOf(saved))
        val repository = HomeRepositoryImpl(FakeCatalogueApi(failFeatured = false), store, BASE)
        val values = repository.featured().toList()
        val first = values.first() as HomeContent.Ready
        assertFalse(first.snapshot.offline)
        assertTrue(first.snapshot.refreshing)
        assertEquals(listOf(saved), first.snapshot.products)
        val last = values.last() as HomeContent.Ready
        assertFalse(last.snapshot.offline)
        assertFalse(last.snapshot.refreshing)
    }

    @Test
    fun theBannerOnlyAppearsAfterTheNetworkFails() = runTest {
        val store = MemoryFeaturedStore(mutableListOf(sample(11)))
        val repository = HomeRepositoryImpl(FakeCatalogueApi(failFeatured = true), store, BASE)
        val offline = repository.featured().toList().map { (it as HomeContent.Ready).snapshot.offline }
        assertEquals(listOf(false, true), offline)
    }

    @Test
    fun networkFailureShowsTheSavedFeaturedProducts() = runTest {
        val saved = sample(11)
        val store = MemoryFeaturedStore(mutableListOf(saved))
        val repository = HomeRepositoryImpl(FakeCatalogueApi(failFeatured = true), store, BASE)
        val ready = repository.featured().toList().last() as HomeContent.Ready
        assertTrue(ready.snapshot.offline)
        assertEquals(listOf(saved), ready.snapshot.products)
        assertTrue(ready.snapshot.categories.isEmpty())
    }

    @Test
    fun networkFailureWithAnEmptyStoreIsAnError() = runTest {
        val repository = HomeRepositoryImpl(FakeCatalogueApi(failFeatured = true), MemoryFeaturedStore(), BASE)
        val last = repository.featured().toList().last()
        assertTrue(last is HomeContent.Failed)
    }
}

private class MemoryFeaturedStore(private val items: MutableList<Product> = mutableListOf()) : FeaturedStore {
    override suspend fun read(): List<Product> = items.toList()

    override suspend fun replace(products: List<Product>) {
        items.clear()
        items.addAll(products)
    }
}

private class FakeCatalogueApi(private val failFeatured: Boolean) : CatalogueApi {
    override suspend fun featured(): ProductListDto {
        if (failFeatured) throw IllegalStateException("offline")
        return ProductListDto(listOf(dto(sample(11))))
    }

    override suspend fun categories() = CategoryListDto(listOf("electronics"))

    override suspend fun category(category: String) = CategoryPageDto(emptyList(), emptyList())

    override suspend fun search(query: String) = ProductListDto(emptyList())

    override suspend fun product(id: Int) = ProductDetailDto(dto(sample(id)))

    override suspend fun enquire(body: EnquiryBodyDto) = EnquiryAcceptedDto("sent")
}

private const val BASE = "http://10.0.2.2:3000"

private fun sample(id: Int) = Product(id, "SSD", 109.0, "Fast", "electronics", "$BASE/api/products/$id/image", 4.8, 3)

private fun dto(product: Product) = ProductDto(
    id = product.id,
    title = product.title,
    price = product.price,
    description = product.description,
    category = product.category,
    image = "/api/products/${product.id}/image",
    rating = RatingDto(product.rating, product.ratingCount),
)
