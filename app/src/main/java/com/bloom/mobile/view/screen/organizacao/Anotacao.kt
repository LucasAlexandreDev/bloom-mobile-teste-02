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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop

data class NoteGroupUiModel(
    val id: String,
    val title: String,
    val description: String,
    val ideasCount: Int,
    @DrawableRes val coverResId: Int
)

@Composable
fun HomeScreen(
    @DrawableRes backdropResId: Int = R.drawable.background_start_screen,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes defaultGroupCoverResId: Int = R.drawable.noticia,
    onNavigateBack: () -> Unit = {},
    onNavigateToNewGroup: () -> Unit = {},
    onGroupClick: (NoteGroupUiModel) -> Unit = {},
    onGroupOptionsClick: (NoteGroupUiModel) -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onSosClick: () -> Unit = {}
) {
    // Paleta extraída da interface
    val DarkForestGreen = Color(0xFF284733)
    val DeepTextGreen = Color(0xFF1F3828)
    val MutedTextGreen = Color(0xFF435B4B)
    val SoftCreamTint = Color(0xFFF6EFE2)
    val SageGlassTint = Color(0xFFD5DFD2)
    val CoralBadgeBg = Color(0xFFE37872)

    var searchQuery by remember { mutableStateOf("") }

    val groups = remember(defaultGroupCoverResId) {
        listOf(
            NoteGroupUiModel(
                id = "1",
                title = "Idéias para jogos",
                description = "Idéias de jogos quero desenvolver",
                ideasCount = 67,
                coverResId = defaultGroupCoverResId
            ),
            NoteGroupUiModel(
                id = "2",
                title = "Idéias para jogos",
                description = "Idéias de jogos quero desenvolver",
                ideasCount = 67,
                coverResId = defaultGroupCoverResId
            )
        )
    }

    val filteredGroups = remember(searchQuery, groups) {
        if (searchQuery.isBlank()) groups
        else groups.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    ProvideLiquidBackdrop(backdropResId = backdropResId, blurRadius = 18f) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Imagem de fundo (Floresta ensolarada)
            Image(
                painter = painterResource(id = backdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Conteúdo rolável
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
                    // Avatar do usuário
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.35f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.80f), CircleShape)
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

                    // Botão de Grid Central em Liquid Glass
                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 1.25f,
                        centerFill = 0.45f,
                        edgeFill = 0.45f,
                        refractionHeight = 12.dp,
                        refractionAmount = 12.dp,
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

                    // Badge SOS
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(CoralBadgeBg)
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(19.dp))
                            .clickable { onSosClick() }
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
                // 2. PÍLULA VOLTAR (Liquid Glass)
                // =============================================================
                LiquidGlassSurface(
                    modifier = Modifier.wrapContentWidth(),
                    cornerRadius = 24.dp,
                    tintColor = SageGlassTint,
                    glassOpacity = 1.25f,
                    centerFill = 0.45f,
                    edgeFill = 0.45f,
                    refractionHeight = 14.dp,
                    refractionAmount = 14.dp,
                    onClick = onNavigateBack
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 22.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(DarkForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Voltar",
                            color = DeepTextGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // =============================================================
                // 3. CARD PRINCIPAL: SUAS ANOTAÇÕES & GRUPOS
                // =============================================================
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    tintColor = SageGlassTint,
                    glassOpacity = 1.25f,
                    centerFill = 0.42f,
                    edgeFill = 0.48f,
                    isInteractive = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Cabeçalho: Ícone folha + Título + Subtítulo
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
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
                            }

                            Column {
                                Text(
                                    text = "Suas anotações",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = "Seus registros",
                                    color = MutedTextGreen,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Barra de Pesquisa em Liquid Glass
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            cornerRadius = 24.dp,
                            tintColor = SoftCreamTint,
                            glassOpacity = 1.30f,
                            centerFill = 0.55f,
                            edgeFill = 0.45f,
                            refractionHeight = 14.dp,
                            refractionAmount = 14.dp,
                            isInteractive = false
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(DarkForestGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Buscar",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Oque você está procurando?",
                                            color = MutedTextGreen.copy(alpha = 0.85f),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = DeepTextGreen,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        cursorBrush = SolidColor(DarkForestGreen),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Botão "Novo grupo +"
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkForestGreen)
                                .clickable { onNavigateToNewGroup() },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Novo grupo",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Label "Grupos:"
                        Text(
                            text = "Grupos:",
                            color = DeepTextGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Lista de Cards de Grupos
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            filteredGroups.forEach { group ->
                                NoteGroupCard(
                                    group = group,
                                    tintColor = SoftCreamTint,
                                    darkForestGreen = DarkForestGreen,
                                    deepTextGreen = DeepTextGreen,
                                    mutedTextGreen = MutedTextGreen,
                                    onClick = { onGroupClick(group) },
                                    onOptionsClick = { onGroupOptionsClick(group) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // Espaço inferior para a Bottom Bar flutuante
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
                                Color.Black.copy(alpha = 0.22f)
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
                        glassOpacity = 1.25f,
                        centerFill = 0.45f,
                        edgeFill = 0.45f,
                        refractionHeight = 14.dp,
                        refractionAmount = 14.dp,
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
                        glassOpacity = 1.25f,
                        centerFill = 0.45f,
                        edgeFill = 0.45f,
                        refractionHeight = 14.dp,
                        refractionAmount = 14.dp,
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
                                imageVector = Icons.Default.GridView,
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
                        glassOpacity = 1.25f,
                        centerFill = 0.45f,
                        edgeFill = 0.45f,
                        refractionHeight = 14.dp,
                        refractionAmount = 14.dp,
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

@Composable
private fun NoteGroupCard(
    group: NoteGroupUiModel,
    tintColor: Color,
    darkForestGreen: Color,
    deepTextGreen: Color,
    mutedTextGreen: Color,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        tintColor = tintColor,
        glassOpacity = 1.35f,
        centerFill = 0.62f,
        edgeFill = 0.48f,
        refractionHeight = 16.dp,
        refractionAmount = 16.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Imagem / Capa do Grupo com moldura em vidro
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.55f))
                    .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                Image(
                    painter = painterResource(id = group.coverResId),
                    contentDescription = group.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            // Textos e Badge de quantidade de ideias
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = group.title,
                    color = deepTextGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = group.description,
                    color = mutedTextGreen,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Pílula "67 idéias"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.72f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${group.ideasCount} idéias",
                        color = deepTextGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Botão circular de opções (3 pontos verticais)
            Box(
                modifier = Modifier
                    .align(Alignment.Top)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(darkForestGreen)
                    .clickable { onOptionsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Opções do grupo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}