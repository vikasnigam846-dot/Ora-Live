package com.oralive.ora_live.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.roundToInt

enum class YouTubeWindowMode {
    FLOATING,
    BUBBLE,
    FRONT_EXPANDED,
    LANDSCAPE_FULLSCREEN
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * OS-style 3D Freeform Floating YouTube Player scoped to the active Room screen:
 * - FLOATING: Freely draggable in X/Y via top handle pill, freely resizable small <-> large via bottom corner,
 *   swipe past left/right edge to dock into a mini live BUBBLE. Background Room remains 100% interactive.
 * - BUBBLE: Compact live PIP docked at screen edge; drag along edge, drag back toward center, or tap to restore.
 * - FRONT_EXPANDED: Large centered Portrait Front Player with soft dark scrim (tap outside/back returns to FLOATING).
 * - LANDSCAPE_FULLSCREEN: Triggered by YouTube's [ ] button (onShowCustomView), Landscape icon, or physical rotation;
 *   rotates into true Landscape fullscreen without restarting MainActivity or reloading the video.
 */
@Composable
fun RoomYouTubeFloatingPlayer(
    videoId: String,
    mode: YouTubeWindowMode,
    onModeChange: (YouTubeWindowMode) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val isSystemLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // YouTube WebChromeClient fullscreen custom view state
    var customFullscreenView by remember(videoId) { mutableStateOf<View?>(null) }
    var customViewCallback by remember(videoId) { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var suppressAutoLandscapeUntilPortrait by remember(videoId) { mutableStateOf(false) }

    fun releaseCustomFullscreenView() {
        runCatching { customViewCallback?.onCustomViewHidden() }
        customFullscreenView = null
        customViewCallback = null
    }

    // Sync physical rotation & explicit landscape mode seamlessly
    LaunchedEffect(isSystemLandscape, mode) {
        if (isSystemLandscape) {
            if (!suppressAutoLandscapeUntilPortrait && mode != YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                onModeChange(YouTubeWindowMode.LANDSCAPE_FULLSCREEN)
            }
        } else {
            suppressAutoLandscapeUntilPortrait = false
            if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN && customFullscreenView == null) {
                onModeChange(YouTubeWindowMode.FLOATING)
            }
        }
    }

    // Apply orientation & immersive system bars when entering/exiting Landscape Fullscreen
    LaunchedEffect(mode, customFullscreenView) {
        val act = activity ?: return@LaunchedEffect
        val window = act.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN || customFullscreenView != null) {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
            act.requestedOrientation = if (suppressAutoLandscapeUntilPortrait) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            releaseCustomFullscreenView()
            activity?.let { act ->
                WindowCompat.getInsetsController(act.window, act.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val goldRimBrush = remember {
        Brush.linearGradient(
            listOf(Color(0xFFF6E27A), Color(0xFFD4AF37), Color(0xFFAA771C), Color(0xFFF6E27A))
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .zIndex(45f)
    ) {
        val screenW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val screenH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val screenWDp = maxWidth.value

        val minFloatingWidthDp = 176f
        val maxFloatingWidthDp = (screenWDp - 16f).coerceAtLeast(minFloatingWidthDp + 20f)
        val defaultFloatingWidthDp = (screenWDp * 0.72f).coerceIn(minFloatingWidthDp, maxFloatingWidthDp)

        var floatingWidthDp by remember { mutableFloatStateOf(defaultFloatingWidthDp) }
        var isDragging by remember { mutableStateOf(false) }
        var isResizing by remember { mutableStateOf(false) }
        var dragTiltX by remember { mutableFloatStateOf(0f) }
        var dragTiltY by remember { mutableFloatStateOf(0f) }

        var bubbleDockedLeft by remember { mutableStateOf(false) }
        var offsetX by remember {
            mutableFloatStateOf(((screenWDp - defaultFloatingWidthDp) * 0.5f) * density.density)
        }
        var offsetY by remember {
            mutableFloatStateOf(with(density) { 88.dp.toPx() })
        }

        val clampedFloatingWidthDp = floatingWidthDp.coerceIn(minFloatingWidthDp, maxFloatingWidthDp)
        val topHeaderDp = 30.dp
        val bottomLipDp = 16.dp

        val targetCardWidthDp = when (mode) {
            YouTubeWindowMode.FLOATING -> clampedFloatingWidthDp.dp
            YouTubeWindowMode.BUBBLE -> 124.dp
            YouTubeWindowMode.FRONT_EXPANDED -> (screenWDp * 0.94f).coerceAtLeast(240f).dp
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> maxWidth
        }

        val targetVideoWidthDp = when (mode) {
            YouTubeWindowMode.FLOATING -> clampedFloatingWidthDp.dp
            YouTubeWindowMode.BUBBLE -> 72.dp
            YouTubeWindowMode.FRONT_EXPANDED -> (screenWDp * 0.94f).coerceAtLeast(240f).dp
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> maxWidth
        }

        val targetVideoHeightDp = when (mode) {
            YouTubeWindowMode.FLOATING -> (clampedFloatingWidthDp * 9f / 16f).dp
            YouTubeWindowMode.BUBBLE -> 42.dp
            YouTubeWindowMode.FRONT_EXPANDED -> ((screenWDp * 0.94f) * 9f / 16f).coerceIn(190f, 300f).dp
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> maxHeight
        }

        val cardTotalHeightPx = with(density) {
            when (mode) {
                YouTubeWindowMode.FLOATING -> (targetVideoHeightDp + topHeaderDp + bottomLipDp).toPx()
                YouTubeWindowMode.BUBBLE -> 48.dp.toPx()
                YouTubeWindowMode.FRONT_EXPANDED -> (targetVideoHeightDp + topHeaderDp + 10.dp).toPx()
                YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> screenH
            }
        }
        val cardTotalWidthPx = with(density) { targetCardWidthDp.toPx() }

        val minY = with(density) { 42.dp.toPx() }
        val maxY = (screenH - cardTotalHeightPx - with(density) { 74.dp.toPx() }).coerceAtLeast(minY)
        val maxFloatingX = (screenW - cardTotalWidthPx - with(density) { 4.dp.toPx() }).coerceAtLeast(0f)

        val animatedWidthDp by animateDpAsState(
            targetValue = targetCardWidthDp,
            animationSpec = if (isResizing) {
                spring(stiffness = Spring.StiffnessHigh)
            } else {
                spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
            },
            label = "ytCardW"
        )
        val liftScale by animateFloatAsState(
            targetValue = when {
                mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> 1f
                isDragging || isResizing -> 1.03f
                else -> 1f
            },
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            label = "ytScale"
        )
        val rotX by animateFloatAsState(
            targetValue = if (isDragging) dragTiltX else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            label = "ytRotX"
        )
        val rotY by animateFloatAsState(
            targetValue = if (isDragging) dragTiltY else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            label = "ytRotY"
        )

        val bubbleEdgeMarginPx = with(density) { 8.dp.toPx() }
        val resolvedX = when (mode) {
            YouTubeWindowMode.FLOATING -> if (isDragging) offsetX else offsetX.coerceIn(with(density) { 4.dp.toPx() }, maxFloatingX)
            YouTubeWindowMode.BUBBLE -> if (isDragging) {
                offsetX.coerceIn(-20f, screenW - cardTotalWidthPx + 20f)
            } else if (bubbleDockedLeft) {
                bubbleEdgeMarginPx
            } else {
                (screenW - cardTotalWidthPx - bubbleEdgeMarginPx).coerceAtLeast(bubbleEdgeMarginPx)
            }
            YouTubeWindowMode.FRONT_EXPANDED -> ((screenW - cardTotalWidthPx) * 0.5f).coerceAtLeast(0f)
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> 0f
        }
        val resolvedY = when (mode) {
            YouTubeWindowMode.FLOATING, YouTubeWindowMode.BUBBLE -> offsetY.coerceIn(minY, maxY)
            YouTubeWindowMode.FRONT_EXPANDED -> ((screenH - cardTotalHeightPx) * 0.38f).coerceAtLeast(minY)
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> 0f
        }

        // Updated state refs so pointerInput drag handlers never restart mid-gesture
        val latestScreenW by rememberUpdatedState(screenW)
        val latestMaxY by rememberUpdatedState(maxY)
        val latestMinY by rememberUpdatedState(minY)
        val latestMaxFloatingX by rememberUpdatedState(maxFloatingX)
        val latestCardW by rememberUpdatedState(cardTotalWidthPx)
        val latestMaxWinDp by rememberUpdatedState(maxFloatingWidthDp)
        val latestMode by rememberUpdatedState(mode)

        // Backdrop scrim for FRONT_EXPANDED (tap outside to shrink cleanly back to FLOATING)
        if (mode == YouTubeWindowMode.FRONT_EXPANDED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onModeChange(YouTubeWindowMode.FLOATING) }
            )
        } else if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
            )
        }

        val windowShape = when (mode) {
            YouTubeWindowMode.LANDSCAPE_FULLSCREEN -> RoundedCornerShape(0.dp)
            YouTubeWindowMode.BUBBLE -> RoundedCornerShape(24.dp)
            YouTubeWindowMode.FRONT_EXPANDED -> RoundedCornerShape(20.dp)
            YouTubeWindowMode.FLOATING -> RoundedCornerShape(18.dp)
        }

        Surface(
            modifier = Modifier
                .offset { IntOffset(resolvedX.roundToInt(), resolvedY.roundToInt()) }
                .then(
                    if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier.width(animatedWidthDp)
                    }
                )
                .graphicsLayer {
                    cameraDistance = 14f * density.density
                    scaleX = liftScale
                    scaleY = liftScale
                    rotationX = rotX
                    rotationY = rotY
                },
            shape = windowShape,
            color = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) Color.Black else Color(0xF514141C),
            shadowElevation = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) 0.dp else 26.dp,
            border = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                null
            } else {
                BorderStroke(1.2.dp, goldRimBrush)
            }
        ) {
            Column(
                modifier = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1F1F2A), Color(0xFF13131A))
                            )
                        )
                }
            ) {
                // Top 3D Glass Handle Bar (FLOATING & FRONT_EXPANDED)
                if (mode == YouTubeWindowMode.FLOATING || mode == YouTubeWindowMode.FRONT_EXPANDED) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(topHeaderDp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF221F2B), Color(0xFF16161F), Color(0xFF221F2B))
                                )
                            )
                            .then(
                                if (mode == YouTubeWindowMode.FLOATING) {
                                    Modifier.pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = {
                                                isDragging = true
                                            },
                                            onDragEnd = {
                                                isDragging = false
                                                dragTiltX = 0f
                                                dragTiltY = 0f
                                                val leftOvershoot = offsetX < -latestCardW * 0.22f
                                                val rightOvershoot = offsetX > latestScreenW - latestCardW * 0.78f
                                                if (leftOvershoot || rightOvershoot) {
                                                    bubbleDockedLeft = leftOvershoot
                                                    onModeChange(YouTubeWindowMode.BUBBLE)
                                                } else {
                                                    offsetX = offsetX.coerceIn(with(density) { 4.dp.toPx() }, latestMaxFloatingX)
                                                    offsetY = offsetY.coerceIn(latestMinY, latestMaxY)
                                                }
                                            },
                                            onDragCancel = {
                                                isDragging = false
                                                dragTiltX = 0f
                                                dragTiltY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                offsetX = (offsetX + dragAmount.x)
                                                    .coerceIn(-latestCardW * 0.45f, latestScreenW - latestCardW * 0.55f)
                                                offsetY = (offsetY + dragAmount.y).coerceIn(latestMinY, latestMaxY)
                                                dragTiltY = (dragAmount.x * 0.35f).coerceIn(-7f, 7f)
                                                dragTiltX = (-dragAmount.y * 0.28f).coerceIn(-6f, 6f)
                                            }
                                        )
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left compact live YouTube badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(Color(0xFFEF4444), CircleShape)
                            )
                            Text(
                                text = "YouTube",
                                color = Color(0xFFF6E27A),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Center 3D metallic grab pill
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0x88F6E27A), Color(0xFFD4AF37), Color(0x88F6E27A))
                                    )
                                )
                        )

                        // Right SVG icon controls (NO Up/Down/Size text labels!)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Minimize to edge bubble
                            FloatingWindowIconButton(
                                icon = Icons.Rounded.Remove,
                                tint = Color(0xFFE5E7EB),
                                contentDescription = "Minimize to Bubble",
                                onClick = {
                                    bubbleDockedLeft = offsetX + latestCardW * 0.5f < latestScreenW * 0.5f
                                    onModeChange(YouTubeWindowMode.BUBBLE)
                                }
                            )
                            // Expand to Front Portrait Player / Restore to Floating
                            FloatingWindowIconButton(
                                icon = if (mode == YouTubeWindowMode.FRONT_EXPANDED) {
                                    Icons.Rounded.CloseFullscreen
                                } else {
                                    Icons.Rounded.OpenInFull
                                },
                                tint = Color(0xFFF6E27A),
                                contentDescription = "Expand / Restore",
                                onClick = {
                                    onModeChange(
                                        if (mode == YouTubeWindowMode.FRONT_EXPANDED) {
                                            YouTubeWindowMode.FLOATING
                                        } else {
                                            YouTubeWindowMode.FRONT_EXPANDED
                                        }
                                    )
                                }
                            )
                            // Switch directly to Full Landscape Player
                            FloatingWindowIconButton(
                                icon = Icons.Rounded.ScreenRotation,
                                tint = Color(0xFF93C5FD),
                                contentDescription = "Landscape Fullscreen",
                                onClick = {
                                    suppressAutoLandscapeUntilPortrait = false
                                    onModeChange(YouTubeWindowMode.LANDSCAPE_FULLSCREEN)
                                }
                            )
                            // Close YouTube
                            FloatingWindowIconButton(
                                icon = Icons.Rounded.Close,
                                tint = Color(0xFFFCA5A5),
                                contentDescription = "Close",
                                onClick = onClose
                            )
                        }
                    }
                }

                // Persistent WebView slot (NEVER unmounted across BUBBLE <-> FLOATING <-> FRONT_EXPANDED <-> LANDSCAPE!)
                Row(
                    modifier = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                        Modifier.fillMaxSize()
                    } else if (mode == YouTubeWindowMode.BUBBLE) {
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = {
                                        isDragging = false
                                        dragTiltX = 0f
                                        dragTiltY = 0f
                                        val center = offsetX + 62f * density.density
                                        val edgeBand = latestScreenW * 0.24f
                                        if (center in edgeBand..(latestScreenW - edgeBand)) {
                                            offsetX = (center - with(density) { defaultFloatingWidthDp.dp.toPx() } * 0.5f)
                                                .coerceIn(with(density) { 4.dp.toPx() }, latestMaxFloatingX)
                                            onModeChange(YouTubeWindowMode.FLOATING)
                                        } else {
                                            bubbleDockedLeft = center < latestScreenW * 0.5f
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        dragTiltX = 0f
                                        dragTiltY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        if (offsetX !in 0f..latestScreenW) {
                                            offsetX = if (bubbleDockedLeft) bubbleEdgeMarginPx else latestScreenW - 130f * density.density
                                        }
                                        offsetX = (offsetX + dragAmount.x).coerceIn(0f, latestScreenW - 80f)
                                        offsetY = (offsetY + dragAmount.y).coerceIn(latestMinY, latestMaxY)
                                    }
                                )
                            }
                            .padding(horizontal = 4.dp)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AndroidView(
                        modifier = if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .width(targetVideoWidthDp)
                                .height(targetVideoHeightDp)
                                .then(
                                    if (mode == YouTubeWindowMode.BUBBLE) {
                                        Modifier.clip(RoundedCornerShape(18.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                        },
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadsImagesAutomatically = true
                                setBackgroundColor(android.graphics.Color.BLACK)
                                webChromeClient = object : WebChromeClient() {
                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view == null) {
                                            callback?.onCustomViewHidden()
                                            return
                                        }
                                        customFullscreenView = view
                                        customViewCallback = callback
                                        suppressAutoLandscapeUntilPortrait = false
                                        onModeChange(YouTubeWindowMode.LANDSCAPE_FULLSCREEN)
                                    }

                                    override fun onHideCustomView() {
                                        releaseCustomFullscreenView()
                                        suppressAutoLandscapeUntilPortrait = true
                                        if (latestMode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN) {
                                            onModeChange(YouTubeWindowMode.FLOATING)
                                        }
                                    }
                                }
                                webViewClient = WebViewClient()
                                loadUrl("https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0")
                            }
                        },
                        update = { webView ->
                            val target = "https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0"
                            if (webView.url != target) {
                                webView.loadUrl(target)
                            }
                        },
                        onRelease = { webView ->
                            runCatching {
                                webView.stopLoading()
                                webView.loadUrl("about:blank")
                                webView.clearHistory()
                                webView.removeAllViews()
                                webView.destroy()
                            }
                        }
                    )

                    if (mode == YouTubeWindowMode.BUBBLE) {
                        Spacer(modifier = Modifier.width(4.dp))
                        FloatingWindowIconButton(
                            icon = Icons.Rounded.OpenInFull,
                            tint = Color(0xFFF6E27A),
                            contentDescription = "Open Floating Player",
                            onClick = { onModeChange(YouTubeWindowMode.FLOATING) }
                        )
                        FloatingWindowIconButton(
                            icon = Icons.Rounded.Close,
                            tint = Color(0xFFFCA5A5),
                            contentDescription = "Close",
                            onClick = onClose
                        )
                    }
                }

                // Bottom 3D Resize Chrome Lip (strictly outside WebView so YouTube [ ] fullscreen icon stays clickable!)
                if (mode == YouTubeWindowMode.FLOATING) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bottomLipDp)
                            .background(Color(0xFF14141C))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isResizing = true },
                                    onDragEnd = { isResizing = false },
                                    onDragCancel = { isResizing = false },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val deltaDp = dragAmount.x / density.density
                                        val maxPossible = (latestScreenW / density.density - 12f)
                                            .coerceAtMost(latestMaxWinDp)
                                        floatingWidthDp = (floatingWidthDp + deltaDp)
                                            .coerceIn(minFloatingWidthDp, maxPossible)
                                    }
                                )
                            }
                            .padding(end = 10.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        // Iconic glowing gold L-corner resize arc + subtle center drag hint
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "⇆ Drag corner to resize",
                                color = Color(0x99A8A8B3),
                                fontSize = 8.5.sp
                            )
                            Canvas(modifier = Modifier.size(12.dp)) {
                                val path = Path().apply {
                                    moveTo(size.width * 0.25f, size.height * 0.85f)
                                    lineTo(size.width * 0.72f, size.height * 0.85f)
                                    quadraticTo(
                                        size.width * 0.85f,
                                        size.height * 0.85f,
                                        size.width * 0.85f,
                                        size.height * 0.72f
                                    )
                                    lineTo(size.width * 0.85f, size.height * 0.25f)
                                }
                                drawPath(
                                    path = path,
                                    color = if (isResizing) Color(0xFFF6E27A) else Color(0xFFD4AF37),
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }
                } else if (mode == YouTubeWindowMode.FRONT_EXPANDED) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // Fullscreen custom view overlay when YouTube's built-in [ ] button is pressed
        val activeCustomView = customFullscreenView
        if (activeCustomView != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .zIndex(50f)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        (activeCustomView.parent as? ViewGroup)?.removeView(activeCustomView)
                        activeCustomView
                    },
                    onRelease = { view ->
                        (view.parent as? ViewGroup)?.removeView(view)
                    }
                )
            }
        }

        // Subtle floating Exit Landscape pill in manual LANDSCAPE_FULLSCREEN mode
        if (mode == YouTubeWindowMode.LANDSCAPE_FULLSCREEN && activeCustomView == null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(14.dp)
                    .zIndex(52f)
                    .clickable {
                        suppressAutoLandscapeUntilPortrait = true
                        onModeChange(YouTubeWindowMode.FLOATING)
                    },
                shape = RoundedCornerShape(50),
                color = Color(0xB317171F),
                border = BorderStroke(1.dp, Color(0xFFD4AF37))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloseFullscreen,
                        contentDescription = "Exit Landscape",
                        tint = Color(0xFFF6E27A),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Float",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingWindowIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.6.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
    }
}
