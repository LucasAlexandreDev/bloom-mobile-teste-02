package com.bloom.mobile.view.screen.autenticacao


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Typeface
import com.bloom.mobile.view.composable.organizar.MoodCarouselSelector
import android.graphics.Color as AndroidColor

import kotlinx.coroutines.delay


/* =========================================================
   TELA INICIAL
   ========================================================= */

@Composable
fun StartScreen(
    onStartClick: () -> Unit = {}
) {

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        /* DIMENSÕES DA TELA */

        val larguraTela = this.maxWidth
        val alturaTela = this.maxHeight

        /* IMAGEM DE FUNDO */

        Image(
            painter = painterResource(
                id = com.bloom.mobile.R.drawable.background_start_screen
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        /* LOGO E TEXTO DE BOAS-VINDAS */

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = alturaTela * 0.20f),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            /* LOGO BLOOM */

            Box(
                modifier = Modifier
                    .width(larguraTela * 0.66f)
                    .height(alturaTela * 0.16f),

                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(
                        id = com.bloom.mobile.R.drawable.logo_bloom_start_screen
                    ),
                    contentDescription = "Logo Bloom",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 2.4f
                            scaleY = 2.4f
                        }
                )
            }

            /* TEXTO ANIMADO */

            Spacer(modifier = Modifier.height(0.dp))

            TextoAnimado(
                modifier = Modifier
                    .width(larguraTela * 0.90f)
                    .height(110.dp)
                    .offset(y = (-10).dp)
            )
        }

        /* BOTÃO COMEÇAR E FOLHAS DECORATIVAS */

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 60.dp),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            /* FOLHAS DO LADO ESQUERDO */

            Image(
                painter = painterResource(
                    id = com.bloom.mobile.R.drawable.folhas_start_screen
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(
                    width = 32.dp,
                    height = 46.dp
                )
            )

            Spacer(modifier = Modifier.width(5.dp))

            /* BOTÃO PRINCIPAL */

            ButtonStart(
                onClick = onStartClick,
                modifier = Modifier
                    .width(larguraTela * 0.70f)
                    .height(66.dp)
            )

            Spacer(modifier = Modifier.width(5.dp))

            /* FOLHAS DO LADO DIREITO */

            Image(
                painter = painterResource(
                    id = com.bloom.mobile.R.drawable.folhas_start_screen
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(
                        width = 32.dp,
                        height = 46.dp
                    )
                    .graphicsLayer {
                        scaleX = -1f
                    }
            )
        }
    }
}


/* =========================================================
   TEXTO ANIMADO
   - Exibe uma letra a cada 90 milissegundos.
   - Divide a frase em duas linhas.
   - Desenha as linhas em formato de arco.
   - Centraliza as letras dentro da curva.
   ========================================================= */

@Composable
fun TextoAnimado(
    modifier: Modifier = Modifier
) {

    val primeiraLinha = "Seja bem-vindo ao"
    val segundaLinha = "Bloom!"

    val fraseCompleta = "$primeiraLinha $segundaLinha"

    /* TEXTO QUE SERÁ EXIBIDO GRADUALMENTE */

    val textoVisivel = remember {
        mutableStateOf("")
    }

    /* ANIMAÇÃO LETRA POR LETRA */

    LaunchedEffect(Unit) {

        for (indice in fraseCompleta.indices) {

            textoVisivel.value =
                fraseCompleta.substring(0, indice + 1)

            delay(90)
        }
    }

    /* SEPARAÇÃO DAS DUAS LINHAS */

    val textoPrimeiraLinha = textoVisivel.value
        .take(primeiraLinha.length)

    val textoSegundaLinha = if (
        textoVisivel.value.length > primeiraLinha.length + 1
    ) {
        textoVisivel.value.drop(primeiraLinha.length + 1)
    } else {
        ""
    }

    /* DESENHO DO TEXTO CURVADO */

    Canvas(
        modifier = modifier.graphicsLayer {
            translationY = (-30).dp.toPx()
        }
    ) {

        val largura = size.width

        /* CONFIGURAÇÃO DA FONTE */

        val pintura = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            color = AndroidColor.rgb(
                255,
                246,
                225
            )

            textSize = 24.sp.toPx()

            typeface = Typeface.create(
                "serif",
                Typeface.BOLD
            )

            textAlign = Paint.Align.LEFT

            /* SOMBRA SUAVE NO TEXTO */

            setShadowLayer(
                3f,
                0f,
                2f,
                AndroidColor.argb(65, 0, 0, 0)
            )
        }

        /* FUNÇÃO PARA DESENHAR UMA LINHA EM ARCO */

        fun desenharTextoCurvado(
            texto: String,
            inicioX: Float,
            fimX: Float,
            topo: Float,
            base: Float
        ) {

            if (texto.isEmpty()) return

            val caminho = Path()

            /* CRIA A CURVA DO TEXTO */

            caminho.moveTo(
                inicioX,
                base
            )

            caminho.quadTo(
                (inicioX + fimX) / 2f,
                topo,
                fimX,
                base
            )

            /* MEDE O COMPRIMENTO DA CURVA */

            val medida = PathMeasure(
                caminho,
                false
            )

            /* CALCULA O TAMANHO DO TEXTO */

            val larguraTexto = pintura.measureText(texto)

            /* CENTRALIZA O TEXTO NO CAMINHO */

            val deslocamento = (
                    medida.length - larguraTexto
                    ) / 2f

            /* DESENHA O TEXTO NA CURVA */

            drawContext.canvas.nativeCanvas.drawTextOnPath(
                texto,
                caminho,
                deslocamento.coerceAtLeast(0f),
                0f,
                pintura
            )
        }

        /* PRIMEIRA LINHA: SEJA BEM-VINDO AO */

        desenharTextoCurvado(
            texto = textoPrimeiraLinha,
            inicioX = largura * 0.02f,
            fimX = largura * 0.98f,
            topo = 0.dp.toPx(),
            base = 48.dp.toPx()
        )

        /* SEGUNDA LINHA: BLOOM! */

        desenharTextoCurvado(
            texto = textoSegundaLinha,
            inicioX = largura * 0.25f,
            fimX = largura * 0.75f,
            topo = 40.dp.toPx(),
            base = 75.dp.toPx()
        )
    }
}


/* =========================================================
   BOTÃO COMEÇAR
   - Fundo com degradê verde.
   - Imagem da planta à esquerda.
   - Texto centralizado.
   - Imagem da seta à direita.
   ========================================================= */

@Composable
fun ButtonStart(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formatoBotao = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .clip(formatoBotao)

            /* DEGRADÊ DO BOTÃO */

            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8FA94C),
                        Color(0xFF496C2E)
                    )
                )
            )

            /* BORDA DO BOTÃO */

            .border(
                width = 1.dp,
                color = Color(0xFFB6C77A),
                shape = formatoBotao
            )

            /* AÇÃO DO CLIQUE */

            .clickable {
                onClick()
            }
    ) {

        /* PLANTA À ESQUERDA */

        Image(
            painter = painterResource(
                id = com.bloom.mobile.R.drawable.button_start_folha
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 34.dp)
                .size(
                    width = 30.dp,
                    height = 28.dp
                )
        )

        /* TEXTO CENTRALIZADO */

        Text(
            text = "Começar",
            color = Color(0xFFFFF4D8),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.align(Alignment.Center)
        )

        /* SETA À DIREITA */

        Image(
            painter = painterResource(
                id = com.bloom.mobile.R.drawable.seta_button
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 24.dp)
                .size(35.dp)
        )
    }
}
