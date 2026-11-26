/*
    Arquivo: RecuperarSenha2.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Segunda etapa da recuperação de senha (Camada View - MVVM).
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
import com.bloom.mobile.view.composable.autenticacao.RadiusNumeros
import com.bloom.mobile.viewModel.autenticacao.RecuperarSenha2ViewModel

/* =========================================================
   TELA DE RECUPERAÇÃO DE SENHA - ETAPA 2 (VIEW)
   - Observa o estado do RecuperarSenha2ViewModel.
   - Dispara onVerificarClick(email, codigo) quando a API validar o código.
   ========================================================= */

@Composable
fun RecuperarSenha2(
    email: String,
    viewModel: RecuperarSenha2ViewModel = viewModel(),
    onVerificarClick: (String, String) -> Unit = { _, _ -> },
    onVoltarClick: () -> Unit = {},
    voltando: Boolean = false,
    duracaoAnimacaoMs: Int = 2000
) {
    val uiState by viewModel.uiState.collectAsState()

    // Avança para a Etapa 3 assim que a API confirmar que o código é válido
    LaunchedEffect(uiState.codigoValidadoSucesso) {
        if (uiState.codigoValidadoSucesso) {
            val codigoConfirmado = uiState.codigo
            viewModel.consumirSucessoNavegacao()
            onVerificarClick(email, codigoConfirmado)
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
                valor = uiState.codigo,
                onValorChange = viewModel::onCodigoChange,
                duracaoAnimacaoMs = duracaoAnimacaoMs
            )

            /* MENSAGEM DE ERRO DE VALIDAÇÃO LOCAL */
            if (uiState.codigoErro) {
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

            /* MENSAGEM DE ERRO DA API (EX: CÓDIGO INVÁLIDO OU EXPIRADO) */
            if (!uiState.erroApi.isNullOrBlank()) {
                Text(
                    text = uiState.erroApi!!,
                    color = Color(0xFFFF7070),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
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
                texto = if (uiState.isLoading) "Verificando..." else "Verificar",
                onClick = { viewModel.validarCodigo(email) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            /* =================================================
               INDICADORES DAS ETAPAS
               ================================================= */
            EtapasRecuperacaoSenha(
                etapaAtual = 2,
                voltando = voltando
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