/*
 * Arquivo: Type.kt
 * Autor: Lucas Alexandre da Silva
 * Descrição: Tipografia (fontes e tamanhos de texto) do Bloom.
 */
package com.bloom.mobile.view.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Fonte provisória: serifada do sistema.
// PARA TROCAR DEPOIS: coloque o arquivo .ttf em res/font (ex.: res/font/fonte_bloom.ttf)
// e troque a linha abaixo por:
//   val FonteBloom = FontFamily(Font(R.font.fonte_bloom, FontWeight.Bold))
// (importe com.bloom.mobile.R e androidx.compose.ui.text.font.Font)
// Como todos os estilos usam FonteBloom, a troca vale para o app inteiro.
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
    )
)
