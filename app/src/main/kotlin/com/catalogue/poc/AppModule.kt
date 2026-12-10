package com.catalogue.poc

import com.catalogue.poc.network.CatalogueBaseUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    @CatalogueBaseUrl
    fun baseUrl(): String = BuildConfig.BASE_URL
}
