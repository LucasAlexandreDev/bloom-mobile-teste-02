/*
    Arquivo: DetalhesDenunciaScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Tela 3 do módulo de Denúncias do Bloom (Detalhes da Denúncia - GET /denuncia/{id}).
               Exibe dentro do container principal em Liquid Glass puro:
               - Cabeçalho com protocolo (#02481) e última atualização
               - Card "Acompanhamento" com linha do tempo de etapas (Enviada, Lida pela equipe,
                 Em andamento e Encerrada)
               - Card interativo "Mensagens da equipe" com contador de não lidas e acesso ao chat
               - Card "Informações da denúncia" (Tipo com medalha Liquid Glass, Quando, Onde e Envolvidos)
               - Card "Relato:" limitado às 4 primeiras linhas com reticências (...) e expansão limpa.
*/
package com.bloom.mobile.view.screen.denuncia

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import java.util.Locale

private enum class ActiveDetalhesPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

/**
 * Etapas possíveis da linha do tempo de acompanhamento da denúncia.
 */
enum class EtapaAcompanhamento {
    ENVIADA,
    LIDA_PELA_EQUIPE,
    EM_ANDAMENTO,
    ENCERRADA
}

/**
 * Modelo de apresentação completo dos detalhes de uma denúncia (GET /denuncia/{id}).
 */
data class DetalhesDenunciaUiModel(
    val id: Int,
    val protocolo: String,
    val ultimaAtualizacao: String,
    val etapaAtual: EtapaAcompanhamento,
    val dataEnviada: String,
    val dataLidaEquipe: String?,
    val dataEncerrada: String?,
    val mensagensNaoLidas: Int,
    val tipo: String,
    val quando: String,
    val onde: String,
    val envolvidos: String,
    val relato: String
)

private fun detalhesDenunciaExemplo(denunciaId: Int): DetalhesDenunciaUiModel {
    val protocoloFormatado = String.format(Locale.getDefault(), "%05d", if (denunciaId == 1) 2481 else denunciaId)
    return DetalhesDenunciaUiModel(
        id = denunciaId,
        protocolo = "#$protocoloFormatado",
        ultimaAtualizacao = "hoje, 14:32",
        etapaAtual = EtapaAcompanhamento.EM_ANDAMENTO,
        dataEnviada = "01 Jul  •  14:30",
        dataLidaEquipe = "02 Jul  •  15:30",
        dataEncerrada = null,
        mensagensNaoLidas = 67,
        tipo = "Bullying",
        quando = "Hoje  •  14:30",
        onde = "Sala B04",
        envolvidos = "Aluno(s) - Professor(es)",
        relato = "Durante a aula ontem alguns alunos fizeram comentários sobre mim, me deixando muito desconfortável e constrangido na frente da turma inteira, mesmo após eu pedir para pararem."
    )
}

@Composable
fun DetalhesDenunciaScreen(
    denunciaId: Int = 1,
    detalhes: DetalhesDenunciaUiModel = remember(denunciaId) { detalhesDenunciaExemplo(denunciaId) },
    isLoading: Boolean = false,
    onVoltarClick: () -> Unit = {},
    onAbrirChatEquipeClick: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    onExploreItemClick: (MenuExploreItem) -> Unit = {},
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    var activePopup by rememberSaveable { mutableStateOf(ActiveDetalhesPopup.NONE) }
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

            // 2. Conteúdo rolável da Tela 3 (Detalhes da Denúncia)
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

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Container principal em Liquid Glass puro
                LiquidGlassDynamicBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    cornerRadius = 32.dp,
                    showShadow = true
                ) {
                    CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(420.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = DeepForestGreen,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 22.dp)
                            ) {
                                // Cabeçalho do container: Medalha de segurança + Protocolo + Última atualização
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BloomIconMedal(
                                        iconResId = R.drawable.seguranca_escudo_perfil,
                                        contentDescription = "Denúncia ${detalhes.protocolo}",
                                        outerSize = 54.dp,
                                        innerSize = 40.dp,
                                        iconSize = 22.dp
                                    )

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Denúncia ${detalhes.protocolo}",
                                            color = DeepForestGreen,
                                            style = TextStyle(
                                                color = DeepForestGreen,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                letterSpacing = (-0.2).sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "Última atualização: ${detalhes.ultimaAtualizacao}",
                                            color = MediumForestGreen,
                                            style = TextStyle(
                                                color = MediumForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Seção 1: Status da denúncia ("Acompanhamento")
                                CardAcompanhamentoDenuncia(
                                    etapaAtual = detalhes.etapaAtual,
                                    dataEnviada = detalhes.dataEnviada,
                                    dataLidaEquipe = detalhes.dataLidaEquipe,
                                    dataEncerrada = detalhes.dataEncerrada,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Seção 2: Mensagens da equipe (abre o chat da denúncia)
                                CardMensagensEquipe(
                                    mensagensNaoLidas = detalhes.mensagensNaoLidas,
                                    onClick = { onAbrirChatEquipeClick(detalhes.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Seção 3: Informações da denúncia (Tipo, Quando, Onde, Envolvidos)
                                CardInformacoesDenuncia(
                                    tipo = detalhes.tipo,
                                    quando = detalhes.quando,
                                    onde = detalhes.onde,
                                    envolvidos = detalhes.envolvidos,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Seção 4: Relato (limitado às 4 primeiras linhas + "...")
                                CardRelatoResumoDenuncia(
                                    relato = detalhes.relato,
                                    modifier = Modifier.fillMaxWidth()
                                )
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
                isQuickAccessOpen = activePopup == ActiveDetalhesPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveDetalhesPopup.QUICK_ACCESS else ActiveDetalhesPopup.NONE
                },
                isSosOpen = activePopup == ActiveDetalhesPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveDetalhesPopup.SOS else ActiveDetalhesPopup.NONE
                },
                onProfileClick = onProfileClick,
                onQuickAccessItemClick = onQuickAccessItemClick
            )

            // 5. Menu de navegação inferior padrão do aplicativo Bloom
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                selectedIndex = 1,
                onTabSelected = onTabSelected,
                isExplorePopupOpen = activePopup == ActiveDetalhesPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveDetalhesPopup.EXPLORE else ActiveDetalhesPopup.NONE
                },
                onExploreItemClick = onExploreItemClick
            )
        }
    }
}

