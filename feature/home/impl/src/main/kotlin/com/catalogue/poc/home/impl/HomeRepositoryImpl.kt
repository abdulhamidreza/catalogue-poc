package com.catalogue.poc.home.impl

import com.catalogue.poc.database.FeaturedStore
import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.home.api.HomeRepository
import com.catalogue.poc.home.api.HomeSnapshot
import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.CatalogueBaseUrl
import com.catalogue.poc.network.toProduct
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

open class HomeRepositoryImpl @Inject constructor(
    private val api: CatalogueApi,
    private val store: FeaturedStore,
    @CatalogueBaseUrl private val baseUrl: String,
) : HomeRepository {
    override fun featured(): Flow<HomeContent> = flow {
        val cached = runCatching { store.read() }.getOrDefault(emptyList())
        if (cached.isNotEmpty()) {
            emit(
                HomeContent.Ready(
                    HomeSnapshot(products = cached, categories = emptyList(), offline = false, refreshing = true),
                ),
            )
        } else {
            emit(HomeContent.Loading)
        }
        try {
            val products = api.featured().products.map { it.toProduct(baseUrl) }
            store.replace(products)
            val categories = runCatching { api.categories().categories }.getOrDefault(emptyList())
            emit(
                HomeContent.Ready(
                    HomeSnapshot(products = products, categories = categories, offline = false),
                ),
            )
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            val saved = runCatching { store.read() }.getOrDefault(emptyList())
            if (saved.isNotEmpty()) {
                emit(
                    HomeContent.Ready(
                        HomeSnapshot(products = saved, categories = emptyList(), offline = true),
                    ),
                )
            } else {
                emit(HomeContent.Failed("We couldn't load featured products."))
            }
        }
    }
}
