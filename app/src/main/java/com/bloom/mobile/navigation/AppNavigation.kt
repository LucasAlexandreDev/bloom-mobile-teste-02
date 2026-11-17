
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
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.TesteScreen
import com.bloom.mobile.view.screen.SplashScreen
import com.bloom.mobile.view.screen.autenticacao.StartScreen
import com.bloom.mobile.view.screen.autenticacao.LoginScreen
import com.bloom.mobile.view.screen.autenticacao.CadastroScreen
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha1
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha2
import com.bloom.mobile.view.screen.autenticacao.RecuperarSenha3
import com.bloom.mobile.view.screen.diario.DiaryBookScreen
import com.bloom.mobile.view.screen.diario.DiaryEntry
import com.bloom.mobile.view.screen.home.HomeScreen


@Composable
fun AppNavigation() {

    /* CONTROLA A PILHA DE TELAS */

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = BloomRoutes.HOME
    ) {

//        composable(BloomRoutes.TESTE) {
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .background(Color(0xFF7D8C6E)), // Fundo neutro para testar o contraste
//                contentAlignment = Alignment.Center
//            ) {
//                MoodCarouselSelector(
//                    onMoodSelected = { mood ->
//                        Log.d("MoodTeste", "Humor selecionado: ${mood.label}")
//                    }
//                )
//            }
//        }

        composable(BloomRoutes.DIARIO) {

            // Lista fictícia de páginas para testar o deslize, o giro 3D e o giroscópio
            val paginasExemplo = remember {
                listOf(
                    DiaryEntry(
                        id = "1",
                        date = "06/07/2026",
                        dayOfWeek = "Segunda-feira",
                        moodBadgeRes = R.drawable.muito_bem,
                        institutionBadgeRes = null,
                        text = "Vi meu amigo Manoel hoje, amo esse cara! já fazia muito tempo que não nos falavamos oque mais me supreendeu foi o fato dele ter me...",
                        photoRes = R.drawable.background_start_screen,
                        audioCurrentTime = "1:30",
                        audioTotalTime = "3:00",
                        audioProgress = 0.5f
                    ),
                    DiaryEntry(
                        id = "2",
                        date = "07/07/2026",
                        dayOfWeek = "Terça-feira",
                        moodBadgeRes = R.drawable.bem,
                        institutionBadgeRes = null,
                        text = "Hoje consegui avançar bastante no desenvolvimento do aplicativo e organizar todas as minhas tarefas da semana.",
                        photoRes = null,
                        audioCurrentTime = "0:45",
                        audioTotalTime = "2:10",
                        audioProgress = 0.35f
                    ),
                    DiaryEntry(
                        id = "3",
                        date = "08/07/2026",
                        dayOfWeek = "Quarta-feira",
                        moodBadgeRes = R.drawable.normal,
                        institutionBadgeRes = null,
                        text = "Dia tranquilo de estudos. Tirei um tempo para descansar a mente e ouvir música no fim da tarde.",
                        photoRes = null,
                        audioCurrentTime = "2:00",
                        audioTotalTime = "2:00",
                        audioProgress = 1.0f
                    )
                )
            }

            DiaryBookScreen(entries = paginasExemplo)
        }


        /* =================================================
           TELA DE CADASTRO
           ================================================= */

        composable(BloomRoutes.CADASTRO) {

            CadastroScreen(

                onCadastroClick = { nome, email, telefone, senha ->

                    // TODO: Conectar com o ViewModel e a API.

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
                },

                onGoogleClick = {

                    // TODO: Cadastro com Google.

                },

                onFacebookClick = {

                    // TODO: Cadastro com Facebook.

                }
            )
        }

        composable(BloomRoutes.TESTE) {

            TesteScreen()
        }

        composable(BloomRoutes.HOME) {

            HomeScreen()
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

                onLoginClick = { email, senha ->

                    // TODO: Autenticação.

                },

                onEsqueciSenhaClick = {

                    navController.navigate(
                        BloomRoutes.RECUPERAR_SENHA1
                    )
                },

                onGoogleClick = {

                    // TODO: Login com Google.

                },

                onFacebookClick = {

                    // TODO: Login com Facebook.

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

            /* RECUPERA O E-MAIL DA NAVEGAÇÃO */

            val email = backStackEntry.arguments
                ?.getString("email")
                .orEmpty()


            /* OBSERVA O RETORNO DA TERCEIRA ETAPA */

            val voltando by backStackEntry.savedStateHandle
                .getStateFlow("voltando_recuperacao", false)
                .collectAsState()


            RecuperarSenha2(

                email = email,

                onVerificarClick = { emailDigitado, codigo ->

                    /* GUARDA OS DADOS PARA A TERCEIRA ETAPA */

                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.apply {

                            set("recuperacao_email", emailDigitado)

                            set("recuperacao_codigo", codigo)

                            set("voltando_recuperacao", false)
                        }


                    /* AVANÇA PARA A TERCEIRA ETAPA */

                    navController.navigate(
                        BloomRoutes.RECUPERAR_SENHA3
                    )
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

            /* RECUPERA OS DADOS DA SEGUNDA ETAPA */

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

                onConfirmarClick = { email, codigo, novaSenha ->

                    // TODO:
                    // Enviar e-mail, código e nova senha
                    // para a API de autenticação.
                    //

                    navController.navigate(
                        BloomRoutes.LOGIN
                    )

                },

                onVoltarClick = {

                    /* PREPARA A ANIMAÇÃO INVERSA */

                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("voltando_recuperacao", true)


                    /* RETORNA PARA A SEGUNDA ETAPA */

                    navController.popBackStack()
                }
            )
        }
    }
}
