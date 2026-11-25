package com.bloom.mobile.view.composable.poupap.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/**
 * Formato geométrico com a ondulação/aba superior centralizada
 * perfeitamente alinhada ao botão central do Header.
 */
class QuickAccessBubbleShape(
    private val bumpHeight: Dp = 18.dp,
    private val bumpWidth: Dp = 88.dp,
    private val cornerRadius: Dp = 28.dp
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
        val cx = w / 2f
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
    @DrawableRes ideiasImageResId: Int = R.drawable.ideias,
    @DrawableRes mascoteImageResId: Int = R.drawable.mascote
) {
    val DeepForestText = Color(0xFF233828)
    val HandleBarColor = Color(0xFF4B5849)

    val items = remember(
        pomodoroImageResId,
        diarioImageResId,
        tarefasImageResId,
        musicaImageResId,
        ideiasImageResId,
        mascoteImageResId
    ) {
        listOf(
            QuickAccessItem(id = "pomodoro", label = "Pomodoro", imageResId = pomodoroImageResId),
            QuickAccessItem(id = "diario", label = "Diário", imageResId = diarioImageResId),
            QuickAccessItem(id = "tarefas", label = "Tarefas", imageResId = tarefasImageResId),
            QuickAccessItem(id = "musica", label = "Música", imageResId = musicaImageResId),
            QuickAccessItem(id = "ideias", label = "Idéias", imageResId = ideiasImageResId),
            QuickAccessItem(id = "mascote", label = "Mascote", imageResId = mascoteImageResId)
        )
    }

    val bumpHeight = 18.dp
    val bubbleShape = remember {
        QuickAccessBubbleShape(
            bumpHeight = bumpHeight,
            bumpWidth = 88.dp,
            cornerRadius = 28.dp
        )
    }

    // 1. Física de mola orgânica (estilo iOS / Dynamic Island) para movimento e escala
    val scaleAndSlideProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            spring(
                dampingRatio = 0.76f,
                stiffness = 260f
            )
        } else {
            tween(
                durationMillis = 220,
                easing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)
            )
        },
        label = "popupSpringProgress"
    )

    // 2. Opacidade separada: aparece rápido na abertura e desaparece suavemente no fechamento
    val alphaProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (visible) 210 else 180,
            easing = LinearOutSlowInEasing
        ),
        label = "popupAlphaProgress"
    )

    if (alphaProgress <= 0.005f && !visible) return

    if (visible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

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
                    alpha = alphaProgress
                    val currentScale = 0.35f + (0.65f * scaleAndSlideProgress)
                    scaleX = currentScale
                    scaleY = currentScale
                    translationY = (1f - scaleAndSlideProgress) * -42.dp.toPx()
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
                .clip(bubbleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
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
                Box(modifier = Modifier.fillMaxSize()) {
                    // Indicador superior (-) centralizado dentro da ondulação
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 11.dp)
                            .width(24.dp)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(HandleBarColor)
                    )

                    // Conteúdo perfeitamente centralizado no corpo principal do card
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
                            color = DeepForestText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        val rows = items.chunked(3)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rows.forEachIndexed { rowIndex, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        12.dp,
                                        Alignment.CenterHorizontally
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowItems.forEachIndexed { colIndex, item ->
                                        val itemIndex = rowIndex * 3 + colIndex
                                        QuickAccessTile(
                                            item = item,
                                            index = itemIndex,
                                            parentVisible = visible,
                                            textColor = DeepForestText,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onItemClick(item) }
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

@Composable
private fun QuickAccessTile(
    item: QuickAccessItem,
    index: Int,
    parentVisible: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tileAlpha by animateFloatAsState(
        targetValue = if (parentVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (parentVisible) 280 else 140,
            delayMillis = if (parentVisible) 60 + (index * 35) else 0,
            easing = LinearOutSlowInEasing
        ),
        label = "tileAlpha_$index"
    )

    val tileMotion by animateFloatAsState(
        targetValue = if (parentVisible) 1f else 0f,
        animationSpec = if (parentVisible) {
            spring(
                dampingRatio = 0.74f,
                stiffness = 280f
            )
        } else {
            tween(durationMillis = 150)
        },
        label = "tileMotion_$index"
    )

    LiquidGlassSurface(
        modifier = modifier
            .aspectRatio(0.95f)
            .graphicsLayer {
                alpha = tileAlpha
                val s = 0.78f + (0.22f * tileMotion)
                scaleX = s
                scaleY = s
                translationY = (1f - tileMotion) * 18.dp.toPx()
            },
        cornerRadius = 18.dp,
        glassOpacity = 0.65f,
        centerFill = 0.12f,
        edgeFill = 0.34f,
        onClick = onClick
    ) {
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
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}