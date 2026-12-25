package com.spandan.naklon.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.spandan.naklon.ui.theme.NaklonBlack
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary
import kotlinx.coroutines.delay

/**
 * Opening splash screen over pure `#000000`.
 *
 * - If `android/app/src/main/res/raw/splash.mp4` is bundled, it plays once muted with a slight
 *   scale crop (`1.08x`) to hide any bottom-right watermark, then crossfades into the app.
 * - Otherwise, it plays a native Compose Canvas stroke-draw + offset-shadow animation of the
 *   signature Naklon "N" mark.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val splashResId = remember(context) {
        context.resources.getIdentifier("splash", "raw", context.packageName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NaklonBlack),
        contentAlignment = Alignment.Center
    ) {
        if (splashResId != 0) {
            VideoSplash(
                videoUri = Uri.parse("android.resource://${context.packageName}/$splashResId"),
                onFinished = onFinished
            )
        } else {
            CanvasLogoSplash(onFinished = onFinished)
        }
    }
}

@Composable
private fun VideoSplash(
    videoUri: Uri,
    onFinished: () -> Unit
) {
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1.08f
                scaleY = 1.08f
            },
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(videoUri)
                setOnPreparedListener { mp ->
                    mp.setVolume(0f, 0f)
                    mp.isLooping = false
                    start()
                }
                setOnCompletionListener { onFinished() }
                setOnErrorListener { _, _, _ ->
                    onFinished()
                    true
                }
            }
        }
    )
}

@Composable
private fun CanvasLogoSplash(
    onFinished: () -> Unit
) {
    val strokeProgress = remember { Animatable(0f) }
    val shadowAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        strokeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
        shadowAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
        delay(260)
        onFinished()
    }

    Canvas(
        modifier = Modifier
            .size(180.dp)
            .alpha(1f)
    ) {
        val w = size.width
        val h = size.height

        // Stylized angular "N" path inspired by the signature Naklon mark
        val nPath = Path().apply {
            moveTo(w * 0.08f, h * 0.42f)
            lineTo(w * 0.64f, h * 0.34f)
            lineTo(w * 0.28f, h * 0.72f)
            lineTo(w * 0.20f, h * 0.62f)
            moveTo(w * 0.64f, h * 0.34f)
            lineTo(w * 0.54f, h * 0.72f)
            lineTo(w * 0.92f, h * 0.24f)
        }

        // Offset slate shadow layer
        if (shadowAlpha.value > 0f) {
            withTransform({
                translate(left = w * 0.045f, top = h * 0.045f)
            }) {
                drawPath(
                    path = nPath,
                    color = NaklonTextMuted.copy(alpha = 0.55f * shadowAlpha.value),
                    style = Stroke(
                        width = w * 0.065f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Primary stroke-draw animation
        val segment = Path()
        val pm = PathMeasure()
        pm.setPath(nPath, false)
        var total = 0f
        do {
            total += pm.length
        } while (pm.nextContour())

        val targetDist = total * strokeProgress.value
        pm.setPath(nPath, false)
        var consumed = 0f
        do {
            val len = pm.length
            if (consumed >= targetDist) break
            val stop = (targetDist - consumed).coerceAtMost(len)
            pm.getSegment(0f, stop, segment, true)
            consumed += len
        } while (pm.nextContour())

        drawPath(
            path = segment,
            color = NaklonTextPrimary,
            style = Stroke(
                width = w * 0.055f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
