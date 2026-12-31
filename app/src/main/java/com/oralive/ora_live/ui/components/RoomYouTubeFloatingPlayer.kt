package com.oralive.ora_live.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.oralive.ora_live.data.CloudflareR2Uploader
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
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

private fun ytEmbedWorkerUrl(videoId: String): String =
    "${CloudflareR2Uploader.DEFAULT_WORKER_URL}/yt-embed?v=$videoId"

/**
 * Shared WebView setup for all in-app YouTube pages (player + search).
 * Uses a normal Chrome mobile user agent (without the "; wv" WebView marker that
 * YouTube sometimes rejects) and enables cookies so YouTube pages and embeds load properly.
 */
internal fun configureYouTubeWebView(view: WebView, context: Context) {
    val rawUa = runCatching { WebSettings.getDefaultUserAgent(context) }.getOrDefault("")
    val cleanUa = rawUa
        .replace("; wv", "")
        .replace(Regex(" Version/[0-9.]+"), "")
        .trim()
        .ifBlank {
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        }
    view.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        loadsImagesAutomatically = true
        mediaPlaybackRequiresUserGesture = false
        useWideViewPort = false
        loadWithOverviewMode = false
        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        javaScriptCanOpenWindowsAutomatically = false
        cacheMode = WebSettings.LOAD_DEFAULT
        userAgentString = cleanUa
    }
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(view, true)
    }
}

/**
 * A WebView that still sends every touch to YouTube untouched, but also reports a clean
 * single tap in the middle of the video. The player uses that tap to hide/show its own
 * top & bottom controls, giving a pure full-bleed video while playing.
 */
private class TapAwareWebView(context: Context) : WebView(context) {
    var onCenterTap: (() -> Unit)? = null

    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var moved = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                downTime = SystemClock.uptimeMillis()
                moved = false
            }
            MotionEvent.ACTION_MOVE -> {
                val slop = 18f * resources.displayMetrics.density
                if (kotlin.math.abs(event.x - downX) > slop ||
                    kotlin.math.abs(event.y - downY) > slop
                ) {
                    moved = true
                }
            }
            MotionEvent.ACTION_UP -> {
                val duration = SystemClock.uptimeMillis() - downTime
                val w = width.toFloat().coerceAtLeast(1f)
                val h = height.toFloat().coerceAtLeast(1f)
                val nx = event.x / w
                val ny = event.y / h
                val inMiddle = nx in 0.15f..0.85f && ny in 0.15f..0.82f
                if (!moved && duration <= 350L && inMiddle) {
                    onCenterTap?.invoke()
                }
            }
            MotionEvent.ACTION_CANCEL -> moved = true
        }
        return super.onTouchEvent(event)
    }
}

private fun applyYouTubeVolume(webView: WebView?, percent: Float) {
    val vol = percent.coerceIn(0f, 100f).roundToInt()
    val js = """
        (function() {
          var v = $vol;
          window.__oraYtVolume = v;
          var f = document.querySelector('iframe');
          if (f && f.contentWindow) {
            try {
              f.contentWindow.postMessage(JSON.stringify({event:'command', func:'setVolume', args:[v]}), '*');
              f.contentWindow.postMessage(JSON.stringify({event:'command', func: v > 0 ? 'unMute' : 'mute', args:[]}), '*');
              f.contentWindow.postMessage(JSON.stringify({event:'listening', id:'ora-volume'}), '*');
            } catch (_) {}
          }
          try {
            var videos = document.querySelectorAll('video');
            for (var i = 0; i < videos.length; i++) {
              videos[i].volume = v / 100;
              videos[i].muted = v === 0;
            }
          } catch (_) {}
        })();
    """.trimIndent()
    webView?.evaluateJavascript(js, null)
}

