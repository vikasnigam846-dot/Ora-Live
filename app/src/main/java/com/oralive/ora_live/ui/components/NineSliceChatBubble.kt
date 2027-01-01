package com.oralive.ora_live.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.NinePatch
import android.graphics.Rect
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Scale
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private data class AutoNineSliceSpec(
    val leftFrac: Float = 0.34f,
    val rightFrac: Float = 0.34f,
    val topFrac: Float = 0.36f,
    val bottomFrac: Float = 0.36f,
    val maxSideToHeightRatio: Float = Float.MAX_VALUE,
    val minScale: Float = 0.45f,
    val maxScale: Float = 1.35f,
    val matchBannerHeight: Boolean = false
)

private val ChatBubbleNineSliceSpec = AutoNineSliceSpec(
    leftFrac = 0.34f,
    rightFrac = 0.34f,
    topFrac = 0.36f,
    bottomFrac = 0.36f,
    minScale = 0.45f,
    maxScale = 1.35f,
    matchBannerHeight = false
)

private val EntryPattiNineSliceSpec = AutoNineSliceSpec(
    leftFrac = 0.28f,
    rightFrac = 0.26f,
    topFrac = 0.28f,
    bottomFrac = 0.28f,
    maxSideToHeightRatio = 1.35f,
    minScale = 0.35f,
    maxScale = 3.0f,
    matchBannerHeight = true
)

private object ChatBubbleBitmapCache {
    private val map = ConcurrentHashMap<String, Bitmap>()

    suspend fun getOrLoad(
        context: Context,
        url: String,
        rasterizeSvg: Boolean = false
    ): Bitmap? {
        val cacheKey = "$url|svg=$rasterizeSvg"
        map[cacheKey]?.takeIf { !it.isRecycled }?.let { return it }
        return withContext(Dispatchers.IO) {
            val localPath = RoomEntryVideoPrefetcher.cachedPath(context, url)
                ?: RoomEntryVideoPrefetcher.downloadNow(context, url)
            val bmp = if (rasterizeSvg) {
                val request = ImageRequest.Builder(context)
                    .data(localPath?.let { File(it) } ?: url)
                    .decoderFactory(SvgDecoder.Factory())
                    .size(1200, 480)
                    .scale(Scale.FIT)
                    .allowHardware(false)
                    .build()
                val result = runCatching { AuraFrameImageLoader.get(context).execute(request) }.getOrNull()
                val drawable = (result as? SuccessResult)?.drawable ?: return@withContext null
                runCatching { drawable.toBitmap() }.getOrNull()
            } else {
                val resolvedPath = localPath ?: return@withContext null
                runCatching { BitmapFactory.decodeFile(resolvedPath) }.getOrNull()
            } ?: return@withContext null

            if (map.size > 48) {
                map.clear()
            }
            map[cacheKey] = bmp
            bmp
        }
    }
}

/**
 * Shared R2 Chat Bubble background renderer for both Room Chat and Private Chat (DM):
 * - `.svga` plays animated SVGA stretched via `SvgaFrameView`.
 * - `.svg` renders vector drawable via Coil `SvgDecoder`.
 * - `.png` / `.webp` / `.jpg` renders via native Android `.9.png` chunk if present, or
 *   Automatic 9-Slice center stretching so decorative borders & crowns stay crisp at any size.
 * - [mirrorHorizontal] mirrors only the background artwork for outgoing right-side DM bubbles.
 */
@Composable
fun ChatBubbleBackgroundLayer(
    bubbleAsset: String,
    mirrorHorizontal: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cleanUrl = bubbleAsset.trim()
    val normalized = cleanUrl.substringBefore('?').substringBefore('#').lowercase()
    val mirrorMod = if (mirrorHorizontal) Modifier.graphicsLayer { scaleX = -1f } else Modifier

    when {
        normalized.endsWith(".svga") -> {
            SvgaFrameView(
                svgaSource = cleanUrl,
                scaleType = ImageView.ScaleType.FIT_XY,
                modifier = modifier.then(mirrorMod)
            )
        }

        normalized.endsWith(".svg") -> {
            val context = LocalContext.current
            val request = remember(context, cleanUrl) {
                ImageRequest.Builder(context)
                    .data(cleanUrl)
                    .decoderFactory(SvgDecoder.Factory())
                    .scale(Scale.FILL)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = modifier.then(mirrorMod)
            )
        }

        else -> {
            val context = LocalContext.current
            val density = LocalDensity.current
            val singleLineRefPx = with(density) { 46.dp.toPx() }
            var loadedBitmap by remember(cleanUrl) { mutableStateOf<Bitmap?>(null) }

            LaunchedEffect(cleanUrl) {
                if (cleanUrl.isNotBlank()) {
                    loadedBitmap = ChatBubbleBitmapCache.getOrLoad(context, cleanUrl)
                }
            }

            val bmp = loadedBitmap
            if (bmp == null || bmp.isRecycled) {
                Box(
                    modifier = modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0x88312E81), Color(0x88581C87))
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .border(0.8.dp, Color(0x66FDE68A), RoundedCornerShape(14.dp))
                )
            } else {
                val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                Box(
                    modifier = modifier.drawBehind {
                        drawBitmapNineSlice(
                            bmp = bmp,
                            imageBitmap = imageBitmap,
                            mirrorHorizontal = mirrorHorizontal,
                            refHeightPx = singleLineRefPx,
                            spec = ChatBubbleNineSliceSpec
                        )
                    }
                )
            }
        }
    }
}

