package com.catalogue.poc.home.impl

import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.home.api.HomeRepository
import com.catalogue.poc.home.api.HomeSnapshot
import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.toProduct
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

open class HomeRepositoryImpl @Inject constructor(
    private val api: CatalogueApi,
) : HomeRepository {
    override fun featured(): Flow<HomeContent> = flow {
        emit(HomeContent.Loading)
        try {
            val featured = api.featured().products.map { it.toProduct() }
            val categories = runCatching { api.categories().categories }.getOrDefault(emptyList())
            emit(
                HomeContent.Ready(
                    HomeSnapshot(products = featured, categories = categories, offline = false),
                ),
            )
        } catch (_: Exception) {
            emit(loadFailure())
        }
    }

    protected open fun loadFailure(): HomeContent =
        HomeContent.Failed("We couldn't load featured products.")
}
