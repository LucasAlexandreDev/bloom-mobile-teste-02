/*
    Arquivo: BloomBackButton.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Botão pílula reutilizável de voltar em Liquid Glass 100% puro,
               com espaçamento harmonioso entre o medalhão BloomIconMedal e o texto.
*/

package com.bloom.mobile.view.composable.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun BloomBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    texto: String = "Voltar",
    largura: Dp = 196.dp,
    altura: Dp = 54.dp,
    @DrawableRes returnIconResId: Int = R.drawable.left,
    @DrawableRes florFundoResId: Int = R.drawable.folha_button_return
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val PillRadius = altura / 2

    LiquidGlassSurface(
        modifier = modifier
            .width(largura)
            .height(altura)
            .clip(CircleShape),
        cornerRadius = PillRadius,
        isInteractive = true,
        showShadow = true,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = florFundoResId),
                    contentDescription = null,
                    alignment = Alignment.BottomEnd,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxHeight()
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp, end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = returnIconResId,
                        contentDescription = texto,
                        outerSize = 38.dp,
                        innerSize = 29.dp,
                        iconSize = 15.dp,
                        iconTint = Color.White
                    )

                    Spacer(modifier = Modifier.width(18.dp))

                    Text(
                        text = texto,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            letterSpacing = 0.2.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer()
                    )
                }
            }
        }
    }
}