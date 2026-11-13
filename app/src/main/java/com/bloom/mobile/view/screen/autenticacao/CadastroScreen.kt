/*
    Arquivo: CadastroScreen.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Tela de cadastro de novos estudantes no Bloom.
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

import com.bloom.mobile.view.composable.autenticacao.InputEmail
import com.bloom.mobile.view.composable.autenticacao.InputSenha
import com.bloom.mobile.view.composable.autenticacao.InputNomeCompleto
import com.bloom.mobile.view.composable.autenticacao.InputTelefone
import com.bloom.mobile.view.composable.autenticacao.InputConfirmarSenha

import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.ButtonReturn
import com.bloom.mobile.view.composable.autenticacao.CirculoRedesSociais


/* =========================================================
   TELA DE CADASTRO
   - Recebe os dados do novo estudante.
   - Realiza validações dos campos.
   - Permite cadastro por e-mail e senha.
   - Disponibiliza autenticação social.
   ========================================================= */

@Composable
fun CadastroScreen(
    onCadastroClick: (String, String, String, String) -> Unit = {
            _, _, _, _ ->
    },
    onVoltarClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
    onFacebookClick: () -> Unit = {},

) {

    /* =====================================================
       ESTADOS DOS CAMPOS
       ===================================================== */

    var nomeCompleto by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var telefone by rememberSaveable {
        mutableStateOf("")
    }

    var senha by rememberSaveable {
        mutableStateOf("")
    }

    var confirmarSenha by rememberSaveable {
        mutableStateOf("")
    }

    var tentouCadastrar by rememberSaveable {
        mutableStateOf(false)
    }


    /* =====================================================
       VALIDAÇÃO DO NOME COMPLETO
       - Exige pelo menos nome e sobrenome.
       ===================================================== */

    val nomeValido = nomeCompleto
        .trim()
        .split(Regex("\\s+"))
        .count { it.isNotBlank() } >= 2


    /* =====================================================
       VALIDAÇÃO DO E-MAIL
       ===================================================== */

    val emailValido = email.trim().matches(
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    )


    /* =====================================================
       VALIDAÇÃO DO TELEFONE
       - Aceita números com DDD.
       - Aceita 10 ou 11 dígitos.
       ===================================================== */

    val telefoneNumeros = telefone.filter {
        it.isDigit()
    }

    val telefoneValido =
        telefoneNumeros.length == 10 ||
                telefoneNumeros.length == 11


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
       VALIDAÇÃO DA CONFIRMAÇÃO DE SENHA
       ===================================================== */

    val confirmarSenhaValida =
        confirmarSenha.isNotBlank() &&
                confirmarSenha == senha


    /* =====================================================
       IDENTIFICA OS CAMPOS INVÁLIDOS
       ===================================================== */

    val nomeErro =
        (nomeCompleto.isNotBlank() || tentouCadastrar) &&
                !nomeValido

    val emailErro =
        (email.isNotBlank() || tentouCadastrar) &&
                !emailValido

    val telefoneErro =
        (telefone.isNotBlank() || tentouCadastrar) &&
                !telefoneValido

    val senhaErro =
        (senha.isNotBlank() || tentouCadastrar) &&
                !senhaValida

    val confirmarSenhaErro =
        (confirmarSenha.isNotBlank() || tentouCadastrar) &&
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
           - Evita sobreposição dos campos.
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


            /* ESPAÇO RESERVADO PARA A IMAGEM DO FUNDO */

            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.31f
                )
            )


            /* =================================================
               TÍTULO DO CADASTRO
               ================================================= */

            Text(
                text = "Vamos criar sua conta?",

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
                    text = "Junte-se ao Bloom",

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
               CAMPO DE NOME COMPLETO
               ================================================= */

            InputNomeCompleto(
                valor = nomeCompleto,
                onValorChange = {
                    nomeCompleto = it
                },
                isError = nomeErro
            )



            /* ERRO DO NOME */

            if (nomeErro) {

                Text(
                    text = "Informe seu nome e sobrenome.",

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
               CAMPO DE E-MAIL
               ================================================= */

            InputEmail(
                valor = email,

                onValorChange = {
                    email = it
                },

                isError = emailErro
            )


            /* ERRO DO E-MAIL */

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


            Spacer(modifier = Modifier.height(16.dp))


            /* =================================================
               CAMPO DE TELEFONE
               ================================================= */

            InputTelefone(
                valor = telefone,
                onValorChange = {
                    telefone = it
                },
                isError = telefoneErro
            )


            /* ERRO DO TELEFONE */

            if (telefoneErro) {

                Text(
                    text = "Informe um telefone com DDD.",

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
               CAMPO DE SENHA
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


            Spacer(modifier = Modifier.height(28.dp))


            /* =================================================
               BOTÃO CRIAR CONTA
               ================================================= */

            ButtonBloom(
                texto = "Criar conta",

                onClick = {

                    tentouCadastrar = true

                    if (
                        nomeValido &&
                        emailValido &&
                        telefoneValido &&
                        senhaValida &&
                        confirmarSenhaValida
                    ) {

                        onCadastroClick(
                            nomeCompleto.trim(),
                            email.trim(),
                            telefoneNumeros,
                            senha
                        )
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )


            Spacer(modifier = Modifier.height(24.dp))


            /* =================================================
               TEXTO DE AUTENTICAÇÃO SOCIAL
               ================================================= */

            Text(
                text = "Ou entre com",

                color = Color(0xFFFFF4DD),

                fontSize = 16.sp,

                fontWeight = FontWeight.Bold,

                fontFamily = FontFamily.Serif
            )


            Spacer(modifier = Modifier.height(16.dp))


            /* =================================================
               REDES SOCIAIS
               ================================================= */

            CirculoRedesSociais(
                onGoogleClick = onGoogleClick,
                onFacebookClick = onFacebookClick
            )


            /* ESPAÇO INFERIOR */

            Spacer(modifier = Modifier.height(30.dp))
        }


        /* =================================================
           BOTÃO DE VOLTAR
           - Permanece fixo no canto superior esquerdo.
           - Não acompanha a rolagem do formulário.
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
