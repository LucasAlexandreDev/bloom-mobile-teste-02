/*
    Arquivo: BloomIconMedal.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente reutilizável de ícone circular com borda externa em Liquid Glass
               puro, núcleo verde escuro (#364E32) e imagem centralizada.
*/

package com.bloom.mobile.view.composable.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun BloomIconMedal(
    @DrawableRes iconResId: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    outerSize: Dp = 54.dp,
    innerSize: Dp = 40.dp,
    iconSize: Dp = 22.dp,
    innerColor: Color = Color(0xFF364E32),
    iconTint: Color? = Color.White
) {
    LiquidGlassSurface(
        modifier = modifier
            .size(outerSize)
            .clip(CircleShape),
        cornerRadius = outerSize / 2,
        isInteractive = false,
        showShadow = false
    ) {
        Box(
            modifier = Modifier.size(outerSize),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
                    .background(innerColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconResId),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    colorFilter = iconTint?.let { ColorFilter.tint(it) },
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}