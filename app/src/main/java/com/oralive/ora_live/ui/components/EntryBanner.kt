package com.oralive.ora_live.ui.components

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

object EntryBanner {

    fun show(
        activity: Activity,
        userName: String,
        userPhoto: Bitmap?,
        level: Int,
        vip: Int
    ) {
        activity.runOnUiThread {
            val root = activity.findViewById<FrameLayout>(android.R.id.content) ?: return@runOnUiThread
            val density = activity.resources.displayMetrics.density

            fun dp(value: Int): Int = (value * density).toInt()

            val banner = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(4), dp(8), dp(4))
                setBackgroundColor(Color.TRANSPARENT)
            }

            val photo = ImageView(activity).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageBitmap(userPhoto)
            }

            banner.addView(
                photo,
                LinearLayout.LayoutParams(dp(48), dp(48))
            )

            val name = TextView(activity).apply {
                text = "  Lv.$level  $userName  VIP$vip"
                textSize = 17f
                setTextColor(Color.YELLOW)
                setTypeface(typeface, Typeface.BOLD)
                setBackgroundColor(Color.TRANSPARENT)
                setShadowLayer(3f, 1f, 1f, Color.BLACK)
            }

            banner.addView(name)

            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
            params.topMargin = dp(130)

            root.addView(banner, params)

            banner.translationX = -root.width.toFloat()
            banner.alpha = 0f

            banner.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(400)
                .start()

            banner.postDelayed({
                banner.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction {
                        runCatching { root.removeView(banner) }
                    }
                    .start()
            }, 3000)
        }
    }
}
