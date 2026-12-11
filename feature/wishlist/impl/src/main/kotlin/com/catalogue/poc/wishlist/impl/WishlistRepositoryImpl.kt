package com.catalogue.poc.wishlist.impl

import com.catalogue.poc.database.WishlistStore
import com.catalogue.poc.model.Product
import com.catalogue.poc.wishlist.api.WishlistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class WishlistRepositoryImpl @Inject constructor(
    private val store: WishlistStore,
) : WishlistRepository {
    override val items: Flow<List<Product>> = store.observe()

    override fun isSaved(productId: Int): Flow<Boolean> =
        store.observeIds().map { productId in it }.distinctUntilChanged()

    override suspend fun toggle(product: Product) {
        if (product.id in store.observeIds().first()) store.remove(product.id) else store.save(product)
    }

    override suspend fun remove(productId: Int) = store.remove(productId)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WishlistModule {
    @Binds
    @Singleton
    abstract fun bindWishlistRepository(impl: WishlistRepositoryImpl): WishlistRepository
}
