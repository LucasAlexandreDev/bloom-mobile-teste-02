package com.bloom.mobile.view.screen.denuncia

/*
    Arquivo: ChatDenunciaScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Tela 4 do módulo de Denúncias do Bloom (Chat direto entre estudante e equipe
               de apoio da instituição - GET/POST /denuncia/{id}/mensagens).
               Inclui cabeçalho com protocolo (#02481), menu de opções (⋮), indicador de
               privacidade ("Conversa anônima"), agrupamento de mensagens por data ("Ontem",
               "Hoje"), balões distintos para Equipe de apoio e Estudante, e barra de envio.
*/

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ActiveChatDenunciaPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

/**
- Modelo de cada mensagem trocada no chat da denúncia.
 */
data class MensagemDenunciaUiModel(
    val id: String,
    val grupoData: String,
    val remetenteEquipe: String? = null,
    val texto: String,
    val enviadaPeloAluno: Boolean,
    val horario: String
)

private fun mensagensIniciaisExemplo(): List<MensagemDenunciaUiModel> = listOf(
    MensagemDenunciaUiModel(
        id = "msg_1",
        grupoData = "Ontem",
        remetenteEquipe = "Equipe de apoio",
        texto = "Olá! Recebemos a sua denúncia e estamos analisando o que aconteceu...",
        enviadaPeloAluno = false,
        horario = "14:32"
    ),
    MensagemDenunciaUiModel(
        id = "msg_2",
        grupoData = "Hoje",
        remetenteEquipe = null,
        texto = "Certo, obrigado pela consideração queria que essa situação fosse resolvida rápido.",
        enviadaPeloAluno = true,
        horario = "16:00"
    )
)

@Composable
fun ChatDenunciaScreen(
    denunciaId: Int = 1,
    protocolo: String = remember(denunciaId) {
        String.format(Locale.getDefault(), "#%05d", if (denunciaId == 1) 2481 else denunciaId)
    },
    ultimaAtualizacao: String = "hoje, 14:32",
    conversaAnonimaInicial: Boolean = true,
    conversaEncerrada: Boolean = false,
    mensagensIniciais: List<MensagemDenunciaUiModel> = remember { mensagensIniciaisExemplo() },
    @DrawableRes avatarAlunoResId: Int? = null,
    onVoltarClick: () -> Unit = {},
    onEnviarMensagem: (denunciaId: Int, texto: String) -> Unit = { _, _ -> },
    onAlternarAnonimatoClick: (denunciaId: Int, novoAnonimo: Boolean) -> Unit = { _, _ -> },
    onEncerrarDenunciaClick: (denunciaId: Int) -> Unit = {},
    onVerDetalhesClick: (denunciaId: Int) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    onExploreItemClick: (MenuExploreItem) -> Unit = {},
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    modifier: Modifier = Modifier
) {
    var activePopup by rememberSaveable { mutableStateOf(ActiveChatDenunciaPopup.NONE) }
    var menuOpcoesAberto by rememberSaveable { mutableStateOf(false) }
    var conversaAnonima by rememberSaveable { mutableStateOf(conversaAnonimaInicial) }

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
                // Linha superior com o botão Voltar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomBackButton(
                        onClick = onVoltarClick
                    )
                }

                // Container principal do Chat da Denúncia em Liquid Glass puro
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    ContainerChatDenunciaCard(
                        denunciaId = denunciaId,
                        protocolo = protocolo,
                        ultimaAtualizacao = ultimaAtualizacao,
                        conversaAnonima = conversaAnonima,
                        conversaEncerrada = conversaEncerrada,
                        mensagensIniciais = mensagensIniciais,
                        avatarAlunoResId = avatarAlunoResId,
                        menuOpcoesAberto = menuOpcoesAberto,
                        onMenuOpcoesOpenChange = { menuOpcoesAberto = it },
                        onEnviarMensagem = onEnviarMensagem,
                        onAlternarAnonimatoClick = {
                            val novoEstado = !conversaAnonima
                            conversaAnonima = novoEstado
                            menuOpcoesAberto = false
                            onAlternarAnonimatoClick(denunciaId, novoEstado)
                        },
                        onEncerrarDenunciaClick = {
                            menuOpcoesAberto = false
                            onEncerrarDenunciaClick(denunciaId)
                        },
                        onVerDetalhesClick = {
                            menuOpcoesAberto = false
                            onVerDetalhesClick(denunciaId)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 3. Header padrão do aplicativo Bloom fixado no topo
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveChatDenunciaPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveChatDenunciaPopup.QUICK_ACCESS else ActiveChatDenunciaPopup.NONE
                },
                isSosOpen = activePopup == ActiveChatDenunciaPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveChatDenunciaPopup.SOS else ActiveChatDenunciaPopup.NONE
                },
                onProfileClick = onProfileClick,
                onQuickAccessItemClick = onQuickAccessItemClick
            )

            // 4. Menu de navegação inferior padrão do aplicativo Bloom
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                selectedIndex = -1,
                onHomeClick = onHomeClick,
                onTabSelected = onTabSelected,
                isExplorePopupOpen = activePopup == ActiveChatDenunciaPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveChatDenunciaPopup.EXPLORE else ActiveChatDenunciaPopup.NONE
                },
                onExploreItemClick = onExploreItemClick
            )
        }
    }
}

