package net.annedawson.shop

import android.app.Application
import net.annedawson.shop.data.ShopDatabase
import net.annedawson.shop.data.ShopRepository

class ShopApplication : Application() {
    val database by lazy { ShopDatabase.getDatabase(this) }
    val repository by lazy { ShopRepository(database.shopDao()) }
}
