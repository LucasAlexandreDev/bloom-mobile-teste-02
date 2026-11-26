/*
    Arquivo: MenuNavegation.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Popup expandido do menu inferior ("Mais") com 6 opções em Liquid Glass
               e ondulação inferior direita alinhada ao botão Mais.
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

data class MenuMoreItem(
    val id: String,
    val label: String,
    @DrawableRes val imageResId: Int
)

/**
 * Formato geométrico espelhado do AcessoRapido:
 * Possui a ondulação/aba na borda inferior direita (bumpCenterFraction = 0.82f)
 * perfeitamente alinhada ao ícone "Mais" do MenuNavegationButton.
 */
class BottomMenuBubbleShape(
    private val bumpHeight: Dp = 18.dp,
    private val bumpWidth: Dp = 88.dp,
    private val cornerRadius: Dp = 28.dp,
    private val bumpCenterFraction: Float = 0.82f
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
            // Canto superior esquerdo
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            quadraticTo(w, 0f, w, r)

            // Lateral direita até a base antes da ondulação
            lineTo(w, baseH - r)
            quadraticTo(w, baseH, w - r, baseH)

            // Início da ondulação inferior direita (descendo até h)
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

            // Base esquerda e canto inferior esquerdo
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
    onItemClick: (MenuMoreItem) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes perfilImageResId: Int = R.drawable.organizacao,
    @DrawableRes chatImageResId: Int = R.drawable.estudo,
    @DrawableRes historicoImageResId: Int = R.drawable.exercicio,
    @DrawableRes ajudaImageResId: Int = R.drawable.instituicao,
    @DrawableRes feedbackImageResId: Int = R.drawable.conquista,
    @DrawableRes sobreImageResId: Int = R.drawable.notificacao
) {
    val DeepBlackText = Color(0xFF141E16)
    val HandleBarColor = Color(0xFF3E4B3C)

    val items = remember(
        perfilImageResId,
        chatImageResId,
        historicoImageResId,
        ajudaImageResId,
        feedbackImageResId,
        sobreImageResId
    ) {
        listOf(
            MenuMoreItem(id = "perfil", label = "Perfil", imageResId = perfilImageResId),
            MenuMoreItem(id = "chat", label = "Chat", imageResId = chatImageResId),
            MenuMoreItem(id = "historico", label = "Histórico", imageResId = historicoImageResId),
            MenuMoreItem(id = "ajuda", label = "Ajuda", imageResId = ajudaImageResId),
            MenuMoreItem(id = "feedback", label = "Feedback", imageResId = feedbackImageResId),
            MenuMoreItem(id = "sobre", label = "Sobre", imageResId = sobreImageResId)
        )
    }

    val bumpHeight = 18.dp
    val bubbleShape = remember {
        BottomMenuBubbleShape(
            bumpHeight = bumpHeight,
            bumpWidth = 88.dp,
            cornerRadius = 28.dp,
            bumpCenterFraction = 0.82f
        )
    }

    // Mesma curva fluida do AcessoRapido na entrada e na saída
    val animProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 240,
            easing = FastOutSlowInEasing
        ),
        label = "menuMoreFluidProgress"
    )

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
                    // Origem na parte inferior direita (alinhado ao ícone Mais)
                    transformOrigin = TransformOrigin(0.82f, 1f)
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
                Box(modifier = Modifier.fillMaxSize()) {
                    // Conteúdo centralizado no corpo principal do card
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
                            text = "Mais opções",
                            color = DeepBlackText,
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
                                        MenuMoreTile(
                                            item = item,
                                            enabled = visible,
                                            textColor = DeepBlackText,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onItemClick(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Indicador inferior (-) alinhado dentro da ondulação direita
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 50.dp, bottom = 10.dp)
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

@Composable
private fun MenuMoreTile(
    item: MenuMoreItem,
    enabled: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier.aspectRatio(0.95f),
        cornerRadius = 18.dp,
        glassOpacity = 0.65f,
        centerFill = 0.12f,
        edgeFill = 0.34f,
        isInteractive = enabled,
        onClick = { if (enabled) onClick() }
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
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}