@Composable
private fun ContainerChatDenunciaCard(
    denunciaId: Int,
    protocolo: String,
    ultimaAtualizacao: String,
    conversaAnonima: Boolean,
    conversaEncerrada: Boolean,
    mensagensIniciais: List<MensagemDenunciaUiModel>,
    @DrawableRes avatarAlunoResId: Int?,
    menuOpcoesAberto: Boolean,
    onMenuOpcoesOpenChange: (Boolean) -> Unit,
    onEnviarMensagem: (Int, String) -> Unit,
    onAlternarAnonimatoClick: () -> Unit,
    onEncerrarDenunciaClick: () -> Unit,
    onVerDetalhesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidActionGreen = Color(0xFF364E32)
    val CardShape = RoundedCornerShape(32.dp)
    val InnerChatShape = RoundedCornerShape(26.dp)

    var textoMensagem by rememberSaveable { mutableStateOf("") }
    var contadorIdMensagem by remember { mutableIntStateOf(mensagensIniciais.size + 1) }
    val mensagens = remember {
        mutableStateListOf<MensagemDenunciaUiModel>().apply {
            addAll(mensagensIniciais)
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val formatadorHora = remember { DateTimeFormatter.ofPattern("HH:mm") }

    fun enviarMensagemAtual() {
        val conteudo = textoMensagem.trim()
        if (conteudo.isEmpty() || conversaEncerrada) return

        val horaAgora = LocalTime.now().format(formatadorHora)
        mensagens.add(
            MensagemDenunciaUiModel(
                id = "msg_${contadorIdMensagem++}",
                grupoData = "Hoje",
                remetenteEquipe = null,
                texto = conteudo,
                enviadaPeloAluno = true,
                horario = horaAgora
            )
        )
        textoMensagem = ""
        focusManager.clearFocus()
        onEnviarMensagem(denunciaId, conteudo)

        coroutineScope.launch {
            delay(50L)
            if (mensagens.isNotEmpty()) {
                listState.animateScrollToItem(mensagens.lastIndex)
            }
        }
    }

    LaunchedEffect(mensagens.size) {
        if (mensagens.isNotEmpty()) {
            listState.scrollToItem(mensagens.lastIndex)
        }
    }

    // Único LiquidGlassSurface estrutural externo (garante 60fps durante digitação e rolagem)
    LiquidGlassSurface(
        modifier = modifier.clip(CardShape),
        cornerRadius = 32.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    // 1. Cabeçalho do Card: Escudo + Protocolo + Última atualização + Botão 3 pontos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BloomIconMedal(
                            iconResId = R.drawable.seguranca_escudo_perfil,
                            contentDescription = "Denúncia $protocolo",
                            outerSize = 52.dp,
                            innerSize = 38.dp,
                            iconSize = 20.dp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Denúncia $protocolo",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "Última atualização: $ultimaAtualizacao",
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

                        BotaoMenuTresPontos(
                            onClick = { onMenuOpcoesOpenChange(!menuOpcoesAberto) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Container interno da conversa ("Conversa anônima" + lista de mensagens)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(InnerChatShape)
                            .background(Color(0xFFF6F4EC).copy(alpha = 0.62f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.65f),
                                shape = InnerChatShape
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        // Selo superior de status de privacidade ("Conversa anônima")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BloomIconMedal(
                                iconResId = if (conversaAnonima) {
                                    R.drawable.identidade_escudo_check
                                } else {
                                    R.drawable.usuario
                                },
                                contentDescription = if (conversaAnonima) "Conversa anônima" else "Conversa identificada",
                                outerSize = 32.dp,
                                innerSize = 24.dp,
                                iconSize = 13.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = if (conversaAnonima) "Conversa anônima" else "Conversa identificada",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        // Lista rolável das mensagens agrupadas por data ("Ontem", "Hoje")
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(
                                count = mensagens.size,
                                key = { index -> mensagens[index].id }
                            ) { index ->
                                val msg = mensagens[index]
                                val mostrarCabecalhoData = index == 0 ||
                                        mensagens[index - 1].grupoData != msg.grupoData

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (mostrarCabecalhoData) {
                                        Text(
                                            text = msg.grupoData,
                                            color = DeepForestGreen,
                                            style = TextStyle(
                                                color = DeepForestGreen,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 13.5.sp
                                            ),
                                            modifier = Modifier
                                                .padding(top = if (index == 0) 2.dp else 6.dp)
                                                .graphicsLayer()
                                        )
                                    }

                                    if (msg.enviadaPeloAluno) {
                                        BolhaMensagemAluno(
                                            mensagem = msg,
                                            avatarAlunoResId = avatarAlunoResId
                                        )
                                    } else {
                                        BolhaMensagemEquipeApoio(
                                            mensagem = msg
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Barra inferior: Campo "Escreva uma mensagem..." + Botão circular de envio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF7F5EE).copy(alpha = 0.86f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.80f),
                                    shape = CircleShape
                                )
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (textoMensagem.isEmpty()) {
                                Text(
                                    text = if (conversaEncerrada) {
                                        "Denúncia encerrada"
                                    } else {
                                        "Escreva uma mensagem..."
                                    },
                                    color = MediumForestGreen.copy(alpha = 0.72f),
                                    style = TextStyle(
                                        color = MediumForestGreen.copy(alpha = 0.72f),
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
                                onValueChange = { if (!conversaEncerrada) textoMensagem = it },
                                enabled = !conversaEncerrada,
                                singleLine = true,
                                cursorBrush = SolidColor(SolidActionGreen),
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

                        Spacer(modifier = Modifier.width(10.dp))

                        val podeEnviar = textoMensagem.isNotBlank() && !conversaEncerrada
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    if (podeEnviar) {
                                        SolidActionGreen
                                    } else {
                                        SolidActionGreen.copy(alpha = 0.88f)
                                    }
                                )
                                .clickable(enabled = podeEnviar) { enviarMensagemAtual() },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.sent),
                                contentDescription = "Enviar mensagem",
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // 4. Overlay e menu suspenso do botão de 3 pontos (⋮)
                if (menuOpcoesAberto) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onMenuOpcoesOpenChange(false) }
                            )
                    )
                }

                AnimatedVisibility(
                    visible = menuOpcoesAberto,
                    enter = fadeIn() + scaleIn(
                        initialScale = 0.88f,
                        transformOrigin = TransformOrigin(1f, 0f),
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
                    ),
                    exit = fadeOut() + scaleOut(
                        targetScale = 0.90f,
                        transformOrigin = TransformOrigin(1f, 0f)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 74.dp, end = 20.dp)
                        .zIndex(10f)
                ) {
                    MenuOpcoesChatDenuncia(
                        conversaAnonima = conversaAnonima,
                        conversaEncerrada = conversaEncerrada,
                        onAlternarAnonimatoClick = onAlternarAnonimatoClick,
                        onVerDetalhesClick = onVerDetalhesClick,
                        onEncerrarDenunciaClick = onEncerrarDenunciaClick
                    )
                }
            }
        }
    }
}

/**
- Botão circular com anel translúcido e centro verde escuro contendo os 3 pontos verticais (⋮).
 */
@Composable
private fun BotaoMenuTresPontos(
    onClick: () -> Unit
) {
    val OuterRing = Color(0xFF364E32).copy(alpha = 0.14f)
    val InnerSolidGreen = Color(0xFF364E32)

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(OuterRing)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(InnerSolidGreen),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val cx = size.width / 2f
                val h = size.height
                val dotRadius = 1.6.dp.toPx()

                drawCircle(color = Color.White, radius = dotRadius, center = Offset(cx, h * 0.22f))
                drawCircle(color = Color.White, radius = dotRadius, center = Offset(cx, h * 0.50f))
                drawCircle(color = Color.White, radius = dotRadius, center = Offset(cx, h * 0.78f))
            }
        }
    }
}

