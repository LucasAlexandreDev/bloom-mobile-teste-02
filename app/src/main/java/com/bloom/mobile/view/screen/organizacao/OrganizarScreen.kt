package com.bloom.mobile.view.screen.organizacao

/*
    Arquivo: OrganizarScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Tela Organizar do aplicativo Bloom, contendo:
               - Header superior e MenuNavegationButton inferior;
               - CardSessao com título "Organizar 🌿" e subtítulo "Algumas funções para te ajudar.";
               - Função interna CardContinueEscrevendo exibindo automaticamente a última
                 anotação/tarefa criada pelo estudante;
               - Card de registro diário ("Como você está hoje?") com CarrosselHumorCapivara
                 interativo (5 opções com destaque nítido e desfoque nos laterais),
                 campo de texto com contador 0/1000 e botões "Registrar >" e "Registro completo >";
               - Componente CardAnotacoesRecentes com "Nova anotação +".
*/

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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bloom.mobile.R
import com.bloom.mobile.model.organizacao.AnotacaoEstudanteItem
import com.bloom.mobile.model.organizacao.DadosSimuladosOrganizar
import com.bloom.mobile.model.organizacao.NivelHumorCapivara
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import com.bloom.mobile.view.composable.home.CardSessao
import com.bloom.mobile.view.composable.home.Header
import com.bloom.mobile.view.composable.home.MenuNavegationButton
import com.bloom.mobile.view.composable.organizacao.CardAnotacoesRecentes
import com.bloom.mobile.view.composable.organizacao.CarrosselHumorCapivara


private enum class ActiveOrganizarPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

@Composable
fun OrganizarScreen(
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    @DrawableRes vasoPlantaCardResId: Int = R.drawable.vaso_planta_card,
    @DrawableRes florDecorativaResId: Int = R.drawable.seta_return
) {
    var activePopup by rememberSaveable { mutableStateOf(ActiveOrganizarPopup.NONE) }
    val scrollState = rememberScrollState()

    // Lista das anotações do estudante: o primeiro item representa sempre a última tarefa/anotação criada
    val listaAnotacoes = remember {
        mutableStateListOf<AnotacaoEstudanteItem>().apply {
            addAll(DadosSimuladosOrganizar.anotacoesIniciais)
        }
    }
    val ultimaAnotacaoCriada = listaAnotacoes.firstOrNull()

    // Estado local do card "Como você está hoje?"
    var humorAtual by rememberSaveable { mutableStateOf(NivelHumorCapivara.NORMAL) }
    var textoDiario by rememberSaveable { mutableStateOf("") }
    val limiteCaracteresDiario = 1000

    ProvideLiquidBackdrop(backdropResId = backgroundResId) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Imagem de fundo padrão do aplicativo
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

            // 2. Conteúdo rolável central da tela Organizar
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(
                        top = 104.dp,
                        bottom = 114.dp,
                        start = 20.dp,
                        end = 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Banner superior reutilizando CardSessao.kt
                CardSessao(
                    titulo = "Organizar \uD83C\uDF3F",
                    subtitulo = "Algumas funções para te ajudar."
                )

                // Seção 1: Continue escrevendo (exibe a última tarefa/anotação criada)
                if (ultimaAnotacaoCriada != null) {
                    CardContinueEscrevendo(
                        ultimaAnotacao = ultimaAnotacaoCriada,
                        vasoPlantaResId = vasoPlantaCardResId,
                        onCardClick = { /* Botão sem ação por enquanto */ }
                    )
                }

                // Seção 2: Como você está hoje? (Carrossel de Humor + Diário rápido)
                CardComoVoceEstaHoje(
                    humorSelecionado = humorAtual,
                    onHumorChange = { humorAtual = it },
                    textoDiario = textoDiario,
                    onTextoDiarioChange = { novoTexto ->
                        if (novoTexto.length <= limiteCaracteresDiario) {
                            textoDiario = novoTexto
                        }
                    },
                    limiteCaracteres = limiteCaracteresDiario,
                    onRegistrarClick = { /* Botão sem ação por enquanto */ },
                    onRegistroCompletoClick = { /* Botão sem ação por enquanto */ }
                )

                // Seção 3: Componente de Anotações Recentes (exibe as demais anotações)
                val anotacoesRecentesLista = if (listaAnotacoes.size > 1) {
                    listaAnotacoes.drop(1)
                } else {
                    listaAnotacoes
                }

                CardAnotacoesRecentes(
                    anotacoes = anotacoesRecentesLista,
                    florDecorativaResId = florDecorativaResId,
                    onAnotacaoClick = { /* Botão sem ação por enquanto */ },
                    onNovaAnotacaoClick = { /* Botão sem ação por enquanto */ }
                )
            }

            // 3. Header fixo no topo
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveOrganizarPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveOrganizarPopup.QUICK_ACCESS else ActiveOrganizarPopup.NONE
                },
                isSosOpen = activePopup == ActiveOrganizarPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveOrganizarPopup.SOS else ActiveOrganizarPopup.NONE
                }
            )

            // 4. Barra de navegação inferior fixa
            MenuNavegationButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(20f),
                isExplorePopupOpen = activePopup == ActiveOrganizarPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveOrganizarPopup.EXPLORE else ActiveOrganizarPopup.NONE
                }
            )
        }
    }
}

/**
 * Função interna na OrganizarScreen inspirada no card de Última Sessão:
 * exibe automaticamente a última tarefa/anotação criada pelo estudante.
 */
