
/*
    Arquivo: RadiusNumeros.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente de entrada do código numérico
                para recuperação de senha.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/* =========================================================
   COMPONENTE DE CÓDIGO NUMÉRICO

   - Apresenta quatro campos individuais.
   - Aceita somente números.
   - Anima o contorno ao inserir um número.
   - Começa com um ponto verde.
   - Preenche o contorno em sentido horário.
   - Mantém o contorno preenchido após a animação.
   - Remove o ponto ao concluir a volta.
   - Permite personalizar a duração da animação.
   ========================================================= */

@Composable
fun RadiusNumeros(
    valor: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier,

    // Duração da animação em milissegundos.
    duracaoAnimacaoMs: Int = 2000
) {

    /* MANTÉM SOMENTE OS NÚMEROS */

    val codigo = valor
        .filter { it.isDigit() }
        .take(4)


    /* DURAÇÃO DA ANIMAÇÃO */

    val duracao = duracaoAnimacaoMs.coerceAtLeast(1)


    /* CAMPO DE DIGITAÇÃO */

    BasicTextField(
        value = codigo,

        onValueChange = { novoValor ->

            onValorChange(
                novoValor
                    .filter { it.isDigit() }
                    .take(4)
            )
        },

        modifier = modifier
            .fillMaxWidth(),

        singleLine = true,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),

        textStyle = TextStyle(
            color = Color.Transparent,
            fontSize = 1.sp
        ),

        cursorBrush = SolidColor(Color.Transparent),


        /* ORGANIZA OS QUATRO CAMPOS */

        decorationBox = { innerTextField ->

            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp),

                    horizontalArrangement = Arrangement.SpaceBetween,

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    repeat(4) { indice ->

                        val preenchido = indice < codigo.length


                        /* =================================
                           ANIMAÇÃO DO PREENCHIMENTO
                           ================================= */

                        val progresso = animateFloatAsState(

                            targetValue = if (preenchido) 1f else 0f,

                            animationSpec = tween(
                                durationMillis = duracao,
                                easing = LinearEasing
                            ),

                            label = "AnimacaoContorno$indice"
                        )


                        /* CONTAINER INDIVIDUAL */

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 5.dp)
                                .height(86.dp)
                                .clip(
                                    RoundedCornerShape(24.dp)
                                )
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xAA526348),
                                            Color(0xAA374432)
                                        )
                                    )
                                ),

                            contentAlignment = Alignment.Center
                        ) {


                            /* =================================
                               CONTORNO ANIMADO
                               ================================= */

                            Canvas(
                                modifier = Modifier.fillMaxSize()
                            ) {

                                val espessura = 2.5.dp.toPx()

                                val margem = espessura / 2f

                                val esquerda = margem
                                val topo = margem

                                val direita = size.width - margem
                                val base = size.height - margem

                                val raio = minOf(
                                    24.dp.toPx(),
                                    size.height / 2f
                                )

                                val centroX = size.width / 2f


                                /* CAMINHO DO CONTORNO

                                   Começa no centro superior
                                   e percorre em sentido horário.
                                */

                                val caminho = Path().apply {

                                    moveTo(centroX, topo)

                                    // Parte superior direita.
                                    lineTo(direita - raio, topo)

                                    // Canto superior direito.
                                    quadraticTo(
                                        direita,
                                        topo,
                                        direita,
                                        topo + raio
                                    )

                                    // Lateral direita.
                                    lineTo(
                                        direita,
                                        base - raio
                                    )

                                    // Canto inferior direito.
                                    quadraticTo(
                                        direita,
                                        base,
                                        direita - raio,
                                        base
                                    )

                                    // Base.
                                    lineTo(
                                        esquerda + raio,
                                        base
                                    )

                                    // Canto inferior esquerdo.
                                    quadraticTo(
                                        esquerda,
                                        base,
                                        esquerda,
                                        base - raio
                                    )

                                    // Lateral esquerda.
                                    lineTo(
                                        esquerda,
                                        topo + raio
                                    )

                                    // Canto superior esquerdo.
                                    quadraticTo(
                                        esquerda,
                                        topo,
                                        esquerda + raio,
                                        topo
                                    )

                                    // Finaliza na posição inicial.
                                    lineTo(centroX, topo)
                                }


                                /* MEDE O CONTORNO */

                                val medidor = PathMeasure().apply {
                                    setPath(caminho, false)
                                }


                                /* CONTORNO BASE */

                                drawPath(
                                    path = caminho,

                                    color = Color.White.copy(
                                        alpha = 0.18f
                                    ),

                                    style = Stroke(
                                        width = 1.dp.toPx()
                                    )
                                )


                                /* CALCULA O PREENCHIMENTO */

                                val distancia = (
                                        medidor.length * progresso.value
                                        ).coerceIn(
                                        0f,
                                        medidor.length
                                    )


                                /* CRIA O CAMINHO PREENCHIDO */

                                val caminhoPreenchido = Path()

                                medidor.getSegment(
                                    startDistance = 0f,
                                    stopDistance = distancia,
                                    destination = caminhoPreenchido,
                                    startWithMoveTo = true
                                )


                                /* DESENHA A ANIMAÇÃO */

                                if (progresso.value > 0f) {

                                    val posicao = medidor.getPosition(
                                        distancia
                                    )


                                    /* SOMBRA VERDE */

                                    if (distancia > 0f) {

                                        drawPath(
                                            path = caminhoPreenchido,

                                            color = Color(0xFF91B77A)
                                                .copy(alpha = 0.28f),

                                            style = Stroke(
                                                width = 7.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        )
                                    }


                                    /* LINHA VERDE PRINCIPAL */

                                    drawPath(
                                        path = caminhoPreenchido,

                                        color = Color(0xFF91B77A),

                                        style = Stroke(
                                            width = espessura,
                                            cap = StrokeCap.Round
                                        )
                                    )


                                    /* =================================
                                       PONTO E BRILHO ANIMADOS

                                       - Aparecem durante o percurso.
                                       - Desaparecem ao completar a volta.
                                       ================================= */

                                    if (progresso.value < 0.999f) {

                                        /* BRILHO DO PONTO */

                                        drawCircle(
                                            color = Color(0xFF91B77A)
                                                .copy(alpha = 0.35f),

                                            radius = 7.dp.toPx(),

                                            center = posicao
                                        )


                                        /* PONTO VERDE PRINCIPAL */

                                        drawCircle(
                                            color = Color(0xFFD4E7B8),

                                            radius = 3.5.dp.toPx(),

                                            center = posicao
                                        )
                                    }
                                }
                            }


                            /* =================================
                               NÚMERO DIGITADO
                               ================================= */

                            if (preenchido) {

                                Text(
                                    text = codigo[indice].toString(),

                                    color = Color(0xFFFFF4DD),

                                    fontSize = 30.sp,

                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }


                /* CAMPO REAL DE DIGITAÇÃO */

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    innerTextField()
                }
            }
        }
    )
}
