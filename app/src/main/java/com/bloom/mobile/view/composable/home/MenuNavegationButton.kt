/*
    Arquivo: MenuNavegationButton.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Barra de navegação inferior em Liquid Glass com indicador deslizante
               horizontal, tintagem dinâmica de ícones e abertura do popup MenuNavegation.
*/
package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.poupap.home.MenuMoreItem
import com.bloom.mobile.view.composable.poupap.home.MenuNavegation

@Composable
fun MenuNavegationButton(
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onTabSelected: (Int) -> Unit = {},
    onMoreItemClick: (MenuMoreItem) -> Unit = {},
    @DrawableRes homeIconResId: Int = R.drawable.home,
    @DrawableRes conteudosIconResId: Int = R.drawable.apps,
    @DrawableRes maisIconResId: Int = R.drawable.settings
) {
    // Cores padrão do Bloom
    val SelectedWhite = Color(0xFFFFF5E9)
    val DefaultGreen = Color(0xFF2D5836)
    val PillGreenTop = Color(0xFF3E6F47)
    val PillGreenBottom = Color(0xFF264E30)

    // Inicia com Home (índice 0) selecionado por padrão
    var internalSelectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val activeTabIndex = selectedIndex ?: internalSelectedIndex

    // Estado de abertura do popup "Mais"
    var isMorePopupOpen by rememberSaveable { mutableStateOf(false) }

    // Índice visual do indicador deslizante (vai para a aba 2 enquanto o popup Mais está aberto)
    val visualPillIndex = if (isMorePopupOpen) 2 else activeTabIndex

    val tabs = remember(homeIconResId, conteudosIconResId, maisIconResId) {
        listOf(
            NavTabData(label = "Home", iconResId = homeIconResId),
            NavTabData(label = "Conteúdos", iconResId = conteudosIconResId),
            NavTabData(label = "Mais", iconResId = maisIconResId)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .zIndex(10f),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Popup MenuNavegation posicionado logo acima da barra inferior
        MenuNavegation(
            visible = isMorePopupOpen,
            onDismiss = { isMorePopupOpen = false },
            onItemClick = { item ->
                isMorePopupOpen = false
                onMoreItemClick(item)
            },
            modifier = Modifier.padding(bottom = 86.dp)
        )

        // Barra horizontal inferior em Liquid Glass puro
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .height(68.dp),
                cornerRadius = 34.dp,
                glassOpacity = 0.76f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                ) {
                    val tabWidth = maxWidth / 3f

                    // Animação horizontal fluida da pílula de seleção de uma aba para a outra
                    val indicatorOffsetX by animateDpAsState(
                        targetValue = tabWidth * visualPillIndex,
                        animationSpec = spring(
                            dampingRatio = 0.80f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "navPillSlideOffset"
                    )

                    // Pílula verde que desliza horizontalmente por baixo do item ativo
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffsetX)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(PillGreenTop, PillGreenBottom)
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(28.dp)
                            )
                    )

                    // 3 Abas horizontais
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val isSelected = visualPillIndex == index
                            val isMoreTab = index == 2

                            // Transição suave entre verde padrão e branco via código
                            val itemTint by animateColorAsState(
                                targetValue = if (isSelected) SelectedWhite else DefaultGreen,
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                ),
                                label = "navItemColor_$index"
                            )

                            // Efeito da ponta superior direita levantada no ícone "Mais" ao abrir o popup
                            val moreLiftProgress by animateFloatAsState(
                                targetValue = if (isMoreTab && isMorePopupOpen) 1f else 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.68f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "moreIconCornerLift"
                            )

                            Column(
                                modifier = Modifier
                                    .width(tabWidth)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            if (isMoreTab) {
                                                isMorePopupOpen = !isMorePopupOpen
                                            } else {
                                                isMorePopupOpen = false
                                                internalSelectedIndex = index
                                                onTabSelected(index)
                                            }
                                        }
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(id = tab.iconResId),
                                    contentDescription = tab.label,
                                    contentScale = ContentScale.Fit,
                                    // Aplica branco via código quando selecionado; mantém o verde original quando inativo
                                    colorFilter = if (isSelected) {
                                        ColorFilter.tint(SelectedWhite)
                                    } else {
                                        null
                                    },
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            if (isMoreTab) {
                                                // Pivô no canto inferior esquerdo para levantar a ponta superior direita
                                                transformOrigin = TransformOrigin(0.15f, 0.85f)
                                                rotationZ = -14f * moreLiftProgress
                                                translationX = 1.5.dp.toPx() * moreLiftProgress
                                                translationY = -2.dp.toPx() * moreLiftProgress
                                                val liftScale = 1f + (0.08f * moreLiftProgress)
                                                scaleX = liftScale
                                                scaleY = liftScale
                                            }
                                        }
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = tab.label,
                                    color = itemTint,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NavTabData(
    val label: String,
    @DrawableRes val iconResId: Int
)