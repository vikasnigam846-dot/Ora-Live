package com.oralive.ora_live.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.CpCelebrationEvent
import com.oralive.ora_live.data.appStr
import kotlinx.coroutines.delay

/**
 * Global CP celebration shown in the centre of the screen for every signed-in user
 * when a CP/Couple relationship is confirmed. Renders the supplied cp_ring.svga.
 */
@Composable
fun CpCelebrationOverlay(
    event: CpCelebrationEvent,
    onFinished: (String) -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Long = 6500L
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(event.id) {
        delay(durationMillis)
        latestOnFinished(event.id)
    }
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = interaction,
                indication = null
            ) { latestOnFinished(event.id) },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                SvgaFrameView(
                    svgaSource = "cp_ring.svga",
                    modifier = Modifier.fillMaxSize(),
                    loops = 0,
                    onError = { latestOnFinished(event.id) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xE6EC4899)
            ) {
                Text(
                    text = appStr("CP SET", "CP लग गया"),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC1E1B2E)
            ) {
                Text(
                    text = "${event.fromName} 💖 ${event.toName}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = appStr(
                    "Tap anywhere to continue",
                    "जारी रखने के लिए कहीं भी टैप करें"
                ),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