private fun injectSafeWatchCleanCss(webView: WebView?) {
    webView?.evaluateJavascript(
        """
        (function() {
          var meta = document.querySelector('meta[name="viewport"]');
          if (!meta) {
            meta = document.createElement('meta');
            meta.name = 'viewport';
            document.head.appendChild(meta);
          }
          meta.content = 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no';
          var styleId = 'ora-yt-clean-watch';
          if (!document.getElementById(styleId)) {
            var s = document.createElement('style');
            s.id = styleId;
            s.textContent =
              'html, body { margin:0!important; padding:0!important; width:100%!important; height:100%!important; background:#000!important; overflow:hidden!important; }' +
              'ytm-mobile-topbar-renderer, header, .mobile-topbar-header, ytm-pivot-bar-renderer, ytm-promoted-sparkles-web-renderer, ' +
              '.watch-below-the-player, ytm-single-column-watch-next-results-renderer, ' +
              'ytm-slim-video-information-renderer, ytm-slim-video-action-bar-renderer, ' +
              'ytm-video-metadata-carousel-renderer, ytm-item-section-renderer, #below, ' +
              'ytd-mini-guide-renderer, #guide, .related-chips-slot-wrapper { display:none!important; height:0!important; }' +
              'ytm-app, ytm-watch, .page-container { margin:0!important; padding:0!important; width:100%!important; height:100%!important; min-width:0!important; background:#000!important; }' +
              '#player-container-id, .player-container, ytm-player, .player-size, #player, #movie_player, .html5-video-player, .html5-video-container { ' +
              '  position:fixed!important; left:0!important; top:0!important; right:0!important; bottom:0!important; ' +
              '  width:100%!important; height:100%!important; max-width:100%!important; max-height:100%!important; ' +
              '  margin:0!important; padding:0!important; transform:none!important; ' +
              '}' +
              'video.video-stream { position:absolute!important; left:0!important; top:0!important; width:100%!important; height:100%!important; object-fit:contain!important; }';
            document.head.appendChild(s);
          }
          try { window.dispatchEvent(new Event('resize')); } catch (_) {}
          var v = document.querySelector('video');
          if (v) {
            try {
              v.volume = typeof window.__oraYtVolume === 'number' ? window.__oraYtVolume / 100 : 1;
              v.muted = false;
              if (v.paused) v.play();
            } catch (_) {}
          }
        })();
        """.trimIndent(),
        null
    )
}

