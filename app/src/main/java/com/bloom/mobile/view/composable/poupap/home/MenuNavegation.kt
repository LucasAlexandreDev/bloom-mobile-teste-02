/*
    Arquivo: MenuNavegation.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Popup expandido do botão central "Explorar" em Liquid Glass com texto verde escuro #344932
               e ondulação inferior centralizada apontando para o botão Explorar.
*/

package com.bloom.mobile.view.composable.poupap.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

data class MenuExploreItem(
    val id: String,
    val label: String,
    @DrawableRes val imageResId: Int
)

class BottomExploreBubbleShape(
    private val bumpHeight: Dp = 18.dp,
    private val bumpWidth: Dp = 92.dp,
    private val cornerRadius: Dp = 28.dp,
    private val bumpCenterFraction: Float = 0.50f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val bh = with(density) { bumpHeight.toPx() }
        val bw = with(density) { bumpWidth.toPx() }
        val r = with(density) { cornerRadius.toPx() }.coerceAtMost((size.height - bh) / 2f)
        val w = size.width
        val h = size.height
        val baseH = h - bh
        val cx = (w * bumpCenterFraction).coerceIn(r + bw / 2f, w - r - bw / 2f)
        val halfBump = bw / 2f

        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            quadraticTo(w, 0f, w, r)

            lineTo(w, baseH - r)
            quadraticTo(w, baseH, w - r, baseH)

            lineTo((cx + halfBump).coerceAtMost(w - r), baseH)
            cubicTo(
                x1 = cx + halfBump * 0.45f, y1 = baseH,
                x2 = cx + halfBump * 0.35f, y2 = h,
                x3 = cx, y3 = h
            )
            cubicTo(
                x1 = cx - halfBump * 0.35f, y1 = h,
                x2 = cx - halfBump * 0.45f, y2 = baseH,
                x3 = (cx - halfBump).coerceAtLeast(r), y3 = baseH
            )

            lineTo(r, baseH)
            quadraticTo(0f, baseH, 0f, baseH - r)
            lineTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun MenuNavegation(
    visible: Boolean,
    onDismiss: () -> Unit,
    onItemClick: (MenuExploreItem) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes agendaImageResId: Int = R.drawable.organizacao,
    @DrawableRes cursosImageResId: Int = R.drawable.estudo,
    @DrawableRes treinosImageResId: Int = R.drawable.exercicio,
    @DrawableRes instituicaoImageResId: Int = R.drawable.instituicao,
    @DrawableRes conquistasImageResId: Int = R.drawable.conquista,
    @DrawableRes avisosImageResId: Int = R.drawable.notificacao
) {
    val DarkGreenText = Color(0xFF344932)
    val HandleBarColor = Color(0xFF344932)

    val items = remember(
        agendaImageResId,
        cursosImageResId,
        treinosImageResId,
        instituicaoImageResId,
        conquistasImageResId,
        avisosImageResId
    ) {
        listOf(
            MenuExploreItem(id = "organizar", label = "Organizar", imageResId = agendaImageResId),
            MenuExploreItem(id = "estudo", label = "Estudo", imageResId = cursosImageResId),
            MenuExploreItem(id = "exercicios", label = "Exercícios", imageResId = treinosImageResId),
            MenuExploreItem(id = "instituicao", label = "Instituição", imageResId = instituicaoImageResId),
            MenuExploreItem(id = "conquistas", label = "Conquistas", imageResId = conquistasImageResId),
            MenuExploreItem(id = "notificacao", label = "Notificações", imageResId = avisosImageResId)
        )
    }

    val bumpHeight = 18.dp
    val bubbleShape = remember {
        BottomExploreBubbleShape(
            bumpHeight = bumpHeight,
            bumpWidth = 92.dp,
            cornerRadius = 28.dp,
            bumpCenterFraction = 0.50f
        )
    }

    val animProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 240,
            easing = FastOutSlowInEasing
        ),
        label = "explorePopupFluidProgress"
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .graphicsLayer {
                    alpha = animProgress
                    val currentScale = 0.84f + (0.16f * animProgress)
                    scaleX = currentScale
                    scaleY = currentScale
                    translationY = (1f - animProgress) * 22.dp.toPx()
                    transformOrigin = TransformOrigin(0.50f, 1f)
                }
                .clip(bubbleShape)
                .then(
                    if (visible) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(316.dp),
                cornerRadius = 28.dp,
                glassOpacity = 0.74f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                CompositionLocalProvider(LocalContentColor provides DarkGreenText) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = 20.dp,
                                    bottom = bumpHeight + 16.dp,
                                    start = 20.dp,
                                    end = 20.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Explorar",
                                color = DarkGreenText,
                                style = TextStyle(
                                    color = DarkGreenText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            val rows = items.chunked(3)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rows.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(
                                            12.dp,
                                            Alignment.CenterHorizontally
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        rowItems.forEach { item ->
                                            MenuExploreTile(
                                                item = item,
                                                enabled = visible,
                                                textColor = DarkGreenText,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onItemClick(item) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Indicador inferior (-) centralizado dentro da ondulação do botão Explorar
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .width(24.dp)
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(HandleBarColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuExploreTile(
    item: MenuExploreItem,
    enabled: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier.aspectRatio(0.95f),
        cornerRadius = 18.dp,
        glassOpacity = 0.46f,
        centerFill = 0.08f,
        edgeFill = 0.36f,
        isInteractive = enabled,
        onClick = { if (enabled) onClick() }
    ) {
        CompositionLocalProvider(LocalContentColor provides textColor) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = item.imageResId),
                    contentDescription = item.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.label,
                    color = textColor,
                    style = TextStyle(
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}