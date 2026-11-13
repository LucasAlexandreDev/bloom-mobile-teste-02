
/*
    Arquivo: Button.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente de botão reutilizável do Bloom.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.bloom.mobile.R


/* =========================================================
   BOTÃO BLOOM
   - Degradê verde.
   - Planta à esquerda.
   - Texto centralizado.
   - Seta à direita.
   ========================================================= */

@Composable
fun ButtonBloom(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formatoBotao = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .clip(formatoBotao)

            /* FUNDO DEGRADÊ */

            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF91AE62),
                        Color(0xFF527D43)
                    )
                )
            )

            /* BORDA */

            .border(
                width = 1.dp,
                color = Color(0xFFB5CA83),
                shape = formatoBotao
            )

            /* CLIQUE */

            .clickable {
                onClick()
            }
    ) {

        /* PLANTA À ESQUERDA */

        Image(
            painter = painterResource(
                id = R.drawable.button_start_folha
            ),

            contentDescription = null,

            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 28.dp)
                .size(25.dp)
        )

        /* TEXTO CENTRALIZADO */

        Text(
            text = texto,
            color = Color(0xFFFFF5DF),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,

            modifier = Modifier.align(Alignment.Center)
        )

        /* SETA À DIREITA */

        Image(
            painter = painterResource(
                id = R.drawable.seta_button
            ),

            contentDescription = null,

            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 25.dp)
                .size(35.dp)
        )
    }
}
