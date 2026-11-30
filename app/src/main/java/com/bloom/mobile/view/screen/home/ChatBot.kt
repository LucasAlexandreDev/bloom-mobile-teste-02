/*
    Arquivo: ChatbotScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Tela completa do Chatbot (CapybaraBot) otimizada para fluidez e toque
               instantâneo (sem recompilação excessiva de shaders na lista),
               com Histórico "Meus Blooms", exclusão individual sem conflito de toque,
               conversas longas (10+ turnos) e bloqueio imediato para SOS.
*/

package com.bloom.mobile.view.screen.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.model.chatbot.BancoConversasCapybaraBot
import com.bloom.mobile.model.chatbot.ResultadoAnaliseChat
import com.bloom.mobile.view.composable.common.BloomBackButton
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import com.bloom.mobile.view.composable.home.Header
import com.bloom.mobile.view.composable.home.MenuNavegationButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class ActiveChatbotPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

private enum class ModoContainerChatbot {
    BOAS_VINDAS,
    CONVERSA_ATIVA,
    HISTORICO_BLOOMS
}

private data class OpcaoConversaInicial(
    val id: String,
    val titulo: String,
    @DrawableRes val iconeResId: Int,
    val frasePronta: String
)

private data class MensagemChatSimulada(
    val id: String,
    val texto: String,
    val enviadaPeloUsuario: Boolean,
    val horario: String
)

private data class SessaoHistoricoBloom(
    val id: String,
    val titulo: String,
    val mensagens: List<MensagemChatSimulada>,
    val interrompidaPorSos: Boolean = false
)

@Composable
fun ChatbotScreen(
    nomeUsuario: String = "Manoel",
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    @DrawableRes capivaraResId: Int = R.drawable.chatbot_capivara,
    @DrawableRes historyIconResId: Int = R.drawable.historico,
    onVoltar: () -> Unit = {}
) {
    var activePopup by rememberSaveable { mutableStateOf(ActiveChatbotPopup.NONE) }
    var exibindoHistorico by rememberSaveable { mutableStateOf(false) }

    ProvideLiquidBackdrop(backdropResId = backgroundResId) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Fundo padrão do app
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

            // 2. Área central entre o Header e o MenuNavegationButton
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(
                        top = 104.dp,
                        bottom = 104.dp,
                        start = 20.dp,
                        end = 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Linha superior: Voltar à esquerda + Histórico à direita
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomBackButton(
                        onClick = {
                            if (exibindoHistorico) {
                                exibindoHistorico = false
                            } else {
                                onVoltar()
                            }
                        },
                        largura = 196.dp,
                        altura = 54.dp
                    )

                    BotaoHistoricoConversas(
                        iconResId = historyIconResId,
                        ativo = exibindoHistorico,
                        onClick = { exibindoHistorico = !exibindoHistorico }
                    )
                }

                // Card central com proporção equilibrada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    VamosConversarCard(
                        nomeUsuario = nomeUsuario,
                        capivaraResId = capivaraResId,
                        exibindoHistorico = exibindoHistorico,
                        onFecharHistorico = { exibindoHistorico = false },
                        onAbrirSos = { activePopup = ActiveChatbotPopup.SOS },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 450.dp, max = 536.dp)
                    )
                }
            }

            // 3. Header superior
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveChatbotPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveChatbotPopup.QUICK_ACCESS else ActiveChatbotPopup.NONE
                },
                isSosOpen = activePopup == ActiveChatbotPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveChatbotPopup.SOS else ActiveChatbotPopup.NONE
                }
            )

            // 4. Barra de navegação inferior
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                isExplorePopupOpen = activePopup == ActiveChatbotPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveChatbotPopup.EXPLORE else ActiveChatbotPopup.NONE
                }
            )
        }
    }
}

