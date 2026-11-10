/*
 * Arquivo: Theme.kt
 * Autor: Lucas Alexandre da Silva
 * Descrição: Tema do Bloom. Reúne cores e tipografia para que todas as telas
 *            tenham a mesma identidade visual. As cores vêm do arquivo colors.xml.
 */
package com.bloom.mobile.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.bloom.mobile.R

@Composable
fun BloomTheme(content: @Composable () -> Unit) {
    // Esquema de cores básico, lido do colors.xml.
    val cores = lightColorScheme(
        primary = colorResource(R.color.button_start_screen_2),
        onPrimary = colorResource(R.color.button_text)
    )

    MaterialTheme(
        colorScheme = cores,
        typography = BloomTypography,
        content = content
    )
}
