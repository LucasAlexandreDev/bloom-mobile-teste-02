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
import com.bloom.mobile.view.theme.BloomTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // Inicializa a Splash Screen nativa antes de super.onCreate
        installSplashScreen()

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            BloomTheme {
                AppNavigation()
            }
        }
    }
}