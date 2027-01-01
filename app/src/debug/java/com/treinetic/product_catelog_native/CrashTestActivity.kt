package com.treinetic.product_catelog_native

import android.app.Activity
import android.os.Bundle

class CrashTestActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        throw IllegalStateException("Test crash from Product Catalog")
    }
}
