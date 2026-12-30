package com.wateri.core.designsystem.visual

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.wateri.core.common.R

/** The app icon as a disc, the same one the splash shows. Always paired with the app name in the surrounding text. */
@Composable
fun WateriMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.wateri_badge),
        contentDescription = null,
        modifier = modifier.aspectRatio(1f),
    )
}
