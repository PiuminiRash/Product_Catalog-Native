package com.treinetic.product_catelog_native.ui.components

fun String.toCategoryLabel(): String = replace('-', ' ').replaceFirstChar { it.uppercase() }