@Composable
private fun CardContinueEscrevendo(
    ultimaAnotacao: AnotacaoEstudanteItem,
    @DrawableRes vasoPlantaResId: Int,
    onCardClick: () -> Unit = {}
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val TagRed = Color(0xFFD9534F)
    val CardShape = RoundedCornerShape(30.dp)
    val InnerCardShape = RoundedCornerShape(22.dp)

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(CardShape),
        cornerRadius = 30.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Título da seção: Medalhão de reload + "Continue escrevendo"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.seta_return,
                        contentDescription = "Continue escrevendo",
                        outerSize = 36.dp,
                        innerSize = 27.dp,
                        iconSize = 15.dp,
                        iconTint = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Continue escrevendo",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                // Card interno da última anotação criada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(InnerCardShape)
                        .background(Color.White.copy(alpha = 0.44f))
                        .border(1.1.dp, Color.White.copy(alpha = 0.72f), InnerCardShape)
                        .clickable { onCardClick() }
                ) {
                    // Ilustração do vaso de planta no canto direito
                    Image(
                        painter = painterResource(id = vasoPlantaResId),
                        contentDescription = null,
                        alignment = Alignment.BottomEnd,
                        contentScale = ContentScale.FillHeight,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .fillMaxHeight()
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 88.dp, top = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BloomIconMedal(
                                iconResId = ultimaAnotacao.iconeResId,
                                contentDescription = ultimaAnotacao.titulo,
                                outerSize = 40.dp,
                                innerSize = 30.dp,
                                iconSize = 16.dp,
                                iconTint = Color.White
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = ultimaAnotacao.titulo,
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!ultimaAnotacao.tempoEstimado.isNullOrBlank()) {
                                        Image(
                                            painter = painterResource(id = R.drawable.seta_return),
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = ultimaAnotacao.tempoEstimado,
                                            color = MediumForestGreen,
                                            style = TextStyle(
                                                color = MediumForestGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }

                                    if (!ultimaAnotacao.tagCategoria.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(TagRed)
                                                .padding(horizontal = 10.dp, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ultimaAnotacao.tagCategoria,
                                                color = Color.White,
                                                style = TextStyle(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = ultimaAnotacao.descricao,
                            color = MediumForestGreen,
                            style = TextStyle(
                                color = MediumForestGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                lineHeight = 14.5.sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardComoVoceEstaHoje(
    humorSelecionado: NivelHumorCapivara,
    onHumorChange: (NivelHumorCapivara) -> Unit,
    textoDiario: String,
    onTextoDiarioChange: (String) -> Unit,
    limiteCaracteres: Int,
    onRegistrarClick: () -> Unit,
    onRegistroCompletoClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val ButtonDarkGreen = Color(0xFF364E32)
    val CardShape = RoundedCornerShape(30.dp)
    val TextAreaShape = RoundedCornerShape(20.dp)

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(CardShape),
        cornerRadius = 30.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cabeçalho: Medalhão + "Como você está hoje?" / "Conte um pouco sobre seu dia"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.seta_return,
                        contentDescription = "Como você está hoje?",
                        outerSize = 36.dp,
                        innerSize = 27.dp,
                        iconSize = 14.dp,
                        iconTint = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Como você está hoje?",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            ),
                            modifier = Modifier.graphicsLayer()
                        )
                        Text(
                            text = "Conte um pouco sobre seu dia",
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

                // Componente Carrossel de Humor (5 opções com destaque nítido e desfoque lateral)
                CarrosselHumorCapivara(
                    humorSelecionado = humorSelecionado,
                    onHumorChange = onHumorChange
                )

                // Subtítulo: Medalhão lápis + "Como vai indo o dia?"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.pencil_icon,
                        contentDescription = "Como vai indo o dia?",
                        outerSize = 32.dp,
                        innerSize = 24.dp,
                        iconSize = 13.dp,
                        iconTint = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Como vai indo o dia?",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                // Caixa de texto translúcida com placeholder e contador 0/1000
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(TextAreaShape)
                        .background(Color.White.copy(alpha = 0.42f))
                        .border(1.1.dp, Color.White.copy(alpha = 0.72f), TextAreaShape)
                        .padding(14.dp)
                ) {
                    if (textoDiario.isEmpty()) {
                        Text(
                            text = "Como está sendo o seu dia? O que aconteceu hoje?",
                            color = MediumForestGreen.copy(alpha = 0.85f),
                            style = TextStyle(
                                color = MediumForestGreen.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        )
                    }

                    BasicTextField(
                        value = textoDiario,
                        onValueChange = onTextoDiarioChange,
                        cursorBrush = SolidColor(ButtonDarkGreen),
                        textStyle = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 18.dp)
                    )

                    Text(
                        text = "${textoDiario.length}/$limiteCaracteres",
                        color = MediumForestGreen.copy(alpha = 0.85f),
                        style = TextStyle(
                            color = MediumForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }

                // Botão primário "Registrar >" (sem ação ativa por enquanto)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(ButtonDarkGreen)
                        .clickable { onRegistrarClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.feather_icon),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Registrar",
                            color = Color.White,
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "›",
                            color = Color.White,
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        )
                    }
                }

                // Botão secundário "Registro completo >" (sem ação ativa por enquanto)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.48f))
                        .border(1.2.dp, Color.White.copy(alpha = 0.78f), CircleShape)
                        .clickable { onRegistroCompletoClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.journal_icon),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Registro completo",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "›",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        )
                    }
                }
            }
        }
    }
}