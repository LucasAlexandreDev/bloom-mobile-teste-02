package com.bloom.mobile.view.composable.organizar

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.bloom.mobile.R
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

data class MoodItem(
    val id: String,
    val label: String,
    @DrawableRes val imageRes: Int,
    val glowColor: Color,
    val selectedTextColor: Color
)

@Composable
fun MoodCarouselSelector(
    modifier: Modifier = Modifier,
    initialIndex: Int = 2, // Começa no "Normal"
    onMoodSelected: (MoodItem) -> Unit = {}
) {
    val moods = remember {
        listOf(
            MoodItem(
                id = "muito_bem",
                label = "Muito bem",
                imageRes = R.drawable.muito_bem,
                glowColor = Color(0xFF66BB6A),
                selectedTextColor = Color(0xFF1B5E20)
            ),
            MoodItem(
                id = "bem",
                label = "Bem",
                imageRes = R.drawable.bem,
                glowColor = Color(0xFF81C784),
                selectedTextColor = Color(0xFF2E5A36)
            ),
            MoodItem(
                id = "normal",
                label = "Normal",
                imageRes = R.drawable.normal,
                glowColor = Color(0xFFFFD54F),
                selectedTextColor = Color(0xFF6B3E26)
            ),
            MoodItem(
                id = "nao_muito_bem",
                label = "Não muito bem",
                imageRes = R.drawable.nao_muito_bem,
                glowColor = Color(0xFFFFB74D),
                selectedTextColor = Color(0xFF7A3E12)
            ),
            MoodItem(
                id = "sobrecarregado",
                label = "Sobrecarregado",
                imageRes = R.drawable.sobrecarregado,
                glowColor = Color(0xFFF06292),
                selectedTextColor = Color(0xFF781C38)
            )
        )
    }

    val pagerState = rememberPagerState(initialPage = initialIndex) { moods.size }
    val coroutineScope = rememberCoroutineScope()

    // Notifica a tela pai sempre que o humor centralizado estabilizar
    LaunchedEffect(pagerState.settledPage) {
        onMoodSelected(moods[pagerState.settledPage])
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val cardSize = 126.dp
        val horizontalPadding = ((maxWidth - cardSize) / 2f).coerceAtLeast(80.dp)

        // Luz difusa central atrás da capivara selecionada
        Box(
            modifier = Modifier
                .size(270.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFBE6).copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                pageSpacing = 8.dp,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
            ) { page ->
                val mood = moods[page]

                // 0f = centro exato | 1f = vizinho imediato | 2f = extremidade
                val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 2f)

                val scale = lerp(1f, 0.58f, pageOffset / 2f)
                val blurRadius = lerp(0f, 6.5f, (pageOffset / 1.35f).coerceIn(0f, 1f)).dp
                val itemAlpha = lerp(1f, 0.78f, pageOffset / 2f)
                val isSelected = pageOffset < 0.35f

                val pillBgColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFFF2ECCF).copy(alpha = 0.94f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "pillBg"
                )
                val pillBorderColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "pillBorder"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = itemAlpha
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page)
                            }
                        }
                ) {
                    // Moldura externa translúcida (squircle com borda cremosa)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(cardSize)
                            .blur(blurRadius)
                            .shadow(
                                elevation = if (isSelected) 14.dp else 0.dp,
                                shape = RoundedCornerShape(34.dp),
                                ambientColor = mood.glowColor.copy(alpha = 0.35f),
                                spotColor = mood.glowColor.copy(alpha = 0.35f)
                            )
                            .background(
                                color = Color(0xFFF6F1DA).copy(alpha = 0.75f),
                                shape = RoundedCornerShape(34.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = Color.White.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(34.dp)
                            )
                            .padding(9.dp)
                    ) {
                        Image(
                            painter = painterResource(id = mood.imageRes),
                            contentDescription = mood.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(25.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Texto do humor acompanhando o movimento do card
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .blur(if (isSelected) 0.dp else blurRadius * 0.5f)
                            .background(color = pillBgColor, shape = CircleShape)
                            .border(width = 1.dp, color = pillBorderColor, shape = CircleShape)
                            .padding(horizontal = 15.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = mood.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) mood.selectedTextColor else Color(0xFFFFF6E1),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Indicador fixo na base
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF2ECCF).copy(alpha = 0.9f))
                    .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
            )
        }
    }
}