package com.treinetic.product_catelog_native.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ProductEntity::class, FavoriteEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class ProductDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao

    companion object {
        private val AddFavoritesTable = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorites` " +
                        "(`productId` INTEGER NOT NULL, PRIMARY KEY(`productId`))",
                )
            }
        }

        fun create(context: Context): ProductDatabase =
            Room.databaseBuilder(context, ProductDatabase::class.java, "products.db")
                .addMigrations(AddFavoritesTable)
                .build()
    }
}
