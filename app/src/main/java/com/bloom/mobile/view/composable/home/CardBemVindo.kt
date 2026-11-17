package com.bloom.mobile.view.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun CardSessao(
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    @DrawableRes plantaEsquerdaRes: Int = R.drawable.planta_maior,
    @DrawableRes plantaSuperiorDireitaRes: Int = R.drawable.planta_media,
    @DrawableRes plantaInferiorDireitaRes: Int = R.drawable.planta_menor,
    isInteractive: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val cardShape = RoundedCornerShape(24.dp)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp),
        tintColor = Color(0xFFF0C894),
        cornerRadius = 24.dp,
        refractionHeight = 16.dp,
        refractionAmount = 14.dp,
        glassOpacity = 0.85f,
        edgeFill = 0.16f,
        centerFill = 0.08f,
        isInteractive = isInteractive,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xE6F0C894), // #F0C894 (90%)
                            Color(0x66F0C894)  // #F0C894 (40%)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x80FFFFFF),
                            Color(0x26F0C894)
                        )
                    ),
                    shape = cardShape
                )
        ) {
            // Planta maior — parte esquerda do card
            Image(
                painter = painterResource(id = plantaEsquerdaRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 78.dp, height = 96.dp)
                    .offset(x = (-10).dp, y = 4.dp)
                    .alpha(0.92f)
            )

            // Planta média — parte superior direita
            Image(
                painter = painterResource(id = plantaSuperiorDireitaRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 52.dp, height = 52.dp)
                    .offset(x = 8.dp, y = (-6).dp)
                    .rotate(-8f)
                    .alpha(0.90f)
            )

            // Planta menor — parte inferior direita
            Image(
                painter = painterResource(id = plantaInferiorDireitaRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = 44.dp, height = 44.dp)
                    .offset(x = 6.dp, y = 8.dp)
                    .rotate(6f)
                    .alpha(0.90f)
            )

            // Título e Subtítulo dinâmicos
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = titulo,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = Color(0xFF231C14),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitulo,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = Color(0xE6231C14),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}