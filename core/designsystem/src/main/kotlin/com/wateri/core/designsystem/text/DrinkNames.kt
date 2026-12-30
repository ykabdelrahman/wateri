package com.wateri.core.designsystem.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.text.DrinkNames

/** [name] in the app language when it is a built-in drink name. */
@Composable
@ReadOnlyComposable
fun drinkName(name: String): String = DrinkNames.resOf(name)?.let { stringResource(it) } ?: name
