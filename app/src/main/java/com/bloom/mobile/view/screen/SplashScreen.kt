/*
    Arquivo  : SplashScreen.kt
    Autor    : Lucas Alexandre da Silva
    Descrição: Tela de inicialização do Bloom com reprodução de vídeo
*/

package com.bloom.mobile.view.screen

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.view.animation.DecelerateInterpolator
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bloom.mobile.R
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

// Tempo de reprodução do vídeo (6 segundos)
private const val DURACAO_VIDEO_MS = 6000L

// Tempo da transição entre o poster e o primeiro quadro do vídeo
private const val TEMPO_FADE_POSTER_MS = 850L


@OptIn(UnstableApi::class)
@Composable
fun SplashScreen(
    onAnimationFinished: () -> Unit
) {

    val context = LocalContext.current
    val applicationContext = context.applicationContext

    // Mantém a função de navegação atualizada
    val callbackAtualizado = rememberUpdatedState(onAnimationFinished)

    // Guarda a referência do poster exibido sobre o vídeo
    val posterReferencia = remember {
        AtomicReference<ImageView?>(null)
    }

    // Impede que a animação do poster seja executada mais de uma vez
    val posterRemovido = remember {
        AtomicBoolean(false)
    }

    // ---| Configuração do ExoPlayer |---

    val exoPlayer = remember(applicationContext) {
        ExoPlayer.Builder(applicationContext).build()
    }

    // ---| Exibição da Splash Screen |---

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.splash_background))
    ) {

        // Reprodução do vídeo com o poster sobreposto
        AndroidView(
            factory = { ctx ->

                // Carrega o layout que contém o PlayerView e a imagem inicial
                val layout = LayoutInflater.from(ctx).inflate(
                    R.layout.splash_player_view,
                    FrameLayout(ctx),
                    false
                ) as FrameLayout

                // Recupera os componentes do layout
                val playerView = layout.findViewById<PlayerView>(
                    R.id.splashPlayerView
                )

                val posterView = layout.findViewById<ImageView>(
                    R.id.splashPoster
                )

                // Guarda a referência para remover o poster após o primeiro quadro
                posterReferencia.set(posterView)

                // Garante que o poster comece totalmente visível
                posterView.alpha = 1f
                posterView.visibility = View.VISIBLE

                // Conecta o player à visualização
                playerView.player = exoPlayer

                layout
            },

            modifier = Modifier.fillMaxSize(),

            update = { layout ->

                // Mantém o player conectado à visualização
                val playerView = layout.findViewById<PlayerView>(
                    R.id.splashPlayerView
                )

                if (playerView.player !== exoPlayer) {
                    playerView.player = exoPlayer
                }
            }
        )
    }

    // ---| Controle da reprodução |---

    DisposableEffect(exoPlayer) {

        // Impede que a navegação seja chamada mais de uma vez
        var navegacaoRealizada = false

        // Função responsável por finalizar a Splash Screen
        fun finalizarSplash() {

            if (!navegacaoRealizada) {

                navegacaoRealizada = true

                callbackAtualizado.value.invoke()
            }
        }

        // Observa os acontecimentos da reprodução
        val listener = object : Player.Listener {

            override fun onRenderedFirstFrame() {

                // Recupera o poster exibido sobre o vídeo
                val poster = posterReferencia.get()

                // Remove o poster somente uma vez
                if (poster != null && posterRemovido.compareAndSet(false, true)) {

                    poster.post {

                        // Faz a imagem desaparecer suavemente
                        poster.animate()
                            .cancel()

                        poster.animate()
                            .alpha(0f)
                            .setDuration(TEMPO_FADE_POSTER_MS)
                            .setInterpolator(DecelerateInterpolator())
                            .withEndAction {
                                poster.visibility = View.GONE
                            }
                            .start()
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {

                // Identifica o término dos seis segundos de reprodução
                if (playbackState == Player.STATE_ENDED) {
                    finalizarSplash()
                }
            }

            override fun onPlayerError(error: PlaybackException) {

                // Evita que o aplicativo fique preso caso ocorra uma falha
                finalizarSplash()
            }
        }

        // Registra o observador antes de iniciar a reprodução
        exoPlayer.addListener(listener)

        // Localiza o vídeo na pasta res/raw
        val videoUri = Uri.parse(
            "android.resource://${applicationContext.packageName}/${R.raw.bloom_splash}"
        )

        // Define o limite de reprodução em seis segundos
        val configuracaoCorte = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(0L)
            .setEndPositionMs(DURACAO_VIDEO_MS)
            .build()

        // Configura o vídeo com o limite de reprodução
        val mediaItem = MediaItem.Builder()
            .setUri(videoUri)
            .setClippingConfiguration(configuracaoCorte)
            .build()

        // Prepara e inicia a reprodução
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.repeatMode = Player.REPEAT_MODE_OFF
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true

        onDispose {

            // Remove o observador
            exoPlayer.removeListener(listener)

            // Cancela uma possível animação do poster
            posterReferencia.get()?.animate()?.cancel()

            // Limpa a referência da imagem
            posterReferencia.set(null)

            // Libera os recursos do player
            exoPlayer.release()
        }
    }
}