@Composable
private fun BotaoHistoricoConversas(
    @DrawableRes iconResId: Int,
    ativo: Boolean,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape),
        cornerRadius = 27.dp,
        isInteractive = false,
        showShadow = true
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            BloomIconMedal(
                iconResId = iconResId,
                contentDescription = if (ativo) "Fechar histórico" else "Histórico de conversas",
                outerSize = 40.dp,
                innerSize = 31.dp,
                iconSize = 17.dp,
                iconTint = Color.White
            )
        }
    }
}

@Composable
fun VamosConversarCard(
    nomeUsuario: String,
    @DrawableRes capivaraResId: Int = R.drawable.chatbot_capivara,
    exibindoHistorico: Boolean = false,
    onFecharHistorico: () -> Unit = {},
    onAbrirSos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val IconDarkGreen = Color(0xFF364E32)
    val SosAlertRed = Color(0xFFD9534F)
    val CardShape = RoundedCornerShape(32.dp)

    var textoMensagem by rememberSaveable { mutableStateOf("") }
    var botDigitando by remember { mutableStateOf(false) }
    var chatInterrompidoPorSos by rememberSaveable { mutableStateOf(false) }
    var mensagemAlertaSos by rememberSaveable { mutableStateOf("") }
    var sessaoAtualId by rememberSaveable { mutableStateOf("sessao_inicial") }
    var contadorIdMensagem by remember { mutableIntStateOf(1) }

    val mensagens = remember { mutableStateListOf<MensagemChatSimulada>() }
    val turnoPorCategoria = remember { mutableMapOf<String, Int>() }

    val historicoSessoes = remember {
        mutableStateListOf(
            SessaoHistoricoBloom(
                id = "hist_1",
                titulo = "Porque me sinto preocupado?",
                mensagens = listOf(
                    MensagemChatSimulada("h1_1", "Porque me sinto preocupado com as provas dessa semana?", true, "14:10"),
                    MensagemChatSimulada(
                        "h1_2",
                        "A pressão das provas e trabalhos acumula rápido mesmo, $nomeUsuario. Quando tudo parece urgente ao mesmo tempo, qual matéria ou atividade está pesando mais na sua cabeça agora?",
                        false,
                        "14:10"
                    )
                )
            ),
            SessaoHistoricoBloom(
                id = "hist_2",
                titulo = "Como organizar minha rotina?",
                mensagens = listOf(
                    MensagemChatSimulada("h2_1", "Como organizar minha rotina de estudos sem ficar exausto?", true, "16:42"),
                    MensagemChatSimulada(
                        "h2_2",
                        "Cansaço acumulado não passa só dormindo correndo; ele pede diminuir a autocobrança. Em qual parte do dia você sente que a sua energia cai mais?",
                        false,
                        "16:42"
                    )
                )
            ),
            SessaoHistoricoBloom(
                id = "hist_3",
                titulo = "Cobranças em casa e na escola",
                mensagens = listOf(
                    MensagemChatSimulada("h3_1", "Às vezes sinto muita cobrança em casa e na escola ao mesmo tempo.", true, "19:05"),
                    MensagemChatSimulada(
                        "h3_2",
                        "Questões dentro de casa mexem muito com a gente porque é onde esperamos encontrar calma. O que aconteceu por aí?",
                        false,
                        "19:05"
                    )
                )
            )
        )
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val formatadorHora = remember { DateTimeFormatter.ofPattern("HH:mm") }

    val opcoesConversa = remember {
        listOf(
            OpcaoConversaInicial(
                id = "refletir",
                titulo = "Quero refletir",
                iconeResId = R.drawable.cloud,
                frasePronta = "Quero refletir um pouco sobre o que tenho sentido ultimamente."
            ),
            OpcaoConversaInicial(
                id = "meu_dia",
                titulo = "Meu dia",
                iconeResId = R.drawable.sun,
                frasePronta = "Quero te contar como foi o meu dia hoje na escola e na minha rotina."
            ),
            OpcaoConversaInicial(
                id = "desabafar",
                titulo = "Desabafar",
                iconeResId = R.drawable.leaf,
                frasePronta = "Preciso desabafar sobre algumas cobranças que estão pesando na minha mente."
            ),
            OpcaoConversaInicial(
                id = "conversa",
                titulo = "Só na conversa",
                iconeResId = R.drawable.heart,
                frasePronta = "Não tenho um motivo específico, só quero conversar um pouco para distrair."
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "capivara_float")
    val deslocamentoCapivaraY by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "capivara_offset_y"
    )

    fun salvarSessaoNoHistorico() {
        if (mensagens.isEmpty()) return
        val primeiraPergunta = mensagens.firstOrNull { it.enviadaPeloUsuario }?.texto ?: "Nova conversa"
        val tituloFormatado = if (primeiraPergunta.length > 32) {
            primeiraPergunta.take(32).trimEnd() + "..."
        } else {
            primeiraPergunta
        }
        val indiceExistente = historicoSessoes.indexOfFirst { it.id == sessaoAtualId }
        val itemAtualizado = SessaoHistoricoBloom(
            id = sessaoAtualId,
            titulo = tituloFormatado,
            mensagens = mensagens.toList(),
            interrompidaPorSos = chatInterrompidoPorSos
        )
        if (indiceExistente >= 0) {
            historicoSessoes[indiceExistente] = itemAtualizado
        } else {
            historicoSessoes.add(0, itemAtualizado)
        }
    }

    fun iniciarNovaConversa() {
        mensagens.clear()
        turnoPorCategoria.clear()
        textoMensagem = ""
        botDigitando = false
        chatInterrompidoPorSos = false
        mensagemAlertaSos = ""
        sessaoAtualId = "sessao_${System.currentTimeMillis()}"
        onFecharHistorico()
    }

    fun enviarMensagemAtual() {
        val conteudo = textoMensagem.trim()
        if (conteudo.isEmpty() || botDigitando || chatInterrompidoPorSos) return

        val horaAgora = LocalTime.now().format(formatadorHora)
        val idUsr = "usr_${contadorIdMensagem++}"
        mensagens.add(
            MensagemChatSimulada(
                id = idUsr,
                texto = conteudo,
                enviadaPeloUsuario = true,
                horario = horaAgora
            )
        )
        textoMensagem = ""
        focusManager.clearFocus()
        salvarSessaoNoHistorico()

        val totalTurnosUsuario = mensagens.count { it.enviadaPeloUsuario }

        coroutineScope.launch {
            delay(50L)
            if (mensagens.isNotEmpty()) {
                listState.scrollToItem(mensagens.lastIndex)
            }
            botDigitando = true
            delay(750L)

            when (
                val resultado = BancoConversasCapybaraBot.analisarEResponder(
                    mensagemUsuario = conteudo,
                    nomeUsuario = nomeUsuario,
                    totalTurnosUsuario = totalTurnosUsuario,
                    turnoPorCategoria = turnoPorCategoria
                )
            ) {
                is ResultadoAnaliseChat.InterrupcaoRiscoSos -> {
                    botDigitando = false
                    chatInterrompidoPorSos = true
                    mensagemAlertaSos = resultado.mensagemAcolhimento
                    salvarSessaoNoHistorico()
                }
                is ResultadoAnaliseChat.RespostaNormal -> {
                    botDigitando = false
                    val idBot = "bot_${contadorIdMensagem++}"
                    mensagens.add(
                        MensagemChatSimulada(
                            id = idBot,
                            texto = resultado.texto,
                            enviadaPeloUsuario = false,
                            horario = LocalTime.now().format(formatadorHora)
                        )
                    )
                    salvarSessaoNoHistorico()
                }
            }
        }
    }

    LaunchedEffect(mensagens.size, botDigitando, chatInterrompidoPorSos) {
        if (mensagens.isNotEmpty()) {
            val ultimoIndice = if (botDigitando || chatInterrompidoPorSos) {
                mensagens.size
            } else {
                mensagens.lastIndex
            }
            listState.animateScrollToItem(ultimoIndice)
        }
    }

    val modoAtual = when {
        exibindoHistorico -> ModoContainerChatbot.HISTORICO_BLOOMS
        mensagens.isEmpty() -> ModoContainerChatbot.BOAS_VINDAS
        else -> ModoContainerChatbot.CONVERSA_ATIVA
    }

    // Único LiquidGlassSurface estrutural externo (evita sobrecarga de shader e travamentos)
    LiquidGlassSurface(
        modifier = modifier.clip(CardShape),
        cornerRadius = 32.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            when (modoAtual) {
                // =========================================================================
                // MODO 1: HISTÓRICO DE CONVERSAS ("Meus Blooms")
                // =========================================================================
                ModoContainerChatbot.HISTORICO_BLOOMS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BloomIconMedal(
                                iconResId = R.drawable.leaf,
                                contentDescription = "Meus Blooms",
                                outerSize = 44.dp,
                                innerSize = 33.dp,
                                iconSize = 17.dp,
                                iconTint = Color.White
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Meus Blooms",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 21.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (historicoSessoes.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Nenhuma conversa salva ainda.\nToque em + Bloom para começar!",
                                    color = MediumForestGreen,
                                    style = TextStyle(
                                        color = MediumForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        lineHeight = 20.sp
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.graphicsLayer()
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = historicoSessoes,
                                    key = { it.id }
                                ) { sessao ->
                                    ItemHistoricoBloomCard(
                                        sessao = sessao,
                                        onAbrir = {
                                            sessaoAtualId = sessao.id
                                            mensagens.clear()
                                            mensagens.addAll(sessao.mensagens)
                                            chatInterrompidoPorSos = sessao.interrompidaPorSos
                                            mensagemAlertaSos = if (sessao.interrompidaPorSos) {
                                                "Esta conversa foi interrompida anteriormente para priorizar sua segurança. Acione o SOS se precisar de apoio imediato."
                                            } else {
                                                ""
                                            }
                                            onFecharHistorico()
                                        },
                                        onExcluir = {
                                            historicoSessoes.remove(sessao)
                                            if (sessao.id == sessaoAtualId) {
                                                mensagens.clear()
                                                chatInterrompidoPorSos = false
                                                mensagemAlertaSos = ""
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .background(IconDarkGreen)
                                    .clickable { iniciarNovaConversa() }
                                    .padding(horizontal = 22.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "+",
                                    color = Color.White,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 22.sp,
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.offset(y = (-0.5).dp)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "Bloom",
                                    color = Color.White,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // =========================================================================
                // MODO 2 E 3: BOAS-VINDAS OU CONVERSA ATIVA + BARRA DE MENSAGEM
                // =========================================================================
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (modoAtual == ModoContainerChatbot.BOAS_VINDAS) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Olá, $nomeUsuario",
                                        color = DeepForestGreen,
                                        style = TextStyle(
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 31.sp,
                                            letterSpacing = 0.2.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.graphicsLayer()
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Vamos conversar?",
                                        color = MediumForestGreen,
                                        style = TextStyle(
                                            color = MediumForestGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.5.sp
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.graphicsLayer()
                                    )
                                }

                                Image(
                                    painter = painterResource(id = capivaraResId),
                                    contentDescription = "CapybaraBot",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(148.dp)
                                        .graphicsLayer {
                                            translationY = deslocamentoCapivaraY
                                        }
                                )

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    opcoesConversa.chunked(2).forEach { linhaOpcoes ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            linhaOpcoes.forEach { opcao ->
                                                OpcaoConversaChip(
                                                    opcao = opcao,
                                                    onClick = {
                                                        textoMensagem = opcao.frasePronta
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Conversa ativa
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = capivaraResId),
                                        contentDescription = "CapybaraBot",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(38.dp)
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CapybaraBot",
                                            color = DeepForestGreen,
                                            style = TextStyle(
                                                color = DeepForestGreen,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                        Text(
                                            text = when {
                                                chatInterrompidoPorSos -> "atendimento interrompido • apoio SOS"
                                                botDigitando -> "digitando..."
                                                else -> "online para você"
                                            },
                                            color = if (chatInterrompidoPorSos) SosAlertRed else MediumForestGreen,
                                            style = TextStyle(
                                                color = if (chatInterrompidoPorSos) SosAlertRed else MediumForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.35f))
                                            .clickable { iniciarNovaConversa() }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "+ Novo",
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    items(
                                        items = mensagens,
                                        key = { it.id }
                                    ) { msg ->
                                        BolhaMensagemChatLeve(
                                            mensagem = msg,
                                            capivaraResId = capivaraResId
                                        )
                                    }

                                    if (botDigitando) {
                                        item(key = "indicador_digitando") {
                                            BolhaDigitandoCapybaraLeve(capivaraResId = capivaraResId)
                                        }
                                    }

                                    if (chatInterrompidoPorSos) {
                                        item(key = "card_interrupcao_sos") {
                                            CardAlertaInterrupcaoSos(
                                                mensagem = mensagemAlertaSos,
                                                onAcionarSos = onAbrirSos,
                                                onIniciarNovaConversa = { iniciarNovaConversa() }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Barra inferior de mensagem com toque instantâneo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.44f))
                                    .border(1.2.dp, Color.White.copy(alpha = 0.72f), CircleShape)
                                    .padding(start = 8.dp, end = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BloomIconMedal(
                                        iconResId = R.drawable.leaf,
                                        contentDescription = null,
                                        outerSize = 38.dp,
                                        innerSize = 29.dp,
                                        iconSize = 15.dp,
                                        iconTint = Color.White
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (textoMensagem.isEmpty()) {
                                            Text(
                                                text = if (chatInterrompidoPorSos) {
                                                    "Chat interrompido • Use o SOS"
                                                } else {
                                                    "Escreva uma mensagem"
                                                },
                                                color = MediumForestGreen.copy(alpha = 0.85f),
                                                style = TextStyle(
                                                    color = MediumForestGreen.copy(alpha = 0.85f),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.graphicsLayer()
                                            )
                                        }

                                        BasicTextField(
                                            value = textoMensagem,
                                            onValueChange = {
                                                if (!chatInterrompidoPorSos) textoMensagem = it
                                            },
                                            enabled = !chatInterrompidoPorSos,
                                            singleLine = true,
                                            cursorBrush = SolidColor(IconDarkGreen),
                                            textStyle = TextStyle(
                                                color = DeepForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            ),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                            keyboardActions = KeyboardActions(
                                                onSend = { enviarMensagemAtual() }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            val podeEnviar = textoMensagem.isNotBlank() && !botDigitando && !chatInterrompidoPorSos
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.44f))
                                    .border(1.2.dp, Color.White.copy(alpha = 0.72f), CircleShape)
                                    .clickable(enabled = podeEnviar) { enviarMensagemAtual() },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (podeEnviar) {
                                                IconDarkGreen
                                            } else {
                                                IconDarkGreen.copy(alpha = 0.55f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.sent),
                                        contentDescription = "Enviar mensagem",
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.tint(Color.White),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Esta é uma conversa com um chatbot controlado por ia e não com uma pessoa real.",
                            color = DeepForestGreen.copy(alpha = 0.85f),
                            style = TextStyle(
                                color = DeepForestGreen.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                lineHeight = 13.5.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .graphicsLayer()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemHistoricoBloomCard(
    sessao: SessaoHistoricoBloom,
    onAbrir: () -> Unit,
    onExcluir: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val CardShape = RoundedCornerShape(18.dp)

    // Áreas de toque separadas entre o texto (abrir) e a lixeira (excluir) para zero conflito de clique
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CardShape)
            .background(Color.White.copy(alpha = 0.42f))
            .border(1.1.dp, Color.White.copy(alpha = 0.68f), CardShape)
            .padding(start = 16.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onAbrir),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = sessao.titulo,
                color = DeepForestGreen,
                style = TextStyle(
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer()
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onExcluir),
            contentAlignment = Alignment.Center
        ) {
            BloomIconMedal(
                iconResId = R.drawable.trash,
                contentDescription = "Excluir conversa",
                outerSize = 32.dp,
                innerSize = 24.dp,
                iconSize = 13.dp,
                iconTint = Color.White
            )
        }
    }
}

@Composable
private fun CardAlertaInterrupcaoSos(
    mensagem: String,
    onAcionarSos: () -> Unit,
    onIniciarNovaConversa: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val SosRed = Color(0xFFE05252)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFFFF4F4).copy(alpha = 0.95f))
            .border(1.5.dp, SosRed.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SosRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "!",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Conversa interrompida • Apoio SOS",
                    color = SosRed,
                    style = TextStyle(
                        color = SosRed,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp
                    )
                )
            }

            Text(
                text = mensagem,
                color = DeepForestGreen,
                style = TextStyle(
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            )

            Text(
                text = "Ligue gratuitamente para o CVV (188) — atendimento 24h, sigiloso e acolhedor — ou toque abaixo para abrir os contatos de emergência.",
                color = DeepForestGreen.copy(alpha = 0.85f),
                style = TextStyle(
                    color = DeepForestGreen.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(SosRed)
                        .clickable(onClick = onAcionarSos),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chamar SOS agora",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(DeepForestGreen.copy(alpha = 0.12f))
                        .clickable(onClick = onIniciarNovaConversa)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reiniciar",
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OpcaoConversaChip(
    opcao: OpcaoConversaInicial,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val CardShape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .height(58.dp)
            .clip(CardShape)
            .background(Color.White.copy(alpha = 0.44f))
            .border(1.1.dp, Color.White.copy(alpha = 0.72f), CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BloomIconMedal(
            iconResId = opcao.iconeResId,
            contentDescription = opcao.titulo,
            outerSize = 34.dp,
            innerSize = 25.dp,
            iconSize = 14.dp,
            iconTint = Color.White
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = opcao.titulo,
            color = DeepForestGreen,
            style = TextStyle(
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                lineHeight = 14.sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .graphicsLayer()
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = "›",
            color = DeepForestGreen,
            style = TextStyle(
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            ),
            modifier = Modifier.graphicsLayer()
        )
    }
}

@Composable
private fun BolhaMensagemChatLeve(
    mensagem: MensagemChatSimulada,
    @DrawableRes capivaraResId: Int
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val SelectedGreen = Color(0xFF364E32)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mensagem.enviadaPeloUsuario) {
            Arrangement.End
        } else {
            Arrangement.Start
        },
        verticalAlignment = Alignment.Bottom
    ) {
        if (!mensagem.enviadaPeloUsuario) {
            Image(
                painter = painterResource(id = capivaraResId),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(28.dp)
                    .padding(end = 6.dp)
            )
        }

        if (mensagem.enviadaPeloUsuario) {
            Box(
                modifier = Modifier
                    .widthIn(max = 245.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 4.dp
                        )
                    )
                    .background(SelectedGreen)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = mensagem.texto,
                        color = Color.White,
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = mensagem.horario,
                        color = Color.White.copy(alpha = 0.72f),
                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        } else {
            val BotBubbleShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 4.dp,
                bottomEnd = 18.dp
            )

            Box(
                modifier = Modifier
                    .widthIn(max = 252.dp)
                    .clip(BotBubbleShape)
                    .background(Color.White.copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.78f), BotBubbleShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column {
                    Text(
                        text = mensagem.texto,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = mensagem.horario,
                        color = DeepForestGreen.copy(alpha = 0.65f),
                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
private fun BolhaDigitandoCapybaraLeve(@DrawableRes capivaraResId: Int) {
    val DeepForestGreen = Color(0xFF2C4830)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Image(
            painter = painterResource(id = capivaraResId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(28.dp)
                .padding(end = 6.dp)
        )

        Box(
            modifier = Modifier
                .width(126.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.52f))
                .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "digitando...",
                color = DeepForestGreen,
                style = TextStyle(
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            )
        }
    }
}