package com.treinetic.product_catelog_native

import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

fun product(id: Int, title: String = "Product $id") =
    Product(id, title, "Description", "category", 10.0, 4.0, "https://example.com/$id.png")

class FakeProductRepository : ProductRepository {
    var products: List<Product> = emptyList()
    var failure: Throwable? = null

    override suspend fun getProducts(): List<Product> {
        failure?.let { throw it }
        return products
    }

    override suspend fun getProductById(id: Int): Product? {
        failure?.let { throw it }
        return products.find { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
