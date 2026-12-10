package com.catalogue.poc.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): CatalogueDatabase =
        Room.databaseBuilder(context, CatalogueDatabase::class.java, "catalogue.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    @Singleton
    fun featuredStore(database: CatalogueDatabase): FeaturedStore =
        RoomFeaturedStore(database.featuredDao())

    @Provides
    @Singleton
    fun wishlistStore(database: CatalogueDatabase): WishlistStore =
        RoomWishlistStore(database.wishlistDao())
}
