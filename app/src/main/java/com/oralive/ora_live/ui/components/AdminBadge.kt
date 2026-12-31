package com.oralive.ora_live.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Modern custom UI "ADMIN" pill badge (replaces legacy drawable image).
 * Shows a compact shield icon at small sizes, and shield + crisp "ADMIN" label when larger.
 */
@Composable
fun AdminBadge(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    showLabel: Boolean = size >= 24.dp
) {
    val bgBrush = Brush.horizontalGradient(
        listOf(
            Color(0xFF4F46E5),
            Color(0xFF7C3AED),
            Color(0xFFC026D3)
        )
    )
    val borderColor = Color(0xFFF6E27A)
    val shape = RoundedCornerShape(50)

    if (showLabel) {
        val hPad = (size.value * 0.24f).dp.coerceAtLeast(5.dp)
        val vPad = (size.value * 0.08f).dp.coerceAtLeast(2.dp)
        val iconSz = (size.value * 0.48f).dp.coerceIn(10.dp, 16.dp)
        val textSz = (size.value * 0.34f).sp
        Row(
            modifier = modifier
                .clip(shape)
                .background(bgBrush, shape)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = hPad, vertical = vPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Admin",
                tint = Color(0xFFFDE047),
                modifier = Modifier.size(iconSz)
            )
            Text(
                text = "ADMIN",
                color = Color.White,
                fontSize = textSz,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(bgBrush, shape)
                .border(1.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Admin",
                tint = Color(0xFFFDE047),
                modifier = Modifier.size(size * 0.62f)
            )
        }
    }
}
