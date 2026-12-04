package com.bloom.mobile.view.screen.denuncia

/*
    Arquivo: HistoricoDenunciasScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Tela 2 do módulo de Denúncias do Bloom (Suas denúncias / Histórico).
               Exibe a listagem de denúncias registradas pelo estudante (GET /denuncia)
               dentro de um container principal em Liquid Glass puro, com badge de status
               ("Em andamento" / "Encerrada"), data e hora da ocorrência, indicador de
               novas mensagens no chat e navegação direta para os detalhes da denúncia.
*/

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.common.BloomBackButton
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import com.bloom.mobile.view.composable.home.Header
import com.bloom.mobile.view.composable.home.MenuNavegationButton
import com.bloom.mobile.view.composable.poupap.home.MenuExploreItem
import com.bloom.mobile.view.composable.poupap.home.QuickAccessItem

private enum class ActiveHistoricoPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

/**
- Status possíveis de uma denúncia na listagem (GET /denuncia).
 */
enum class StatusDenuncia(val label: String) {
    EM_ANDAMENTO("Em andamento"),
    ENCERRADA("Encerrada")
}

/**
- Modelo de apresentação de cada item da lista "Suas denúncias".
 */
data class DenunciaResumoUiModel(
    val id: Int,
    val titulo: String,
    val dataHoraFormatada: String,
    val status: StatusDenuncia,
    val novasMensagens: Int = 0
)

private fun denunciasIniciaisExemplo(): List<DenunciaResumoUiModel> = listOf(
    DenunciaResumoUiModel(
        id = 1,
        titulo = "Bullying/Ameaça",
        dataHoraFormatada = "01 Jul  •  14:30",
        status = StatusDenuncia.EM_ANDAMENTO,
        novasMensagens = 67
    ),
    DenunciaResumoUiModel(
        id = 2,
        titulo = "Discriminação",
        dataHoraFormatada = "01 Jul  •  14:30",
        status = StatusDenuncia.ENCERRADA,
        novasMensagens = 0
    )
)

@Composable
fun HistoricoDenunciasScreen(
    denuncias: List<DenunciaResumoUiModel> = denunciasIniciaisExemplo(),
    isLoading: Boolean = false,
    onVoltarClick: () -> Unit = {},
    onDenunciaClick: (Int) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    onExploreItemClick: (MenuExploreItem) -> Unit = {},
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    var activePopup by rememberSaveable { mutableStateOf(ActiveHistoricoPopup.NONE) }
    val scrollState = rememberScrollState()

    ProvideLiquidBackdrop(backdropResId = backgroundResId) {
        Box(modifier = modifier.fillMaxSize()) {
            // 1. Imagem de fundo padrão do app para alimentar a refração do Liquid Glass
            Image(
                painter = painterResource(id = backgroundResId),
                contentDescription = null,
                alignment = Alignment.CenterStart,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = 24f
                    }
            )

            // 2. Conteúdo rolável da Tela 2 (Suas denúncias)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .padding(top = 112.dp, bottom = 120.dp)
            ) {
                // Botão Voltar alinhado à esquerda
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomBackButton(
                        onClick = onVoltarClick
                    )
                }

                Spacer(modifier = Modifier.height(44.dp))

                // 3. Container principal em Liquid Glass puro ("Suas denúncias")
                LiquidGlassDynamicBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    cornerRadius = 32.dp,
                    showShadow = true
                ) {
                    CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 460.dp)
                                .padding(horizontal = 18.dp, vertical = 22.dp)
                        ) {
                            // Cabeçalho do container: Medalha + "Suas denúncias"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BloomIconMedal(
                                    iconResId = R.drawable.suas_denuncias,
                                    contentDescription = "Suas denúncias",
                                    outerSize = 54.dp,
                                    innerSize = 40.dp,
                                    iconSize = 22.dp
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Text(
                                    text = "Suas denúncias",
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        letterSpacing = (-0.2).sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            when {
                                isLoading -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(260.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = DeepForestGreen,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }

                                denuncias.isEmpty() -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(260.dp)
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Você ainda não possui denúncias registradas.",
                                            color = MediumForestGreen,
                                            textAlign = TextAlign.Center,
                                            style = TextStyle(
                                                color = MediumForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }
                                }

                                else -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        denuncias.forEach { denuncia ->
                                            CardHistoricoDenunciaItem(
                                                denuncia = denuncia,
                                                onClick = { onDenunciaClick(denuncia.id) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Header padrão do aplicativo Bloom fixado no topo
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveHistoricoPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveHistoricoPopup.QUICK_ACCESS else ActiveHistoricoPopup.NONE
                },
                isSosOpen = activePopup == ActiveHistoricoPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveHistoricoPopup.SOS else ActiveHistoricoPopup.NONE
                },
                onProfileClick = onProfileClick,
                onQuickAccessItemClick = onQuickAccessItemClick
            )

            // 5. Menu de navegação inferior padrão do aplicativo Bloom
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                selectedIndex = -1,
                onHomeClick = onHomeClick,
                onTabSelected = onTabSelected,
                isExplorePopupOpen = activePopup == ActiveHistoricoPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveHistoricoPopup.EXPLORE else ActiveHistoricoPopup.NONE
                },
                onExploreItemClick = onExploreItemClick
            )
        }
    }
}

