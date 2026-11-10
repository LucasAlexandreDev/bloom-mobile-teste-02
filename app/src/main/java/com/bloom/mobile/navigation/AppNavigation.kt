/*
    Arquivo: AppNavigation.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Gerencia a navegação entre as telas do Bloom (Navigation Compose)
 */
package com.bloom.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bloom.mobile.view.screen.SplashScreen
import com.bloom.mobile.view.screen.StartScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = BloomRoutes.Splash
    ) {
        composable(BloomRoutes.Splash) {
            SplashScreen(
                onAnimationFinished = {
                    navController.navigate(BloomRoutes.START) {
                        popUpTo(BloomRoutes.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable(BloomRoutes.START) {
            StartScreen(
                onStartClick = {
                    // Defina para onde a aplicação deve ir ao clicar no botão de início
                    // Exemplo: navController.navigate(BloomRoutes.LOGIN)
                }
            )
        }

        // Adicione as próximas rotas do projeto aqui...
    }
}