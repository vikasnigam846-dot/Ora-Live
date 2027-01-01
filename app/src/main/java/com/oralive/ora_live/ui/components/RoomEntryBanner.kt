package com.oralive.ora_live.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oralive.ora_live.data.ProfileStoreData
import com.oralive.ora_live.data.ShopCategory
import com.oralive.ora_live.data.WealthLevelCatalog
import com.oralive.ora_live.data.appStr
import com.oralive.ora_live.room.RoomEntryBannerEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import androidx.compose.foundation.basicMarquee

/**
 * Sliding room entry banner ("entry show") positioned at the Room Chat entrance.
 * Slides in from right -> left with user's avatar, equipped frame, name, and "enters in this room".
 * When the entering user has equipped an Entry Effect Patti (from Cloudflare R2 Entry Effect/),
 * renders that patti with native .9.png / Auto 9-Slice (.svg/.png/.webp/.jpg) or SVGA as the full
 * sliding background with Avatar + Frame + Name layered cleanly on top;
 * otherwise renders the default Royal Black + Gold gradient pill.
 */
@Composable
fun RoomEntryBanner(
    event: RoomEntryBannerEvent,
    onFinished: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val offsetFraction = remember(event.id) { Animatable(1.05f) }
    var consumed by remember(event.id) { mutableStateOf(false) }

    fun finishBannerOnce() {
        if (!consumed) {
            consumed = true
            onFinished(event.id)
        }
    }

    DisposableEffect(event.id) {
        onDispose { finishBannerOnce() }
    }

    val frameAsset = remember(event.frameId) { ProfileStoreData.frameSvgaForId(event.frameId) }
    val frameColors = remember(event.frameId) {
        ProfileStoreData.frameColorsForId(event.frameId)?.map { Color(it) }
    }
    val entryEffectItem = remember(event.entryEffectId, ProfileStoreData.catalogRevision) {
        event.entryEffectId?.let { id ->
            ProfileStoreData.shopItemById(id)?.takeIf { it.category == ShopCategory.ENTRY_EFFECT }
        }
    }
    val levelEntryUrl = remember(event.level, WealthLevelCatalog.catalogRevision) {
        WealthLevelCatalog.entryShowUrlForLevel(event.level)
    }
    val customPattiUrl = remember(event.entryPattiUrl, event.entryEffectId, levelEntryUrl, ProfileStoreData.catalogRevision) {
        val direct = event.entryPattiUrl?.trim().orEmpty()
        val fromItem = entryEffectItem?.frameAssetName?.trim().orEmpty()
        val fromCatalog = event.entryEffectId?.let { ProfileStoreData.entryUrlForId(it) }.orEmpty().trim()
        direct.ifBlank { fromItem }.ifBlank { fromCatalog }.ifBlank { levelEntryUrl.orEmpty() }
    }
    // Entry effect equipped (or Wealth Level Entry Show unlocked) -> render its patti with the user's name layered on top.
    // Otherwise -> render the default Royal Black + Gold gradient banner.
    val hasCustomPatti = customPattiUrl.startsWith("http://", true) || customPattiUrl.startsWith("https://", true)
    val bannerContext = LocalContext.current
    var pattiHasPhotoSlot by remember(event.id, customPattiUrl) { mutableStateOf(false) }
    LaunchedEffect(event.id, customPattiUrl, hasCustomPatti) {
        pattiHasPhotoSlot = if (hasCustomPatti) {
            withContext(Dispatchers.IO) {
                if (customPattiUrl.endsWith(".svga", ignoreCase = true)) {
                    AuraSvgaParser.hasDynamicImageKey(bannerContext, customPattiUrl, "Avatar")
                } else {
                    // Level Entry Show .webp/.png/.jpg assets have a reserved photo circle on the left.
                    customPattiUrl.contains("entry show", ignoreCase = true) ||
                        customPattiUrl.contains("entry_show", ignoreCase = true)
                }
            }
        } else {
            false
        }
    }

    val defaultBgBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color(0xF217171F),
                Color(0xEE2B200D),
                Color(0xF217171F)
            )
        )
    }
    val defaultBorderBrush = remember {
        Brush.horizontalGradient(
            listOf(Color(0xFFF6E27A), Color(0xFFD4AF37), Color(0xFFAA771C))
        )
    }

    LaunchedEffect(event.id) {
        offsetFraction.snapTo(1.05f)
        offsetFraction.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        delay(3000L)
        offsetFraction.animateTo(
            targetValue = -1.05f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
        )
        finishBannerOnce()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
    ) {
        val travelPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val xPx = (offsetFraction.value * travelPx).roundToInt()
        val textHalo = Shadow(
            color = Color(0xE6000000),
            offset = Offset(0f, 1.5f),
            blurRadius = 6f
        )

        val bannerMaxWidth = maxWidth * 0.94f
        var svgaAspectRatio by remember(event.id, customPattiUrl) { mutableStateOf<Float?>(null) }
        val customPattiHeight = remember(bannerMaxWidth, svgaAspectRatio, hasCustomPatti, pattiHasPhotoSlot) {
            val ratio = svgaAspectRatio
            if (ratio != null && ratio > 0f) {
                (bannerMaxWidth / ratio).coerceIn(54.dp, 110.dp)
            } else if (hasCustomPatti && pattiHasPhotoSlot) {
                (bannerMaxWidth / 4.8f).coerceIn(54.dp, 110.dp)
            } else {
                64.dp
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.94f)
                .offset { IntOffset(x = xPx, y = 0) },
            shape = if (hasCustomPatti) RectangleShape else RoundedCornerShape(50.dp),
            color = Color.Transparent,
            shadowElevation = if (hasCustomPatti) 0.dp else 6.dp,
            border = if (hasCustomPatti) null else BorderStroke(1.2.dp, defaultBorderBrush)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (hasCustomPatti) customPattiHeight else 54.dp)
                    .then(
                        if (hasCustomPatti) {
                            Modifier
                        } else {
                            Modifier.background(defaultBgBrush)
                        }
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                if (hasCustomPatti) {
                    EntryPattiBackgroundLayer(
                        pattiUrl = customPattiUrl,
                        contentDescription = entryEffectItem?.name ?: "Entry Patti",
                        onVideoSize = { w, h ->
                            if (w > 0f && h > 0f) {
                                svgaAspectRatio = w / h
                            }
                        },
                        dynamicAvatarUrl = if (pattiHasPhotoSlot) {
                            event.avatarUrl.ifBlank { null }
                        } else null,
                        modifier = Modifier.matchParentSize()
                    )
                }
                if (hasCustomPatti && pattiHasPhotoSlot && !customPattiUrl.endsWith(".svga", ignoreCase = true)) {
                    // Level Entry Show patti has a circular photo slot on the left: place user's photo there.
                    val photoSize = customPattiHeight * 0.74f
                    val photoOffsetX = customPattiHeight * 0.20f
                    AvatarWithFrame(
                        name = event.userName,
                        avatarIndex = event.avatarIndex,
                        svgaSource = null,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = photoOffsetX),
                        size = photoSize,
                        photoBorderWidth = 0.dp,
                        avatarUrl = event.avatarUrl,
                        photoScale = 1f
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (hasCustomPatti && pattiHasPhotoSlot) customPattiHeight * 0.92f
                            else if (hasCustomPatti) 18.dp else 8.dp,
                            end = if (hasCustomPatti) 26.dp else 14.dp,
                            top = if (hasCustomPatti) 6.dp else 5.dp,
                            bottom = if (hasCustomPatti) 6.dp else 5.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasCustomPatti) {
                        AvatarWithFrame(
                            name = event.userName,
                            avatarIndex = event.avatarIndex,
                            svgaSource = frameAsset,
                            size = 42.dp,
                            frameColors = frameColors,
                            photoBorderWidth = 1.4.dp,
                            photoBorderColor = Color(0xFFF6E27A),
                            avatarUrl = event.avatarUrl
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (hasCustomPatti) {
                                    Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                } else {
                                    Modifier
                                }
                            ),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (event.isAdmin) {
                                AdminBadge(
                                    size = 16.dp,
                                    modifier = Modifier.padding(end = 2.dp)
                                )
                            }
                            WealthLevelBadge(level = event.level, compact = true)
                            Text(
                                text = event.userName,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    shadow = textHalo
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .basicMarquee(
                                        iterations = Int.MAX_VALUE,
                                        initialDelayMillis = 700,
                                        velocity = 26.dp
                                    )
                            )
                            VerifiedBadge(
                                uid = event.uid,
                                size = 15.dp,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                            if (event.vipLevel >= 1) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xD9140D02), RoundedCornerShape(50))
                                        .border(0.8.dp, Color(0xFFD4AF37), RoundedCornerShape(50))
                                        .padding(horizontal = 5.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = "VIP${event.vipLevel}",
                                        color = Color(0xFFF6E27A),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Text(
                            text = appStr(
                                "enters in this room",
                                "रूम में आए"
                            ),
                            style = TextStyle(
                                color = Color(0xFFF6E27A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                shadow = textHalo
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
