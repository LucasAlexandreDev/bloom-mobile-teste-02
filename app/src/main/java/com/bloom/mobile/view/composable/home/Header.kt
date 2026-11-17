package com.bloom.mobile.view.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Support
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun Header(
    modifier: Modifier = Modifier,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    onProfileClick: () -> Unit = {},
    onQuickAccessClick: () -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Imagem de Perfil (Esquerda)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0xCCFFFFFF), CircleShape)
                .clickable(onClick = onProfileClick)
        ) {
            Image(
                painter = painterResource(id = avatarResId),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(44.dp)
            )
        }

        // 2. Botão Central de Acesso Rápido (Liquid Glass Circular)
        LiquidGlassSurface(
            modifier = Modifier.size(46.dp),
            cornerRadius = 23.dp,
            refractionHeight = 12.dp,
            refractionAmount = 10.dp,
            glassOpacity = 0.85f,
            onClick = onQuickAccessClick
        ) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Acesso rápido",
                    tint = Color(0xFF233022),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 3. Botão SOS (Direita)
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFE86A6A),
                            Color(0xFFD95353)
                        )
                    )
                )
                .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(20.dp))
                .clickable(onClick = onSosClick)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Support,
                    contentDescription = "SOS",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SOS",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
