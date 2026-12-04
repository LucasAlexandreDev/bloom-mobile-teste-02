/*
    Arquivo: TesteScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Tela Home completa com fundo em Liquid Glass, Header, CardHome,
               CardUltimaSessao, MomentoBloom, CalendarioTarefasSection (com feriados
               e datas comemorativas) e overlays modais animados em Liquid Glass puro.
*/

package com.bloom.mobile.view.screen.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bloom.mobile.R
import com.bloom.mobile.model.UltimaSessao
import com.bloom.mobile.model.home.MomentoBloomData
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import com.bloom.mobile.view.composable.home.CalendarioTarefasSection
import com.bloom.mobile.view.composable.home.Header
import com.bloom.mobile.view.composable.home.MenuNavegationButton
import com.bloom.mobile.view.composable.home.NovaTarefaLiquidOverlay
import com.bloom.mobile.view.composable.home.SeletorAnoLiquidOverlay
import com.bloom.mobile.view.composable.poupap.home.QuickAccessItem
import com.bloom.mobile.viewModel.home.HomeViewModel
import kotlinx.coroutines.delay

private enum class ActiveHomePopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

@Composable
fun HomeScreen(
    nomeUsuario: String = "Liv",
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    homeViewModel: HomeViewModel = viewModel(),
    onNavegarParaSessao: (String) -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {}
){
    var activePopup by rememberSaveable { mutableStateOf(ActiveHomePopup.NONE) }
    var mostrarSeletorAno by rememberSaveable { mutableStateOf(false) }
    var mostrarNovaTarefa by rememberSaveable { mutableStateOf(false) }

    val ultimaSessao by homeViewModel.ultimaSessao.collectAsState()
    val mesAtual by homeViewModel.mesAtual.collectAsState()
    val diaSelecionado by homeViewModel.diaSelecionado.collectAsState()
    val todasTarefas by homeViewModel.todasTarefas.collectAsState()

    val tarefasDoDia = remember(todasTarefas, diaSelecionado) {
        homeViewModel.filtrarEOrdenarTarefasDoDia(todasTarefas, diaSelecionado)
    }

    val diasComTarefas = remember(todasTarefas) {
        todasTarefas.map { it.data }.toSet()
    }

    val feriadosDoMes = remember(mesAtual) {
        homeViewModel.obterFeriadosDoMes(mesAtual)
    }

    val dataComemorativaAtual = remember(diaSelecionado) {
        homeViewModel.obterDataComemorativaDoDia(diaSelecionado)
    }

    val scrollState = rememberScrollState()

    ProvideLiquidBackdrop(backdropResId = backgroundResId) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Imagem de fundo preenchendo toda a tela sem corte/faixa lateral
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

            // 2. Conteúdo rolável da Home
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .padding(top = 112.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                CardHome(
                    nomeUsuario = nomeUsuario
                )

                CardUltimaSessao(
                    sessao = ultimaSessao,
                    onClick = { onNavegarParaSessao(ultimaSessao.rotaDestino) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                MomentoBloom(
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                CalendarioTarefasSection(
                    mesAtual = mesAtual,
                    diaSelecionado = diaSelecionado,
                    tarefasDoDia = tarefasDoDia,
                    diasComTarefas = diasComTarefas,
                    feriadosDoMes = feriadosDoMes,
                    dataComemorativaAtual = dataComemorativaAtual,
                    onSelecionarDia = { homeViewModel.selecionarDia(it) },
                    onMesAnterior = { homeViewModel.irParaMesAnterior() },
                    onProximoMes = { homeViewModel.irParaProximoMes() },
                    onAbrirSeletorAno = { mostrarSeletorAno = true },
                    onAbrirNovaTarefa = { mostrarNovaTarefa = true },
                    onIncrementarTarefa = { homeViewModel.incrementarTarefa(it) },
                    onDecrementarTarefa = { homeViewModel.decrementarTarefa(it) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // 3. Header e popups superiores
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveHomePopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveHomePopup.QUICK_ACCESS else ActiveHomePopup.NONE
                },

                onQuickAccessItemClick = { item ->
                    onQuickAccessItemClick(item)
                },

                isSosOpen = activePopup == ActiveHomePopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveHomePopup.SOS else ActiveHomePopup.NONE
                }
            )

            // 4. Barra inferior e popup Explorar
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                isExplorePopupOpen = activePopup == ActiveHomePopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveHomePopup.EXPLORE else ActiveHomePopup.NONE
                }
            )

            // 5. Overlays modais em Liquid Glass 100% puro com animação fluida
            Box(modifier = Modifier.fillMaxSize().zIndex(30f)) {
                SeletorAnoLiquidOverlay(
                    visivel = mostrarSeletorAno,
                    anoAtual = mesAtual.year,
                    onDismiss = { mostrarSeletorAno = false },
                    onAnoSelecionado = { anoEscolhido ->
                        homeViewModel.selecionarAno(anoEscolhido)
                    }
                )

                NovaTarefaLiquidOverlay(
                    visivel = mostrarNovaTarefa,
                    onDismiss = { mostrarNovaTarefa = false },
                    onConfirmar = { titulo, meta, iconeUri ->
                        homeViewModel.adicionarNovaTarefa(titulo, meta, iconeUri)
                    }
                )
            }
        }
    }
}

