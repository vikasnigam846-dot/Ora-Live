package com.oralive.ora_live.ui.components

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt

enum class YouTubeWindowMode {
    FLOATING,
    BUBBLE,
    FRONT_EXPANDED
}

private fun buildFullBleedYouTubeHtml(videoId: String): String = """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
      <style>
        html, body {
          margin: 0;
          padding: 0;
          width: 100%;
          height: 100%;
          background: #000000;
          overflow: hidden;
        }
        #yt-player {
          position: fixed;
          inset: 0;
          width: 100%;
          height: 100%;
          border: 0;
        }
      </style>
    </head>
    <body>
      <div id="yt-player"></div>
      <script src="https://www.youtube.com/iframe_api"></script>
      <script>
        var player;
        function onYouTubeIframeAPIReady() {
          player = new YT.Player('yt-player', {
            width: '100%',
            height: '100%',
            videoId: '$videoId',
            playerVars: {
              autoplay: 1,
              playsinline: 1,
              rel: 0,
              modestbranding: 1,
              iv_load_policy: 3,
              fs: 0,
              controls: 1
            },
            events: {
              onReady: function(e) {
                try { e.target.playVideo(); } catch (_) {}
              },
              onError: function(e) {
                console.log('ORALIVE_YT_ERR:' + e.data);
              }
            }
          });
        }
      </script>
    </body>
    </html>
""".trimIndent()

private fun injectWatchPagePureVideoCss(webView: WebView?) {
    webView?.evaluateJavascript(
        """
        (function() {
          var styleId = 'ora-pure-video-css';
          if (!document.getElementById(styleId)) {
            var s = document.createElement('style');
            s.id = styleId;
            s.textContent =
              'html, body { margin:0!important; padding:0!important; background:#000!important; overflow:hidden!important; width:100%!important; height:100%!important; }' +
              'ytm-mobile-topbar-renderer, header, .mobile-topbar-header, ytm-promoted-sparkles-web-renderer, ' +
              'ytm-item-section-renderer, ytm-single-column-watch-next-results-renderer > :not(.watch-below-the-player), ' +
              '.related-chips-slot-wrapper, ytm-slim-video-information-renderer, ytm-slim-video-action-bar-renderer, ' +
              'ytm-video-metadata-carousel-renderer, ytm-comments-entry-point-header-renderer, ' +
              '.watch-below-the-player, ytm-companion-slot-renderer { display:none!important; height:0!important; }' +
              '#player-container-id, .player-container, #player, ytm-player, .html5-video-player { ' +
              '  position:fixed!important; inset:0!important; top:0!important; left:0!important; ' +
              '  width:100vw!important; height:100vh!important; max-width:none!important; max-height:none!important; ' +
              '  z-index:99999!important; background:#000!important; padding:0!important; margin:0!important; ' +
              '}' +
              'video.video-stream { width:100%!important; height:100%!important; object-fit:contain!important; left:0!important; top:0!important; }';
            document.head.appendChild(s);
          }
          var v = document.querySelector('video');
          if (v && v.paused) {
            try { v.play(); } catch (_) {}
          }
        })();
        """.trimIndent(),
        null
    )
}