/**
- Card individual em Liquid Glass puro para cada denúncia na lista "Suas denúncias",
- exibindo título, pílula de status, data/hora, contador de novas mensagens e seta (>).
 */
@Composable
fun CardHistoricoDenunciaItem(
    denuncia: DenunciaResumoUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidBadgeGreen = Color(0xFF364E32)
    val CardShape = RoundedCornerShape(22.dp)

    val textoMensagens = remember(denuncia.novasMensagens) {
        when {
            denuncia.novasMensagens <= 0 -> "Sem novas mensagens"
            denuncia.novasMensagens == 1 -> "1 nova mensagem"
            else -> "${denuncia.novasMensagens} novas mensagens"
        }
    }

    LiquidGlassSurface(
        modifier = modifier
            .height(122.dp)
            .clip(CardShape),
        cornerRadius = 22.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Linha superior: Título da denúncia + Pílula de status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = denuncia.titulo,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            letterSpacing = (-0.1).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .graphicsLayer()
                    )

                    BadgeStatusDenuncia(status = denuncia.status)
                }

                // Área inferior: Metadados (Data/Hora + Mensagens) à esquerda e seta (>) à direita
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // Linha de Data e Hora
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(SolidBadgeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.calendario),
                                    contentDescription = "Data e horário",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(Color.White),
                                    modifier = Modifier.size(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = denuncia.dataHoraFormatada,
                                color = MediumForestGreen,
                                style = TextStyle(
                                    color = MediumForestGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        // Linha de Novas Mensagens no Chat
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(SolidBadgeGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.chat_mensagem),
                                    contentDescription = "Mensagens",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(Color.White),
                                    modifier = Modifier.size(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = textoMensagens,
                                color = if (denuncia.novasMensagens > 0) DeepForestGreen else MediumForestGreen,
                                style = TextStyle(
                                    color = if (denuncia.novasMensagens > 0) DeepForestGreen else MediumForestGreen,
                                    fontWeight = if (denuncia.novasMensagens > 0) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Seta indicativa à direita (>)
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val w = size.width
                        val h = size.height
                        val chevron = Path().apply {
                            moveTo(w * 0.30f, h * 0.20f)
                            lineTo(w * 0.70f, h * 0.50f)
                            lineTo(w * 0.30f, h * 0.80f)
                        }
                        drawPath(
                            path = chevron,
                            color = DeepForestGreen,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
- Pílula clara de status ("Em andamento" ou "Encerrada") no canto superior
- direito de cada card de denúncia.
 */
@Composable
private fun BadgeStatusDenuncia(
    status: StatusDenuncia,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val SolidBadgeGreen = Color(0xFF364E32)
    val CreamPillColor = Color(0xFFF7F4EA).copy(alpha = 0.92f)

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(CreamPillColor)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.75f),
                shape = CircleShape
            )
            .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(SolidBadgeGreen),
            contentAlignment = Alignment.Center
        ) {
            when (status) {
                StatusDenuncia.EM_ANDAMENTO -> {
                    Image(
                        painter = painterResource(id = R.drawable.horario),
                        contentDescription = status.label,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(10.dp)
                    )
                }

                StatusDenuncia.ENCERRADA -> {
                    Canvas(modifier = Modifier.size(9.dp)) {
                        val w = size.width
                        val h = size.height
                        val checkPath = Path().apply {
                            moveTo(w * 0.16f, h * 0.53f)
                            lineTo(w * 0.41f, h * 0.77f)
                            lineTo(w * 0.85f, h * 0.25f)
                        }
                        drawPath(
                            path = checkPath,
                            color = Color.White,
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = status.label,
            color = DeepForestGreen,
            style = TextStyle(
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            ),
            maxLines = 1,
            modifier = Modifier.graphicsLayer()
        )
    }
}

/**
- Wrapper local que mede a altura real do conteúdo dinâmico e entrega uma altura
- explícita ao LiquidGlassSurface, garantindo que o efeito de refração, bisel
- luminoso e sombra renderizem sem alterar o LiquidGlassSurface.kt.
 */
@Composable
private fun LiquidGlassDynamicBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    showShadow: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    var measuredHeightPx by remember { mutableIntStateOf(0) }
    val shape = RoundedCornerShape(cornerRadius)

    Box(modifier = modifier) {
        if (measuredHeightPx > 0) {
            val heightDp = with(density) { measuredHeightPx.toDp() }
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .clip(shape),
                cornerRadius = cornerRadius,
                isInteractive = false,
                showShadow = showShadow
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .onSizeChanged { size ->
                    if (size.height > 0 && size.height != measuredHeightPx) {
                        measuredHeightPx = size.height
                    }
                },
            content = content
        )
    }
}