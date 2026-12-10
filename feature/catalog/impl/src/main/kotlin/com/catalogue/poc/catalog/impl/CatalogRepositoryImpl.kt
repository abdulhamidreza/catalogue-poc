package com.catalogue.poc.catalog.impl

import com.catalogue.poc.catalog.api.CatalogRepository
import com.catalogue.poc.catalog.api.ListContent
import com.catalogue.poc.catalog.api.ProductSection
import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.toProduct
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CatalogRepositoryImpl @Inject constructor(
    private val api: CatalogueApi,
) : CatalogRepository {
    override fun category(name: String): Flow<ListContent> = flow {
        emit(ListContent.Loading)
        try {
            val page = api.category(name)
            emit(
                ListContent.Ready(
                    listOf(
                        ProductSection("Top rated", page.topRated.map { it.toProduct() }),
                        ProductSection("Also in this category", page.additional.map { it.toProduct() }),
                    ),
                ),
            )
        } catch (_: Exception) {
            emit(ListContent.Failed("We couldn't load this category."))
        }
    }

    override fun search(query: String): Flow<ListContent> = flow {
        emit(ListContent.Loading)
        try {
            val products = api.search(query).products.map { it.toProduct() }
            emit(ListContent.Ready(listOf(ProductSection("Results", products))))
        } catch (_: Exception) {
            emit(ListContent.Failed("We couldn't search the catalogue."))
        }
    }
}
