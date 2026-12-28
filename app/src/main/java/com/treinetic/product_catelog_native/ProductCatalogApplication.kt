package com.treinetic.product_catelog_native

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.treinetic.product_catelog_native.data.local.ProductDatabase
import com.treinetic.product_catelog_native.data.remote.RetrofitProvider
import com.treinetic.product_catelog_native.data.repository.DefaultProductRepository
import com.treinetic.product_catelog_native.data.repository.ProductRepository

class ProductCatalogApplication : Application(), ImageLoaderFactory {

    val productRepository: ProductRepository by lazy {
        DefaultProductRepository(
            api = RetrofitProvider.productApi,
            dao = ProductDatabase.create(this).productDao(),
        )
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this).respectCacheHeaders(false).build()
}
