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
    isQuickAccessOpen: Boolean? = null,
    onQuickAccessOpenChange: ((Boolean) -> Unit)? = null,
    isSosOpen: Boolean? = null,
    onSosOpenChange: ((Boolean) -> Unit)? = null,
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {}
) {
    val CoralTop = Color(0xFFE9887C)
    val CoralBottom = Color(0xFFDF6863)

    // Fallback interno caso o Header seja usado sozinho sem estado externo
    var internalQuickAccessOpen by rememberSaveable { mutableStateOf(false) }
    var internalSosOpen by rememberSaveable { mutableStateOf(false) }

    val quickAccessVisible = isQuickAccessOpen ?: internalQuickAccessOpen
    val sosVisible = isSosOpen ?: internalSosOpen

    fun setQuickAccess(open: Boolean) {
        if (onQuickAccessOpenChange != null) {
            onQuickAccessOpenChange(open)
        } else {
            if (open) internalSosOpen = false
            internalQuickAccessOpen = open
        }
    }

    fun setSos(open: Boolean) {
        if (onSosOpenChange != null) {
            onSosOpenChange(open)
        } else {
            if (open) internalQuickAccessOpen = false
            internalSosOpen = open
        }
    }

    val iconRotation by animateFloatAsState(
        targetValue = if (quickAccessVisible) 45f else 0f,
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
            // 1. Imagem de Perfil (Esquerda)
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

            // 2. Botão Central de Acesso Rápido
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(50.dp),
                cornerRadius = 25.dp,
                onClick = { setQuickAccess(!quickAccessVisible) }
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

            // 3. Botão SOS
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
                        onClick = { setSos(!sosVisible) }
                    )
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = sosIconResId),
                        contentDescription = "Ícone SOS",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "SOS",
                        color = Color(0xFFFFF5E9),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }

        // Popup de Acesso Rápido
        AcessoRapido(
            visible = quickAccessVisible,
            onDismiss = { setQuickAccess(false) },
            onItemClick = { item ->
                setQuickAccess(false)
                onQuickAccessItemClick(item)
            },
            modifier = Modifier.padding(top = 74.dp)
        )

        // Popup SOS
        ButtonSOS(
            visible = sosVisible,
            onDismiss = { setSos(false) },
            modifier = Modifier.padding(top = 74.dp)
        )
    }
}