package com.catalogue.poc.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.catalogue.poc.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val ratingCount: Int,
    val savedAt: Long,
)

fun Product.toWishlistEntity(savedAt: Long) = WishlistEntity(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount,
    savedAt = savedAt,
)

fun WishlistEntity.toProduct() = Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = imageUrl,
    rating = rating,
    ratingCount = ratingCount,
)

interface WishlistStore {
    fun observe(): Flow<List<Product>>

    fun observeIds(): Flow<Set<Int>>

    suspend fun save(product: Product)

    suspend fun remove(productId: Int)
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<WishlistEntity>>

    @Query("SELECT id FROM wishlist")
    fun observeIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE id = :productId")
    suspend fun delete(productId: Int)
}

class RoomWishlistStore(
    private val dao: WishlistDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : WishlistStore {
    override fun observe(): Flow<List<Product>> = dao.observeAll().map { rows -> rows.map { it.toProduct() } }

    override fun observeIds(): Flow<Set<Int>> = dao.observeIds().map { it.toSet() }

    override suspend fun save(product: Product) = dao.upsert(product.toWishlistEntity(clock()))

    override suspend fun remove(productId: Int) = dao.delete(productId)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `wishlist` (
                `id` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `price` REAL NOT NULL,
                `description` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `imageUrl` TEXT NOT NULL,
                `rating` REAL NOT NULL,
                `ratingCount` INTEGER NOT NULL,
                `savedAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
    }
}
