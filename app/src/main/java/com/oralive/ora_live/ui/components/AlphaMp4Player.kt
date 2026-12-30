package com.oralive.ora_live.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AlphaMp4Layout {
    NONE,
    LEFT_ALPHA_RIGHT_RGB,
    LEFT_RGB_RIGHT_ALPHA
}

/**
 * Auto-detects side-by-side alpha-matte MP4 videos (e.g. Left = Grayscale Alpha Mask, Right = RGB)
 * and renders/extracts thumbnails with true transparency.
 */
object AlphaMp4Detector {
    private val layoutCache = ConcurrentHashMap<String, AlphaMp4Layout>()

    suspend fun detectLayout(
        context: Context,
        playableSource: String,
        isAssetSource: Boolean
    ): AlphaMp4Layout {
        val cacheKey = "$isAssetSource|$playableSource"
        layoutCache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            layoutCache[cacheKey]?.let { return@withContext it }
            val retriever = MediaMetadataRetriever()
            val detected = try {
                if (isAssetSource) {
                    context.assets.openFd(playableSource).use { afd ->
                        retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                } else {
                    retriever.setDataSource(playableSource)
                }
                val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                val sampleTimes = if (durationMs > 600L) {
                    listOf((durationMs * 1000L) / 3L, (durationMs * 1000L) / 2L)
                } else {
                    listOf(150_000L, 0L)
                }

                var result = AlphaMp4Layout.NONE
                for (tUs in sampleTimes) {
                    val frame = retriever.getFrameAtTime(tUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: continue
                    result = classifyFrame(frame)
                    frame.recycle()
                    if (result != AlphaMp4Layout.NONE) break
                }
                result
            } catch (_: Throwable) {
                AlphaMp4Layout.NONE
            } finally {
                runCatching { retriever.release() }
            }

            if (layoutCache.size > 128) {
                layoutCache.clear()
            }
            layoutCache[cacheKey] = detected
            detected
        }
    }

    fun classifyFrame(frame: Bitmap): AlphaMp4Layout {
        val w = frame.width
        val h = frame.height
        if (w < 16 || h < 8) return AlphaMp4Layout.NONE

        val sw = 128
        val sh = 64
        val scaled = if (w == sw && h == sh) {
            frame
        } else {
            Bitmap.createScaledBitmap(frame, sw, sh, false)
        }
        val pixels = IntArray(sw * sh)
        scaled.getPixels(pixels, 0, sw, 0, 0, sw, sh)
        if (scaled !== frame) scaled.recycle()

        var leftSatSum = 0.0
        var leftCount = 0
        var leftGrayCount = 0

        var rightSatSum = 0.0
        var rightCount = 0
        var rightGrayCount = 0

        for (y in 4 until (sh - 4) step 2) {
            val rowOffset = y * sw
            for (x in 4 until 60 step 2) {
                val c = pixels[rowOffset + x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val sat = max(r, max(g, b)) - min(r, min(g, b))
                leftSatSum += sat
                if (sat <= 14) leftGrayCount++
                leftCount++
            }
            for (x in 68 until (sw - 4) step 2) {
                val c = pixels[rowOffset + x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val sat = max(r, max(g, b)) - min(r, min(g, b))
                rightSatSum += sat
                if (sat <= 14) rightGrayCount++
                rightCount++
            }
        }

        if (leftCount == 0 || rightCount == 0) return AlphaMp4Layout.NONE
        val leftSat = leftSatSum / leftCount
        val rightSat = rightSatSum / rightCount
        val leftGrayPct = leftGrayCount.toFloat() / leftCount
        val rightGrayPct = rightGrayCount.toFloat() / rightCount

        return when {
            leftSat <= 14.0 && leftGrayPct >= 0.85f && rightSat >= 16.0 && rightSat >= leftSat * 1.5 -> {
                AlphaMp4Layout.LEFT_ALPHA_RIGHT_RGB
            }
            rightSat <= 14.0 && rightGrayPct >= 0.85f && leftSat >= 16.0 && leftSat >= rightSat * 1.5 -> {
                AlphaMp4Layout.LEFT_RGB_RIGHT_ALPHA
            }
            else -> AlphaMp4Layout.NONE
        }
    }

    /**
     * Composites a crisp transparent RGBA thumbnail from a side-by-side alpha video frame.
     */
    fun extractTransparentThumb(rawFrame: Bitmap, layout: AlphaMp4Layout): Bitmap {
        if (layout == AlphaMp4Layout.NONE || rawFrame.width < 4) return rawFrame
        val halfW = (rawFrame.width / 2).coerceAtLeast(1)
        val rawH = rawFrame.height.coerceAtLeast(1)
        val scale = if (max(halfW, rawH) > 256) 256f / max(halfW, rawH).toFloat() else 1f
        val outW = (halfW * scale).roundToInt().coerceAtLeast(1)
        val outH = (rawH * scale).roundToInt().coerceAtLeast(1)

        val scaledFull = Bitmap.createScaledBitmap(rawFrame, outW * 2, outH, true)
        val fullPixels = IntArray(outW * 2 * outH)
        scaledFull.getPixels(fullPixels, 0, outW * 2, 0, 0, outW * 2, outH)
        if (scaledFull !== rawFrame) scaledFull.recycle()

        val outPixels = IntArray(outW * outH)
        val alphaOnLeft = layout == AlphaMp4Layout.LEFT_ALPHA_RIGHT_RGB
        val stride = outW * 2

        for (y in 0 until outH) {
            val srcRow = y * stride
            val dstRow = y * outW
            for (x in 0 until outW) {
                val alphaPx = if (alphaOnLeft) fullPixels[srcRow + x] else fullPixels[srcRow + outW + x]
                val colorPx = if (alphaOnLeft) fullPixels[srcRow + outW + x] else fullPixels[srcRow + x]
                val luma = (alphaPx shr 16) and 0xFF
                val cleanAlpha = if (luma < 8) 0 else luma
                outPixels[dstRow + x] = (cleanAlpha shl 24) or (colorPx and 0x00FFFFFF)
            }
        }
        return Bitmap.createBitmap(outPixels, outW, outH, Bitmap.Config.ARGB_8888)
    }
}

private const val TAG_ALPHA_MP4 = "AlphaMp4Player"
private const val EGL_OPENGL_ES2_BIT = 4
private const val EGL_CONTEXT_CLIENT_VERSION = 0x3098

private const val ALPHA_VERTEX_SHADER = """
    attribute vec4 aPosition;
    attribute vec2 aTexCoord;
    varying vec2 vRawTexCoord;
    void main() {
        gl_Position = aPosition;
        vRawTexCoord = aTexCoord;
    }
"""

private const val ALPHA_FRAGMENT_SHADER = """
    #extension GL_OES_EGL_image_external : require
    precision mediump float;
    uniform samplerExternalOES uTexture;
    uniform mat4 uTexMatrix;
    uniform int uAlphaMode;
    varying vec2 vRawTexCoord;

    vec2 mapTex(vec2 uv) {
        return (uTexMatrix * vec4(uv, 0.0, 1.0)).xy;
    }

    void main() {
        float clampedX = clamp(vRawTexCoord.x, 0.002, 0.998);
        vec2 colorUv;
        vec2 alphaUv;
        if (uAlphaMode == 1) {
            alphaUv = vec2(clampedX * 0.5, vRawTexCoord.y);
            colorUv = vec2(0.5 + clampedX * 0.5, vRawTexCoord.y);
        } else {
            colorUv = vec2(clampedX * 0.5, vRawTexCoord.y);
            alphaUv = vec2(0.5 + clampedX * 0.5, vRawTexCoord.y);
        }
        vec4 color = texture2D(uTexture, mapTex(colorUv));
        vec4 mask = texture2D(uTexture, mapTex(alphaUv));
        float a = smoothstep(0.03, 0.96, clamp(mask.r, 0.0, 1.0));
        gl_FragColor = vec4(color.rgb * a, a);
    }
"""

private val QUAD_COORDS = floatArrayOf(
    -1f, -1f,
    1f, -1f,
    -1f, 1f,
    1f, 1f
)

private val QUAD_TEX_COORDS = floatArrayOf(
    0f, 0f,
    1f, 0f,
    0f, 1f,
    1f, 1f
)

private class AlphaGlController(
    private val context: Context,
    private val playableSource: String,
    private val isAssetSource: Boolean,
    private val alphaLayout: AlphaMp4Layout,
    private val onVideoAspect: (Float) -> Unit,
    private val onFinished: () -> Unit,
    private val onError: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val disposed = AtomicBoolean(false)
    private val startedMedia = AtomicBoolean(false)

    private var glThread: HandlerThread? = null
    private var glHandler: Handler? = null

    private var egl: EGL10? = null
    private var eglDisplay: EGLDisplay = EGL10.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL10.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL10.EGL_NO_SURFACE

    private var programId = 0
    private var videoTexId = 0
    private var videoSurfaceTexture: SurfaceTexture? = null
    private var videoSurface: Surface? = null
    private var mediaPlayer: MediaPlayer? = null

    private var viewportW = 1
    private var viewportH = 1
    private val texMatrix = FloatArray(16)

    private val vertexBuf: FloatBuffer = ByteBuffer.allocateDirect(QUAD_COORDS.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(QUAD_COORDS)
            position(0)
        }
    private val texBuf: FloatBuffer = ByteBuffer.allocateDirect(QUAD_TEX_COORDS.size * 4)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(QUAD_TEX_COORDS)
            position(0)
        }

    fun attach(viewTexture: SurfaceTexture, width: Int, height: Int) {
        if (disposed.get()) return
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        val thread = HandlerThread("AlphaMp4GL-${System.nanoTime()}").apply { start() }
        val handler = Handler(thread.looper)
        glThread = thread
        glHandler = handler
        handler.post { initGlAndPlayer(viewTexture) }
    }

    fun updateSize(width: Int, height: Int) {
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        glHandler?.post {
            if (!disposed.get() && eglDisplay !== EGL10.EGL_NO_DISPLAY) {
                GLES20.glViewport(0, 0, viewportW, viewportH)
            }
        }
    }

    fun release() {
        if (!disposed.compareAndSet(false, true)) return
        val mp = mediaPlayer
        mediaPlayer = null
        mainHandler.post {
            try { mp?.stop() } catch (_: Throwable) {}
            try { mp?.release() } catch (_: Throwable) {}
        }
        val handler = glHandler
        val thread = glThread
        glHandler = null
        glThread = null
        if (handler != null) {
            handler.post {
                destroyGlResources()
                thread?.quitSafely()
            }
        } else {
            thread?.quitSafely()
        }
    }

    private fun initGlAndPlayer(viewTexture: SurfaceTexture) {
        if (disposed.get()) return
        try {
            val eglInst = EGLContext.getEGL() as EGL10
            egl = eglInst
            val display = eglInst.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            eglDisplay = display
            val version = IntArray(2)
            eglInst.eglInitialize(display, version)

            val configSpec = intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, EGL_OPENGL_ES2_BIT,
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 8,
                EGL10.EGL_DEPTH_SIZE, 0,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfig = IntArray(1)
            eglInst.eglChooseConfig(display, configSpec, configs, 1, numConfig)
            val cfg = configs[0] ?: throw IllegalStateException("No RGBA8888 EGLConfig")

            val ctxAttribs = intArrayOf(EGL_CONTEXT_CLIENT_VERSION, 2, EGL10.EGL_NONE)
            val ctx = eglInst.eglCreateContext(display, cfg, EGL10.EGL_NO_CONTEXT, ctxAttribs)
            eglContext = ctx
            val surface = eglInst.eglCreateWindowSurface(display, cfg, viewTexture, null)
            eglSurface = surface

            if (!eglInst.eglMakeCurrent(display, surface, surface, ctx)) {
                throw IllegalStateException("eglMakeCurrent failed")
            }

            programId = createProgram(ALPHA_VERTEX_SHADER, ALPHA_FRAGMENT_SHADER)
            if (programId == 0) throw IllegalStateException("Shader compile failed")

            val textures = IntArray(1)
            GLES20.glGenTextures(1, textures, 0)
            videoTexId = textures[0]
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTexId)
            GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR.toFloat())
            GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR.toFloat())
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

            GLES20.glViewport(0, 0, viewportW, viewportH)
            GLES20.glClearColor(0f, 0f, 0f, 0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            eglInst.eglSwapBuffers(display, surface)

            val st = SurfaceTexture(videoTexId)
            videoSurfaceTexture = st
            val handler = glHandler
            st.setOnFrameAvailableListener({
                handler?.post { renderFrame() }
            }, handler)

            val outSurface = Surface(st)
            videoSurface = outSurface
            mainHandler.post { startMediaPlayer(outSurface) }
        } catch (t: Throwable) {
            Log.e(TAG_ALPHA_MP4, "GL init failed for $playableSource", t)
            mainHandler.post { onError(t.message ?: "GL init failed") }
        }
    }

