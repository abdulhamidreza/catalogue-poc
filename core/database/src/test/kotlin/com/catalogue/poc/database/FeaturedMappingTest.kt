package com.catalogue.poc.database

import com.catalogue.poc.model.Product
import org.junit.Assert.assertEquals
import org.junit.Test

class FeaturedMappingTest {
    @Test
    fun roundTripsAProductAndKeepsPosition() {
        val product = Product(
            id = 11,
            title = "Silicon Power 256GB SSD",
            price = 109.0,
            description = "Fast solid state drive",
            category = "electronics",
            imageUrl = "https://example.test/ssd.jpg",
            rating = 4.8,
            ratingCount = 319,
        )
        val restored = product.toFeaturedEntity(position = 0).toProduct()
        assertEquals(product, restored)
        assertEquals(0, product.toFeaturedEntity(0).position)
    }
}
