package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.remember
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
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun Header(
    modifier: Modifier = Modifier,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes quickAccessIconResId: Int = R.drawable.acesso_rapido,
    @DrawableRes sosIconResId: Int = R.drawable.sos,
    isQuickAccessOpen: Boolean = false,
    onToggleQuickAccess: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    val CoralTop = Color(0xFFE9887C)
    val CoralBottom = Color(0xFFDF6863)

    val iconRotation by animateFloatAsState(
        targetValue = if (isQuickAccessOpen) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quickAccessIconRotation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        // 1. Imagem de Perfil (Esquerda)
        Image(
            painter = painterResource(id = avatarResId),
            contentDescription = "Perfil do usuário",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(46.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onProfileClick
                )
        )

        // 2. Botão Central de Acesso Rápido (LiquidGlassSurface 100% puro + imagem)
        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.Center)
                .size(46.dp),
            cornerRadius = 23.dp,
            onClick = onToggleQuickAccess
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
                        .size(21.dp)
                        .rotate(iconRotation)
                )
            }
        }

        // 3. Botão SOS (Capsule Coral + sua imagem R.drawable.sos + texto "SOS")
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CoralTop, CoralBottom)
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = Color(0xFFF6C2B8).copy(alpha = 0.75f),
                    shape = RoundedCornerShape(20.dp)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onSosClick
                )
                .padding(horizontal = 16.dp),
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
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "SOS",
                    color = Color(0xFFFFF5E9),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}