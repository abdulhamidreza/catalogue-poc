package com.catalogue.poc.product.impl

import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.toProduct
import com.catalogue.poc.product.api.ProductContent
import com.catalogue.poc.product.api.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProductRepositoryImpl @Inject constructor(
    private val api: CatalogueApi,
) : ProductRepository {
    override fun product(id: Int): Flow<ProductContent> = flow {
        emit(ProductContent.Loading)
        try {
            emit(ProductContent.Ready(api.product(id).product.toProduct()))
        } catch (_: Exception) {
            emit(ProductContent.Failed("We couldn't load this product."))
        }
    }
}
