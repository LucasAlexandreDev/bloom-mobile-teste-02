/*
    Arquivo: CardHome.kt
    Autor: Lucas Alexandre da Silva
    Data: 26/11/2026
    Descrição: Componente de boas-vindas da Home que integra o CardSessao dinâmico
               com o nome do usuário logado e a ilustração da capivara ao lado direito.
*/
package com.bloom.mobile.view.screen.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.home.CardSessao

@Composable
fun CardHome(
    nomeUsuario: String,
    modifier: Modifier = Modifier,
    subtitulo: String = "Que bom ter você aqui.",
    @DrawableRes capivaraResId: Int = R.drawable.capivara_home,
    @DrawableRes plantaMaiorResId: Int = R.drawable.planta_maior,
    @DrawableRes plantaMediaResId: Int = R.drawable.planta_media,
    @DrawableRes plantaMenorResId: Int = R.drawable.planta_menor
) {
    // Extrai o primeiro nome limpo para manter o layout compacto e acolhedor
    val primeiroNome = nomeUsuario
        .trim()
        .substringBefore(" ")
        .ifEmpty { "Estudante" }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card da sessão à esquerda ocupando o espaço proporcional
        CardSessao(
            titulo = "Eai $primeiroNome!",
            subtitulo = subtitulo,
            cardHeight = 104.dp,
            plantaMaiorResId = plantaMaiorResId,
            plantaMediaResId = plantaMediaResId,
            plantaMenorResId = plantaMenorResId,
            modifier = Modifier.weight(1f)
        )

        // Capivara ao lado direito do card
        Image(
            painter = painterResource(id = capivaraResId),
            contentDescription = "Mascote Capivara Bloom",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(106.dp)
                .height(118.dp)
        )
    }
}