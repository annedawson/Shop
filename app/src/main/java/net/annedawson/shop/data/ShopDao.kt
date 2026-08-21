package net.annedawson.shop.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    @Query("SELECT * FROM shopping_items ORDER BY position ASC")
    fun getAllItems(): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM stores")
    fun getAllStores(): Flow<List<Store>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: Store)

    @Update
    suspend fun updateItem(item: ShoppingItem)

    @Update
    suspend fun updateItems(items: List<ShoppingItem>)

    @Delete
    suspend fun deleteItem(item: ShoppingItem)

    @Delete
    suspend fun deleteStore(store: Store)
}
