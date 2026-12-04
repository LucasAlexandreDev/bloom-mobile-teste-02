/*
    Arquivo: AcessoRapido.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Popup expandido de acessos rápidos em Liquid Glass com texto verde escuro #344932
               e proporções idênticas ao popup Explorar do menu inferior.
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

data class QuickAccessItem(
    val id: String,
    val label: String,
    @DrawableRes val imageResId: Int
)

class TopQuickAccessBubbleShape(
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
        val cx = (w * bumpCenterFraction).coerceIn(r + bw / 2f, w - r - bw / 2f)
        val halfBump = bw / 2f

        val path = Path().apply {
            moveTo(r, bh)
            lineTo((cx - halfBump).coerceAtLeast(r), bh)
            cubicTo(
                x1 = cx - halfBump * 0.45f, y1 = bh,
                x2 = cx - halfBump * 0.35f, y2 = 0f,
                x3 = cx, y3 = 0f
            )
            cubicTo(
                x1 = cx + halfBump * 0.35f, y1 = 0f,
                x2 = cx + halfBump * 0.45f, y2 = bh,
                x3 = (cx + halfBump).coerceAtMost(w - r), y3 = bh
            )
            lineTo(w - r, bh)
            quadraticTo(w, bh, w, bh + r)
            lineTo(w, h - r)
            quadraticTo(w, h, w - r, h)
            lineTo(r, h)
            quadraticTo(0f, h, 0f, h - r)
            lineTo(0f, bh + r)
            quadraticTo(0f, bh, r, bh)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun AcessoRapido(
    visible: Boolean,
    onDismiss: () -> Unit,
    onItemClick: (QuickAccessItem) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes pomodoroImageResId: Int = R.drawable.pomoro,
    @DrawableRes diarioImageResId: Int = R.drawable.diario,
    @DrawableRes tarefasImageResId: Int = R.drawable.tarefas,
    @DrawableRes musicaImageResId: Int = R.drawable.musica,
    @DrawableRes denunciaImageResId: Int = R.drawable.chat_denuncia,
    @DrawableRes mascoteImageResId: Int = R.drawable.mascote
) {
    val DarkGreenText = Color(0xFF344932)
    val HandleBarColor = Color(0xFF344932)

    val items = remember(
        pomodoroImageResId,
        diarioImageResId,
        tarefasImageResId,
        musicaImageResId,
        denunciaImageResId,
        mascoteImageResId
    ) {
        listOf(
            QuickAccessItem(id = "pomodoro", label = "Pomoro", imageResId = pomodoroImageResId),
            QuickAccessItem(id = "diario", label = "Diario", imageResId = diarioImageResId),
            QuickAccessItem(id = "tarefas", label = "Tarefas", imageResId = tarefasImageResId),
            QuickAccessItem(id = "musica", label = "Musica", imageResId = musicaImageResId),
            QuickAccessItem(id = "denuncia", label = "Denúncia", imageResId = denunciaImageResId),
            QuickAccessItem(id = "mascote", label = "Mascote", imageResId = mascoteImageResId)
        )
    }

    val bumpHeight = 18.dp
    val bubbleShape = remember {
        TopQuickAccessBubbleShape(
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
        label = "quickAccessFluidProgress"
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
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
                    translationY = -(1f - animProgress) * 22.dp.toPx()
                    transformOrigin = TransformOrigin(0.50f, 0f)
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
                        // Indicador superior (-) centralizado na ondulação
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                                .width(24.dp)
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(HandleBarColor)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = bumpHeight + 16.dp,
                                    bottom = 20.dp,
                                    start = 20.dp,
                                    end = 20.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Acessos rápidos",
                                color = DarkGreenText,
                                style = TextStyle(
                                    color = DarkGreenText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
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
                                            QuickAccessTile(
                                                item = item,
                                                enabled = visible,
                                                textColor = DarkGreenText,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    onDismiss()
                                                    onItemClick(item)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    item: QuickAccessItem,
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