private enum class EstadoEtapaTimeline {
    CONCLUIDA,
    ATUAL,
    PENDENTE
}

private data class ItemEtapaTimeline(
    val titulo: String,
    val subtitulo: String?,
    val estado: EstadoEtapaTimeline
)

/**
 * Card "Acompanhamento" em Liquid Glass puro com linha do tempo vertical
 * das 4 etapas de tramitação da denúncia.
 */
@Composable
fun CardAcompanhamentoDenuncia(
    etapaAtual: EtapaAcompanhamento,
    dataEnviada: String,
    dataLidaEquipe: String?,
    dataEncerrada: String?,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CompletedGreen = Color(0xFF3A8E55)
    val CurrentAmber = Color(0xFFF0B11A)
    val PendingBorder = Color(0xFF5C6F5B)
    val CardShape = RoundedCornerShape(26.dp)

    val etapas = remember(etapaAtual, dataEnviada, dataLidaEquipe, dataEncerrada) {
        val indiceAtual = etapaAtual.ordinal

        fun estadoPara(indice: Int): EstadoEtapaTimeline = when {
            indice < indiceAtual -> EstadoEtapaTimeline.CONCLUIDA
            indice == indiceAtual -> {
                if (etapaAtual == EtapaAcompanhamento.ENCERRADA) {
                    EstadoEtapaTimeline.CONCLUIDA
                } else {
                    EstadoEtapaTimeline.ATUAL
                }
            }
            else -> EstadoEtapaTimeline.PENDENTE
        }

        listOf(
            ItemEtapaTimeline(
                titulo = "Enviada",
                subtitulo = dataEnviada,
                estado = estadoPara(0)
            ),
            ItemEtapaTimeline(
                titulo = "Lida pela equipe",
                subtitulo = when {
                    estadoPara(1) == EstadoEtapaTimeline.ATUAL -> "Etapa atual"
                    estadoPara(1) == EstadoEtapaTimeline.CONCLUIDA -> dataLidaEquipe
                    else -> null
                },
                estado = estadoPara(1)
            ),
            ItemEtapaTimeline(
                titulo = "Em andamento",
                subtitulo = when {
                    estadoPara(2) == EstadoEtapaTimeline.ATUAL -> "Etapa atual"
                    else -> null
                },
                estado = estadoPara(2)
            ),
            ItemEtapaTimeline(
                titulo = "Encerrada",
                subtitulo = dataEncerrada,
                estado = estadoPara(3)
            )
        )
    }

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 26.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                // Cabeçalho: Medalha + "Acompanhamento"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.suas_denuncias,
                        contentDescription = "Acompanhamento",
                        outerSize = 44.dp,
                        innerSize = 32.dp,
                        iconSize = 17.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Acompanhamento",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = (-0.1).sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Linha do tempo vertical
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp)
                ) {
                    etapas.forEachIndexed { index, etapa ->
                        val ehUltima = index == etapas.lastIndex
                        val proximaEtapa = if (!ehUltima) etapas[index + 1] else null

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Coluna do indicador circular + linha conectora vertical
                            Column(
                                modifier = Modifier
                                    .width(30.dp)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Círculo da etapa com halo suave
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (etapa.estado) {
                                                EstadoEtapaTimeline.ATUAL -> CurrentAmber.copy(alpha = 0.22f)
                                                EstadoEtapaTimeline.CONCLUIDA -> CompletedGreen.copy(alpha = 0.14f)
                                                EstadoEtapaTimeline.PENDENTE -> Color.White.copy(alpha = 0.45f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (etapa.estado) {
                                        EstadoEtapaTimeline.CONCLUIDA -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(CompletedGreen),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Canvas(modifier = Modifier.size(11.dp)) {
                                                    val w = size.width
                                                    val h = size.height
                                                    val check = Path().apply {
                                                        moveTo(w * 0.16f, h * 0.53f)
                                                        lineTo(w * 0.41f, h * 0.77f)
                                                        lineTo(w * 0.85f, h * 0.25f)
                                                    }
                                                    drawPath(
                                                        path = check,
                                                        color = Color.White,
                                                        style = Stroke(
                                                            width = 1.9.dp.toPx(),
                                                            cap = StrokeCap.Round,
                                                            join = StrokeJoin.Round
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        EstadoEtapaTimeline.ATUAL -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(CurrentAmber)
                                            )
                                        }

                                        EstadoEtapaTimeline.PENDENTE -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        width = 1.8.dp,
                                                        color = PendingBorder,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }

                                // Linha conectora vertical até a próxima etapa
                                if (!ehUltima) {
                                    val corLinha = when {
                                        etapa.estado == EstadoEtapaTimeline.CONCLUIDA &&
                                                proximaEtapa?.estado == EstadoEtapaTimeline.CONCLUIDA -> {
                                            CompletedGreen.copy(alpha = 0.65f)
                                        }
                                        etapa.estado == EstadoEtapaTimeline.CONCLUIDA &&
                                                proximaEtapa?.estado == EstadoEtapaTimeline.ATUAL -> {
                                            Color(0xFFB3BA68)
                                        }
                                        else -> {
                                            Color(0xFF9EB39C).copy(alpha = 0.65f)
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 20.dp)
                                            .background(corLinha)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Textos da etapa (Título + Data ou "Etapa atual")
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(
                                        top = if (etapa.subtitulo == null) 4.dp else 1.dp,
                                        bottom = if (ehUltima) 2.dp else 14.dp
                                    )
                            ) {
                                Text(
                                    text = etapa.titulo,
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.5.sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )

                                if (!etapa.subtitulo.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = etapa.subtitulo,
                                        color = MediumForestGreen,
                                        style = TextStyle(
                                            color = MediumForestGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        modifier = Modifier.graphicsLayer()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Card interativo "Mensagens da equipe" em Liquid Glass puro que navega
 * para o chat da denúncia ao ser tocado.
 */
@Composable
fun CardMensagensEquipe(
    mensagensNaoLidas: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CardShape = RoundedCornerShape(26.dp)

    val subtituloMensagens = remember(mensagensNaoLidas) {
        when {
            mensagensNaoLidas <= 0 -> "Nenhuma mensagem não lida"
            mensagensNaoLidas == 1 -> "1 mensagem não lida"
            else -> "$mensagensNaoLidas mensagens não lidas"
        }
    }

    LiquidGlassSurface(
        modifier = modifier
            .height(78.dp)
            .clip(CardShape),
        cornerRadius = 26.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BloomIconMedal(
                    iconResId = R.drawable.chat_mensagem,
                    contentDescription = "Mensagens da equipe",
                    outerSize = 46.dp,
                    innerSize = 34.dp,
                    iconSize = 18.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Mensagens da equipe",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            letterSpacing = (-0.1).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer()
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = subtituloMensagens,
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

                Spacer(modifier = Modifier.width(8.dp))

                // Seta indicativa (>)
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

/**
 * Card "Informações da denúncia" em Liquid Glass puro contendo as 4 pílulas:
 * Tipo (com medalha Liquid Glass + ícone vetorial), Quando, Onde e Envolvidos.
 */
@Composable
fun CardInformacoesDenuncia(
    tipo: String,
    quando: String,
    onde: String,
    envolvidos: String,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val CardShape = RoundedCornerShape(26.dp)

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 26.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                // Cabeçalho: Medalha + "Informações da denúncia"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.suas_denuncias,
                        contentDescription = "Informações da denúncia",
                        outerSize = 44.dp,
                        innerSize = 32.dp,
                        iconSize = 17.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Informações da denúncia",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = (-0.1).sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Tipo (com medalha Liquid Glass + ícone de etiqueta/tag desenhado em Canvas)
                    PillInformacaoDenuncia(
                        rotulo = "Tipo",
                        valor = tipo,
                        medalhaCustomizada = { MedalhaIconeTipoTag() }
                    )

                    // 2. Quando
                    PillInformacaoDenuncia(
                        rotulo = "Quando",
                        valor = quando,
                        iconeResId = R.drawable.horario
                    )

                    // 3. Onde
                    PillInformacaoDenuncia(
                        rotulo = "Onde",
                        valor = onde,
                        iconeResId = R.drawable.localizacao
                    )

                    // 4. Envolvidos
                    PillInformacaoDenuncia(
                        rotulo = "Envolvidos",
                        valor = envolvidos,
                        iconeResId = R.drawable.bullying
                    )
                }
            }
        }
    }
}

/**
 * Pílula individual de metadado dentro de "Informações da denúncia".
 */
@Composable
private fun PillInformacaoDenuncia(
    rotulo: String,
    valor: String,
    @DrawableRes iconeResId: Int? = null,
    medalhaCustomizada: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val PillShape = RoundedCornerShape(22.dp)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(PillShape),
        cornerRadius = 22.dp,
        isInteractive = false,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = PillShape
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (medalhaCustomizada != null) {
                    medalhaCustomizada()
                } else if (iconeResId != null) {
                    BloomIconMedal(
                        iconResId = iconeResId,
                        contentDescription = rotulo,
                        outerSize = 40.dp,
                        innerSize = 30.dp,
                        iconSize = 16.dp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        ) {
                            append("$rotulo: ")
                        }
                        withStyle(
                            style = SpanStyle(
                                color = MediumForestGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        ) {
                            append(valor)
                        }
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer()
                )
            }
        }
    }
}

/**
 * Medalha com anel externo em LiquidGlassSurface (idêntica ao BloomIconMedal)
 * e círculo interno verde escuro contendo o ícone de etiqueta/tag desenhado em Canvas.
 */
@Composable
private fun MedalhaIconeTipoTag() {
    val InnerSolidGreen = Color(0xFF364E32)

    LiquidGlassSurface(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape),
        cornerRadius = 20.dp,
        isInteractive = false,
        showShadow = false
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.50f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(InnerSolidGreen),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height

                    val tagPath = Path().apply {
                        moveTo(w * 0.20f, h * 0.20f)
                        lineTo(w * 0.52f, h * 0.20f)
                        lineTo(w * 0.84f, h * 0.52f)
                        lineTo(w * 0.52f, h * 0.84f)
                        lineTo(w * 0.20f, h * 0.52f)
                        close()
                    }
                    drawPath(
                        path = tagPath,
                        color = Color.White
                    )

                    // Furo da etiqueta
                    drawCircle(
                        color = InnerSolidGreen,
                        radius = w * 0.065f,
                        center = Offset(w * 0.36f, h * 0.36f)
                    )
                }
            }
        }
    }
}

/**
 * Card "Relato:" em Liquid Glass puro que exibe no máximo as 4 primeiras linhas
 * do relato com reticências ("...") e botão "Ver completo v" / "Ver menos ^"
 * com atualização limpa de altura (sem gargalo de shader frame a frame).
 */
@Composable
fun CardRelatoResumoDenuncia(
    relato: String,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CardShape = RoundedCornerShape(26.dp)
    val PillButtonColor = Color(0xFFF7F4EA).copy(alpha = 0.88f)

    var relatoExpandido by rememberSaveable { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (relatoExpandido) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "relato_chevron_rotation"
    )

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 26.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                // Cabeçalho: Medalha + "Relato:"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.suas_denuncias,
                        contentDescription = "Relato",
                        outerSize = 44.dp,
                        innerSize = 32.dp,
                        iconSize = 17.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Relato:",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = (-0.1).sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Texto do relato limitado às 4 primeiras linhas + reticências ("...")
                Text(
                    text = "“$relato”",
                    color = MediumForestGreen,
                    style = TextStyle(
                        color = MediumForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    maxLines = if (relatoExpandido) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 4.dp)
                        .graphicsLayer()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Pílula "Ver completo v" / "Ver menos ^"
                Row(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(CircleShape)
                        .background(PillButtonColor)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.80f),
                            shape = CircleShape
                        )
                        .clickable { relatoExpandido = !relatoExpandido }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (relatoExpandido) "Ver menos" else "Ver completo",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Canvas(
                        modifier = Modifier
                            .size(11.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    ) {
                        val w = size.width
                        val h = size.height
                        val downChevron = Path().apply {
                            moveTo(w * 0.18f, h * 0.34f)
                            lineTo(w * 0.50f, h * 0.68f)
                            lineTo(w * 0.82f, h * 0.34f)
                        }
                        drawPath(
                            path = downChevron,
                            color = DeepForestGreen,
                            style = Stroke(
                                width = 1.8.dp.toPx(),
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
 * Wrapper local que mede a altura real do conteúdo dinâmico e entrega uma altura
 * explícita ao LiquidGlassSurface, garantindo que o efeito de refração, bisel
 * luminoso e sombra renderizem sem alterar o LiquidGlassSurface.kt.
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