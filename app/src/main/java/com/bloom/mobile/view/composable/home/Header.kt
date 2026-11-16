
package com.bloom.mobile.view.composable.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R


// -----------------------------------------------------
// HEADER GLOBAL
// Componente compartilhado entre todas as telas
// -----------------------------------------------------

@Composable
fun HeaderGlobal(
    modifier: Modifier = Modifier,
    altura: Dp = 144.dp,
    onPerfilClick: () -> Unit = {},
    onAcessoRapidoClick: () -> Unit = {},
    onSosClick: () -> Unit = {}

) {

    BoxWithConstraints(

        modifier = modifier
            .fillMaxWidth()
            .height(altura)

    ) {

        // ---------------------------------------------
        // DIMENSÕES RESPONSIVAS
        // ---------------------------------------------

        val tamanhoPerfil = (maxWidth * 0.22f)
            .coerceIn(60.dp, 94.dp)

        val tamanhoAcessoRapido = (maxWidth * 0.19f)
            .coerceIn(58.dp, 88.dp)

        val larguraSos = (maxWidth * 0.33f)
            .coerceIn(124.dp, 210.dp)

        val alturaSos = (altura * 0.58f)
            .coerceIn(64.dp, 86.dp)


        // ---------------------------------------------
        // BACKGROUND
        // ---------------------------------------------

        Image(

            painter = painterResource(
                id = R.drawable.background_start_screen
            ),

            contentDescription = null,

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxSize()
                .blur(10.dp)

        )


        // Sobreposição de cores
        Box(

            modifier = Modifier
                .fillMaxSize()
                .background(

                    Brush.horizontalGradient(

                        colors = listOf(
                            Color(0x55313E16),
                            Color(0x22B98A40),
                            Color(0x44F2A35E)
                        )

                    )

                )

        )


        // ---------------------------------------------
        // CONTEÚDO DA HEADER
        // ---------------------------------------------

        Box(

            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)

        ) {

            // PERFIL
            ImagemPerfil(

                tamanho = tamanhoPerfil,

                modifier = Modifier
                    .align(Alignment.CenterStart),

                onClick = onPerfilClick

            )


            // ACESSO RÁPIDO
            ImagemAcessoRapido(

                tamanho = tamanhoAcessoRapido,

                modifier = Modifier
                    .align(Alignment.Center),

                onClick = onAcessoRapidoClick

            )


            // SOS
            ImagemSos(

                largura = larguraSos,

                altura = alturaSos,

                modifier = Modifier
                    .align(Alignment.CenterEnd),

                onClick = onSosClick

            )

        }

    }

}


// -----------------------------------------------------
// COMPONENTE: IMAGEM DE PERFIL
// -----------------------------------------------------

@Composable
private fun ImagemPerfil(

    tamanho: Dp,

    modifier: Modifier = Modifier,

    onClick: () -> Unit

) {

    Box(

        modifier = modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(Color(0xFFD6CBB0))
            .border(
                width = 3.dp,
                color = Color(0xFFD6CBB0),
                shape = CircleShape
            )
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(5.dp)

    ) {

        Image(

            painter = painterResource(
                id = R.drawable.perfil
            ),

            contentDescription = "Perfil do usuário",

            contentScale = ContentScale.Crop,

            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)

        )

    }

}


// -----------------------------------------------------
// COMPONENTE: ACESSO RÁPIDO
// -----------------------------------------------------

@Composable
private fun ImagemAcessoRapido(

    tamanho: Dp,

    modifier: Modifier = Modifier,

    onClick: () -> Unit

) {

    Box(

        modifier = modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(Color(0xD9F3E7D0))
            .border(
                width = 2.dp,
                color = Color(0x66FFFFFF),
                shape = CircleShape
            )
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),

        contentAlignment = Alignment.Center

    ) {

        Image(

            painter = painterResource(
                id = R.drawable.acesso_rapido
            ),

            contentDescription = "Acesso rápido",

            contentScale = ContentScale.Fit,

            modifier = Modifier
                .fillMaxSize(0.55f)

        )

    }

}


// -----------------------------------------------------
// COMPONENTE: SOS
// -----------------------------------------------------

@Composable
private fun ImagemSos(

    largura: Dp,

    altura: Dp,

    modifier: Modifier = Modifier,

    onClick: () -> Unit

) {

    Box(

        modifier = modifier
            .width(largura)
            .height(altura)
            .clip(CircleShape)
            .background(Color(0xFFF36F72))
            .border(
                width = 4.dp,
                color = Color(0xFFE99A85),
                shape = CircleShape
            )
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 10.dp),

        contentAlignment = Alignment.Center

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.Center

        ) {

            // Imagem do ícone SOS
            Image(

                painter = painterResource(
                    id = R.drawable.sos
                ),

                contentDescription = "Ícone de emergência",

                contentScale = ContentScale.Fit,

                modifier = Modifier
                    .size(altura * 0.53f)

            )


            Spacer(
                modifier = Modifier.width(6.dp)
            )


            // Texto SOS
            Text(

                text = "SOS",

                fontSize = (altura.value * 0.32f).sp,

                fontWeight = FontWeight.Bold,

                color = Color(0xFFFFF5E7),

                letterSpacing = 0.3.sp,

                maxLines = 1

            )

        }

    }

}
