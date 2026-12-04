/*
    Arquivo: AppNavigation.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Controla a navegação entre as telas do Bloom.
*/

package com.bloom.mobile.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bloom.mobile.view.composable.poupap.home.QuickAccessItem
import com.bloom.mobile.view.screen.SplashScreen
import com.bloom.mobile.view.screen.autenticacao.CadastroScreen
import com.bloom.mobile.view.screen.autenticacao.LoginScreen
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha1
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha2
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha3
import com.bloom.mobile.view.screen.autenticacao.StartScreen
import com.bloom.mobile.view.screen.denuncia.ChatDenunciaScreen
import com.bloom.mobile.view.screen.denuncia.DenunciaScreen
import com.bloom.mobile.view.screen.denuncia.DetalhesDenunciaScreen
import com.bloom.mobile.view.screen.denuncia.HistoricoDenunciasScreen
import com.bloom.mobile.view.screen.home.ChatbotScreen
import com.bloom.mobile.view.screen.home.HomeScreen


@Composable
fun AppNavigation() {

    /* CONTROLA A PILHA DE TELAS */
    val navController = rememberNavController()

    /* RETORNA PARA A HOME LIMPANDO AS TELAS SECUNDÁRIAS DA PILHA */
    fun voltarParaHome() {
        val voltouNaPilha = navController.popBackStack(
            route = BloomRoutes.HOME,
            inclusive = false
        )
        if (!voltouNaPilha) {
            navController.navigate(BloomRoutes.HOME) {
                popUpTo(navController.graph.startDestinationId) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    /* CENTRALIZA A NAVEGAÇÃO POR ID DE SESSÃO (HOME E ACESSO RÁPIDO) */
    fun navegarPorSessao(sessaoId: String) {
        when (sessaoId) {
            "denuncia" -> {
                navController.navigate(BloomRoutes.DENUNCIA) {
                    launchSingleTop = true
                }
            }
            "mascote" -> {
                navController.navigate(BloomRoutes.CHATBOT) {
                    launchSingleTop = true
                }
            }
            // Demais sessões: "pomodoro", "diario", "tarefas", "musica"
        }
    }

    /* TRATA OS CLIQUES DO POPUP DE ACESSO RÁPIDO EM QUALQUER TELA */
    fun navegarPorAcessoRapido(item: QuickAccessItem) {
        navegarPorSessao(item.id)
    }

    NavHost(
        navController = navController,
        startDestination = BloomRoutes.HOME
    ) {

        /* =================================================
           TELA DE CADASTRO (MVVM)
           ================================================= */
        composable(BloomRoutes.CADASTRO) {
            CadastroScreen(
                onCadastroSucesso = {
                    navController.navigate(BloomRoutes.HOME) {
                        popUpTo(BloomRoutes.CADASTRO) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onVoltarClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(BloomRoutes.LOGIN) {
                            popUpTo(BloomRoutes.CADASTRO) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        /* =================================================
           SPLASH SCREEN
           ================================================= */
        composable(BloomRoutes.SPLASH) {
            SplashScreen(
                onAnimationFinished = {
                    navController.navigate(BloomRoutes.START) {
                        popUpTo(BloomRoutes.SPLASH) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        /* =================================================
           TELA INICIAL
           ================================================= */
        composable(BloomRoutes.START) {
            StartScreen(
                onStartClick = {
                    navController.navigate(BloomRoutes.LOGIN)
                }
            )
        }

        /* =================================================
           TELA DE LOGIN
           ================================================= */
        composable(BloomRoutes.LOGIN) {
            LoginScreen(
                onLoginSucesso = {
                    navController.navigate(BloomRoutes.HOME) {
                        popUpTo(BloomRoutes.LOGIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onEsqueciSenhaClick = {
                    navController.navigate(BloomRoutes.RECUPERAR_SENHA1)
                },
                onCadastroClick = {
                    navController.navigate(BloomRoutes.CADASTRO)
                }
            )
        }

        /* =================================================
           RECUPERAÇÃO DE SENHA - ETAPA 1
           ================================================= */
        composable(BloomRoutes.RECUPERAR_SENHA1) {
            RecuperarSenha1(
                onEnviarClick = { email ->
                    navController.navigate(
                        "${BloomRoutes.RECUPERAR_SENHA2}/${Uri.encode(email)}"
                    )
                },
                onVoltarClick = {
                    navController.popBackStack()
                }
            )
        }

        /* =================================================
           RECUPERAÇÃO DE SENHA - ETAPA 2
           ================================================= */
        composable(
            route = "${BloomRoutes.RECUPERAR_SENHA2}/{email}",
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments
                ?.getString("email")
                .orEmpty()

            val voltando by backStackEntry.savedStateHandle
                .getStateFlow("voltando_recuperacao", false)
                .collectAsState()

            RecuperarSenha2(
                email = email,
                onVerificarClick = { emailDigitado, codigo ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.apply {
                            set("recuperacao_email", emailDigitado)
                            set("recuperacao_codigo", codigo)
                            set("voltando_recuperacao", false)
                        }

                    navController.navigate(BloomRoutes.RECUPERAR_SENHA3)
                },
                onVoltarClick = {
                    navController.popBackStack()
                },
                voltando = voltando
            )
        }

        /* =================================================
           RECUPERAÇÃO DE SENHA - ETAPA 3
           ================================================= */
        composable(BloomRoutes.RECUPERAR_SENHA3) {
            val dadosEtapaAnterior =
                navController.previousBackStackEntry
                    ?.savedStateHandle

            val email = dadosEtapaAnterior
                ?.get<String>("recuperacao_email")
                .orEmpty()

            val codigo = dadosEtapaAnterior
                ?.get<String>("recuperacao_codigo")
                .orEmpty()

            RecuperarSenha3(
                email = email,
                codigo = codigo,
                onConfirmarClick = { _, _, _ ->
                    // TODO: Enviar e-mail, código e nova senha para a API de autenticação.
                    navController.navigate(BloomRoutes.LOGIN)
                },
                onVoltarClick = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("voltando_recuperacao", true)

                    navController.popBackStack()
                }
            )
        }

        /* =================================================
           HOME & CHATBOT
           ================================================= */
        composable(BloomRoutes.HOME) {
            HomeScreen(
                onNavegarParaSessao = { sessaoId ->
                    navegarPorSessao(sessaoId)
                },
                onQuickAccessItemClick = { item ->
                    navegarPorAcessoRapido(item)
                }
            )
        }

        composable(BloomRoutes.CHATBOT) {
            ChatbotScreen()
        }

        /* =================================================
           MÓDULO DE DENÚNCIAS
           ================================================= */

        // Tela 1: Fazer Denúncia
        composable(route = BloomRoutes.DENUNCIA) {
            DenunciaScreen(
                onVoltarClick = {
                    navController.popBackStack()
                },
                onAbrirHistoricoClick = {
                    navController.navigate(BloomRoutes.HISTORICO_DENUNCIAS) {
                        launchSingleTop = true
                    }
                },
                onEnviarDenunciaClick = { formState ->
                    // TODO: Chamar ViewModel para enviar (POST /denuncia) com formState
                    navController.navigate(BloomRoutes.HISTORICO_DENUNCIAS) {
                        launchSingleTop = true
                    }
                },
                onHomeClick = {
                    voltarParaHome()
                },
                onProfileClick = { /* Navegação de perfil */ },
                onQuickAccessItemClick = { item ->
                    navegarPorAcessoRapido(item)
                },
                onTabSelected = { index ->
                    if (index == 0) voltarParaHome()
                }
            )
        }

        // Tela 2: Suas Denúncias (Histórico)
        composable(route = BloomRoutes.HISTORICO_DENUNCIAS) {
            HistoricoDenunciasScreen(
                onVoltarClick = {
                    navController.popBackStack()
                },
                onDenunciaClick = { denunciaId ->
                    navController.navigate(BloomRoutes.detalhesDenuncia(denunciaId)) {
                        launchSingleTop = true
                    }
                },
                onHomeClick = {
                    voltarParaHome()
                },
                onProfileClick = { /* Navegação de perfil */ },
                onQuickAccessItemClick = { item ->
                    navegarPorAcessoRapido(item)
                },
                onTabSelected = { index ->
                    if (index == 0) voltarParaHome()
                }
            )
        }

        // Tela 3: Detalhes da Denúncia (GET /denuncia/{id})
        composable(
            route = BloomRoutes.DETALHES_DENUNCIA,
            arguments = listOf(
                navArgument("denunciaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val denunciaId = backStackEntry.arguments?.getInt("denunciaId") ?: 1

            DetalhesDenunciaScreen(
                denunciaId = denunciaId,
                onVoltarClick = {
                    navController.popBackStack()
                },
                onAbrirChatEquipeClick = { id ->
                    navController.navigate(BloomRoutes.chatDenuncia(id)) {
                        launchSingleTop = true
                    }
                },
                onHomeClick = {
                    voltarParaHome()
                },
                onProfileClick = { /* Navegação de perfil */ },
                onQuickAccessItemClick = { item ->
                    navegarPorAcessoRapido(item)
                },
                onTabSelected = { index ->
                    if (index == 0) voltarParaHome()
                }
            )
        }

        // Tela 4: Chat da Denúncia
        composable(
            route = BloomRoutes.CHAT_DENUNCIA,
            arguments = listOf(
                navArgument("denunciaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val denunciaId = backStackEntry.arguments?.getInt("denunciaId") ?: 1

            ChatDenunciaScreen(
                denunciaId = denunciaId,
                onVoltarClick = {
                    navController.popBackStack()
                },
                onVerDetalhesClick = { id ->
                    if (!navController.popBackStack()) {
                        navController.navigate(BloomRoutes.detalhesDenuncia(id)) {
                            launchSingleTop = true
                        }
                    }
                },
                onHomeClick = {
                    voltarParaHome()
                },
                onProfileClick = { /* Navegação de perfil */ },
                onQuickAccessItemClick = { item ->
                    navegarPorAcessoRapido(item)
                },
                onTabSelected = { index ->
                    if (index == 0) voltarParaHome()
                }
            )
        }
    }
}