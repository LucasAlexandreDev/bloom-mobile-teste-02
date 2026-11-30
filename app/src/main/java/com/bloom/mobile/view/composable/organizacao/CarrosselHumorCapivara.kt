/*
    Arquivo: CarrosselHumorCapivara.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Componente de carrossel giratório para seleção das 5 opções de humor
               da capivara. O humor central em destaque permanece 100% nítido,
               elevado e iluminado, enquanto os humores laterais recebem desfoque
               progressivo (Modifier.blur) e redução de escala conforme a distância.
*/

package com.bloom.mobile.view.composable.organizacao

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.bloom.mobile.model.organizacao.NivelHumorCapivara
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun CarrosselHumorCapivara(
    humorSelecionado: NivelHumorCapivara = NivelHumorCapivara.NORMAL,
    onHumorChange: (NivelHumorCapivara) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val humores = remember { NivelHumorCapivara.entries }
    val indiceInicial = remember(humorSelecionado) {
        humores.indexOf(humorSelecionado).coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = indiceInicial,
        pageCount = { humores.size }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onHumorChange(humores[pagerState.currentPage])
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp),
            contentAlignment = Alignment.Center
        ) {
            val larguraItem = 96.dp
            val paddingLateral = ((maxWidth - larguraItem) / 2).coerceAtLeast(0.dp)

            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(larguraItem),
                contentPadding = PaddingValues(horizontal = paddingLateral),
                beyondViewportPageCount = 3,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val humor = humores[page]

                // Distância contínua em relação ao centro do carrossel (0f = exatamente no centro)
                val distanciaCentro = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue

                val fatorFoco = (1f - (distanciaCentro / 1.45f)).coerceIn(0f, 1f)
                val emDestaque = distanciaCentro < 0.35f

                // Escala, rotação 3D sutil e elevação vertical animadas
                val escala = lerp(0.68f, 1.04f, fatorFoco)
                val translacaoY = lerp(8f, -4f, fatorFoco)
                val rotacaoY = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).coerceIn(-2f, 2f) * -10f

                // Desfoque progressivo: 0.dp no item central nítido até 4.5.dp nos extremos
                val raioDesfoque by animateDpAsState(
                    targetValue = if (emDestaque) 0.dp else (distanciaCentro * 2.6f).coerceIn(1.2f, 4.8f).dp,
                    animationSpec = tween(durationMillis = 180),
                    label = "blur_humor"
                )

                val alphaItem = lerp(0.62f, 1f, fatorFoco)

                val corBordaCard by animateColorAsState(
                    targetValue = if (emDestaque) {
                        Color(0xFFFFF8DC)
                    } else {
                        Color.White.copy(alpha = 0.55f)
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "borda_humor"
                )

                val corFundoCard by animateColorAsState(
                    targetValue = if (emDestaque) {
                        Color(0xFFFDF8E7).copy(alpha = 0.88f)
                    } else {
                        Color.White.copy(alpha = 0.38f)
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "fundo_humor"
                )

                Column(
                    modifier = Modifier
                        .width(larguraItem)
                        .fillMaxHeight()
                        .zIndex(if (emDestaque) 10f else (5f - distanciaCentro).coerceAtLeast(1f))
                        .graphicsLayer {
                            scaleX = escala
                            scaleY = escala
                            translationY = translacaoY
                            rotationY = rotacaoY
                            alpha = alphaItem
                            cameraDistance = 12f * density
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = page,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Card arredondado com a ilustração do humor da capivara
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .then(
                                if (emDestaque) {
                                    Modifier.shadow(
                                        elevation = 10.dp,
                                        shape = RoundedCornerShape(24.dp),
                                        ambientColor = Color(0x55E9D384),
                                        spotColor = Color(0x66C7B26B)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        corFundoCard,
                                        corFundoCard.copy(alpha = 0.72f)
                                    )
                                )
                            )
                            .border(
                                width = if (emDestaque) 2.2.dp else 1.dp,
                                color = corBordaCard,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .blur(radius = raioDesfoque),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = humor.imagemResId),
                            contentDescription = humor.titulo,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(68.dp)
                                .padding(4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Rótulo do humor: pílula iluminada no centro e texto desfocado nos lados
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (emDestaque) {
                                    Color(0xFFFDF8E7).copy(alpha = 0.88f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .border(
                                width = if (emDestaque) 1.dp else 0.dp,
                                color = if (emDestaque) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .padding(horizontal = if (emDestaque) 10.dp else 2.dp, vertical = 3.dp)
                            .blur(radius = raioDesfoque),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = humor.titulo,
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = if (emDestaque) FontWeight.Black else FontWeight.Bold,
                                fontSize = if (emDestaque) 11.5.sp else 10.sp,
                                lineHeight = 12.sp
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Indicador de posição do carrossel (pílula alongada no item ativo + pontos nos demais)
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            humores.forEachIndexed { index, _ ->
                val ativo = pagerState.currentPage == index
                val larguraDot by animateFloatAsState(
                    targetValue = if (ativo) 18f else 6f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "dot_width"
                )
                Box(
                    modifier = Modifier
                        .width(larguraDot.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (ativo) {
                                Color(0xFFFDF8E7)
                            } else {
                                DeepForestGreen.copy(alpha = 0.32f)
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Como está se sentindo?",
            color = MediumForestGreen,
            style = TextStyle(
                color = MediumForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            ),
            modifier = Modifier.graphicsLayer()
        )
    }
}