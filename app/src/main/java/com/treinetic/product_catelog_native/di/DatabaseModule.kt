package com.treinetic.product_catelog_native.di

import android.content.Context
import com.treinetic.product_catelog_native.data.local.ProductDao
import com.treinetic.product_catelog_native.data.local.ProductDatabase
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
    fun provideProductDatabase(@ApplicationContext context: Context): ProductDatabase =
        ProductDatabase.create(context)

    @Provides
    fun provideProductDao(database: ProductDatabase): ProductDao = database.productDao()
}