/**
 * Smooth 60fps 3D Freeform Floating YouTube Player scoped to the active Room screen (Portrait only):
 * - Pure full-bleed video inside the window box (no YouTube navbar / Open App / comments clutter).
 * - Single WebView instance retained cleanly across FLOATING <-> BUBBLE <-> FRONT_EXPANDED (zero stutter/reload on drag/resize).
 * - Top gold 3D handle bar for free 2D drag, bottom gold L-corner for resize, edge swipe/minimize for compact live Bubble,
 *   and Expand button for a large Front Portrait Player (never Landscape).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RoomYouTubeFloatingPlayer(
    videoId: String,
    mode: YouTubeWindowMode,
    onModeChange: (YouTubeWindowMode) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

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

        val minFloatingWidthDp = 190f
        val maxFloatingWidthDp = (screenWDp - 16f).coerceAtLeast(minFloatingWidthDp + 20f)
        val defaultFloatingWidthDp = (screenWDp * 0.78f).coerceIn(minFloatingWidthDp, maxFloatingWidthDp)

        var floatingWidthDp by remember { mutableFloatStateOf(defaultFloatingWidthDp) }
        var isDragging by remember { mutableStateOf(false) }
        var isResizing by remember { mutableStateOf(false) }
        var bubbleDockedLeft by remember { mutableStateOf(false) }
        var offsetX by remember {
            mutableFloatStateOf(((screenWDp - defaultFloatingWidthDp) * 0.5f) * density.density)
        }
        var offsetY by remember {
            mutableFloatStateOf(with(density) { 104.dp.toPx() })
        }

        val clampedFloatingWidthDp = floatingWidthDp.coerceIn(minFloatingWidthDp, maxFloatingWidthDp)
        val topHeaderDp = 28.dp
        val bottomLipDp = 16.dp

        val targetCardWidthDp = when (mode) {
            YouTubeWindowMode.FLOATING -> clampedFloatingWidthDp.dp
            YouTubeWindowMode.BUBBLE -> 124.dp
            YouTubeWindowMode.FRONT_EXPANDED -> (screenWDp * 0.94f).coerceAtLeast(260f).dp
        }

        val targetVideoWidthDp = when (mode) {
            YouTubeWindowMode.FLOATING -> clampedFloatingWidthDp.dp
            YouTubeWindowMode.BUBBLE -> 72.dp
            YouTubeWindowMode.FRONT_EXPANDED -> (screenWDp * 0.94f).coerceAtLeast(260f).dp
        }

        val targetVideoHeightDp = when (mode) {
            YouTubeWindowMode.FLOATING -> (clampedFloatingWidthDp * 9f / 16f).dp
            YouTubeWindowMode.BUBBLE -> 42.dp
            YouTubeWindowMode.FRONT_EXPANDED -> ((screenWDp * 0.94f) * 9f / 16f).coerceIn(210f, 320f).dp
        }

        val cardTotalHeightPx = with(density) {
            when (mode) {
                YouTubeWindowMode.FLOATING -> (targetVideoHeightDp + topHeaderDp + bottomLipDp).toPx()
                YouTubeWindowMode.BUBBLE -> 48.dp.toPx()
                YouTubeWindowMode.FRONT_EXPANDED -> (targetVideoHeightDp + topHeaderDp + 8.dp).toPx()
            }
        }
        val cardTotalWidthPx = with(density) { targetCardWidthDp.toPx() }

        val minY = with(density) { 44.dp.toPx() }
        val maxY = (screenH - cardTotalHeightPx - with(density) { 74.dp.toPx() }).coerceAtLeast(minY)
        val maxFloatingX = (screenW - cardTotalWidthPx - with(density) { 4.dp.toPx() }).coerceAtLeast(0f)
        val bubbleEdgeMarginPx = with(density) { 8.dp.toPx() }

        val latestScreenW by rememberUpdatedState(screenW)
        val latestMaxY by rememberUpdatedState(maxY)
        val latestMinY by rememberUpdatedState(minY)
        val latestMaxFloatingX by rememberUpdatedState(maxFloatingX)
        val latestCardW by rememberUpdatedState(cardTotalWidthPx)
        val latestMaxWinDp by rememberUpdatedState(maxFloatingWidthDp)

        // Soft backdrop scrim ONLY in FRONT_EXPANDED (tap outside returns smoothly to FLOATING)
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
        }

        val windowShape = when (mode) {
            YouTubeWindowMode.BUBBLE -> RoundedCornerShape(24.dp)
            YouTubeWindowMode.FRONT_EXPANDED -> RoundedCornerShape(20.dp)
            YouTubeWindowMode.FLOATING -> RoundedCornerShape(18.dp)
        }

        Surface(
            modifier = Modifier
                .offset {
                    val rx = when (mode) {
                        YouTubeWindowMode.FLOATING -> {
                            if (isDragging) offsetX else offsetX.coerceIn(with(density) { 4.dp.toPx() }, maxFloatingX)
                        }
                        YouTubeWindowMode.BUBBLE -> {
                            if (isDragging) {
                                offsetX.coerceIn(-20f, screenW - cardTotalWidthPx + 20f)
                            } else if (bubbleDockedLeft) {
                                bubbleEdgeMarginPx
                            } else {
                                (screenW - cardTotalWidthPx - bubbleEdgeMarginPx).coerceAtLeast(bubbleEdgeMarginPx)
                            }
                        }
                        YouTubeWindowMode.FRONT_EXPANDED -> ((screenW - cardTotalWidthPx) * 0.5f).coerceAtLeast(0f)
                    }
                    val ry = when (mode) {
                        YouTubeWindowMode.FLOATING, YouTubeWindowMode.BUBBLE -> offsetY.coerceIn(minY, maxY)
                        YouTubeWindowMode.FRONT_EXPANDED -> ((screenH - cardTotalHeightPx) * 0.38f).coerceAtLeast(minY)
                    }
                    IntOffset(rx.roundToInt(), ry.roundToInt())
                }
                .width(targetCardWidthDp),
            shape = windowShape,
            color = Color(0xF812121A),
            shadowElevation = if (isDragging || isResizing) 30.dp else 22.dp,
            border = BorderStroke(1.3.dp, goldRimBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF262636), Color(0xFF14141D), Color(0xFF0E0E15))
                        )
                    )
            ) {
                // Glossy top 3D rim light
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                )

                // Top 3D Handle Bar (FLOATING & FRONT_EXPANDED)
                if (mode == YouTubeWindowMode.FLOATING || mode == YouTubeWindowMode.FRONT_EXPANDED) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(topHeaderDp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF262433), Color(0xFF161620))
                                )
                            )
                            .then(
                                if (mode == YouTubeWindowMode.FLOATING) {
                                    Modifier.pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { isDragging = true },
                                            onDragEnd = {
                                                isDragging = false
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
                                            onDragCancel = { isDragging = false },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                offsetX = (offsetX + dragAmount.x)
                                                    .coerceIn(-latestCardW * 0.45f, latestScreenW - latestCardW * 0.55f)
                                                offsetY = (offsetY + dragAmount.y).coerceIn(latestMinY, latestMaxY)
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

                        // Center 3D metallic grab bar
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0x88F6E27A), Color(0xFFD4AF37), Color(0x88F6E27A))
                                    )
                                )
                        )

                        // Minimize Bubble, Front Expand / Restore, Close (no Landscape button)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FloatingWindowIconButton(
                                icon = Icons.Rounded.Remove,
                                tint = Color(0xFFE5E7EB),
                                contentDescription = "Minimize to Bubble",
                                onClick = {
                                    bubbleDockedLeft = offsetX + latestCardW * 0.5f < latestScreenW * 0.5f
                                    onModeChange(YouTubeWindowMode.BUBBLE)
                                }
                            )
                            FloatingWindowIconButton(
                                icon = if (mode == YouTubeWindowMode.FRONT_EXPANDED) {
                                    Icons.Rounded.CloseFullscreen
                                } else {
                                    Icons.Rounded.OpenInFull
                                },
                                tint = Color(0xFFF6E27A),
                                contentDescription = "Front Player",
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
                            FloatingWindowIconButton(
                                icon = Icons.Rounded.Close,
                                tint = Color(0xFFFCA5A5),
                                contentDescription = "Close",
                                onClick = onClose
                            )
                        }
                    }
                }

                // Single persistent hardware-accelerated WebView slot (0 reloads on drag/resize/expand)
                Row(
                    modifier = if (mode == YouTubeWindowMode.BUBBLE) {
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = {
                                        isDragging = false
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
                                    onDragCancel = { isDragging = false },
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
                    var fallbackTriggered by remember(videoId) { mutableStateOf(false) }

                    AndroidView(
                        modifier = Modifier
                            .width(targetVideoWidthDp)
                            .height(targetVideoHeightDp)
                            .then(
                                if (mode == YouTubeWindowMode.BUBBLE) {
                                    Modifier.clip(RoundedCornerShape(18.dp))
                                } else {
                                    Modifier
                                }
                            ),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadsImagesAutomatically = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                setBackgroundColor(android.graphics.Color.BLACK)

                                webChromeClient = object : WebChromeClient() {
                                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                        val msg = consoleMessage?.message().orEmpty()
                                        if (!fallbackTriggered && msg.startsWith("ORALIVE_YT_ERR:")) {
                                            fallbackTriggered = true
                                            // Uploader blocked iframe embed (101/150/153): fall back once to clean pure-video watch mode.
                                            post {
                                                loadUrl("https://m.youtube.com/watch?v=$videoId")
                                            }
                                        }
                                        return super.onConsoleMessage(consoleMessage)
                                    }

                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        // Stay cleanly in Portrait Front Expanded instead of rotating Landscape.
                                        callback?.onCustomViewHidden()
                                        onModeChange(YouTubeWindowMode.FRONT_EXPANDED)
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url?.toString().orEmpty()
                                        if (url.isBlank()) return false
                                        // Allow initial video player/embed frames; block external app/Open App links.
                                        val isAllowedPlayerFrame =
                                            url.startsWith("https://www.youtube.com/embed/") ||
                                                url.startsWith("https://www.youtube-nocookie.com/embed/") ||
                                                url.startsWith("https://accounts.google.com/") ||
                                                (fallbackTriggered && url.contains("youtube.com/watch"))
                                        return !isAllowedPlayerFrame
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (url != null && url.contains("m.youtube.com/watch")) {
                                            injectWatchPagePureVideoCss(view)
                                            view?.postDelayed({ injectWatchPagePureVideoCss(view) }, 450L)
                                        }
                                    }
                                }

                                tag = videoId
                                loadDataWithBaseURL(
                                    "https://www.youtube.com",
                                    buildFullBleedYouTubeHtml(videoId),
                                    "text/html",
                                    "utf-8",
                                    null
                                )
                            }
                        },
                        update = { webView ->
                            // Only reload when videoId actually changes — NEVER reload during drag/resize/expand!
                            if (webView.tag != videoId) {
                                fallbackTriggered = false
                                webView.tag = videoId
                                webView.loadDataWithBaseURL(
                                    "https://www.youtube.com",
                                    buildFullBleedYouTubeHtml(videoId),
                                    "text/html",
                                    "utf-8",
                                    null
                                )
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

                // Bottom 3D Corner Resize Strip (FLOATING)
                if (mode == YouTubeWindowMode.FLOATING) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bottomLipDp)
                            .background(Color(0xFF14141D))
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "⇆ Drag to resize",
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
            .background(Color.White.copy(alpha = 0.09f))
            .border(0.6.dp, Color.White.copy(alpha = 0.16f), CircleShape)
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
