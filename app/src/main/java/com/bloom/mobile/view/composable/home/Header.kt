/*
    Arquivo: Header.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componente de cabeçalho da tela inicial com foto de perfil,
               acesso rápido central e botão SOS com popups em Liquid Glass.
*/

package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.poupap.home.AcessoRapido
import com.bloom.mobile.view.composable.poupap.home.ButtonSOS
import com.bloom.mobile.view.composable.poupap.home.QuickAccessItem

@Composable
fun Header(
    modifier: Modifier = Modifier,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes quickAccessIconResId: Int = R.drawable.acesso_rapido,
    @DrawableRes sosIconResId: Int = R.drawable.sos,
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {}
) {
    val CoralTop = Color(0xFFE9887C)
    val CoralBottom = Color(0xFFDF6863)

    // Estados internos independentes para cada popup
    var isQuickAccessOpen by rememberSaveable { mutableStateOf(false) }
    var isSosOpen by rememberSaveable { mutableStateOf(false) }

    val iconRotation by animateFloatAsState(
        targetValue = if (isQuickAccessOpen) 45f else 0f,
        animationSpec = tween(
            durationMillis = 240,
            easing = FastOutSlowInEasing
        ),
        label = "quickAccessIconRotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .zIndex(10f)
    ) {
        // Barra superior do Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // 1. Imagem de Perfil (Esquerda) - Levemente maior (50.dp)
            Image(
                painter = painterResource(id = avatarResId),
                contentDescription = "Perfil do usuário",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(50.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = Color.White.copy(alpha = 0.55f),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onProfileClick
                    )
            )

            // 2. Botão Central de Acesso Rápido (50.dp + ícone 24.dp)
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(50.dp),
                cornerRadius = 25.dp,
                onClick = {
                    if (!isQuickAccessOpen) isSosOpen = false
                    isQuickAccessOpen = !isQuickAccessOpen
                }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = quickAccessIconResId),
                        contentDescription = "Acessos rápidos",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(iconRotation)
                    )
                }
            }

            // 3. Botão SOS (Capsule Coral maior e mais proporcional: 44.dp de altura)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CoralTop, CoralBottom)
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = Color(0xFFF6C2B8).copy(alpha = 0.80f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!isSosOpen) isQuickAccessOpen = false
                            isSosOpen = !isSosOpen
                        }
                    )
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.sos),
                        contentDescription = "Ícone SOS",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "SOS",
                        color = Color(0xFFFFF5E9),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        // Popup de Acesso Rápido (com espaçamento limpo abaixo do Header)
        AcessoRapido(
            visible = isQuickAccessOpen,
            onDismiss = { isQuickAccessOpen = false },
            onItemClick = { item ->
                isQuickAccessOpen = false
                onQuickAccessItemClick(item)
            },
            modifier = Modifier.padding(top = 74.dp)
        )

        // Popup SOS (com espaçamento limpo abaixo do Header, sem encostar na ponta)
        ButtonSOS(
            visible = isSosOpen,
            onDismiss = { isSosOpen = false },
            modifier = Modifier.padding(top = 74.dp)
        )
    }
}