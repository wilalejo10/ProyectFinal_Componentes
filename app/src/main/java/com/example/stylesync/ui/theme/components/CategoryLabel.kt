package com.example.stylesync.ui.theme.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.stylesync.R

@Composable
fun categoryDisplayName(category: String): String = when (category) {
    "Top" -> stringResource(R.string.category_top)
    "Bottom" -> stringResource(R.string.category_bottom)
    "Calzado" -> stringResource(R.string.category_shoes)
    "Accesorio" -> stringResource(R.string.category_accessory)
    else -> category
}
