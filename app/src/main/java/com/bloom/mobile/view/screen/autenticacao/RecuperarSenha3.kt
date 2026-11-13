/*
    Arquivo: RecuperarSenha3.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Terceira etapa da recuperação de senha.
                Permite cadastrar uma nova senha.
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

import com.bloom.mobile.view.composable.autenticacao.InputSenha
import com.bloom.mobile.view.composable.autenticacao.InputConfirmarSenha

import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.ButtonReturn
import com.bloom.mobile.view.composable.autenticacao.EtapasRecuperacaoSenha


/* =========================================================
   TELA DE RECUPERAÇÃO DE SENHA - ETAPA 3

   - Recebe o e-mail e o código da etapa anterior.
   - Permite cadastrar uma nova senha.
   - Solicita a confirmação da nova senha.
   - Realiza validações dos campos.
   ========================================================= */

@Composable
fun RecuperarSenha3(
    email: String,
    codigo: String,

    onConfirmarClick: (String, String, String) -> Unit = {
            _, _, _ ->
    },

    onVoltarClick: () -> Unit = {}
) {

    /* =====================================================
       ESTADOS DOS CAMPOS
       ===================================================== */

    var senha by rememberSaveable {
        mutableStateOf("")
    }

    var confirmarSenha by rememberSaveable {
        mutableStateOf("")
    }

    var tentouConfirmar by rememberSaveable {
        mutableStateOf(false)
    }


    /* =====================================================
       VALIDAÇÃO DA SENHA

       - Mínimo de 8 caracteres.
       - Pelo menos uma letra.
       - Pelo menos um número.
       ===================================================== */

    val senhaValida =
        senha.length >= 8 &&
                senha.any { it.isLetter() } &&
                senha.any { it.isDigit() }


    /* =====================================================
       VALIDAÇÃO DA CONFIRMAÇÃO
       ===================================================== */

    val confirmarSenhaValida =
        confirmarSenha.isNotBlank() &&
                confirmarSenha == senha


    /* IDENTIFICA OS CAMPOS INVÁLIDOS */

    val senhaErro =
        (senha.isNotBlank() || tentouConfirmar) &&
                !senhaValida

    val confirmarSenhaErro =
        (confirmarSenha.isNotBlank() || tentouConfirmar) &&
                !confirmarSenhaValida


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


            /* SUBTÍTULO COM FOLHA */

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Crie uma nova senha segura",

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


            Spacer(modifier = Modifier.height(30.dp))


            /* =================================================
               CAMPO DE NOVA SENHA
               ================================================= */

            InputSenha(
                valor = senha,

                onValorChange = {
                    senha = it
                },

                isError = senhaErro
            )


            /* ERRO DA SENHA */

            if (senhaErro) {

                Text(
                    text = "A senha precisa ter 8 caracteres, uma letra e um número.",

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


            Spacer(modifier = Modifier.height(16.dp))


            /* =================================================
               CAMPO DE CONFIRMAR SENHA
               ================================================= */

            InputConfirmarSenha(
                valor = confirmarSenha,

                onValorChange = {
                    confirmarSenha = it
                },

                isError = confirmarSenhaErro
            )


            /* ERRO DA CONFIRMAÇÃO */

            if (confirmarSenhaErro) {

                Text(
                    text = "As senhas não coincidem.",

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


            /* ESPAÇO ATÉ O BOTÃO */

            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.17f
                )
            )


            /* =================================================
               BOTÃO CONFIRMAR
               ================================================= */

            ButtonBloom(
                texto = "Confirmar",

                onClick = {

                    tentouConfirmar = true

                    if (
                        senhaValida &&
                        confirmarSenhaValida
                    ) {

                        onConfirmarClick(
                            email,
                            codigo,
                            senha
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
                etapaAtual = 3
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
