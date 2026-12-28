package com.treinetic.product_catelog_native

import com.treinetic.product_catelog_native.data.model.Product
import com.treinetic.product_catelog_native.data.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

fun product(id: Int, title: String = "Product $id") =
    Product(id, title, "Description", "category", 10.0, 4.0, "https://example.com/$id.png")

class FakeProductRepository : ProductRepository {
    var remote: List<Product> = emptyList()
    var failure: Throwable? = null

    val saved = MutableStateFlow<List<Product>>(emptyList())

    override val products: Flow<List<Product>> = saved

    override fun observeProduct(id: Int): Flow<Product?> =
        saved.map { list -> list.find { it.id == id } }

    override suspend fun refreshProducts() {
        failure?.let { throw it }
        saved.value = remote
    }

    override suspend fun refreshProduct(id: Int) {
        failure?.let { throw it }
        val product = remote.find { it.id == id } ?: return
        saved.value = saved.value.filterNot { it.id == id } + product
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
