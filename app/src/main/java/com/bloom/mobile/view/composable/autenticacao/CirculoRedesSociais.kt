/*
    Arquivo: CirculoRedesSociais.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente reutilizável dos botões
                de autenticação com Google e Facebook.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable

import com.bloom.mobile.R


/* =========================================================
   CÍRCULOS DAS REDES SOCIAIS
   - Exibe os ícones do Google e Facebook.
   - Cada círculo possui sua própria ação.
   - Permite reutilização em diferentes telas.
   ========================================================= */

@Composable
fun CirculoRedesSociais(
    onGoogleClick: () -> Unit = {},
    onFacebookClick: () -> Unit = {}
) {

    Row(
        horizontalArrangement = Arrangement.spacedBy(30.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {


        /* GOOGLE */

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xAA354534))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.12f),
                    CircleShape
                )
                .clickable {
                    onGoogleClick()
                },

            contentAlignment = Alignment.Center
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.login_google
                ),

                contentDescription = "Google",

                modifier = Modifier.size(50.dp)
            )
        }


        /* FACEBOOK */

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xAA354534))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.12f),
                    CircleShape
                )
                .clickable {
                    onFacebookClick()
                },

            contentAlignment = Alignment.Center
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.login_facebook
                ),

                contentDescription = "Facebook",

                modifier = Modifier.size(34.dp)
            )
        }
    }
}
