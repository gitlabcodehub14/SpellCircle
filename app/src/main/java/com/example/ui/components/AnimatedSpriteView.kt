package com.example.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Displays a cropped animated GIF sprite from `assets/` on Android 9+ (API 28+)
 * using native [AnimatedImageDrawable], seamlessly falling back to the matching
 * high-resolution still [fallbackRes] drawable on older API levels or if absent.
 */
@Composable
fun AnimatedSpriteView(
    assetGifPath: String?,
    @DrawableRes fallbackRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    scaleType: ImageView.ScaleType = ImageView.ScaleType.CENTER_CROP,
) {
    val context = LocalContext.current
    val animatedDrawable: Drawable? = remember(assetGifPath) {
        if (assetGifPath.isNullOrBlank() || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            null
        } else {
            runCatching {
                val source = ImageDecoder.createSource(context.assets, assetGifPath)
                ImageDecoder.decodeDrawable(source).also { drawable ->
                    if (drawable is AnimatedImageDrawable) {
                        drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                        drawable.start()
                    }
                }
            }.getOrNull()
        }
    }

    if (animatedDrawable != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        AndroidView(
            factory = { ctx ->
                ImageView(ctx).apply {
                    this.scaleType = scaleType
                    this.contentDescription = contentDescription
                    setImageDrawable(animatedDrawable)
                    if (animatedDrawable is AnimatedImageDrawable) animatedDrawable.start()
                }
            },
            update = { view ->
                view.scaleType = scaleType
                view.contentDescription = contentDescription
                if (view.drawable !== animatedDrawable) {
                    view.setImageDrawable(animatedDrawable)
                }
                if (animatedDrawable is AnimatedImageDrawable && !animatedDrawable.isRunning) {
                    animatedDrawable.start()
                }
            },
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = when (scaleType) {
                ImageView.ScaleType.FIT_CENTER -> ContentScale.Fit
                else -> ContentScale.Crop
            },
            modifier = modifier,
        )
    }
}
