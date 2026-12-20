package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [SsProductEntity::class, CartItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class MdewDatabase : RoomDatabase() {
    abstract fun productDao(): SsProductDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: MdewDatabase? = null

        fun getInstance(context: Context): MdewDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MdewDatabase::class.java,
                    "mdew_ss_catalog.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class MdewRepository(private val database: MdewDatabase) {
    private val productDao = database.productDao()
    private val cartDao = database.cartDao()

    val products: Flow<List<SsProductEntity>> = productDao.observeAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCartItems()

    suspend fun ensureSeeded() {
        if (productDao.getProductCount() == 0) {
            productDao.insertAll(SsCatalogSeed.initialProducts())
        }
    }

    suspend fun toggleFavorite(product: SsProductEntity) {
        productDao.setFavorite(product.id, !product.isFavorite)
    }

    suspend fun updateProductRate(id: Int, priceBdt: Int, stockStatus: String) {
        productDao.updateProductRate(id, priceBdt.coerceAtLeast(0), stockStatus)
    }

    suspend fun updatePriceOnly(id: Int, priceBdt: Int) {
        productDao.updatePriceById(id, priceBdt.coerceAtLeast(0))
    }

    suspend fun bulkAdjustPrices(
        categoryId: String?,
        isPercent: Boolean,
        delta: Double
    ): Int {
        val targets = if (categoryId == null) {
            productDao.getAllProductsOnce()
        } else {
            productDao.getProductsByCategoryOnce(categoryId)
        }
        targets.forEach { product ->
            val newPrice = if (isPercent) {
                (product.priceBdt * (1.0 + delta / 100.0)).toInt()
            } else {
                (product.priceBdt + delta).toInt()
            }.coerceAtLeast(1)
            productDao.updatePriceById(product.id, newPrice)
        }
        return targets.size
    }

    suspend fun addCustomProduct(product: SsProductEntity) {
        productDao.insert(product)
    }

    suspend fun deleteCustomProduct(id: Int) {
        productDao.deleteCustomProduct(id)
    }

    suspend fun addProductToQuote(product: SsProductEntity, qtyToAdd: Int = 1) {
        val existing = cartDao.findByProductId(product.id)
        if (existing != null) {
            cartDao.updateQuantity(existing.id, existing.quantity + qtyToAdd)
        } else {
            cartDao.insert(
                CartItemEntity(
                    productId = product.id,
                    nameBn = product.nameBn,
                    grade = product.grade,
                    specLine = "${product.sizeSpec} • ${product.finish}",
                    unit = product.unit,
                    unitWeightKg = product.weightKg,
                    unitPriceBdt = product.priceBdt,
                    quantity = qtyToAdd,
                    imageKey = product.imageKey
                )
            )
        }
    }

    suspend fun addCalculatedItemToQuote(
        nameBn: String,
        grade: String,
        specLine: String,
        unitWeightKg: Double,
        unitPriceBdt: Int,
        quantity: Int,
        imageKey: String
    ) {
        cartDao.insert(
            CartItemEntity(
                productId = null,
                nameBn = nameBn,
                grade = grade,
                specLine = specLine,
                unit = "পিস",
                unitWeightKg = unitWeightKg,
                unitPriceBdt = unitPriceBdt,
                quantity = quantity,
                imageKey = imageKey
            )
        )
    }

    suspend fun updateCartQuantity(item: CartItemEntity, newQty: Int) {
        if (newQty <= 0) {
            cartDao.deleteById(item.id)
        } else {
            cartDao.updateQuantity(item.id, newQty)
        }
    }

    suspend fun removeCartItem(itemId: Int) {
        cartDao.deleteById(itemId)
    }

    suspend fun clearCart() {
        cartDao.clearAll()
    }
}
