package com.oralive.ora_live.ui.components

import android.widget.ImageView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.oralive.ora_live.data.WealthLevelCatalog

/**
 * Renders the Wealth Level badge.
 * When Cloudflare R2 (`level/level icon/`) supplies a full capsule badge image (e.g. `lv1_9.png`),
 * renders that asset directly without any extra outer pill/shadow, overlaying `Lv.X` cleanly inside
 * the right capsule area. Falls back cleanly to a Royal tier pill when offline/unset.
 */
@Composable
fun WealthLevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val safeLevel = level.coerceIn(0, WealthLevelCatalog.MAX_LEVEL)
    val rev = WealthLevelCatalog.catalogRevision
    val iconUrl = remember(safeLevel, rev) {
        WealthLevelCatalog.iconUrlForLevel(safeLevel)
    }

    if (!iconUrl.isNullOrBlank()) {
        val badgeWidth = if (compact) 58.dp else 72.dp
        val badgeHeight = if (compact) 20.dp else 25.dp
        val fontSize = if (compact) 9.sp else 11.sp
        val startPad = if (compact) 17.dp else 21.dp
        val endPad = if (compact) 5.dp else 7.dp
        val textShadow = remember {
            Shadow(color = Color(0xD9000000), offset = Offset(0f, 1f), blurRadius = 3f)
        }
        Box(
            modifier = modifier
                .widthIn(min = badgeWidth)
                .height(badgeHeight),
            contentAlignment = Alignment.CenterEnd
        ) {
            WealthLevelCapsuleGraphic(
                url = iconUrl,
                contentDescription = "Lv.$safeLevel",
                modifier = Modifier.matchParentSize()
            )
            Text(
                text = "Lv.$safeLevel",
                style = TextStyle(
                    color = Color.White,
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = textShadow
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = startPad, end = endPad)
            )
        }
        return
    }

    val (bgBrush, borderColor, textColor) = remember(safeLevel) {
        tierPaletteFor(safeLevel)
    }
    val pillHeight = if (compact) 19.dp else 23.dp
    val fontSize = if (compact) 9.5.sp else 11.sp

    Surface(
        modifier = modifier.height(pillHeight),
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(0.9.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .background(bgBrush, RoundedCornerShape(50))
                .padding(
                    start = if (compact) 5.dp else 7.dp,
                    end = if (compact) 6.dp else 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (safeLevel >= 30) Icons.Rounded.WorkspacePremium else Icons.Rounded.Shield,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Spacer(modifier = Modifier.width(if (compact) 3.dp else 4.dp))
            Text(
                text = "Lv.$safeLevel",
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun WealthLevelCapsuleGraphic(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val normalized = remember(url) {
        url.trim().substringBefore('?').substringBefore('#').lowercase()
    }
    if (normalized.endsWith(".svga")) {
        SvgaFrameView(
            svgaSource = url,
            loops = 0,
            scaleType = ImageView.ScaleType.FIT_XY,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = url,
            imageLoader = remember(context) { AuraFrameImageLoader.get(context) },
            contentDescription = contentDescription,
            contentScale = ContentScale.FillBounds,
            modifier = modifier
        )
    }
}

/**
 * Renders any R2 Level Icon graphic (.png/.webp/.jpg/.svg/.gif/.svga).
 */
@Composable
fun WealthLevelAssetGraphic(
    url: String,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val normalized = remember(url) {
        url.trim().substringBefore('?').substringBefore('#').lowercase()
    }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (normalized.endsWith(".svga")) {
            SvgaFrameView(
                svgaSource = url,
                loops = 0,
                scaleType = ImageView.ScaleType.FIT_CENTER,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = url,
                imageLoader = remember(context) { AuraFrameImageLoader.get(context) },
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size)
            )
        }
    }
}

internal data class WealthTierVisuals(
    val bgBrush: Brush,
    val borderColor: Color,
    val textColor: Color
)

internal fun tierPaletteFor(level: Int): WealthTierVisuals = when {
    level <= 0 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF64748B))),
        borderColor = Color(0xFFCBD5E1).copy(alpha = 0.7f),
        textColor = Color(0xFFF8FAFC)
    )
    level < 10 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFF94A3B8))),
        borderColor = Color(0xFFE2E8F0).copy(alpha = 0.8f),
        textColor = Color(0xFF0F172A)
    )
    level < 30 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFFAA771C), Color(0xFFD4AF37))),
        borderColor = Color(0xFFF6E27A).copy(alpha = 0.85f),
        textColor = Color(0xFF140D02)
    )
    level < 60 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFF0E7490), Color(0xFF06B6D4))),
        borderColor = Color(0xFF67E8F9).copy(alpha = 0.85f),
        textColor = Color.White
    )
    level < 100 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFFA855F7))),
        borderColor = Color(0xFFE9D5FF).copy(alpha = 0.85f),
        textColor = Color.White
    )
    level < 150 -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFFBE185D), Color(0xFFEC4899))),
        borderColor = Color(0xFFFBCFE8).copy(alpha = 0.85f),
        textColor = Color.White
    )
    else -> WealthTierVisuals(
        bgBrush = Brush.horizontalGradient(listOf(Color(0xFFF6E27A), Color(0xFFD4AF37), Color(0xFFAA771C))),
        borderColor = Color(0xFFFFF7CC),
        textColor = Color(0xFF140D02)
    )
}
