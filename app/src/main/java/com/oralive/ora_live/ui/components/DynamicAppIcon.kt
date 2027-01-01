package com.oralive.ora_live.ui.components

import android.net.Uri
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.oralive.ora_live.data.AppIconPackManager
import java.io.File

/**
 * Renders an app icon from private hidden local storage (`AppIconPackManager`) when installed
 * from Cloudflare R2 `app icon/`, with seamless fallback to the default vector/drawable icon.
 * Never re-fetches from Cloudflare during normal rendering.
 */
@Composable
fun DynamicAppIcon(
    slot: String,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    fallbackIcon: ImageVector? = null,
    @DrawableRes fallbackRes: Int? = null,
    applyTintToCustomIcon: Boolean = false
) {
    val context = LocalContext.current
    val rev = AppIconPackManager.revision
    val installed = remember(slot, rev) {
        AppIconPackManager.resolveInstalledIcon(slot)
    }

    if (installed != null) {
        val localFile = remember(installed.filePath) { File(installed.filePath) }
        val ext = installed.ext.lowercase()
        when (ext) {
            "svga" -> {
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    SvgaFrameView(
                        svgaSource = Uri.fromFile(localFile).toString(),
                        loops = 0,
                        scaleType = ImageView.ScaleType.FIT_CENTER,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            else -> {
                val request = remember(installed.filePath, ext) {
                    ImageRequest.Builder(context)
                        .data(localFile)
                        .apply {
                            if (ext == "svg") {
                                decoderFactory(SvgDecoder.Factory())
                            }
                        }
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = request,
                    imageLoader = remember(context) { AuraFrameImageLoader.get(context) },
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    colorFilter = if (applyTintToCustomIcon) ColorFilter.tint(tint) else null,
                    modifier = modifier
                )
            }
        }
    } else if (fallbackIcon != null) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    } else if (fallbackRes != null) {
        Icon(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}
