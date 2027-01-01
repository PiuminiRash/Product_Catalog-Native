package com.treinetic.product_catelog_native.ui.common

import androidx.annotation.StringRes
import com.treinetic.product_catelog_native.R
import java.io.IOException

enum class DataError(@param:StringRes val messageRes: Int) {
    NO_INTERNET(R.string.error_no_internet),
    UNKNOWN(R.string.error_unknown),
}

fun Throwable.toDataError(): DataError =
    if (this is IOException) DataError.NO_INTERNET else DataError.UNKNOWN
