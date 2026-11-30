/*
    Arquivo: ButtonSOS.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Popup de emergência (SOS) com textos em verde escuro #344932,
               opções de discagem para SAMU, CVV e abertura da agenda de contatos.
*/

package com.bloom.mobile.view.composable.poupap.home

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ButtonSOS(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Verde escuro exato (#344932)
    val DarkGreenText = Color(0xFF344932)

    // Cores temáticas de cada opção
    val CoralAccent = Color(0xFFDF6863)
    val CoralLight = Color(0xFFE9887C)
    val WarmGold = Color(0xFFC88232)
    val LeafGreen = Color(0xFF2E5A38)

    var selectedOptionId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(visible) {
        if (!visible) {
            selectedOptionId = null
        }
    }

    val animProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 240,
            easing = FastOutSlowInEasing
        ),
        label = "sosFluidProgress"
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
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .widthIn(max = 350.dp)
                .fillMaxWidth()
                .height(326.dp)
                .graphicsLayer {
                    alpha = animProgress
                    val currentScale = 0.84f + (0.16f * animProgress)
                    scaleX = currentScale
                    scaleY = currentScale
                    translationY = (1f - animProgress) * -22.dp.toPx()
                    transformOrigin = TransformOrigin(0.90f, 0f)
                }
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
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 28.dp,
                glassOpacity = 0.76f,
                centerFill = 0.16f,
                edgeFill = 0.32f,
                isInteractive = false,
                showShadow = false
            ) {
                CompositionLocalProvider(LocalContentColor provides DarkGreenText) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Central de Apoio SOS",
                                    color = DarkGreenText,
                                    style = TextStyle(
                                        color = DarkGreenText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                )
                                Text(
                                    text = "Escolha uma opção de atendimento:",
                                    color = DarkGreenText,
                                    style = TextStyle(
                                        color = DarkGreenText,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                )
                            }

                            LiquidGlassSurface(
                                modifier = Modifier.size(34.dp),
                                cornerRadius = 17.dp,
                                glassOpacity = 0.65f,
                                centerFill = 0.14f,
                                edgeFill = 0.35f,
                                isInteractive = visible,
                                onClick = { if (visible) onDismiss() }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Fechar janela SOS",
                                        tint = DarkGreenText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // 1. SAMU
                        SosOptionCard(
                            enabled = visible,
                            isSelected = selectedOptionId == "samu",
                            title = "SAMU",
                            subtitle = "Serviço de Atendimento Móvel de Urgência",
                            actionLabel = "Ligar",
                            icon = Icons.Rounded.LocalHospital,
                            accentColor = CoralAccent,
                            accentGradientEnd = CoralLight,
                            titleColor = DarkGreenText,
                            subtitleColor = DarkGreenText,
                            onClick = {
                                selectedOptionId = "samu"
                                scope.launch {
                                    delay(160)
                                    onDismiss()
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:192")
                                    }
                                    context.startActivity(intent)
                                }
                            }
                        )

                        // 2. CVV
                        SosOptionCard(
                            enabled = visible,
                            isSelected = selectedOptionId == "cvv",
                            title = "CVV",
                            subtitle = "Centro de Valorização da Vida — apoio emocional",
                            actionLabel = "Ligar",
                            icon = Icons.Rounded.Favorite,
                            accentColor = WarmGold,
                            accentGradientEnd = Color(0xFFE3A65B),
                            titleColor = DarkGreenText,
                            subtitleColor = DarkGreenText,
                            onClick = {
                                selectedOptionId = "cvv"
                                scope.launch {
                                    delay(160)
                                    onDismiss()
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:188")
                                    }
                                    context.startActivity(intent)
                                }
                            }
                        )

                        // 3. Contatos do Celular
                        SosOptionCard(
                            enabled = visible,
                            isSelected = selectedOptionId == "contatos",
                            title = "Contatos",
                            subtitle = "Abrir lista de contatos do telefone para ligar",
                            actionLabel = "Abrir",
                            icon = Icons.Rounded.Contacts,
                            accentColor = LeafGreen,
                            accentGradientEnd = Color(0xFF4C8057),
                            titleColor = DarkGreenText,
                            subtitleColor = DarkGreenText,
                            onClick = {
                                selectedOptionId = "contatos"
                                scope.launch {
                                    delay(160)
                                    onDismiss()
                                    val contactsIntent = Intent(
                                        Intent.ACTION_VIEW,
                                        ContactsContract.Contacts.CONTENT_URI
                                    )
                                    try {
                                        context.startActivity(contactsIntent)
                                    } catch (_: Exception) {
                                        val dialerIntent = Intent(Intent.ACTION_DIAL)
                                        context.startActivity(dialerIntent)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SosOptionCard(
    enabled: Boolean,
    isSelected: Boolean,
    title: String,
    subtitle: String,
    actionLabel: String,
    icon: ImageVector,
    accentColor: Color,
    accentGradientEnd: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = isPressed || isSelected

    val cardFillColor by animateColorAsState(
        targetValue = if (isActive) accentColor.copy(alpha = 0.88f) else Color.Transparent,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "sosCardFill"
    )

    val animatedTitleColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFFF5E9) else titleColor,
        animationSpec = tween(durationMillis = 150),
        label = "sosTitleColor"
    )

    val animatedSubtitleColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFFF5E9).copy(alpha = 0.92f) else subtitleColor,
        animationSpec = tween(durationMillis = 150),
        label = "sosSubtitleColor"
    )

    val pillBackgroundColor by animateColorAsState(
        targetValue = if (isActive) Color.White.copy(alpha = 0.24f) else accentColor.copy(alpha = 0.18f),
        animationSpec = tween(durationMillis = 150),
        label = "sosPillBg"
    )

    val pillContentColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFFF5E9) else accentColor,
        animationSpec = tween(durationMillis = 150),
        label = "sosPillContent"
    )

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp),
        cornerRadius = 18.dp,
        glassOpacity = 0.46f,
        centerFill = 0.08f,
        edgeFill = 0.36f,
        isInteractive = false,
        showShadow = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(cardFillColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accentGradientEnd, accentColor)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.65f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color(0xFFFFF5E9),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = animatedTitleColor,
                    style = TextStyle(
                        color = animatedTitleColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = animatedSubtitleColor,
                    style = TextStyle(
                        color = animatedSubtitleColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        lineHeight = 13.5.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(pillBackgroundColor)
                    .border(
                        width = 1.dp,
                        color = if (isActive) Color.White.copy(alpha = 0.50f) else accentColor.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = pillContentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = actionLabel,
                        color = pillContentColor,
                        style = TextStyle(
                            color = pillContentColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}