@Composable
fun CardUltimaSessao(
    sessao: UltimaSessao,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes plantaResId: Int = R.drawable.planta_ultima_acao,
    @DrawableRes playerResId: Int = R.drawable.player,
    @DrawableRes estrelasResId: Int = R.drawable.estrela_player
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(108.dp)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxSize()
                .clip(CardShape),
            cornerRadius = 24.dp,
            isInteractive = true,
            showShadow = true,
            onClick = onClick
        ) {
            CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 84.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = sessao.iconeResId,
                        contentDescription = sessao.nomeSessao,
                        outerSize = 64.dp,
                        innerSize = 48.dp,
                        iconSize = 28.dp,
                        iconTint = null
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Continue de onde parou",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp,
                                letterSpacing = 0.1.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    style = SpanStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp,
                                        letterSpacing = 0.2.sp
                                    )
                                ) {
                                    append(sessao.nomeSessao)
                                }
                                if (sessao.detalheSessao.isNotBlank()) {
                                    withStyle(
                                        style = SpanStyle(
                                            color = MediumForestGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            letterSpacing = 0.15.sp
                                        )
                                    ) {
                                        append(" - ${sessao.detalheSessao}")
                                    }
                                }
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = sessao.tempoRestante,
                            color = MediumForestGreen,
                            style = TextStyle(
                                color = MediumForestGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                letterSpacing = 0.2.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )
                    }
                }
            }
        }

        Image(
            painter = painterResource(id = plantaResId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-10).dp, y = 24.dp)
                .size(86.dp)
                .zIndex(2f)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 12.dp)
                .size(54.dp)
                .zIndex(2f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = playerResId),
                contentDescription = "Continuar ${sessao.nomeSessao}",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(48.dp)
                    .offset(y = 14.dp)
                    .graphicsLayer {
                        scaleX = 3.4f
                        scaleY = 3.4f
                    }
                    .clickable(onClick = onClick)
            )

            Image(
                painter = painterResource(id = estrelasResId),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-22).dp)
                    .size(24.dp)
            )
        }
    }
}

@Composable
fun MomentoBloom(
    modifier: Modifier = Modifier,
    frases: Array<String> = MomentoBloomData.frases,
    @DrawableRes plantaSuperiorResId: Int = R.drawable.broto_momento_bloom,
    @DrawableRes plantaDireitaResId: Int = R.drawable.planta_momento_bloom
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val PhraseForestGreen = Color(0xFF42593B)
    val AccentLeafGreen = Color(0xFF5A8A3C)
    val CardShape = RoundedCornerShape(24.dp)

    var indiceAtual by rememberSaveable { mutableIntStateOf(0) }
    var textoVisivel by remember { mutableStateOf(frases.firstOrNull().orEmpty()) }
    var visivel by remember { mutableStateOf(true) }
    var animando by remember { mutableStateOf(false) }
    var gatilhoTroca by remember { mutableIntStateOf(0) }

    val alphaFrase by animateFloatAsState(
        targetValue = if (visivel) 1f else 0f,
        animationSpec = tween(durationMillis = 520),
        label = "momento_bloom_fade"
    )
    val deslocamentoYFrase by animateFloatAsState(
        targetValue = if (visivel) 0f else -10f,
        animationSpec = tween(durationMillis = 520),
        label = "momento_bloom_slide"
    )

    val escalaBroto by animateFloatAsState(
        targetValue = if (animando) 1.22f else 1f,
        animationSpec = spring(
            dampingRatio = 0.45f,
            stiffness = 260f
        ),
        label = "momento_bloom_sprout_scale"
    )
    val rotacaoBroto by animateFloatAsState(
        targetValue = if (animando) -14f else 0f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 240f
        ),
        label = "momento_bloom_sprout_rotation"
    )

    val cursorAlpha by animateFloatAsState(
        targetValue = if (animando && visivel) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "momento_bloom_cursor"
    )

    LaunchedEffect(gatilhoTroca) {
        if (gatilhoTroca == 0 || frases.isEmpty()) return@LaunchedEffect

        animando = true
        visivel = false
        delay(540L)

        val proximoIndice = (indiceAtual + 1) % frases.size
        indiceAtual = proximoIndice
        val proximaFrase = frases[proximoIndice]
        textoVisivel = ""
        visivel = true

        for (i in 1..proximaFrase.length) {
            textoVisivel = proximaFrase.substring(0, i)
            val charAtual = proximaFrase[i - 1]
            val pausa = when (charAtual) {
                ',', ';' -> 130L
                '.', '!', '?' -> 180L
                else -> 38L
            }
            delay(pausa)
        }

        delay(180L)
        animando = false
    }

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(CardShape),
        cornerRadius = 24.dp,
        isInteractive = true,
        showShadow = true,
        onClick = {
            if (!animando && frases.size > 1) {
                gatilhoTroca++
            }
        }
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = plantaDireitaResId),
                    contentDescription = null,
                    alignment = Alignment.CenterEnd,
                    contentScale = ContentScale.FillHeight,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 22.dp, top = 20.dp, end = 128.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = plantaSuperiorResId),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    scaleX = escalaBroto
                                    scaleY = escalaBroto
                                    rotationZ = rotacaoBroto
                                }
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Momento Bloom",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                letterSpacing = 0.1.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = buildAnnotatedString {
                            append(textoVisivel)
                            if (cursorAlpha > 0.05f) {
                                withStyle(
                                    style = SpanStyle(
                                        color = AccentLeafGreen.copy(alpha = cursorAlpha),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append(" |")
                                }
                            }
                        },
                        color = PhraseForestGreen,
                        style = TextStyle(
                            color = PhraseForestGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            lineHeight = 22.sp,
                            letterSpacing = 0.15.sp
                        ),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            alpha = alphaFrase
                            translationY = deslocamentoYFrase
                        }
                    )
                }
            }
        }
    }
}