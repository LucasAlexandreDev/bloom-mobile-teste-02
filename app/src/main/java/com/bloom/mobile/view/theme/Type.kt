/*
    Arquivo: Type.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Tipografia (fontes e tamanhos de texto) do Bloom
 */
package com.bloom.mobile.view.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val FonteBloom: FontFamily = FontFamily.Serif

val BloomTypography = Typography(
    // Mensagem de boas-vindas.
    titleLarge = TextStyle(
        fontFamily = FonteBloom,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    // Texto dos botões.
    labelLarge = TextStyle(
        fontFamily = FonteBloom,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),

    // Texto dos campos e dos links.
    bodyLarge = TextStyle(
        fontFamily = FonteBloom,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    // Subtítulo da tela de login.
    bodyMedium = TextStyle(
        fontFamily = FonteBloom,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)
