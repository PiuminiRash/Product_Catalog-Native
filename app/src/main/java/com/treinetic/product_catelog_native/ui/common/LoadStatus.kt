package com.treinetic.product_catelog_native.ui.common

data class LoadStatus(
    val isLoading: Boolean = true,
    val error: DataError? = null,
)
