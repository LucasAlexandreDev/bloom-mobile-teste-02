/*
    Arquivo: RecuperarSenha1.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Primeira etapa da recuperação de senha do Bloom.
*/

package com.bloom.mobile.view.screen.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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

import com.bloom.mobile.view.composable.autenticacao.InputEmail
import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.ButtonReturn
import com.bloom.mobile.view.composable.autenticacao.EtapasRecuperacaoSenha


/* =========================================================
   TELA DE RECUPERAÇÃO DE SENHA - ETAPA 1

   - Solicita o e-mail do estudante.
   - Realiza validação básica do endereço.
   - Prepara o envio da solicitação de recuperação.
   ========================================================= */

@Composable
fun RecuperarSenha1(
    onEnviarClick: (String) -> Unit = {},
    onVoltarClick: () -> Unit = {}
) {

    /* ESTADO DO E-MAIL */

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var tentouEnviar by rememberSaveable {
        mutableStateOf(false)
    }


    /* VALIDAÇÃO DO E-MAIL */

    val emailValido = email.trim().matches(
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    )


    /* IDENTIFICA SE O E-MAIL É INVÁLIDO */

    val emailErro =
        (email.isNotBlank() || tentouEnviar) && !emailValido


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


        /* CAMADA ESCURA PARA MELHORAR A LEITURA */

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
           ================================================= */

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 28.dp,
                    end = 28.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            /* ESPAÇO RESERVADO PARA A IMAGEM DE FUNDO */

            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.38f
                )
            )


            /* =================================================
               TÍTULO DA RECUPERAÇÃO
               ================================================= */

            Text(
                text = "Recupere seu acesso",

                color = Color(0xFFFFF4DD),

                fontSize = 26.sp,

                fontWeight = FontWeight.Bold,

                fontFamily = FontFamily.Serif
            )


            Spacer(modifier = Modifier.height(6.dp))


            /* SUBTÍTULO COM FOLHA */

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Insira seu email",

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


            Spacer(modifier = Modifier.height(26.dp))


            /* =================================================
               CAMPO DE E-MAIL
               ================================================= */

            InputEmail(
                valor = email,

                onValorChange = {
                    email = it
                },

                isError = emailErro
            )


            /* MENSAGEM DE ERRO DO E-MAIL */

            if (emailErro) {

                Text(
                    text = "Digite um e-mail válido.",

                    color = Color(0xFFFF7070),

                    fontSize = 12.sp,

                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(
                            start = 16.dp,
                            top = 4.dp
                        )
                )
            }


            /* ESPAÇO ENTRE O CAMPO E O BOTÃO */

            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.24f
                )
            )


            /* =================================================
               BOTÃO ENVIAR
               ================================================= */

            ButtonBloom(
                texto = "Enviar",

                onClick = {

                    tentouEnviar = true

                    if (emailValido) {

                        onEnviarClick(email.trim())
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )


            Spacer(modifier = Modifier.height(32.dp))


            /* =================================================
               INDICADORES DAS ETAPAS DE RECUPERAÇÃO
               - Primeira etapa ativa.
               - Animação de preenchimento do centro para fora.
               ================================================= */

            EtapasRecuperacaoSenha(
                etapaAtual = 1
            )


            /* ESPAÇO INFERIOR */

            Spacer(modifier = Modifier.height(30.dp))
        }

        /* =================================================
         BOTÃO DE VOLTAR
         - Permanece fixo no canto superior esquerdo.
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

@Composable
fun RecuperarSenha1(
    onEnviarClick: (String) -> Unit = {},
    onVoltarClick: () -> Unit = {},
    voltandoEtapa: Boolean = false
) {

    EtapasRecuperacaoSenha(
        etapaAtual = 1,
        voltando = voltandoEtapa
    )
}