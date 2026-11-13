
/*
    Arquivo: LoginScreen.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Tela de autenticação do aplicativo Bloom.
*/

package com.bloom.mobile.view.screen.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration

import com.bloom.mobile.R
import com.bloom.mobile.view.composable.autenticacao.InputEmail
import com.bloom.mobile.view.composable.autenticacao.InputSenha
import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.CirculoRedesSociais


/* =========================================================
   TELA DE LOGIN
   - Apresenta os campos de e-mail e senha.
   - Realiza validações básicas.
   - Direciona para recuperação de senha e cadastro.
   - Permite rolagem quando o conteúdo ultrapassa a tela.
   ========================================================= */

@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit = { _, _ -> },
    onEsqueciSenhaClick: () -> Unit = {},
    onCadastroClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
    onFacebookClick: () -> Unit = {}
) {

    /* ESTADOS DOS CAMPOS */

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var senha by rememberSaveable {
        mutableStateOf("")
    }

    var tentouEntrar by rememberSaveable {
        mutableStateOf(false)
    }


    /* VALIDAÇÃO DO E-MAIL */

    val emailValido = email.trim().matches(
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    )


    /* VALIDAÇÃO DA SENHA */

    val senhaValida =
        senha.length >= 8 &&
                senha.any { it.isLetter() } &&
                senha.any { it.isDigit() }


    /* IDENTIFICA OS CAMPOS INVÁLIDOS */

    val emailErro =
        (email.isNotBlank() || tentouEntrar) && !emailValido

    val senhaErro =
        (senha.isNotBlank() || tentouEntrar) && !senhaValida


    /* DIMENSÃO DA TELA */

    val alturaTela = LocalConfiguration.current.screenHeightDp.dp


    /* ESTRUTURA PRINCIPAL */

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


        /* LOGO BLOOM */

        Image(
            painter = painterResource(
                id = R.drawable.logo_bloom_login_screen
            ),

            contentDescription = "Logo Bloom",

            contentScale = ContentScale.Fit,

            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(
                    start = 20.dp,
                    top = 15.dp
                )
                .width(380.dp)
                .height(230.dp)
                .offset(x = (-100).dp, y = (-50).dp)
        )


        /* =================================================
           CONTEÚDO PRINCIPAL DA TELA

           - Organiza os elementos verticalmente.
           - Permite rolagem durante as validações.
           - Evita sobreposição entre os componentes.
           - Adapta o conteúdo quando o teclado aparece.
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


            /* ESPAÇO RESERVADO PARA A LOGO */

            Spacer(
                modifier = Modifier.height(
                    alturaTela * 0.36f
                )
            )


            /* TÍTULO E MENSAGEM DE BOAS-VINDAS */

            Text(
                text = "Bem-vindo de volta!",
                color = Color(0xFFFFF4DD),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(6.dp))


            /* MENSAGEM COM FOLHA */

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Que bom ter você aqui no Bloom",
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


            /* =============================================
               CAMPO DE E-MAIL
               ============================================= */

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


            Spacer(modifier = Modifier.height(16.dp))


            /* =============================================
               CAMPO DE SENHA
               ============================================= */

            InputSenha(
                valor = senha,

                onValorChange = {
                    senha = it
                },

                isError = senhaErro
            )


            /* MENSAGEM DE ERRO DA SENHA */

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


            /* ESQUECI MINHA SENHA */

            Text(
                text = "Esqueceu sua senha?",

                color = Color(0xFF91B77A),

                fontSize = 13.sp,

                fontWeight = FontWeight.Bold,

                fontFamily = FontFamily.Serif,

                textDecoration = TextDecoration.Underline,

                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 12.dp)
                    .clickable {
                        onEsqueciSenhaClick()
                    }
            )


            Spacer(modifier = Modifier.height(20.dp))


            /* =============================================
               BOTÃO ENTRAR
               ============================================= */

            ButtonBloom(
                texto = "Entrar",

                onClick = {

                    tentouEntrar = true

                    if (emailValido && senhaValida) {

                        onLoginClick(
                            email.trim(),
                            senha
                        )
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )


            Spacer(modifier = Modifier.height(24.dp))


            /* =============================================
               REDES SOCIAIS
               ============================================= */

            CirculoRedesSociais(
                onGoogleClick = onGoogleClick,
                onFacebookClick = onFacebookClick
            )

            Spacer(modifier = Modifier.height(20.dp))


            /* =============================================
               BOTÃO CRIAR UMA CONTA
               ============================================= */

            CriarUmaConta(
                onClick = onCadastroClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            )


            /* ESPAÇO INFERIOR */

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/* =========================================================
   BOTÃO CRIAR UMA CONTA
   - Fundo transparente.
   - Borda clara.
   - Texto centralizado.
   - Seta à direita.
   ========================================================= */

@Composable
fun CriarUmaConta(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formatoBotao = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .clip(formatoBotao)


            /* BORDA DO BOTÃO */

            .border(
                width = 1.5.dp,
                color = Color(0xFFD5D4B9),
                shape = formatoBotao
            )


            /* AÇÃO DO CLIQUE */

            .clickable {
                onClick()
            }
    ) {


        /* TEXTO CENTRALIZADO */

        Text(
            text = "Criar uma conta",
            color = Color(0xFFFFF4DF),
            fontSize = 18.sp,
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
                .padding(end = 22.dp)
                .size(22.dp)
        )
    }
}