/**
- Menu contextual exibido ao acionar o botão de 3 pontos (⋮) no cabeçalho do chat.
 */
@Composable
private fun MenuOpcoesChatDenuncia(
    conversaAnonima: Boolean,
    conversaEncerrada: Boolean,
    onAlternarAnonimatoClick: () -> Unit,
    onVerDetalhesClick: () -> Unit,
    onEncerrarDenunciaClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val DangerRed = Color(0xFFC62828)
    val MenuShape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .width(214.dp)
            .clip(MenuShape)
            .background(Color(0xFFF8F6EE).copy(alpha = 0.96f))
            .border(1.dp, Color.White, MenuShape)
            .padding(vertical = 6.dp)
    ) {
        ItemMenuChat(
            texto = if (conversaAnonima) "Quero me identificar" else "Manter anonimato",
            corTexto = DeepForestGreen,
            onClick = onAlternarAnonimatoClick
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(horizontal = 14.dp)
                .background(DeepForestGreen.copy(alpha = 0.10f))
        )

        ItemMenuChat(
            texto = "Detalhes da denúncia",
            corTexto = DeepForestGreen,
            onClick = onVerDetalhesClick
        )

        if (!conversaEncerrada) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 14.dp)
                    .background(DeepForestGreen.copy(alpha = 0.10f))
            )

            ItemMenuChat(
                texto = "Encerrar denúncia",
                corTexto = DangerRed,
                onClick = onEncerrarDenunciaClick
            )
        }
    }
}

