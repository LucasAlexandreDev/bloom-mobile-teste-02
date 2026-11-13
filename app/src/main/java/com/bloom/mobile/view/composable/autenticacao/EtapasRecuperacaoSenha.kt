
/*
    Arquivo: EtapasRecuperacaoSenha.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente reutilizável e animado dos indicadores
                das etapas de recuperação de senha do Bloom.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.unit.dp

import kotlinx.coroutines.launch


/* =========================================================
   ETAPAS DA RECUPERAÇÃO DE SENHA

   - Apresenta três indicadores circulares.
   - Preenche as bolinhas do centro para fora.
   - Esvazia as bolinhas de fora para dentro.
   - Controla a animação conforme a etapa atual.
   - Permite identificar quando o usuário está voltando.
   ========================================================= */

@Composable
fun EtapasRecuperacaoSenha(
    etapaAtual: Int,
    voltando: Boolean = false,
    modifier: Modifier = Modifier
) {

    /* LIMITA A ETAPA ENTRE 1 E 3 */

    val etapa = etapaAtual.coerceIn(1, 3)


    /* =====================================================
       ESTADOS DAS ANIMAÇÕES

       Cada bolinha possui sua própria animação.

       Avançando:
       - Mantém as etapas anteriores preenchidas.
       - Prepara a etapa atual para ser preenchida.

       Voltando:
       - Mantém a etapa atual preenchida inicialmente.
       - Prepara a etapa seguinte para esvaziar.
       ===================================================== */

    val progressoEtapas = remember(etapa, voltando) {

        List(3) { indice ->

            val numeroEtapa = indice + 1

            val progressoInicial = if (voltando) {

                // Ao voltar, começa com a etapa anterior
                // ainda preenchida para executar o inverso.

                if (numeroEtapa <= etapa + 1) {
                    1f
                } else {
                    0f
                }

            } else {

                // Ao avançar, mantém somente as etapas
                // anteriores preenchidas inicialmente.

                if (numeroEtapa < etapa) {
                    1f
                } else {
                    0f
                }
            }

            Animatable(progressoInicial)
        }
    }


    /* =====================================================
       CONTROLA AS ANIMAÇÕES

       - Avançando: preenche a etapa atual.
       - Voltando: esvazia a etapa anterior.
       ===================================================== */

    LaunchedEffect(etapa, voltando) {

        progressoEtapas.forEachIndexed { indice, progresso ->

            launch {

                val numeroEtapa = indice + 1

                val valorFinal = if (numeroEtapa <= etapa) {
                    1f
                } else {
                    0f
                }

                progresso.animateTo(
                    targetValue = valorFinal,

                    animationSpec = tween(
                        durationMillis = 750,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }


    /* =====================================================
       EXIBIÇÃO DOS TRÊS INDICADORES
       ===================================================== */

    Row(
        modifier = modifier,

        horizontalArrangement = Arrangement.spacedBy(16.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        progressoEtapas.forEach { progresso ->

            Canvas(
                modifier = Modifier.size(20.dp)
            ) {

                val raio = size.minDimension / 2f


                /* FUNDO DA BOLINHA */

                drawCircle(
                    color = Color(0x665B7154),
                    radius = raio
                )


                /* PREENCHIMENTO ANIMADO */

                drawCircle(
                    color = Color(0xFF91B77A),

                    radius = raio * progresso.value
                )


                /* BORDA SUTIL */

                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),

                    radius = raio,

                    style = Stroke(
                        width = 1.dp.toPx()
                    )
                )
            }
        }
    }
}
