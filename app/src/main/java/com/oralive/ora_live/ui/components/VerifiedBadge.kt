package com.oralive.ora_live.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oralive.ora_live.R

/** UID(s) that show the verified blue seal next to their name. */
const val VERIFIED_UID = "10000"

fun isVerifiedUid(uid: String?): Boolean {
    val clean = uid?.trim().orEmpty()
    return clean == VERIFIED_UID || clean == "UID:$VERIFIED_UID" || clean == "UID: $VERIFIED_UID"
}

/**
 * Blue verified seal shown after the user's name. [animated] adds a subtle pop/rotation
 * like the reference preview; keep it false inside dense lists for smooth scrolling.
 */
@Composable
fun VerifiedBadge(
    uid: String?,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    animated: Boolean = false
) {
    if (!isVerifiedUid(uid)) return
    val painter = painterResource(id = R.drawable.verify_badge)
    if (animated) {
        val transition = rememberInfiniteTransition(label = "verified_badge_pop")
        val scale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "verified_scale"
        )
        val rotation by transition.animateFloat(
            initialValue = -4f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "verified_rotation"
        )
        Image(
            painter = painter,
            contentDescription = "Verified",
            modifier = modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                }
        )
    } else {
        Image(
            painter = painter,
            contentDescription = "Verified",
            modifier = modifier.size(size)
        )
    }
}