    private fun startMediaPlayer(surface: Surface) {
        if (disposed.get() || !startedMedia.compareAndSet(false, true)) return
        try {
            val mp = MediaPlayer()
            mediaPlayer = mp
            mp.setSurface(surface)
            mp.isLooping = false
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val inVoiceRoute = am != null &&
                (am.mode == AudioManager.MODE_IN_COMMUNICATION || am.mode == AudioManager.MODE_IN_CALL) &&
                am.isSpeakerphoneOn
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(
                        if (inVoiceRoute) AudioAttributes.USAGE_VOICE_COMMUNICATION
                        else AudioAttributes.USAGE_MEDIA
                    )
                    .build()
            )
            if (isAssetSource) {
                context.assets.openFd(playableSource).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
            } else {
                mp.setDataSource(playableSource)
            }
            mp.setOnVideoSizeChangedListener { _, vw, vh ->
                if (!disposed.get() && vw > 0 && vh > 0) {
                    onVideoAspect((vw.toFloat() / 2f) / vh.toFloat())
                }
            }
            mp.setOnPreparedListener { readyMp ->
                if (disposed.get() || mediaPlayer !== readyMp) {
                    try { readyMp.stop() } catch (_: Throwable) {}
                    try { readyMp.release() } catch (_: Throwable) {}
                    return@setOnPreparedListener
                }
                readyMp.setVolume(1f, 1f)
                val vw = readyMp.videoWidth
                val vh = readyMp.videoHeight
                if (vw > 0 && vh > 0) {
                    onVideoAspect((vw.toFloat() / 2f) / vh.toFloat())
                }
                readyMp.start()
            }
            mp.setOnCompletionListener {
                if (!disposed.get()) onFinished()
            }
            mp.setOnErrorListener { _, what, extra ->
                Log.e(TAG_ALPHA_MP4, "Alpha MediaPlayer error $what/$extra ($playableSource)")
                if (!disposed.get()) onError("MediaPlayer error $what/$extra")
                true
            }
            mp.prepareAsync()
        } catch (t: Throwable) {
            Log.e(TAG_ALPHA_MP4, "Alpha MediaPlayer start failed for $playableSource", t)
            if (!disposed.get()) onError(t.message ?: "MediaPlayer failed")
        }
    }

    private fun renderFrame() {
        if (disposed.get()) return
        val eglInst = egl ?: return
        val st = videoSurfaceTexture ?: return
        if (eglDisplay === EGL10.EGL_NO_DISPLAY || eglSurface === EGL10.EGL_NO_SURFACE) return

        try {
            st.updateTexImage()
            st.getTransformMatrix(texMatrix)

            GLES20.glViewport(0, 0, viewportW, viewportH)
            GLES20.glClearColor(0f, 0f, 0f, 0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glDisable(GLES20.GL_BLEND)

            GLES20.glUseProgram(programId)
            val aPos = GLES20.glGetAttribLocation(programId, "aPosition")
            val aTex = GLES20.glGetAttribLocation(programId, "aTexCoord")
            val uTex = GLES20.glGetUniformLocation(programId, "uTexture")
            val uMat = GLES20.glGetUniformLocation(programId, "uTexMatrix")
            val uMode = GLES20.glGetUniformLocation(programId, "uAlphaMode")

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTexId)
            GLES20.glUniform1i(uTex, 0)
            GLES20.glUniformMatrix4fv(uMat, 1, false, texMatrix, 0)
            GLES20.glUniform1i(
                uMode,
                if (alphaLayout == AlphaMp4Layout.LEFT_ALPHA_RIGHT_RGB) 1 else 2
            )

            vertexBuf.position(0)
            GLES20.glEnableVertexAttribArray(aPos)
            GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 0, vertexBuf)

            texBuf.position(0)
            GLES20.glEnableVertexAttribArray(aTex)
            GLES20.glVertexAttribPointer(aTex, 2, GLES20.GL_FLOAT, false, 0, texBuf)

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            GLES20.glDisableVertexAttribArray(aPos)
            GLES20.glDisableVertexAttribArray(aTex)
            eglInst.eglSwapBuffers(eglDisplay, eglSurface)
        } catch (_: Throwable) {
            // Frame can arrive while tearing down.
        }
    }

    private fun destroyGlResources() {
        runCatching { videoSurfaceTexture?.setOnFrameAvailableListener(null) }
        runCatching { videoSurface?.release() }
        runCatching { videoSurfaceTexture?.release() }
        videoSurface = null
        videoSurfaceTexture = null

        val eglInst = egl
        if (eglInst != null && eglDisplay !== EGL10.EGL_NO_DISPLAY) {
            runCatching {
                eglInst.eglMakeCurrent(eglDisplay, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
            }
            if (programId != 0) runCatching { GLES20.glDeleteProgram(programId) }
            if (videoTexId != 0) runCatching { GLES20.glDeleteTextures(1, intArrayOf(videoTexId), 0) }
            if (eglSurface !== EGL10.EGL_NO_SURFACE) runCatching { eglInst.eglDestroySurface(eglDisplay, eglSurface) }
            if (eglContext !== EGL10.EGL_NO_CONTEXT) runCatching { eglInst.eglDestroyContext(eglDisplay, eglContext) }
            runCatching { eglInst.eglTerminate(eglDisplay) }
        }
        programId = 0
        videoTexId = 0
        eglSurface = EGL10.EGL_NO_SURFACE
        eglContext = EGL10.EGL_NO_CONTEXT
        eglDisplay = EGL10.EGL_NO_DISPLAY
        egl = null
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG_ALPHA_MP4, "Shader error: ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    private fun createProgram(vsSrc: String, fsSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSrc)
        if (vs == 0 || fs == 0) return 0
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val link = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, link, 0)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        if (link[0] == 0) {
            GLES20.glDeleteProgram(program)
            return 0
        }
        return program
    }
}