/**
 * Shared R2 Entry Patti background renderer for sliding room entry banners:
 * - `.svga` renders animated SVGA with aspect-preserving `FIT_CENTER` (never `FIT_XY` squashed).
 * - `.gif` renders animated GIF via Coil `ImageDecoderDecoder`/`GifDecoder` with `ContentScale.Fit`.
 * - `.9.png` renders via native Android `NinePatch`.
 * - `.svg` / `.png` / `.webp` / `.jpg` rasterize if SVG and render via Auto 9-Slice
 *   so left/right decorative crests stay crisp while only the middle strip expands cleanly.
 */
@Composable
fun EntryPattiBackgroundLayer(
    pattiUrl: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    onVideoSize: ((Float, Float) -> Unit)? = null,
    dynamicAvatarUrl: String? = null,
    loadingFallback: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val cleanUrl = pattiUrl.trim()
    val normalized = cleanUrl.substringBefore('?').substringBefore('#').lowercase()

    when {
        normalized.endsWith(".svga") -> {
            SvgaFrameView(
                svgaSource = cleanUrl,
                loops = 0,
                scaleType = ImageView.ScaleType.FIT_CENTER,
                onVideoSize = onVideoSize,
                dynamicAvatarUrl = dynamicAvatarUrl,
                modifier = modifier
            )
        }

        normalized.endsWith(".gif") -> {
            AsyncImage(
                model = cleanUrl,
                imageLoader = remember(context) { AuraFrameImageLoader.get(context) },
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier
            )
        }

        else -> {
            val isSvg = normalized.endsWith(".svg")
            val density = LocalDensity.current
            val maxBorderHeightPx = with(density) { 76.dp.toPx() }
            var loadedBitmap by remember(cleanUrl) { mutableStateOf<Bitmap?>(null) }

            LaunchedEffect(cleanUrl, isSvg) {
                if (cleanUrl.isNotBlank()) {
                    loadedBitmap = ChatBubbleBitmapCache.getOrLoad(
                        context = context,
                        url = cleanUrl,
                        rasterizeSvg = isSvg
                    )
                }
            }

            val bmp = loadedBitmap
            if (bmp == null || bmp.isRecycled) {
                if (isSvg) {
                    AsyncImage(
                        model = cleanUrl,
                        imageLoader = remember(context) { AuraFrameImageLoader.get(context) },
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                    )
                } else {
                    loadingFallback()
                }
            } else {
                val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                Box(
                    modifier = modifier.drawBehind {
                        drawBitmapNineSlice(
                            bmp = bmp,
                            imageBitmap = imageBitmap,
                            mirrorHorizontal = false,
                            refHeightPx = maxBorderHeightPx,
                            spec = EntryPattiNineSliceSpec
                        )
                    }
                )
            }
        }
    }
}

private fun DrawScope.drawBitmapNineSlice(
    bmp: Bitmap,
    imageBitmap: ImageBitmap,
    mirrorHorizontal: Boolean,
    refHeightPx: Float,
    spec: AutoNineSliceSpec
) {
    val w = size.width.roundToInt()
    val h = size.height.roundToInt()
    if (w <= 0 || h <= 0) return

    val chunk = bmp.ninePatchChunk
    withTransform({
        if (mirrorHorizontal) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(size.width / 2f, size.height / 2f))
        }
    }) {
        if (chunk != null && NinePatch.isNinePatchChunk(chunk)) {
            drawIntoCanvas { canvas ->
                val np = NinePatch(bmp, chunk, null)
                np.draw(canvas.nativeCanvas, Rect(0, 0, w, h))
            }
        } else {
            drawAutoNineSlice(
                image = imageBitmap,
                destW = w,
                destH = h,
                refHeightPx = refHeightPx,
                spec = spec
            )
        }
    }
}

