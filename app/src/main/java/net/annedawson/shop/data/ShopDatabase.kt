package net.annedawson.shop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ShoppingItem::class, Store::class], version = 1, exportSchema = false)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao

    companion object {
        @Volatile
        private var Instance: ShopDatabase? = null

        fun getDatabase(context: Context): ShopDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, ShopDatabase::class.java, "shop_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
