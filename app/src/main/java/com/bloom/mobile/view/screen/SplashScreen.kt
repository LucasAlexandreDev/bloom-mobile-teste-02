// app/src/main/java/com/bloom/mobile/view/screen/SplashScreen.kt
package com.bloom.mobile.view.screen

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onAnimationFinished: () -> Unit,
    videoDurationMillis: Long = 3500L
) {
    val context = LocalContext.current
    val alpha = remember { Animatable(1f) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            // Busca o ID do vídeo na pasta res/raw dinamicamente pelo nome
            val rawResId = context.resources.getIdentifier("bloom_splash", "raw", context.packageName)
            val rawUri = Uri.parse("android.resource://${context.packageName}/$rawResId")

            setMediaItem(MediaItem.fromUri(rawUri))
            repeatMode = Player.REPEAT_MODE_OFF
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    LaunchedEffect(key1 = true) {
        delay(videoDurationMillis)

        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 400)
        )

        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alpha.value)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}