private fun DrawScope.drawAutoNineSlice(
    image: ImageBitmap,
    destW: Int,
    destH: Int,
    refHeightPx: Float,
    spec: AutoNineSliceSpec = ChatBubbleNineSliceSpec
) {
    val srcW = image.width
    val srcH = image.height
    if (srcW < 4 || srcH < 4 || destW <= 0 || destH <= 0) return

    val maxSideCap = if (spec.maxSideToHeightRatio < Float.MAX_VALUE) {
        (srcH * spec.maxSideToHeightRatio).roundToInt().coerceAtLeast(1)
    } else {
        srcW
    }
    val capSrcL = minOf((srcW * spec.leftFrac).roundToInt(), maxSideCap).coerceIn(1, srcW / 2 - 1)
    val capSrcR = minOf((srcW * spec.rightFrac).roundToInt(), maxSideCap).coerceIn(1, srcW - capSrcL - 1)
    val capSrcMidW = (srcW - capSrcL - capSrcR).coerceAtLeast(1)

    val capSrcT = (srcH * spec.topFrac).roundToInt().coerceIn(1, srcH / 2 - 1)
    val capSrcB = (srcH * spec.bottomFrac).roundToInt().coerceIn(1, srcH - capSrcT - 1)
    val capSrcMidH = (srcH - capSrcT - capSrcB).coerceAtLeast(1)

    val targetRefPx = if (spec.matchBannerHeight) minOf(destH.toFloat(), refHeightPx) else refHeightPx
    val preferredScale = (targetRefPx / srcH.toFloat()).coerceIn(spec.minScale, spec.maxScale)
    val maxWBudget = if (spec.matchBannerHeight) destW * 0.72f else destW.toFloat()
    val maxScaleW = maxWBudget / (capSrcL + capSrcR + 2).toFloat()
    val maxScaleH = destH.toFloat() / (capSrcT + capSrcB + 2).toFloat()
    val capScale = minOf(preferredScale, maxScaleW, maxScaleH).coerceAtLeast(0.15f)

    val dstL = (capSrcL * capScale).roundToInt().coerceIn(1, (destW / 2 - 1).coerceAtLeast(1))
    val dstR = (capSrcR * capScale).roundToInt().coerceIn(1, (destW - dstL - 1).coerceAtLeast(1))
    val dstMidW = (destW - dstL - dstR).coerceAtLeast(0)

    val dstT = (capSrcT * capScale).roundToInt().coerceIn(1, (destH / 2 - 1).coerceAtLeast(1))
    val dstB = (capSrcB * capScale).roundToInt().coerceIn(1, (destH - dstT - 1).coerceAtLeast(1))
    val dstMidH = (destH - dstT - dstB).coerceAtLeast(0)

    fun patch(sx: Int, sy: Int, sw: Int, sh: Int, dx: Int, dy: Int, dw: Int, dh: Int) {
        if (sw <= 0 || sh <= 0 || dw <= 0 || dh <= 0) return
        drawImage(
            image = image,
            srcOffset = IntOffset(sx, sy),
            srcSize = IntSize(sw, sh),
            dstOffset = IntOffset(dx, dy),
            dstSize = IntSize(dw, dh)
        )
    }

    val sx1 = capSrcL
    val sx2 = capSrcL + capSrcMidW
    val sy1 = capSrcT
    val sy2 = capSrcT + capSrcMidH

    val dx1 = dstL
    val dx2 = dstL + dstMidW
    val dy1 = dstT
    val dy2 = dstT + dstMidH

    // Top row
    patch(0, 0, capSrcL, capSrcT, 0, 0, dstL, dstT)
    patch(sx1, 0, capSrcMidW, capSrcT, dx1, 0, dstMidW, dstT)
    patch(sx2, 0, capSrcR, capSrcT, dx2, 0, dstR, dstT)

    // Middle row
    patch(0, sy1, capSrcL, capSrcMidH, 0, dy1, dstL, dstMidH)
    patch(sx1, sy1, capSrcMidW, capSrcMidH, dx1, dy1, dstMidW, dstMidH)
    patch(sx2, sy1, capSrcR, capSrcMidH, dx2, dy1, dstR, dstMidH)

    // Bottom row
    patch(0, sy2, capSrcL, capSrcB, 0, dy2, dstL, dstB)
    patch(sx1, sy2, capSrcMidW, capSrcB, dx1, dy2, dstMidW, dstB)
    patch(sx2, sy2, capSrcR, capSrcB, dx2, dy2, dstR, dstB)
}
