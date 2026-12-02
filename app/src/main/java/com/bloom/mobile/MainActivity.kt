
/*
    Arquivo: MainActivity.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Atividade principal do aplicativo Bloom (Single Activity)
*/

package com.bloom.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

import com.bloom.mobile.navigation.AppNavigation
import com.bloom.mobile.routerExpress.SessionManager
import com.bloom.mobile.view.theme.BloomTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // Inicializa a Splash Screen nativa
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Carrega o token JWT e os dados da sessão salvos no dispositivo antes de montar a UI
        SessionManager.init(applicationContext)

        // Habilita o layout Edge-to-Edge
        enableEdgeToEdge()

        // Inicializa o conteúdo do aplicativo
        setContent {

            BloomTheme {

                // Inicializa a navegação entre as telas
                AppNavigation()

            }
        }
    }
}