/*
    Arquivo: MenuNavegationButton.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Barra de navegação inferior composta por 3 containers separados em Liquid Glass:
               Home (circular), Explorar (pílula horizontal com popup) e Configurações (circular),
               com texto verde escuro #344932 quando inativo e gradiente vertical #8D8C53 -> #555C32 quando selecionado.
*/

package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.poupap.home.MenuExploreItem
import com.bloom.mobile.view.composable.poupap.home.MenuNavegation


@Composable
fun MenuNavegationButton(
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onTabSelected: (Int) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onConfiguracoesClick: () -> Unit = {},
    isExplorePopupOpen: Boolean? = null,
    onExplorePopupOpenChange: ((Boolean) -> Unit)? = null,
    onExploreItemClick: (MenuExploreItem) -> Unit = {},
    @DrawableRes homeIconResId: Int = R.drawable.home,
    @DrawableRes explorarIconResId: Int = R.drawable.acesso_rapido,
    @DrawableRes configuracoesIconResId: Int = R.drawable.settings
) {
    val SelectedWhite = Color(0xFFFFFFFF)
    val DarkGreenText = Color(0xFF344932)

    val ActiveGreenGradient = Brush.verticalGradient(
        0.0f to Color(0xFF8D8C53),
        1.0f to Color(0xFF555C32)
    )

    var internalSelectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val activeTabIndex = selectedIndex ?: internalSelectedIndex

    var internalExplorePopupOpen by rememberSaveable { mutableStateOf(false) }
    val explorePopupVisible = isExplorePopupOpen ?: internalExplorePopupOpen

    fun setExplorePopup(open: Boolean) {
        if (onExplorePopupOpenChange != null) {
            onExplorePopupOpenChange(open)
        } else {
            internalExplorePopupOpen = open
        }
    }

    val isHomeSelected = !explorePopupVisible && activeTabIndex == 0
    val isExploreSelected = explorePopupVisible || activeTabIndex == 1
    val isConfigSelected = !explorePopupVisible && activeTabIndex == 2

    val homeCircleScale by animateFloatAsState(
        targetValue = if (isHomeSelected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "homeCircleSelection"
    )

    val configCircleScale by animateFloatAsState(
        targetValue = if (isConfigSelected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "configCircleSelection"
    )

    val explorePillAlpha by animateFloatAsState(
        targetValue = if (isExploreSelected) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "explorePillSelection"
    )

    val exploreContentColor by animateColorAsState(
        targetValue = if (isExploreSelected) SelectedWhite else DarkGreenText,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "exploreContentColor"
    )

    val exploreIconLiftProgress by animateFloatAsState(
        targetValue = if (explorePopupVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "exploreIconCornerLift"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .navigationBarsPadding()
            .zIndex(10f),
        contentAlignment = Alignment.BottomCenter
    ) {
        MenuNavegation(
            visible = explorePopupVisible,
            onDismiss = { setExplorePopup(false) },
            onItemClick = { item ->
                setExplorePopup(false)
                onExploreItemClick(item)
            },
            modifier = Modifier.padding(bottom = 86.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. CONTAINER CIRCULAR: HOME (64.dp)
            LiquidGlassSurface(
                modifier = Modifier.size(64.dp),
                cornerRadius = 32.dp,
                glassOpacity = 0.74f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                setExplorePopup(false)
                                internalSelectedIndex = 0
                                onTabSelected(0)
                                onHomeClick()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer {
                                scaleX = homeCircleScale
                                scaleY = homeCircleScale
                                alpha = homeCircleScale
                            }
                            .clip(CircleShape)
                            .background(ActiveGreenGradient)
                    )

                    Image(
                        painter = painterResource(id = homeIconResId),
                        contentDescription = "Home",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(
                            if (isHomeSelected) SelectedWhite else DarkGreenText
                        ),
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            // 2. CONTAINER CENTRAL HORIZONTAL: EXPLORAR (height 64.dp, fonte 15.sp)
            LiquidGlassSurface(
                modifier = Modifier
                    .widthIn(min = 164.dp, max = 184.dp)
                    .height(64.dp),
                cornerRadius = 32.dp,
                glassOpacity = 0.74f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                CompositionLocalProvider(LocalContentColor provides exploreContentColor) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    internalSelectedIndex = 1
                                    onTabSelected(1)
                                    setExplorePopup(!explorePopupVisible)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .graphicsLayer {
                                    alpha = explorePillAlpha
                                }
                                .clip(RoundedCornerShape(26.dp))
                                .background(ActiveGreenGradient)
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(26.dp)
                                )
                        )

                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = explorarIconResId),
                                contentDescription = "Explorar",
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(exploreContentColor),
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        transformOrigin = TransformOrigin(0.15f, 0.85f)
                                        rotationZ = -14f * exploreIconLiftProgress
                                        translationX = 1.5.dp.toPx() * exploreIconLiftProgress
                                        translationY = -2.dp.toPx() * exploreIconLiftProgress
                                        val liftScale = 1f + (0.08f * exploreIconLiftProgress)
                                        scaleX = liftScale
                                        scaleY = liftScale
                                    }
                            )

                            Text(
                                text = "Explorar",
                                color = exploreContentColor,
                                style = TextStyle(
                                    color = exploreContentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 3. CONTAINER CIRCULAR: CONFIGURAÇÕES (64.dp)
            LiquidGlassSurface(
                modifier = Modifier.size(64.dp),
                cornerRadius = 32.dp,
                glassOpacity = 0.74f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                setExplorePopup(false)
                                internalSelectedIndex = 2
                                onTabSelected(2)
                                onConfiguracoesClick()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer {
                                scaleX = configCircleScale
                                scaleY = configCircleScale
                                alpha = configCircleScale
                            }
                            .clip(CircleShape)
                            .background(ActiveGreenGradient)
                    )

                    Image(
                        painter = painterResource(id = configuracoesIconResId),
                        contentDescription = "Configurações",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(
                            if (isConfigSelected) SelectedWhite else DarkGreenText
                        ),
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}