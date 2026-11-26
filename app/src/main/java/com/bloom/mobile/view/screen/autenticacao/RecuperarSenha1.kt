/*
    Arquivo: RecuperarSenha1.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Primeira etapa da recuperação de senha do Bloom (Camada View - MVVM).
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
import com.bloom.mobile.view.composable.autenticacao.EtapasRecuperacaoSenha
import com.bloom.mobile.view.composable.autenticacao.InputEmail
import com.bloom.mobile.viewModel.autenticacao.RecuperarSenha1ViewModel

/* =========================================================
   TELA DE RECUPERAÇÃO DE SENHA - ETAPA 1 (VIEW)
   - Observa o estado do RecuperarSenha1ViewModel.
   - Dispara onEnviarClick(email) assim que a API confirmar o envio.
   ========================================================= */

@Composable
fun RecuperarSenha1(
    viewModel: RecuperarSenha1ViewModel = viewModel(),
    onEnviarClick: (String) -> Unit = {},
    onVoltarClick: () -> Unit = {},
    voltandoEtapa: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsState()

    // Avança para a Etapa 2 passando o e-mail assim que a API enviar o código
    LaunchedEffect(uiState.codigoEnviadoSucesso) {
        if (uiState.codigoEnviadoSucesso) {
            val emailConfirmado = uiState.email.trim()
            viewModel.consumirSucessoNavegacao()
            onEnviarClick(emailConfirmado)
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
                valor = uiState.email,
                onValorChange = viewModel::onEmailChange,
                isError = uiState.emailErro
            )

            /* MENSAGEM DE ERRO DO E-MAIL */
            if (uiState.emailErro) {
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

            /* MENSAGEM DE ERRO DA API */
            if (!uiState.erroApi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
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
                texto = if (uiState.isLoading) "Enviando..." else "Enviar",
                onClick = { viewModel.solicitarCodigo() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            /* =================================================
               INDICADORES DAS ETAPAS DE RECUPERAÇÃO
               ================================================= */
            EtapasRecuperacaoSenha(
                etapaAtual = 1,
                voltando = voltandoEtapa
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