@Composable
private fun ItemMenuChat(
    texto: String,
    corTexto: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = texto,
            color = corTexto,
            style = TextStyle(
                color = corTexto,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer()
        )
    }
}

/**
- Balão de mensagem recebida da "Equipe de apoio" (alinhado à esquerda com medalha de escudo).
 */
@Composable
private fun BolhaMensagemEquipeApoio(
    mensagem: MensagemDenunciaUiModel
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val BubbleShape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        BloomIconMedal(
            iconResId = R.drawable.seguranca_escudo_perfil,
            contentDescription = mensagem.remetenteEquipe ?: "Equipe de apoio",
            outerSize = 36.dp,
            innerSize = 28.dp,
            iconSize = 15.dp
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 248.dp)
                .clip(BubbleShape)
                .background(Color(0xFFF9F7F0).copy(alpha = 0.90f))
                .border(1.dp, Color.White.copy(alpha = 0.85f), BubbleShape)
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = mensagem.remetenteEquipe ?: "Equipe de apoio",
                    color = DeepForestGreen,
                    style = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp
                    ),
                    modifier = Modifier.graphicsLayer()
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = mensagem.texto,
                    color = MediumForestGreen,
                    style = TextStyle(
                        color = MediumForestGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp
                    ),
                    modifier = Modifier.graphicsLayer()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = mensagem.horario,
                    color = MediumForestGreen.copy(alpha = 0.85f),
                    style = TextStyle(
                        color = MediumForestGreen.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier
                        .align(Alignment.End)
                        .graphicsLayer()
                )
            }
        }
    }
}

/**
- Balão de mensagem enviada pelo(a) aluno(a) (alinhado à direita com avatar circular).
 */
@Composable
private fun BolhaMensagemAluno(
    mensagem: MensagemDenunciaUiModel,
    @DrawableRes avatarAlunoResId: Int?
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val BubbleShape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 246.dp)
                .clip(BubbleShape)
                .background(Color(0xFFF9F7F0).copy(alpha = 0.90f))
                .border(1.dp, Color.White.copy(alpha = 0.85f), BubbleShape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = mensagem.texto,
                    color = DeepForestGreen,
                    style = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp
                    ),
                    modifier = Modifier.graphicsLayer()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = mensagem.horario,
                    color = MediumForestGreen.copy(alpha = 0.85f),
                    style = TextStyle(
                        color = MediumForestGreen.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier
                        .align(Alignment.End)
                        .graphicsLayer()
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (avatarAlunoResId != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.80f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = avatarAlunoResId),
                    contentDescription = "Seu perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                )
            }
        } else {
            BloomIconMedal(
                iconResId = R.drawable.usuario,
                contentDescription = "Você",
                outerSize = 36.dp,
                innerSize = 28.dp,
                iconSize = 15.dp
            )
        }
    }
}