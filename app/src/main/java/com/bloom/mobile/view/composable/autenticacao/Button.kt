/*
    Arquivo: Button.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Botão principal das telas de autenticação
 */

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R

/**
 * @param texto Texto mostrado no centro do botão (ex.: "Entrar").
 * @param onClick Ação executada ao tocar no botão.
 * @param modifier Quem usa o botão define a largura (ex.: fillMaxWidth()).
 */
@Composable
fun BloomButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Formato com cantos totalmente arredondados.
    val formato = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .height(56.dp)
            .clip(formato)
            .background(colorResource(R.color.login_button), formato)
            .border(1.dp, colorResource(R.color.button_border), formato)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ícone da folha (decorativo, sem descrição).
        Image(
            painter = painterResource(id = R.drawable.button_start_folha),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )

        // Texto no meio: weight(1f) ocupa o espaço livre entre os dois ícones.
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = colorResource(R.color.button_text),
            textAlign = TextAlign.Center
        )

        // Ícone da seta.
        Image(
            painter = painterResource(id = R.drawable.button_start_seta),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
    }
}