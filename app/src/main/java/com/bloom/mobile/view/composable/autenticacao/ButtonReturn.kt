/*
    Arquivo: ButtonReturn.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente reutilizável do botão de voltar.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R


/* =========================================================
   BOTÃO DE VOLTAR
   - Formato circular.
   - Fundo verde translúcido.
   - Utiliza imagem personalizada do Bloom.
   - Permite reutilização em diferentes telas.
   ========================================================= */

@Composable
fun ButtonReturn(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color(0xAA526348))
            .border(
                width = 1.5.dp,
                color = Color(0xFF91B77A),
                shape = CircleShape
            )
            .clickable {
                onClick()
            },

        contentAlignment = Alignment.Center
    ) {

        /* IMAGEM DA SETA PARA VOLTAR */

        Image(
            painter = painterResource(
                id = R.drawable.seta_return
            ),

            contentDescription = "Voltar",

            modifier = Modifier.size(35.dp)
        )
    }
}
