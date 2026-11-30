/*
    Arquivo: CardSessao.kt
    Autor: Lucas Alexandre da Silva
    Data: 26/11/2026
    Descrição: Card reutilizável de cabeçalho de seção com efeito Liquid Glass + gradiente
               horizontal #F0C894 (90% -> 40%), três elementos botânicos contidos na moldura,
               título #372D1D e subtítulo #5C5831.
*/

package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
fun CardSessao(
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    cardHeight: Dp = 104.dp,
    @DrawableRes plantaMaiorResId: Int = R.drawable.planta_maior,
    @DrawableRes plantaMediaResId: Int = R.drawable.planta_media,
    @DrawableRes plantaMenorResId: Int = R.drawable.planta_menor
) {
    val TitleColor = Color(0xFF372D1D)
    val SubtitleColor = Color(0xFF5C5831)
    val WarmSandBase = Color(0xFFF0C894)

    // Gradiente linear horizontal: 0% #F0C894 (90%) -> 100% #F0C894 (40%)
    val sessionHorizontalGradient = Brush.horizontalGradient(
        0.0f to WarmSandBase.copy(alpha = 0.90f),
        1.0f to WarmSandBase.copy(alpha = 0.40f)
    )

    val cardShape = RoundedCornerShape(22.dp)

    LiquidGlassSurface(
        modifier = modifier
            .height(cardHeight)
            .clip(cardShape),
        tintColor = WarmSandBase,
        cornerRadius = 22.dp,
        glassOpacity = 0.28f,
        centerFill = 0.08f,
        edgeFill = 0.30f,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides TitleColor) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(sessionHorizontalGradient)
            ) {
                // 1. Canto esquerdo completo: planta_maior
                Image(
                    painter = painterResource(id = plantaMaiorResId),
                    contentDescription = null,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .widthIn(max = 78.dp)
                )

                // 2. Canto inferior direito: planta_media (contida dentro do card)
                Image(
                    painter = painterResource(id = plantaMediaResId),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp)
                )

                // Conteúdo textual dinâmico (Título #372D1D + Subtítulo #5C5831)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 28.dp, end = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = titulo,
                            color = TitleColor,
                            style = TextStyle(
                                color = TitleColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .graphicsLayer()
                        )

                        // 3. Canto superior ao lado do título: planta_menor
                        Image(
                            painter = painterResource(id = plantaMenorResId),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(26.dp)
                                .offset(y = (-2).dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subtitulo,
                        color = SubtitleColor,
                        style = TextStyle(
                            color = SubtitleColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer()
                    )
                }
            }
        }
    }
}