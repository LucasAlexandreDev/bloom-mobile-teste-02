/*
    Arquivo: CadastroScreen.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Tela de cadastro de novos estudantes no Bloom (Camada View - MVVM).
*/

package com.bloom.mobile.view.screen.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.viewmodel.compose.viewModel

import com.bloom.mobile.R
import com.bloom.mobile.view.composable.autenticacao.ButtonBloom
import com.bloom.mobile.view.composable.autenticacao.ButtonReturn
import com.bloom.mobile.view.composable.autenticacao.CirculoRedesSociais
import com.bloom.mobile.view.composable.autenticacao.InputConfirmarSenha
import com.bloom.mobile.view.composable.autenticacao.InputEmail
import com.bloom.mobile.view.composable.autenticacao.InputNomeCompleto
import com.bloom.mobile.view.composable.autenticacao.InputSenha
import com.bloom.mobile.view.composable.autenticacao.InputTelefone
import com.bloom.mobile.viewModel.autenticacao.CadastroViewModel

@Composable
fun CadastroScreen(
    viewModel: CadastroViewModel = viewModel(),
    onCadastroSucesso: () -> Unit = {},
    onVoltarClick: () -> Unit = {},
    onGoogleClick: () -> Unit = { viewModel.cadastrarComRedeSocial("google") },
    onFacebookClick: () -> Unit = { viewModel.cadastrarComRedeSocial("facebook") }
) {
    val uiState by viewModel.uiState.collectAsState()

    // Dispara a navegação assim que a API confirmar o cadastro
    LaunchedEffect(uiState.cadastroSucesso) {
        if (uiState.cadastroSucesso) {
            viewModel.consumirSucessoNavegacao()
            onCadastroSucesso()
        }
    }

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
                valor = uiState.nomeCompleto,
                onValorChange = viewModel::onNomeChange,
                isError = uiState.nomeErro
            )

            if (uiState.nomeErro) {
                Text(
                    text = "Informe seu nome e sobrenome.",
                    color = Color(0xFFFF7070),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* =================================================
               CAMPO DE E-MAIL
               ================================================= */
            InputEmail(
                valor = uiState.email,
                onValorChange = viewModel::onEmailChange,
                isError = uiState.emailErro
            )

            if (uiState.emailErro) {
                Text(
                    text = "Digite um e-mail válido.",
                    color = Color(0xFFFF7070),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* =================================================
               CAMPO DE TELEFONE
               ================================================= */
            InputTelefone(
                valor = uiState.telefone,
                onValorChange = viewModel::onTelefoneChange,
                isError = uiState.telefoneErro
            )

            if (uiState.telefoneErro) {
                Text(
                    text = "Informe um telefone com DDD.",
                    color = Color(0xFFFF7070),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* =================================================
               CAMPO DE SENHA
               ================================================= */
            InputSenha(
                valor = uiState.senha,
                onValorChange = viewModel::onSenhaChange,
                isError = uiState.senhaErro
            )

            if (uiState.senhaErro) {
                Text(
                    text = "A senha precisa ter 8 caracteres, uma letra e um número.",
                    color = Color(0xFFFF7070),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* =================================================
               CAMPO DE CONFIRMAR SENHA
               ================================================= */
            InputConfirmarSenha(
                valor = uiState.confirmarSenha,
                onValorChange = viewModel::onConfirmarSenhaChange,
                isError = uiState.confirmarSenhaErro
            )

            if (uiState.confirmarSenhaErro) {
                Text(
                    text = "As senhas não coincidem.",
                    color = Color(0xFFFF7070),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp, top = 4.dp)
                )
            }

            /* MENSAGEM DE RETORNO DA API (EX: E-MAIL DUPLICADO OU RATE LIMIT) */
            if (!uiState.erroApi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.erroApi!!,
                    color = Color(0xFFFF7070),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(start = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            /* =================================================
               BOTÃO CRIAR CONTA
               ================================================= */
            ButtonBloom(
                texto = if (uiState.isLoading) "Criando conta..." else "Criar conta",
                onClick = { viewModel.cadastrarAluno() },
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