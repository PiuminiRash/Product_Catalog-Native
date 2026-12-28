package com.treinetic.product_catelog_native.data.repository

import com.treinetic.product_catelog_native.data.model.Product

/** Single source of product data. Returns dummy data for now. */
class ProductRepository {

    fun getProducts(): List<Product> = dummyProducts

    fun getProductById(id: Int): Product? = dummyProducts.find { it.id == id }

    private val dummyProducts = listOf(
        Product(1, "Wireless Headphones", "Over-ear Bluetooth headphones with noise cancelling and 30 hours of battery life.", "electronics", 89.99, 4.6),
        Product(2, "Smart Watch", "Fitness tracking watch with heart rate monitor, GPS and water resistance.", "electronics", 129.00, 4.3),
        Product(3, "Cotton T-Shirt", "Soft, breathable 100% cotton T-shirt with a regular fit.", "clothing", 12.50, 4.1),
        Product(4, "Running Shoes", "Lightweight running shoes with cushioned soles and a mesh upper.", "footwear", 64.95, 4.5),
        Product(5, "Ceramic Coffee Mug", "350 ml glazed ceramic mug that is dishwasher and microwave safe.", "kitchen", 8.99, 4.8),
        Product(6, "Stainless Steel Insulated Water Bottle with Leak-Proof Lid and Carry Handle", "Keeps drinks cold for 24 hours or hot for 12 hours.", "kitchen", 21.75, 4.7),
        Product(7, "Backpack", "Water-resistant backpack with a padded laptop compartment up to 15.6 inches.", "accessories", 39.90, 4.4),
        Product(8, "Desk Lamp", "Adjustable LED desk lamp with three color temperatures and a USB charging port.", "home", 27.49, 4.2),
        Product(9, "Yoga Mat", "Non-slip 6 mm exercise mat with a carry strap.", "sports", 18.00, 4.0),
        Product(10, "Mechanical Keyboard", "Compact backlit keyboard with hot-swappable switches.", "electronics", 74.99, 4.9),
    )
}
