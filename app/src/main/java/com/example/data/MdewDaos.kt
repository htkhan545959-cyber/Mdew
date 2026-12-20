package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SsProductDao {
    @Query("SELECT * FROM ss_products ORDER BY isCustom DESC, isPopular DESC, id ASC")
    fun observeAllProducts(): Flow<List<SsProductEntity>>

    @Query("SELECT COUNT(*) FROM ss_products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<SsProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: SsProductEntity): Long

    @Update
    suspend fun update(product: SsProductEntity)

    @Query("UPDATE ss_products SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE ss_products SET priceBdt = :priceBdt, stockStatus = :stockStatus WHERE id = :id")
    suspend fun updateProductRate(id: Int, priceBdt: Int, stockStatus: String)

    @Query("UPDATE ss_products SET priceBdt = :priceBdt WHERE id = :id")
    suspend fun updatePriceById(id: Int, priceBdt: Int)

    @Query("SELECT * FROM ss_products")
    suspend fun getAllProductsOnce(): List<SsProductEntity>

    @Query("SELECT * FROM ss_products WHERE categoryId = :categoryId")
    suspend fun getProductsByCategoryOnce(categoryId: String): List<SsProductEntity>

    @Query("DELETE FROM ss_products WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomProduct(id: Int)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun findByProductId(productId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}
