package com.oralive.ora_live.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.R

/**
 * Winged blue/gold shield "Admin" tag shown before the name of room admins.
 * The Admin ribbon text is overlaid in Compose so it stays crisp at every size.
 */
@Composable
fun AdminBadge(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    showLabel: Boolean = size >= 28.dp
) {
    Box(
        modifier = modifier.size(width = size * 1.09f, height = size),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.admin_badge),
            contentDescription = "Admin",
            modifier = Modifier.fillMaxSize()
        )
        if (showLabel) {
            Text(
                text = "Admin",
                color = Color.White,
                fontSize = (size.value * 0.155f).sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = size * 0.185f)
            )
        }
    }
}
