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
        // 1. Inicializa a SplashScreen nativa (deve ser chamada antes de super.onCreate)
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // 2. Transita imediatamente para o Compose sem reter a janela nativa do Android
        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()

        setContent {
            BloomTheme {
                AppNavigation()
            }
        }
    }
}