
/*
    Arquivo: RecuperarSenha2.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Segunda etapa da recuperação de senha.
                Recebe e valida o código enviado ao e-mail.
*/

package com.bloom.mobile.view.screen.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.bloom.mobile.R

import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.ButtonReturn
import com.bloom.mobile.view.composable.autenticacao.EtapasRecuperacaoSenha
import com.bloom.mobile.view.composable.autenticacao.RadiusNumeros


/* =========================================================
   TELA DE RECUPERAÇÃO DE SENHA - ETAPA 2

   - Exibe o e-mail recebido da primeira etapa.
   - Recebe o código de quatro dígitos.
   - Permite verificar o código informado.
   - Apresenta a segunda etapa da recuperação.
   ========================================================= */

@Composable
fun RecuperarSenha2(
    email: String,
    onVerificarClick: (String, String) -> Unit = { _, _ -> },
    onVoltarClick: () -> Unit = {},
    voltando: Boolean = false,
    duracaoAnimacaoMs: Int = 2000
) {

    /* ESTADO DO CÓDIGO */

    var codigo by rememberSaveable {
        mutableStateOf("")
    }

    var tentouVerificar by rememberSaveable {
        mutableStateOf(false)
    }


    /* VALIDAÇÃO DO CÓDIGO */

    val codigoValido = codigo.length == 4


    /* DIMENSÃO DA TELA */

    val alturaTela = LocalConfiguration.current.screenHeightDp.dp


    /* =====================================================
       ESTRUTURA PRINCIPAL
       ===================================================== */

    Box(
        modifier = Modifier.fillMaxSize()
    ) {


        /* IMAGEM DE FUNDO */

        Image(
            painter = painterResource(
                id = R.drawable.background_login_screen
            ),

            contentDescription = null,

            contentScale = ContentScale.Crop,

            modifier = Modifier.fillMaxSize()
        )


        /* CAMADA ESCURA */

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.08f),
                            Color(0xFF101A10).copy(alpha = 0.35f),
                            Color(0xFF101A10).copy(alpha = 0.90f)
                        )
                    )
                )
        )


        /* =================================================
           CONTEÚDO PRINCIPAL

           - Permite rolagem.
           - Adapta-se ao teclado.
           - Reserva espaço para o botão de voltar.
           ================================================= */

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 100.dp)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 28.dp,
                    end = 28.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            /* ESPAÇO RESERVADO PARA A IMAGEM */

            Spacer(
                modifier = Modifier.height(
                    maxOf(
                        0.dp,
                        alturaTela * 0.38f - 100.dp
                    )
                )
            )


            /* =================================================
               TÍTULO
               ================================================= */

            Text(
                text = "Recupere seu acesso",

                color = Color(0xFFFFF4DD),

                fontSize = 26.sp,

                fontWeight = FontWeight.Bold,

                fontFamily = FontFamily.Serif
            )


            Spacer(modifier = Modifier.height(6.dp))


            /* SUBTÍTULO */

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Enviamos um código para",

                    color = Color(0xFF91B77A),

                    fontSize = 14.sp,

                    fontWeight = FontWeight.SemiBold,

                    fontFamily = FontFamily.Serif
                )

                Spacer(modifier = Modifier.width(6.dp))

                Image(
                    painter = painterResource(
                        id = R.drawable.planta_button
                    ),

                    contentDescription = null,

                    modifier = Modifier.size(16.dp)
                )
            }


            Spacer(modifier = Modifier.height(8.dp))


            /* E-MAIL RECEBIDO DA PRIMEIRA ETAPA */

            Text(
                text = email,

                color = Color(0xFFFFF4DD),

                fontSize = 15.sp,

                fontWeight = FontWeight.Bold,

                fontFamily = FontFamily.Serif
            )


            Spacer(modifier = Modifier.height(58.dp))


            /* =================================================
               CAMPOS DO CÓDIGO DE VERIFICAÇÃO
               ================================================= */

            RadiusNumeros(
                valor = codigo,

                onValorChange = {
                    codigo = it
                },

                duracaoAnimacaoMs = duracaoAnimacaoMs
            )


            /* MENSAGEM DE ERRO */

            if (tentouVerificar && !codigoValido) {

                Text(
                    text = "Informe os quatro números do código.",

                    color = Color(0xFFFF7070),

                    fontSize = 12.sp,

                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(
                            start = 12.dp,
                            top = 8.dp
                        )
                )
            }


            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.17f
                )
            )


            /* =================================================
               BOTÃO VERIFICAR
               ================================================= */

            ButtonBloom(
                texto = "Verificar",

                onClick = {

                    tentouVerificar = true

                    if (codigoValido) {

                        onVerificarClick(
                            email,
                            codigo
                        )
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )


            Spacer(modifier = Modifier.height(32.dp))


            /* =================================================
               INDICADORES DAS ETAPAS
               ================================================= */

            EtapasRecuperacaoSenha(
                etapaAtual = 2
            )


            /* ESPAÇO INFERIOR */

            Spacer(modifier = Modifier.height(30.dp))
        }


        /* =================================================
           BOTÃO DE VOLTAR
           - Permanece fixo.
           - Não acompanha a rolagem.
           ================================================= */

        ButtonReturn(
            onClick = onVoltarClick,

            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(
                    start = 28.dp,
                    top = 12.dp
                )
        )
    }
}