/**
 * Renders a side-by-side alpha-matte MP4 video with a completely transparent background
 * using OpenGL ES 2.0 on a non-opaque TextureView (safe with all Compose UI z-orders).
 */
@Composable
fun AlphaMp4TextureView(
    context: Context,
    playableSource: String,
    isAssetSource: Boolean,
    alphaLayout: AlphaMp4Layout,
    modifier: Modifier = Modifier,
    onFinished: (() -> Unit)? = null,
    onError: ((String) -> Unit)? = null
) {
    var singleAspectRatio by remember(playableSource) { mutableStateOf<Float?>(null) }
    val controller = remember(playableSource, isAssetSource, alphaLayout) {
        AlphaGlController(
            context = context.applicationContext,
            playableSource = playableSource,
            isAssetSource = isAssetSource,
            alphaLayout = alphaLayout,
            onVideoAspect = { ratio ->
                if (ratio > 0f) singleAspectRatio = ratio
            },
            onFinished = { onFinished?.invoke() },
            onError = { err -> onError?.invoke(err) }
        )
    }

    DisposableEffect(controller) {
        onDispose { controller.release() }
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val ratio = singleAspectRatio
        val viewModifier = if (ratio != null && ratio > 0f && maxWidth.value > 0f && maxHeight.value > 0f) {
            val containerRatio = maxWidth.value / maxHeight.value
            if (containerRatio > ratio) {
                Modifier.height(maxHeight).width(maxHeight * ratio)
            } else {
                Modifier.width(maxWidth).height(maxWidth / ratio)
            }
        } else {
            Modifier.fillMaxSize()
        }

        AndroidView(
            modifier = viewModifier,
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                            controller.attach(st, w, h)
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
                            controller.updateSize(w, h)
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            controller.release()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    }
                }
            }
        )
    }
}
