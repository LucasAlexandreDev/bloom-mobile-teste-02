package com.bloom.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bloom.mobile.view.screen.LoginScreen
import com.bloom.mobile.view.screen.SplashScreen
import com.bloom.mobile.view.screen.StartScreen

@Composable
fun AppNavigation() {

    // Controla a pilha de telas.
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = BloomRoutes.SPLASH
    ) {

        // Reproduz a animação antes de mostrar a tela inicial.
        composable(BloomRoutes.SPLASH) {

            SplashScreen(
                onAnimationFinished = {

                    navController.navigate(BloomRoutes.START) {

                        // Remove a Splash da pilha de navegação.
                        popUpTo(BloomRoutes.SPLASH) {
                            inclusive = true
                        }

                        // Evita duplicar a tela inicial.
                        launchSingleTop = true
                    }
                }
            )
        }

        // Tela inicial.
        composable(BloomRoutes.START) {

            StartScreen(
                onStartClick = {
                    navController.navigate(BloomRoutes.LOGIN)
                }
            )
        }

        // Tela de login.
        composable(BloomRoutes.LOGIN) {

            LoginScreen(
                onLoginClick = { _, _ ->
                    // TODO: autenticação.
                },
                onForgotPasswordClick = {
                    // TODO: recuperação de senha.
                },
                onGoogleClick = {
                    // TODO: login com Google.
                },
                onFacebookClick = {
                    // TODO: login com Facebook.
                },
                onCreateAccountClick = {
                    // TODO: cadastro.
                }
            )
        }
    }
}