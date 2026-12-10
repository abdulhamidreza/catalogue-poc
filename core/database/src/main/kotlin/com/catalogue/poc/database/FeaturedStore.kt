package com.catalogue.poc.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.catalogue.poc.model.Product

@Entity(tableName = "featured")
data class FeaturedEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val ratingCount: Int,
    val position: Int,
)

fun Product.toFeaturedEntity(position: Int) = FeaturedEntity(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount,
    position = position,
)

fun FeaturedEntity.toProduct() = Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount,
)

interface FeaturedStore {
    suspend fun read(): List<Product>

    suspend fun replace(products: List<Product>)
}

@Dao
abstract class FeaturedDao {
    @Query("SELECT * FROM featured ORDER BY position ASC")
    abstract suspend fun all(): List<FeaturedEntity>

    @Query("DELETE FROM featured")
    abstract suspend fun clear()

    @Insert
    abstract suspend fun insertAll(items: List<FeaturedEntity>)

    @Transaction
    open suspend fun replaceAll(items: List<FeaturedEntity>) {
        clear()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}

@Database(entities = [FeaturedEntity::class, WishlistEntity::class], version = 2, exportSchema = false)
abstract class CatalogueDatabase : RoomDatabase() {
    abstract fun featuredDao(): FeaturedDao

    abstract fun wishlistDao(): WishlistDao
}

class RoomFeaturedStore(private val dao: FeaturedDao) : FeaturedStore {
    override suspend fun read(): List<Product> = dao.all().map { it.toProduct() }

    override suspend fun replace(products: List<Product>) {
        dao.replaceAll(products.mapIndexed { index, product -> product.toFeaturedEntity(index) })
    }
}
