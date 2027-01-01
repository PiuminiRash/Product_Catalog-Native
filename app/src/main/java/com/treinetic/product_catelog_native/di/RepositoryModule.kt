package com.treinetic.product_catelog_native.di

import com.treinetic.product_catelog_native.data.repository.DefaultProductRepository
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(repository: DefaultProductRepository): ProductRepository
}