/**
 * Floating 3D YouTube Window (Portrait only) for the Room screen:
 * - Single remembered WebView per videoId with empty AndroidView update = {} (zero reload/pause on tap or recomposition).
 * - Drag strictly on top header bar; video Box has zero clickable/pointerInput/overlay so taps go straight to YouTube.
 * - Full-bleed responsive 16:9 HTML iframe with zero padding/margin/offset and scrollbars disabled.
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
    val context = LocalContext.current
    val density = LocalDensity.current

    var volumePercent by remember { mutableFloatStateOf(100f) }
    val chromeVisibleState = remember(videoId) { mutableStateOf(true) }
    var showPlayerChrome by chromeVisibleState
    val rememberedWebView = remember(videoId) {
        var watchFallbackTriggered = false
        var workerPageFinished = false
        TapAwareWebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            configureYouTubeWebView(this, context)
            setBackgroundColor(android.graphics.Color.BLACK)

            fun fallbackToWatchPage() {
                if (watchFallbackTriggered) return
                watchFallbackTriggered = true
                post {
                    loadUrl("https://m.youtube.com/watch?v=$videoId")
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    val msg = consoleMessage?.message().orEmpty()
                    if (msg.startsWith("ORALIVE_YT_ERR:")) {
                        fallbackToWatchPage()
                    }
                    return super.onConsoleMessage(consoleMessage)
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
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
                    return !(url.startsWith("http://", true) || url.startsWith("https://", true))
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        fallbackToWatchPage()
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?
                ) {
                    super.onReceivedHttpError(view, request, errorResponse)
                    if (request?.isForMainFrame == true) {
                        fallbackToWatchPage()
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (url != null && url.contains("/yt-embed")) {
                        workerPageFinished = true
                    }
                    if (url != null && url.contains("youtube.com/watch")) {
                        injectSafeWatchCleanCss(view)
                        view?.postDelayed({ injectSafeWatchCleanCss(view) }, 450L)
                        view?.postDelayed({ injectSafeWatchCleanCss(view) }, 1200L)
                    }
                    applyYouTubeVolume(view, volumePercent)
                    view?.postDelayed({ applyYouTubeVolume(view, volumePercent) }, 500L)
                    view?.postDelayed({ applyYouTubeVolume(view, volumePercent) }, 1400L)
                    view?.postDelayed({ applyYouTubeVolume(view, volumePercent) }, 2800L)
                }
            }
            loadUrl(ytEmbedWorkerUrl(videoId))
            // If the embed page never finishes (network/YouTube API issue), switch to watch page.
            postDelayed({
                if (!workerPageFinished && !watchFallbackTriggered) {
                    fallbackToWatchPage()
                }
            }, 12000L)
        }
    }

    // Tap in the middle of the video to hide/show all player side controls (volume, expand, close).
    // Every touch is still forwarded to YouTube, so play/pause/seek work normally.
    rememberedWebView.onCenterTap = {
        if (mode != YouTubeWindowMode.BUBBLE) {
            chromeVisibleState.value = !chromeVisibleState.value
        }
    }

    DisposableEffect(rememberedWebView) {
        onDispose {
            runCatching {
                (rememberedWebView.parent as? ViewGroup)?.removeView(rememberedWebView)
                rememberedWebView.stopLoading()
                rememberedWebView.loadUrl("about:blank")
                rememberedWebView.clearHistory()
                rememberedWebView.removeAllViews()
                rememberedWebView.destroy()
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

        val minFloatingWidthDp = 190f
        val maxFloatingWidthDp = (screenWDp - 16f).coerceAtLeast(minFloatingWidthDp + 20f)
        val defaultFloatingWidthDp = (screenWDp * 0.80f).coerceIn(minFloatingWidthDp, maxFloatingWidthDp)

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
        val showSideChrome = showPlayerChrome && mode != YouTubeWindowMode.BUBBLE
        val topHeaderDp = if (showSideChrome) 28.dp else 0.dp
        val bottomLipDp = if (showSideChrome) 44.dp else 0.dp
        val bubbleVideoWidthDp = 74.dp

        val targetCardWidthDp = when (mode) {
            YouTubeWindowMode.FLOATING -> clampedFloatingWidthDp.dp
            YouTubeWindowMode.BUBBLE -> 132.dp
            YouTubeWindowMode.FRONT_EXPANDED -> (screenWDp * 0.94f).coerceAtLeast(260f).dp
        }

        val cardTotalHeightPx = with(density) {
            when (mode) {
                YouTubeWindowMode.FLOATING -> (clampedFloatingWidthDp * 9f / 16f).dp.toPx() + topHeaderDp.toPx() + bottomLipDp.toPx()
                YouTubeWindowMode.BUBBLE -> 46.dp.toPx()
                YouTubeWindowMode.FRONT_EXPANDED -> ((screenWDp * 0.94f) * 9f / 16f).dp.toPx() + topHeaderDp.toPx() + bottomLipDp.toPx()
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

        Column(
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
                .width(targetCardWidthDp)
        ) {
            // Top Header Patti — drag ONLY here (hidden when tapping video middle)
            if (showSideChrome) {
                val topCapShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topHeaderDp)
                        .clip(topCapShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF282638), Color(0xFF161620))
                            )
                        )
                        .border(BorderStroke(1.1.dp, goldRimBrush), topCapShape)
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

            // Player Box — strict 16:9 aspectRatio, ZERO clickable/pointerInput/overlay, WebView fills 100%
            Row(
                modifier = if (mode == YouTubeWindowMode.BUBBLE) {
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xF812121A), RoundedCornerShape(22.dp))
                        .border(BorderStroke(1.1.dp, goldRimBrush), RoundedCornerShape(22.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                } else {
                    Modifier.fillMaxWidth()
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = (if (mode == YouTubeWindowMode.BUBBLE) {
                        Modifier.width(bubbleVideoWidthDp)
                    } else {
                        Modifier.fillMaxWidth()
                    })
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            (rememberedWebView.parent as? ViewGroup)?.removeView(rememberedWebView)
                            rememberedWebView
                        },
                        update = {}
                    )
                }

                if (mode == YouTubeWindowMode.BUBBLE) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = {
                                        isDragging = false
                                        val center = offsetX + 66f * density.density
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
                                            offsetX = if (bubbleDockedLeft) bubbleEdgeMarginPx else latestScreenW - 138f * density.density
                                        }
                                        offsetX = (offsetX + dragAmount.x).coerceIn(0f, latestScreenW - 80f)
                                        offsetY = (offsetY + dragAmount.y).coerceIn(latestMinY, latestMaxY)
                                    }
                                )
                            }
                            .padding(start = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
            }

            // Bottom Volume + Resize Strip (below 16:9 Box) — hidden with side controls
            if (mode == YouTubeWindowMode.FLOATING && showPlayerChrome) {
                val bottomCapShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bottomLipDp)
                        .clip(bottomCapShape)
                        .background(Color(0xFF14141D))
                        .border(BorderStroke(1.1.dp, goldRimBrush), bottomCapShape)
                        .padding(start = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YouTubeVolumeControls(
                        volumePercent = volumePercent,
                        onVolumeChange = { newValue ->
                            volumePercent = newValue
                            applyYouTubeVolume(rememberedWebView, newValue)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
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
                            },
                        contentAlignment = Alignment.Center
                    ) {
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
            } else if (mode == YouTubeWindowMode.FRONT_EXPANDED && showPlayerChrome) {
                val bottomCapShape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bottomLipDp)
                        .clip(bottomCapShape)
                        .background(Color(0xFF14141D))
                        .border(BorderStroke(1.1.dp, goldRimBrush), bottomCapShape)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YouTubeVolumeControls(
                        volumePercent = volumePercent,
                        onVolumeChange = { newValue ->
                            volumePercent = newValue
                            applyYouTubeVolume(rememberedWebView, newValue)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeVolumeControls(
    volumePercent: Float,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .clickable {
                    onVolumeChange(if (volumePercent > 0f) 0f else 100f)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (volumePercent <= 0f) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                contentDescription = if (volumePercent <= 0f) "Unmute YouTube" else "Mute YouTube",
                tint = Color(0xFFF6E27A),
                modifier = Modifier.size(14.dp)
            )
        }
        Slider(
            value = volumePercent,
            onValueChange = onVolumeChange,
            valueRange = 0f..100f,
            modifier = Modifier
                .weight(1f)
                .height(26.dp)
        )
        Text(
            text = "${volumePercent.roundToInt()}%",
            color = Color(0xFFE5E7EB),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(30.dp)
        )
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
