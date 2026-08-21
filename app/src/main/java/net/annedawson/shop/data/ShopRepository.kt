package net.annedawson.shop.data

import kotlinx.coroutines.flow.Flow

class ShopRepository(private val shopDao: ShopDao) {
    val allItems: Flow<List<ShoppingItem>> = shopDao.getAllItems()
    val allStores: Flow<List<Store>> = shopDao.getAllStores()

    suspend fun insertItem(item: ShoppingItem) = shopDao.insertItem(item)
    suspend fun insertStore(store: Store) = shopDao.insertStore(store)
    suspend fun updateItem(item: ShoppingItem) = shopDao.updateItem(item)
    suspend fun updateItems(items: List<ShoppingItem>) = shopDao.updateItems(items)
    suspend fun deleteItem(item: ShoppingItem) = shopDao.deleteItem(item)
    suspend fun deleteStore(store: Store) = shopDao.deleteStore(store)
}
