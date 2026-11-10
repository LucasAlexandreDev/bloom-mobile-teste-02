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
import com.bloom.mobile.view.screen.StartScreen

@Composable
fun AppNavigation() {

    // Controla a pilha de telas (backstack)
    val navController = rememberNavController()

    // NavHost = lista de telas do app. A primeira a abrir é a startDestination
    NavHost(
        navController    = navController,
        startDestination = BloomRoutes.START
    ) {

        composable(BloomRoutes.START) {
            StartScreen(
                onStartClick = { }
            )
        }
    }
}
