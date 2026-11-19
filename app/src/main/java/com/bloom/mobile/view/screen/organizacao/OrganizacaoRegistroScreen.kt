package com.bloom.mobile.view.screen.organizacao

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop

@Composable
fun HomeScreen5(
    @DrawableRes backdropResId: Int = R.drawable.background_start_screen,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes moodVeryGoodResId: Int = R.drawable.muito_bem,
    @DrawableRes moodGoodResId: Int = R.drawable.bem,
    @DrawableRes moodNormalResId: Int = R.drawable.normal,
    @DrawableRes moodNotGoodResId: Int = R.drawable.nao_muito_bem,
    @DrawableRes moodOverwhelmedResId: Int = R.drawable.sobrecarregado,
    onNavigateBack: () -> Unit = {},
    onSubmitRegister: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    // Paleta de cores do Bloom
    val DarkForestGreen = Color(0xFF284733)
    val DeepTextGreen = Color(0xFF1F3828)
    val MutedTextGreen = Color(0xFF425949)
    val SoftCreamTint = Color(0xFFF6EFE2)
    val SageGreenTint = Color(0xFFD5DFD2)
    val CoralBadgeBg = Color(0xFFE37872)
    val SelectedMoodYellow = Color(0xFFEBD475)

    var selectedMoodIndex by remember { mutableIntStateOf(2) }
    var diaryText by remember { mutableStateOf("") }
    val maxDiaryChars = 1000
    var isRecordingAudio by remember { mutableStateOf(false) }

    val selectedImpacts = remember { mutableStateListOf(0) }

    val moodsList = listOf(
        Triple("Muito bem", moodVeryGoodResId, Color(0xFF81B979)),
        Triple("Bem", moodGoodResId, Color(0xFFA2C98A)),
        Triple("Normal", moodNormalResId, SelectedMoodYellow),
        Triple("Não muito\nbem", moodNotGoodResId, Color(0xFFE49D72)),
        Triple("Sobrecarregado", moodOverwhelmedResId, Color(0xFFE27C78))
    )

    val impactFactors: List<Pair<String, ImageVector>> = listOf(
        Pair("Sobrecarga acadêmica", Icons.Default.School),
        Pair("Qualidade de sono", Icons.Default.Bedtime),
        Pair("Ansiedade", Icons.Default.Psychology),
        Pair("Organização", Icons.Default.AutoAwesomeMosaic),
        Pair("Falta de pertencimento", Icons.Default.Groups)
    )

    val waveformHeights = listOf(
        10, 18, 12, 24, 16, 28, 14, 22, 30, 16, 20, 26, 12, 24, 18,
        28, 15, 22, 10, 26, 20, 14, 24, 18, 12, 20, 14, 10
    )

    ProvideLiquidBackdrop(backdropResId = backdropResId, blurRadius = 8.5f) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Imagem de fundo (Floresta ensolarada)
            Image(
                painter = painterResource(id = backdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Conteúdo principal rolável
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // =============================================================
                // 1. TOP BAR (Avatar, Menu Central, Badge SOS)
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = avatarResId),
                            contentDescription = "Avatar do usuário",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.78f,
                        onClick = { }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Menu",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(CoralBadgeBg)
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(19.dp))
                            .clickable { }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Support,
                                contentDescription = "SOS",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "SOS",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // =============================================================
                // 2. BARRA DE AÇÃO: VOLTAR + BOTÃO RESET/HISTÓRICO
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(42.dp)
                            .width(148.dp),
                        cornerRadius = 21.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.80f,
                        onClick = onNavigateBack
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Voltar",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.82f,
                        onClick = {
                            selectedMoodIndex = 2
                            diaryText = ""
                            selectedImpacts.clear()
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Limpar registro",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // =============================================================
                // 3. CARD PRINCIPAL: FAZER REGISTRO DIÁRIO
                // =============================================================
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    tintColor = SageGreenTint,
                    glassOpacity = 0.82f,
                    isInteractive = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Cabeçalho: Como você está hoje?
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Como você está hoje?",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Conte um pouco sobre seu dia",
                                    color = MutedTextGreen,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Seletor de Humor (5 Capivaras)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            moodsList.forEachIndexed { index, (label, iconRes, _) ->
                                val isSelected = index == selectedMoodIndex

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedMoodIndex = index }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 64.dp else 44.dp)
                                            .clip(RoundedCornerShape(if (isSelected) 18.dp else 13.dp))
                                            .background(
                                                if (isSelected) Color.White.copy(alpha = 0.78f)
                                                else Color.White.copy(alpha = 0.45f)
                                            )
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                                                shape = RoundedCornerShape(if (isSelected) 18.dp else 13.dp)
                                            )
                                            .padding(if (isSelected) 6.dp else 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = iconRes),
                                            contentDescription = label,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(SelectedMoodYellow)
                                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                color = DeepTextGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = label,
                                            color = DeepTextGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.5.sp,
                                            lineHeight = 11.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Indicador de paginação
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(5) { idx ->
                                val active = idx == selectedMoodIndex
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .height(4.dp)
                                        .width(if (active) 12.dp else 4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) DarkForestGreen
                                            else DarkForestGreen.copy(alpha = 0.3f)
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Como está se sentindo?",
                            color = MutedTextGreen,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Seção: Como vai indo o dia?
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Como vai indo o dia?",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Campo de texto do diário
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            BasicTextField(
                                value = diaryText,
                                onValueChange = {
                                    if (it.length <= maxDiaryChars) diaryText = it
                                },
                                textStyle = TextStyle(
                                    color = DeepTextGreen,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                cursorBrush = SolidColor(DarkForestGreen),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 16.dp),
                                decorationBox = { innerTextField ->
                                    if (diaryText.isEmpty()) {
                                        Text(
                                            text = "Como está sendo o seu dia? O que aconteceu hoje?",
                                            color = MutedTextGreen.copy(alpha = 0.75f),
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )

                            Text(
                                text = "${diaryText.length}/$maxDiaryChars",
                                color = MutedTextGreen,
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // =====================================================
                        // ÁREA DE UPLOAD: ADICIONAR FOTO
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                .clickable { /* Abrir seletor de câmera/galeria */ },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(DarkForestGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = "Adicionar foto",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Adicionar foto",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Registre um momento do seu dia.",
                                    color = MutedTextGreen,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // =====================================================
                        // GRAVADOR DE ÁUDIO COM ONDAS SONORAS
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.58f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isRecordingAudio) CoralBadgeBg else DarkForestGreen)
                                        .clickable { isRecordingAudio = !isRecordingAudio },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Gravar áudio",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Visualização das ondas sonoras
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                ) {
                                    waveformHeights.forEach { barHeight ->
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(barHeight.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(DarkForestGreen.copy(alpha = 0.65f))
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    text = "1:20/3:00",
                                    color = MutedTextGreen,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .align(Alignment.Bottom)
                                        .padding(bottom = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // =====================================================
                        // SEÇÃO: O QUE MAIS TE IMPACTOU HOJE?
                        // =====================================================
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Spa,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "O que mais te impactou hoje?",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            impactFactors.forEachIndexed { index, (title, icon) ->
                                val isChecked = selectedImpacts.contains(index)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.58f))
                                        .border(
                                            width = 1.dp,
                                            color = if (isChecked) DarkForestGreen.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            if (isChecked) selectedImpacts.remove(index)
                                            else selectedImpacts.add(index)
                                        }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(DarkForestGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = title,
                                            color = DeepTextGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }

                                    if (isChecked) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(DarkForestGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selecionado",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Circle,
                                            contentDescription = "Não selecionado",
                                            tint = MutedTextGreen.copy(alpha = 0.7f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // =====================================================
                        // BOTÃO FINAL: FAZER REGISTRO
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(DarkForestGreen)
                                .clickable { onSubmitRegister() },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Fazer registro",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // Espaço extra para não ficar coberto pela Bottom Bar flutuante
                Spacer(modifier = Modifier.height(92.dp))
            }

            // =================================================================
            // 4. BOTTOM NAVIGATION BAR FLUTUANTE
            // =================================================================
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Botão Home
                    LiquidGlassSurface(
                        modifier = Modifier.size(52.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToHome
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Início",
                                    tint = DarkForestGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Botão Explorar (Pílula Expandida)
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(52.dp)
                            .width(142.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToExplore
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Explorar",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Explorar",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Botão Configurações
                    LiquidGlassSurface(
                        modifier = Modifier.size(52.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToSettings
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}