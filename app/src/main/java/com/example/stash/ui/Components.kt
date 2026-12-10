package com.example.stash.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.stash.ui.theme.Ink
import com.example.stash.ui.theme.Line
import com.example.stash.ui.theme.Muted
import com.example.stash.ui.theme.Paper

/** Plain pill. Active is paper with dark text, inactive is just an outline. */
@Composable
fun LabelChip(label: String, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val background = if (active) Paper else Color.Transparent
    val textColor = if (active) Ink else Muted

    Box(
        Modifier
            .clip(shape)
            .background(background)
            .border(1.dp, if (active) Color.Transparent else Line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}
