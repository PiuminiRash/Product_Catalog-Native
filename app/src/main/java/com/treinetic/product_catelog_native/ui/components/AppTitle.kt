package com.treinetic.product_catelog_native.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.treinetic.product_catelog_native.R

@Composable
fun AppTitle(style: TextStyle, modifier: Modifier = Modifier) {
    val name = stringResource(R.string.app_name)
    val firstWord = name.substringBefore(' ')

    Text(
        text = buildAnnotatedString {
            append(firstWord)
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary)) {
                append(name.removePrefix(firstWord))
            }
        },
        modifier = modifier,
        style = style,
    )
}
