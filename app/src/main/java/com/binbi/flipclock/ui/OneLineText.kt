package com.binbi.flipclock.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer

/** Text that gets smaller rather than wrapping when there is no room for it. */
@Composable
fun OneLineText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val measurer = rememberTextMeasurer()
        val width = remember(text, style) { measurer.measure(text, style, maxLines = 1, softWrap = false).size.width }
        val scale = minOf(1f, constraints.maxWidth * 0.99f / width.coerceAtLeast(1))
        Text(text, style = style.copy(fontSize = style.fontSize * scale), maxLines = 1, softWrap = false)
    }
}
