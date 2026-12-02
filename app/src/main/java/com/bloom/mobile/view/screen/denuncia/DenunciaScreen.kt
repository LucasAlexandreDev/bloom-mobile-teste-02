/*
    Arquivo: DenunciaScreen.kt
    Autor: Lucas Alexandre da Silva
    Data: 02/12/2026
    Descrição: Tela principal completa do módulo de Denúncias do Bloom (Tela 1 - Criar Denúncia).
               Integra ProvideLiquidBackdrop, Header, MenuNavegationButton, botão Voltar com
               atalho de Histórico ampliado e todo o formulário em Liquid Glass puro:
               - Bloco "Sua segurança importa" (CardSeguranca)
               - Seletor de "Tipo de denúncia" (OpcaoDenunciaItem)
               - Seção "Quando aconteceu" (Data limitada ao ano atual e Horário em Liquid Glass)
               - Caixa de seleção "Onde aconteceu" com popup de salas em Liquid Glass puro
               - Seletor vertical de "Envolvidos" (OpcaoEnvolvidoItem)
               - Campo de relato "Conte o que aconteceu" com bloqueio e borda vermelha em 5000 palavras
               - Seção "Anexar provas (Máximo 4)" com seleção real da galeria e cards de prévia
               - Status "Você está anônimo", seletor "Quero me identificar" e botão "Fazer denúncia".
*/
package com.bloom.mobile.view.screen.denuncia

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import java.text.Normalizer
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ActiveDenunciaPopup {
    NONE,
    QUICK_ACCESS,
    SOS,
    EXPLORE
}

private const val LIMITE_PALAVRAS_RELATO = 5000
private const val MAXIMO_PROVAS_ANEXADAS = 4

/**
 * Modelo de cada imagem selecionada da galeria do dispositivo para anexar como prova.
 */
data class ProvaAnexada(
    val uri: Uri,
    val nomeArquivo: String,
    val tamanhoFormatado: String
)

/**
 * Payload consolidado emitido ao acionar o botão final "Fazer denúncia".
 */
data class NovaDenunciaFormState(
    val tipoDenuncia: String?,
    val data: LocalDate,
    val horario: LocalTime,
    val local: String?,
    val envolvido: String?,
    val relato: String,
    val anexos: List<ProvaAnexada>,
    val anonimo: Boolean
)

@Composable
fun DenunciaScreen(
    onVoltarClick: () -> Unit = {},
    onAbrirHistoricoClick: () -> Unit = {},
    onAbrirSeletorLocalClick: () -> Unit = {},
    localSelecionado: String? = null,
    onEnviarDenunciaClick: (NovaDenunciaFormState) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onQuickAccessItemClick: (QuickAccessItem) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    onExploreItemClick: (MenuExploreItem) -> Unit = {},
    @DrawableRes backgroundResId: Int = R.drawable.bg_screens_all,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidActionGreen = Color(0xFF364E32)

    val context = LocalContext.current
    var activePopup by rememberSaveable { mutableStateOf(ActiveDenunciaPopup.NONE) }
    var tipoDenunciaSelecionado by rememberSaveable { mutableStateOf<String?>(null) }
    var envolvidoSelecionado by rememberSaveable { mutableStateOf<String?>(null) }
    var relatoTexto by rememberSaveable { mutableStateOf("") }
    var anexos by remember { mutableStateOf<List<ProvaAnexada>>(emptyList()) }
    var queroMeIdentificar by rememberSaveable { mutableStateOf(false) }

    // Estado interno do local selecionado sincronizado com eventual valor externo
    var localSelecionadoInterno by rememberSaveable(localSelecionado) {
        mutableStateOf(localSelecionado)
    }
    var mostrarSeletorLocal by rememberSaveable { mutableStateOf(false) }

    // Lista local de salas e ambientes da instituição (enquanto não há conexão com a API)
    val salasInstituicao = remember {
        listOf(
            "Sala 01 - Térreo",
            "Sala 02 - Térreo",
            "Sala 03 - 1º Andar",
            "Sala 04 - 1º Andar",
            "Sala 05 - 2º Andar",
            "Sala 06 - 2º Andar",
            "Laboratório de Informática 01",
            "Laboratório de Informática 02",
            "Laboratório de Redes e Hardware",
            "Biblioteca",
            "Auditório",
            "Quadra Poliesportiva",
            "Pátio Central",
            "Refeitório / Cantina",
            "Secretaria",
            "Coordenação Pedagógica",
            "Corredor Principal",
            "Estacionamento"
        )
    }

    // Launcher nativo da galeria para selecionar imagens (respeitando o máximo de 4 provas)
    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { urisSelecionadas: List<Uri> ->
        if (urisSelecionadas.isNotEmpty()) {
            val vagasRestantes = (MAXIMO_PROVAS_ANEXADAS - anexos.size).coerceAtLeast(0)
            if (vagasRestantes > 0) {
                val novasProvas = urisSelecionadas
                    .take(vagasRestantes)
                    .mapIndexed { idx, uri ->
                        lerMetadadosProva(
                            context = context,
                            uri = uri,
                            indiceFallback = anexos.size + idx + 1
                        )
                    }
                anexos = anexos + novasProvas
            }
        }
    }

    // Estados de Data (delimitada ao ano atual) e Horário
    val hoje = remember { LocalDate.now() }
    val anoAtual = hoje.year
    var mesSelecionado by rememberSaveable { mutableIntStateOf(hoje.monthValue) }
    var diaSelecionado by rememberSaveable { mutableIntStateOf(hoje.dayOfMonth) }

    val agora = remember { LocalTime.now() }
    var horaSelecionada by rememberSaveable { mutableIntStateOf(agora.hour) }
    var minutoSelecionado by rememberSaveable { mutableIntStateOf(agora.minute) }

    var mostrarSeletorData by rememberSaveable { mutableStateOf(false) }
    var mostrarSeletorHorario by rememberSaveable { mutableStateOf(false) }

    val dataSelecionadaObj = remember(anoAtual, mesSelecionado, diaSelecionado) {
        LocalDate.of(
            anoAtual,
            mesSelecionado,
            diaSelecionado.coerceAtMost(YearMonth.of(anoAtual, mesSelecionado).lengthOfMonth())
        )
    }

    val dataFormatada = remember(dataSelecionadaObj, hoje) {
        when (dataSelecionadaObj) {
            hoje -> "Hoje"
            hoje.minusDays(1) -> "Ontem"
            else -> String.format(
                Locale.getDefault(),
                "%02d/%02d",
                dataSelecionadaObj.dayOfMonth,
                dataSelecionadaObj.monthValue
            )
        }
    }

    val horarioFormatado = remember(horaSelecionada, minutoSelecionado) {
        String.format(Locale.getDefault(), "%02d:%02d", horaSelecionada, minutoSelecionado)
    }

    val opcoesEnvolvidos = remember {
        listOf(
            "Aluno(s)",
            "Professor(es)",
            "Funcionário(s)",
            "Grupo de pessoas",
            "Outra pessoa",
            "Não sei/não responder"
        )
    }

    val scrollState = rememberScrollState()

    ProvideLiquidBackdrop(backdropResId = backgroundResId) {
        Box(modifier = modifier.fillMaxSize()) {
            // 1. Imagem de fundo idêntica à HomeScreen para alimentar a refração do Liquid Glass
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

            // 2. Conteúdo rolável da Tela 1 (Criar Denúncia)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .padding(top = 112.dp, bottom = 120.dp)
            ) {
                // Barra superior: BloomBackButton + botão circular de Histórico ampliado
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomBackButton(
                        onClick = onVoltarClick
                    )

                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape),
                        cornerRadius = 27.dp,
                        isInteractive = true,
                        showShadow = true,
                        onClick = onAbrirHistoricoClick
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.historico),
                                contentDescription = "Histórico de denúncias",
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(DeepForestGreen),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Container geral da denúncia em Liquid Glass puro (altura sincronizada ao conteúdo)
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
                                .padding(horizontal = 18.dp, vertical = 22.dp)
                        ) {
                            // Cabeçalho do bloco 1: Sua segurança importa
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BloomIconMedal(
                                    iconResId = R.drawable.seguranca_escudo_perfil,
                                    contentDescription = "Sua segurança importa",
                                    outerSize = 54.dp,
                                    innerSize = 40.dp,
                                    iconSize = 22.dp
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Text(
                                    text = "Sua segurança importa",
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

                            Spacer(modifier = Modifier.height(18.dp))

                            // Os 3 cards informativos de segurança
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CardSeguranca(
                                    iconeResId = R.drawable.identidade_escudo_check,
                                    titulo = "Sua identidade importa",
                                    descricao = "Seus dados não são compartilhados com a instituição."
                                )

                                CardSeguranca(
                                    iconeResId = R.drawable.comunicacao_segura_chat,
                                    titulo = "Comunicação segura",
                                    descricao = "Você pode se comunicar com a equipe responsável pelo chat."
                                )

                                CardSeguranca(
                                    iconeResId = R.drawable.usuario,
                                    titulo = "Você decide",
                                    descricao = "Você pode se identificar posteriormente."
                                )
                            }

                            Spacer(modifier = Modifier.height(26.dp))

                            // Cabeçalho do bloco 2: Fazer denúncia (usando R.drawable.calendario)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BloomIconMedal(
                                    iconResId = R.drawable.calendario,
                                    contentDescription = "Fazer denúncia",
                                    outerSize = 54.dp,
                                    innerSize = 40.dp,
                                    iconSize = 22.dp
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Text(
                                    text = "Fazer denúncia",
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

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Tipo de denúncia",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Lista espaçosa de opções usando a função reutilizável OpcaoDenunciaItem
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OpcaoDenunciaItem(
                                    iconeResId = R.drawable.bullying,
                                    titulo = "Bullying",
                                    selecionado = tipoDenunciaSelecionado == "Bullying",
                                    onClick = { tipoDenunciaSelecionado = "Bullying" },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OpcaoDenunciaItem(
                                    iconeResId = R.drawable.usuario,
                                    titulo = "Assédio",
                                    selecionado = tipoDenunciaSelecionado == "Assédio",
                                    onClick = { tipoDenunciaSelecionado = "Assédio" },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OpcaoDenunciaItem(
                                    iconeResId = R.drawable.ameaca,
                                    titulo = "Ameaça",
                                    selecionado = tipoDenunciaSelecionado == "Ameaça",
                                    onClick = { tipoDenunciaSelecionado = "Ameaça" },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OpcaoDenunciaItem(
                                    iconeResId = R.drawable.cyberbullying,
                                    titulo = "Cyberbullying",
                                    selecionado = tipoDenunciaSelecionado == "Cyberbullying",
                                    onClick = { tipoDenunciaSelecionado = "Cyberbullying" },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OpcaoDenunciaItem(
                                    iconeResId = R.drawable.outro,
                                    titulo = "Outro",
                                    selecionado = tipoDenunciaSelecionado == "Outro",
                                    onClick = { tipoDenunciaSelecionado = "Outro" },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bloco 3: Quando aconteceu (Data + Horário)
                            Text(
                                text = "Quando aconteceu",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CardDataHoraDenuncia(
                                    iconeResId = R.drawable.calendario,
                                    rotulo = "Data",
                                    valor = dataFormatada,
                                    onClick = { mostrarSeletorData = true },
                                    modifier = Modifier.weight(1f)
                                )

                                CardDataHoraDenuncia(
                                    iconeResId = R.drawable.horario,
                                    rotulo = "Horário",
                                    valor = horarioFormatado,
                                    onClick = { mostrarSeletorHorario = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bloco 4: Onde aconteceu (caixa de seleção que abre o popup de salas)
                            Text(
                                text = "Onde aconteceu",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            CaixaOndeAconteceu(
                                texto = localSelecionadoInterno ?: "Selecione o local",
                                possuiSelecao = !localSelecionadoInterno.isNullOrBlank(),
                                onClick = {
                                    mostrarSeletorLocal = true
                                    onAbrirSeletorLocalClick()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bloco 5: Envolvidos (um abaixo do outro com a mesma animação de seleção)
                            Text(
                                text = "Envolvidos",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                opcoesEnvolvidos.forEach { opcao ->
                                    OpcaoEnvolvidoItem(
                                        titulo = opcao,
                                        selecionado = envolvidoSelecionado == opcao,
                                        onClick = { envolvidoSelecionado = opcao },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bloco 6: Conte o que aconteceu (limite de 5000 palavras com bloqueio e borda vermelha)
                            Text(
                                text = "Conte o que aconteceu",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.1).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            CaixaRelatoDenuncia(
                                texto = relatoTexto,
                                onTextoChange = { novoTexto ->
                                    relatoTexto = limitarTextoPorPalavras(
                                        textoAtual = relatoTexto,
                                        novoTexto = novoTexto,
                                        limitePalavras = LIMITE_PALAVRAS_RELATO
                                    )
                                },
                                limitePalavras = LIMITE_PALAVRAS_RELATO,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bloco 7: Anexar provas (Máximo 4) — inicia sem anexos e exibe grade ao anexar
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        style = SpanStyle(
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp
                                        )
                                    ) {
                                        append("Anexar provas ")
                                    }
                                    withStyle(
                                        style = SpanStyle(
                                            color = MediumForestGreen.copy(alpha = 0.85f),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    ) {
                                        append("(Máximo $MAXIMO_PROVAS_ANEXADAS)")
                                    }
                                },
                                modifier = Modifier.graphicsLayer()
                            )

                            // Grade de até 2 colunas com os cards das imagens anexadas da galeria
                            if (anexos.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))

                                val linhasAnexos = anexos.chunked(2)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    linhasAnexos.forEach { parAnexos ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            parAnexos.forEach { prova ->
                                                CardProvaAnexada(
                                                    prova = prova,
                                                    onRemoverClick = {
                                                        anexos = anexos
                                                            .filterNot { it.uri == prova.uri }
                                                            .mapIndexed { index, item ->
                                                                item.copy(nomeArquivo = "Prova ${index + 1}")
                                                            }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (parAnexos.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Botão verde sólido "Anexar prova"
                            val podeAnexarMais = anexos.size < MAXIMO_PROVAS_ANEXADAS
                            BotaoVerdeDenuncia(
                                texto = if (podeAnexarMais) "Anexar prova" else "Limite de 4 provas atingido",
                                iconeResId = R.drawable.anexar,
                                habilitado = podeAnexarMais,
                                corFundo = SolidActionGreen,
                                onClick = {
                                    if (podeAnexarMais) {
                                        galeriaLauncher.launch("image/*")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Bloco 8: Card de status de anonimato ("Você está anônimo")
                            CardStatusAnonimato(
                                anonimo = !queroMeIdentificar,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Bloco 9: Pílula interativa "Quero me identificar" com animação de seleção
                            OpcaoIdentificacaoItem(
                                selecionado = queroMeIdentificar,
                                onClick = { queroMeIdentificar = !queroMeIdentificar },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Bloco 10: Botão final "Fazer denúncia"
                            BotaoVerdeDenuncia(
                                texto = "Fazer denúncia",
                                iconeResId = null,
                                habilitado = true,
                                corFundo = SolidActionGreen,
                                onClick = {
                                    onEnviarDenunciaClick(
                                        NovaDenunciaFormState(
                                            tipoDenuncia = tipoDenunciaSelecionado,
                                            data = dataSelecionadaObj,
                                            horario = LocalTime.of(horaSelecionada, minutoSelecionado),
                                            local = localSelecionadoInterno,
                                            envolvido = envolvidoSelecionado,
                                            relato = relatoTexto,
                                            anexos = anexos,
                                            anonimo = !queroMeIdentificar
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 4. Header padrão do aplicativo Bloom fixado no topo
            Header(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f),
                isQuickAccessOpen = activePopup == ActiveDenunciaPopup.QUICK_ACCESS,
                onQuickAccessOpenChange = { open ->
                    activePopup = if (open) ActiveDenunciaPopup.QUICK_ACCESS else ActiveDenunciaPopup.NONE
                },
                isSosOpen = activePopup == ActiveDenunciaPopup.SOS,
                onSosOpenChange = { open ->
                    activePopup = if (open) ActiveDenunciaPopup.SOS else ActiveDenunciaPopup.NONE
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
                isExplorePopupOpen = activePopup == ActiveDenunciaPopup.EXPLORE,
                onExplorePopupOpenChange = { open ->
                    activePopup = if (open) ActiveDenunciaPopup.EXPLORE else ActiveDenunciaPopup.NONE
                },
                onExploreItemClick = onExploreItemClick
            )

            // 6. Overlays modais em Liquid Glass para Data, Horário e Seleção de Local (Salas)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(30f)
            ) {
                SeletorDataAnoAtualOverlay(
                    visivel = mostrarSeletorData,
                    anoAtual = anoAtual,
                    mesInicial = mesSelecionado,
                    diaInicial = diaSelecionado,
                    onDismiss = { mostrarSeletorData = false },
                    onConfirmar = { novoMes, novoDia ->
                        mesSelecionado = novoMes
                        diaSelecionado = novoDia
                        mostrarSeletorData = false
                    }
                )

                SeletorHorarioLiquidOverlay(
                    visivel = mostrarSeletorHorario,
                    horaInicial = horaSelecionada,
                    minutoInicial = minutoSelecionado,
                    onDismiss = { mostrarSeletorHorario = false },
                    onConfirmar = { novaHora, novoMinuto ->
                        horaSelecionada = novaHora
                        minutoSelecionado = novoMinuto
                        mostrarSeletorHorario = false
                    }
                )

                SeletorLocalLiquidOverlay(
                    visivel = mostrarSeletorLocal,
                    salas = salasInstituicao,
                    salaInicial = localSelecionadoInterno,
                    onDismiss = { mostrarSeletorLocal = false },
                    onConfirmar = { salaEscolhida ->
                        localSelecionadoInterno = salaEscolhida
                        mostrarSeletorLocal = false
                    }
                )
            }
        }
    }
}

/**
 * Normaliza textos removendo acentos para permitir busca fluida na lista de salas.
 */
private fun String.normalizarBuscaSala(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .lowercase(Locale.getDefault())
        .trim()

/**
 * Popup modal em Liquid Glass puro para selecionar a sala/local da instituição,
 * com medalha superior de localização, barra de busca por sala, lista interativa
 * de opções e botões "Selecionar local" e "Cancelar".
 */
@Composable
fun SeletorLocalLiquidOverlay(
    visivel: Boolean,
    salas: List<String>,
    salaInicial: String?,
    onDismiss: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidActionGreen = Color(0xFF364E32)

    var termoBusca by remember(visivel) { mutableStateOf("") }
    var salaTemp by remember(visivel, salaInicial) { mutableStateOf(salaInicial) }

    val salasFiltradas = remember(salas, termoBusca) {
        if (termoBusca.isBlank()) {
            salas
        } else {
            val queryNormalizada = termoBusca.normalizarBuscaSala()
            salas.filter { sala ->
                sala.normalizarBuscaSala().contains(queryNormalizada)
            }
        }
    }

    AnimatedVisibility(
        visible = visivel,
        enter = fadeIn(tween(200)) + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(dampingRatio = 0.75f)
        ),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.94f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF142116).copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            // Wrapper com medalha circular de localização sobreposta ao topo do card Liquid Glass
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                LiquidGlassDynamicBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 31.dp),
                    cornerRadius = 32.dp,
                    showShadow = true
                ) {
                    CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(32.dp)
                                )
                                .padding(
                                    start = 18.dp,
                                    end = 18.dp,
                                    top = 42.dp,
                                    bottom = 20.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Selecionar local",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Procure e selecione a sala da instituição onde ocorreu.",
                                color = MediumForestGreen,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    color = MediumForestGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 18.sp
                                ),
                                modifier = Modifier
                                    .padding(horizontal = 10.dp)
                                    .graphicsLayer()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Barra de filtro "Procurar uma sala" em Liquid Glass puro
                            CampoBuscaSalaLiquid(
                                valor = termoBusca,
                                onValorChange = { termoBusca = it },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Lista rolável das salas da instituição em Liquid Glass puro
                            if (salasFiltradas.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(132.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Nenhuma sala encontrada para \"$termoBusca\".",
                                        color = MediumForestGreen,
                                        textAlign = TextAlign.Center,
                                        style = TextStyle(
                                            color = MediumForestGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        ),
                                        modifier = Modifier.graphicsLayer()
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 128.dp, max = 248.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(
                                        items = salasFiltradas,
                                        key = { it }
                                    ) { sala ->
                                        OpcaoSalaLiquidItem(
                                            nomeSala = sala,
                                            selecionada = salaTemp == sala,
                                            onClick = { salaTemp = sala },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Botão principal verde sólido "Selecionar local"
                            BotaoVerdeDenuncia(
                                texto = "Selecionar local",
                                iconeResId = null,
                                habilitado = !salaTemp.isNullOrBlank(),
                                corFundo = SolidActionGreen,
                                onClick = {
                                    salaTemp?.let { onConfirmar(it) }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Botão secundário "Cancelar" em Liquid Glass puro
                            val cancelShape = RoundedCornerShape(26.dp)
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(cancelShape),
                                cornerRadius = 26.dp,
                                isInteractive = true,
                                showShadow = false,
                                onClick = onDismiss
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.45f),
                                            shape = cancelShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Cancelar",
                                        color = DeepForestGreen,
                                        style = TextStyle(
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp
                                        ),
                                        modifier = Modifier.graphicsLayer()
                                    )
                                }
                            }
                        }
                    }
                }

                // Medalha superior centralizada com o ícone do lugar (R.drawable.localizacao)
                BloomIconMedal(
                    iconResId = R.drawable.localizacao,
                    contentDescription = "Local da instituição",
                    outerSize = 62.dp,
                    innerSize = 46.dp,
                    iconSize = 23.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

/**
 * Barra de pesquisa em Liquid Glass puro para filtrar as salas da instituição.
 */
@Composable
private fun CampoBuscaSalaLiquid(
    valor: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidActionGreen = Color(0xFF364E32)
    val PillShape = RoundedCornerShape(27.dp)

    LiquidGlassSurface(
        modifier = modifier
            .height(54.dp)
            .clip(PillShape),
        cornerRadius = 27.dp,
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
                    .padding(start = 9.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Medalha circular verde com lupa branca nítida
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(SolidActionGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.8.dp.toPx()
                            drawCircle(
                                color = Color.White,
                                radius = w * 0.30f,
                                center = Offset(w * 0.44f, h * 0.44f),
                                style = Stroke(width = strokeW)
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(w * 0.66f, h * 0.66f),
                                end = Offset(w * 0.88f, h * 0.88f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                BasicTextField(
                    value = valor,
                    onValueChange = onValorChange,
                    singleLine = true,
                    cursorBrush = SolidColor(DeepForestGreen),
                    textStyle = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (valor.isEmpty()) {
                            Text(
                                text = "Procurar uma sala...",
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
                        innerTextField()
                    }
                )

                if (valor.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(DeepForestGreen.copy(alpha = 0.14f))
                            .clickable { onValorChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(9.dp)) {
                            val strokeW = 1.6.dp.toPx()
                            drawLine(
                                color = DeepForestGreen,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = DeepForestGreen,
                                start = Offset(size.width, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Card de opção de sala em Liquid Glass puro com ícone de localização à esquerda,
 * nome da sala no centro e indicador circular animado à direita.
 */
@Composable
private fun OpcaoSalaLiquidItem(
    nomeSala: String,
    selecionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SelectedGreen = Color(0xFF364E32)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }
    val CardShape = RoundedCornerShape(22.dp)

    val selectionProgress by animateFloatAsState(
        targetValue = if (selecionada) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "opcao_sala_selection"
    )

    val checkStrokeProgress by animateFloatAsState(
        targetValue = if (selecionada) 1f else 0f,
        animationSpec = tween(durationMillis = 260, delayMillis = if (selecionada) 50 else 0),
        label = "opcao_sala_check_stroke"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selecionada) {
            SelectedGreen.copy(alpha = 0.72f)
        } else {
            Color.White.copy(alpha = 0.38f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "opcao_sala_border"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(60.dp)
            .clip(CardShape),
        cornerRadius = 22.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF8D8C53).copy(alpha = 0.16f * selectionProgress.coerceIn(0f, 1f)),
                                Color(0xFF555C32).copy(alpha = 0.10f * selectionProgress.coerceIn(0f, 1f))
                            )
                        )
                    )
                    .border(
                        width = if (selecionada) 1.6.dp else 1.dp,
                        color = borderColor,
                        shape = CardShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = R.drawable.localizacao,
                        contentDescription = nomeSala,
                        outerSize = 42.dp,
                        innerSize = 32.dp,
                        iconSize = 17.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = nomeSala,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer()
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.6.dp,
                                color = if (selecionada) {
                                    SelectedGreen
                                } else {
                                    MediumForestGreen.copy(alpha = 0.55f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val fillScale = selectionProgress.coerceIn(0f, 1.15f)
                        if (fillScale > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = fillScale
                                        scaleY = fillScale
                                        alpha = selectionProgress.coerceIn(0f, 1f)
                                    }
                                    .clip(CircleShape)
                                    .background(ActiveGreenGradient)
                            )
                        }

                        if (checkStrokeProgress > 0.01f) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val w = size.width
                                val h = size.height
                                val fullCheckPath = Path().apply {
                                    moveTo(w * 0.16f, h * 0.53f)
                                    lineTo(w * 0.41f, h * 0.77f)
                                    lineTo(w * 0.85f, h * 0.25f)
                                }
                                val animatedCheckPath = Path()
                                val pathMeasure = PathMeasure()
                                pathMeasure.setPath(fullCheckPath, false)
                                pathMeasure.getSegment(
                                    startDistance = 0f,
                                    stopDistance = pathMeasure.length * checkStrokeProgress.coerceIn(0f, 1f),
                                    destination = animatedCheckPath,
                                    startWithMoveTo = true
                                )
                                drawPath(
                                    path = animatedCheckPath,
                                    color = Color.White,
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
    }
}

/**
 * Extrai nome real e tamanho formatado (em mb) da imagem escolhida na galeria.
 */
private fun lerMetadadosProva(
    context: Context,
    uri: Uri,
    indiceFallback: Int
): ProvaAnexada {
    val nome = "Prova $indiceFallback"
    var tamanhoBytes = -1L

    runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    tamanhoBytes = cursor.getLong(sizeIndex)
                }
            }
        }
    }

    val tamanhoFormatado = if (tamanhoBytes > 0L) {
        val mb = (tamanhoBytes / (1024.0 * 1024.0)).coerceAtLeast(0.1)
        String.format(Locale.US, "%.1f mb", mb)
    } else {
        "1.0 mb"
    }

    return ProvaAnexada(
        uri = uri,
        nomeArquivo = nome,
        tamanhoFormatado = tamanhoFormatado
    )
}

/**
 * Card em Liquid Glass puro para cada imagem anexada da galeria, contendo:
 * miniatura da foto, nome do arquivo, tamanho em mb e botão verde circular para remover.
 */
@Composable
fun CardProvaAnexada(
    prova: ProvaAnexada,
    onRemoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SolidActionGreen = Color(0xFF364E32)
    val CardShape = RoundedCornerShape(22.dp)
    val context = LocalContext.current

    val thumbnailBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = prova.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(prova.uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                }
                var sampleSize = 1
                val maxDimension = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
                while (maxDimension / sampleSize > 512) {
                    sampleSize *= 2
                }
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                context.contentResolver.openInputStream(prova.uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 22.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.40f),
                        shape = CardShape
                    )
                    .padding(10.dp)
            ) {
                // Miniatura da foto selecionada na galeria
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(98.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    val bitmap = thumbnailBitmap
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = prova.nomeArquivo,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.anexar),
                            contentDescription = prova.nomeArquivo,
                            colorFilter = ColorFilter.tint(DeepForestGreen.copy(alpha = 0.6f)),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Nome do arquivo
                Text(
                    text = prova.nomeArquivo,
                    color = DeepForestGreen,
                    style = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Rodapé: Tamanho à esquerda + botão verde circular de lixeira à direita
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prova.tamanhoFormatado,
                        color = MediumForestGreen.copy(alpha = 0.85f),
                        style = TextStyle(
                            color = MediumForestGreen.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1,
                        modifier = Modifier.graphicsLayer()
                    )

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(SolidActionGreen)
                            .clickable(onClick = onRemoverClick),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ícone de lixeira branco nítido
                        Canvas(modifier = Modifier.size(11.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.3.dp.toPx()

                            // Tampa da lixeira
                            drawLine(
                                color = Color.White,
                                start = Offset(w * 0.16f, h * 0.24f),
                                end = Offset(w * 0.84f, h * 0.24f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(w * 0.38f, h * 0.12f),
                                end = Offset(w * 0.62f, h * 0.12f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            // Corpo da lixeira
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(w * 0.24f, h * 0.32f),
                                size = Size(w * 0.52f, h * 0.56f),
                                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                style = Stroke(width = strokeW)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Botão verde sólido padrão da seção de denúncia ("Anexar prova" e "Fazer denúncia").
 */
@Composable
fun BotaoVerdeDenuncia(
    texto: String,
    @DrawableRes iconeResId: Int? = null,
    habilitado: Boolean = true,
    corFundo: Color = Color(0xFF364E32),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ButtonShape = RoundedCornerShape(28.dp)
    val backgroundColor by animateColorAsState(
        targetValue = if (habilitado) corFundo else corFundo.copy(alpha = 0.52f),
        animationSpec = tween(durationMillis = 200),
        label = "botao_verde_denuncia_bg"
    )

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(ButtonShape)
            .background(backgroundColor)
            .then(
                if (habilitado) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (iconeResId != null) {
                Image(
                    painter = painterResource(id = iconeResId),
                    contentDescription = texto,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))
            }

            Text(
                text = texto,
                color = Color.White,
                style = TextStyle(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    letterSpacing = 0.1.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer()
            )
        }
    }
}

/**
 * Card informativo em Liquid Glass puro que exibe o estado atual de privacidade
 * ("Você está anônimo" por padrão ou "Você será identificado" ao marcar a opção abaixo).
 */
@Composable
fun CardStatusAnonimato(
    anonimo: Boolean,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CardShape = RoundedCornerShape(24.dp)

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 24.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.40f),
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BloomIconMedal(
                    iconResId = if (anonimo) R.drawable.cadeado else R.drawable.usuario,
                    contentDescription = if (anonimo) "Você está anônimo" else "Você será identificado",
                    outerSize = 52.dp,
                    innerSize = 38.dp,
                    iconSize = 20.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                AnimatedContent(
                    targetState = anonimo,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "status_anonimato_content",
                    modifier = Modifier.weight(1f)
                ) { estaAnonimo ->
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = if (estaAnonimo) "Você está anônimo" else "Você será identificado",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            ),
                            modifier = Modifier.graphicsLayer()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (estaAnonimo) {
                                "Sua identidade não será revelada enquanto você se mantiver anônimo."
                            } else {
                                "Sua identidade será compartilhada com a equipe responsável pelo atendimento."
                            },
                            color = MediumForestGreen,
                            style = TextStyle(
                                color = MediumForestGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                lineHeight = 16.5.sp
                            ),
                            modifier = Modifier.graphicsLayer()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pílula interativa em Liquid Glass puro para "Quero me identificar", com
 * BloomIconMedal à esquerda e indicador circular animado à direita.
 */
@Composable
fun OpcaoIdentificacaoItem(
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SelectedGreen = Color(0xFF364E32)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }
    val PillShape = RoundedCornerShape(29.dp)

    val selectionProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "identificacao_selection"
    )

    val checkStrokeProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = tween(durationMillis = 280, delayMillis = if (selecionado) 60 else 0),
        label = "identificacao_check_stroke"
    )

    val medalScale by animateFloatAsState(
        targetValue = if (selecionado) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "identificacao_medal_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selecionado) {
            SelectedGreen.copy(alpha = 0.72f)
        } else {
            Color.White.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "identificacao_border_color"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                val cardScale = 1f + (0.014f * selectionProgress)
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(PillShape),
        cornerRadius = 29.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF8D8C53).copy(alpha = 0.16f * selectionProgress.coerceIn(0f, 1f)),
                                Color(0xFF555C32).copy(alpha = 0.10f * selectionProgress.coerceIn(0f, 1f))
                            )
                        )
                    )
                    .border(
                        width = if (selecionado) 1.6.dp else 1.dp,
                        color = borderColor,
                        shape = PillShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = medalScale
                            scaleY = medalScale
                        }
                    ) {
                        BloomIconMedal(
                            iconResId = R.drawable.usuario,
                            contentDescription = "Quero me identificar",
                            outerSize = 40.dp,
                            innerSize = 30.dp,
                            iconSize = 16.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Quero me identificar",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                translationX = 2.dp.toPx() * selectionProgress.coerceIn(0f, 1f)
                            }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.6.dp,
                                color = if (selecionado) {
                                    SelectedGreen
                                } else {
                                    MediumForestGreen.copy(alpha = 0.55f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val fillScale = selectionProgress.coerceIn(0f, 1.15f)
                        if (fillScale > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = fillScale
                                        scaleY = fillScale
                                        alpha = selectionProgress.coerceIn(0f, 1f)
                                    }
                                    .clip(CircleShape)
                                    .background(ActiveGreenGradient)
                            )
                        }

                        if (checkStrokeProgress > 0.01f) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val w = size.width
                                val h = size.height
                                val fullCheckPath = Path().apply {
                                    moveTo(w * 0.16f, h * 0.53f)
                                    lineTo(w * 0.41f, h * 0.77f)
                                    lineTo(w * 0.85f, h * 0.25f)
                                }
                                val animatedCheckPath = Path()
                                val pathMeasure = PathMeasure()
                                pathMeasure.setPath(fullCheckPath, false)
                                pathMeasure.getSegment(
                                    startDistance = 0f,
                                    stopDistance = pathMeasure.length * checkStrokeProgress.coerceIn(0f, 1f),
                                    destination = animatedCheckPath,
                                    startWithMoveTo = true
                                )
                                drawPath(
                                    path = animatedCheckPath,
                                    color = Color.White,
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
    }
}

/**
 * Conta a quantidade de palavras de um texto separadas por espaços/quebras de linha.
 */
private fun contarPalavras(texto: String): Int {
    val trimmed = texto.trim()
    if (trimmed.isEmpty()) return 0
    return trimmed.split(Regex("\\s+")).size
}

/**
 * Garante o limite máximo de 5000 palavras bloqueando novas inserções ao atingir o teto.
 */
private fun limitarTextoPorPalavras(
    textoAtual: String,
    novoTexto: String,
    limitePalavras: Int
): String {
    val palavrasAtuais = contarPalavras(textoAtual)
    val novasPalavras = contarPalavras(novoTexto)

    if (novoTexto.length < textoAtual.length) {
        return novoTexto
    }

    if (palavrasAtuais >= limitePalavras) {
        return textoAtual
    }

    if (novasPalavras > limitePalavras) {
        val matcher = Regex("\\S+").findAll(novoTexto).take(limitePalavras).toList()
        val ultimoMatch = matcher.lastOrNull() ?: return textoAtual
        return novoTexto.substring(0, ultimoMatch.range.last + 1)
    }

    return novoTexto
}

/**
 * Caixa de texto em Liquid Glass puro para "Conte o que aconteceu" com contador
 * de palavras (0/5000). Ao atingir 5000 palavras, bloqueia novas inserções e
 * destaca toda a borda e o contador em vermelho.
 */
@Composable
fun CaixaRelatoDenuncia(
    texto: String,
    onTextoChange: (String) -> Unit,
    limitePalavras: Int = LIMITE_PALAVRAS_RELATO,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val LimitRed = Color(0xFFC62828)
    val CardShape = RoundedCornerShape(26.dp)

    val totalPalavras = remember(texto) { contarPalavras(texto) }
    val limiteAtingido = totalPalavras >= limitePalavras

    val borderColor by animateColorAsState(
        targetValue = if (limiteAtingido) LimitRed else Color.White.copy(alpha = 0.40f),
        animationSpec = tween(durationMillis = 220),
        label = "relato_border_color"
    )

    val redTintAlpha by animateFloatAsState(
        targetValue = if (limiteAtingido) 0.12f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "relato_red_tint"
    )

    val counterColor by animateColorAsState(
        targetValue = if (limiteAtingido) LimitRed else MediumForestGreen.copy(alpha = 0.75f),
        animationSpec = tween(durationMillis = 220),
        label = "relato_counter_color"
    )

    LiquidGlassDynamicBox(
        modifier = modifier,
        cornerRadius = 26.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 168.dp)
                    .background(LimitRed.copy(alpha = redTintAlpha))
                    .border(
                        width = if (limiteAtingido) 2.dp else 1.dp,
                        color = borderColor,
                        shape = CardShape
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 136.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        BloomIconMedal(
                            iconResId = R.drawable.editar,
                            contentDescription = "Conte seu relato",
                            outerSize = 40.dp,
                            innerSize = 30.dp,
                            iconSize = 15.dp,
                            innerColor = if (limiteAtingido) LimitRed else Color(0xFF364E32)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 8.dp)
                        ) {
                            BasicTextField(
                                value = texto,
                                onValueChange = onTextoChange,
                                cursorBrush = SolidColor(if (limiteAtingido) LimitRed else DeepForestGreen),
                                textStyle = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 96.dp),
                                decorationBox = { innerTextField ->
                                    if (texto.isEmpty()) {
                                        Text(
                                            text = "Conte seu relato",
                                            color = MediumForestGreen.copy(alpha = 0.68f),
                                            style = TextStyle(
                                                color = MediumForestGreen.copy(alpha = 0.68f),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.5.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (limiteAtingido) Arrangement.SpaceBetween else Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (limiteAtingido) {
                            Text(
                                text = "Limite de 5000 palavras atingido (bloqueado)",
                                color = LimitRed,
                                style = TextStyle(
                                    color = LimitRed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        Text(
                            text = "$totalPalavras/$limitePalavras",
                            color = counterColor,
                            style = TextStyle(
                                color = counterColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            modifier = Modifier.graphicsLayer()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Componente reutilizável em Liquid Glass puro para cada opção de "Envolvidos",
 * empilhado verticalmente e com a mesma física e animação de seleção de OpcaoDenunciaItem.
 */
@Composable
fun OpcaoEnvolvidoItem(
    titulo: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SelectedGreen = Color(0xFF364E32)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }
    val PillShape = RoundedCornerShape(29.dp)

    val selectionProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "opcao_envolvido_selection"
    )

    val checkStrokeProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = tween(durationMillis = 280, delayMillis = if (selecionado) 60 else 0),
        label = "opcao_envolvido_check_stroke"
    )

    val textColor by animateColorAsState(
        targetValue = if (selecionado) DeepForestGreen else MediumForestGreen,
        animationSpec = tween(durationMillis = 200),
        label = "opcao_envolvido_text_color"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selecionado) {
            SelectedGreen.copy(alpha = 0.72f)
        } else {
            Color.White.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "opcao_envolvido_border_color"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                val cardScale = 1f + (0.014f * selectionProgress)
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(PillShape),
        cornerRadius = 29.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF8D8C53).copy(alpha = 0.16f * selectionProgress.coerceIn(0f, 1f)),
                                Color(0xFF555C32).copy(alpha = 0.10f * selectionProgress.coerceIn(0f, 1f))
                            )
                        )
                    )
                    .border(
                        width = if (selecionado) 1.6.dp else 1.dp,
                        color = borderColor,
                        shape = PillShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.6.dp,
                                color = if (selecionado) {
                                    SelectedGreen
                                } else {
                                    MediumForestGreen.copy(alpha = 0.55f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val fillScale = selectionProgress.coerceIn(0f, 1.15f)
                        if (fillScale > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = fillScale
                                        scaleY = fillScale
                                        alpha = selectionProgress.coerceIn(0f, 1f)
                                    }
                                    .clip(CircleShape)
                                    .background(ActiveGreenGradient)
                            )
                        }

                        if (checkStrokeProgress > 0.01f) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val w = size.width
                                val h = size.height
                                val fullCheckPath = Path().apply {
                                    moveTo(w * 0.16f, h * 0.53f)
                                    lineTo(w * 0.41f, h * 0.77f)
                                    lineTo(w * 0.85f, h * 0.25f)
                                }
                                val animatedCheckPath = Path()
                                val pathMeasure = PathMeasure()
                                pathMeasure.setPath(fullCheckPath, false)
                                pathMeasure.getSegment(
                                    startDistance = 0f,
                                    stopDistance = pathMeasure.length * checkStrokeProgress.coerceIn(0f, 1f),
                                    destination = animatedCheckPath,
                                    startWithMoveTo = true
                                )
                                drawPath(
                                    path = animatedCheckPath,
                                    color = Color.White,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = titulo,
                        color = textColor,
                        style = TextStyle(
                            color = textColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                translationX = 2.dp.toPx() * selectionProgress.coerceIn(0f, 1f)
                            }
                    )
                }
            }
        }
    }
}

/**
 * Card reutilizável em Liquid Glass para os campos "Data" e "Horário"
 * na seção "Quando aconteceu".
 */
@Composable
fun CardDataHoraDenuncia(
    @DrawableRes iconeResId: Int,
    rotulo: String,
    valor: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val CardShape = RoundedCornerShape(22.dp)

    LiquidGlassSurface(
        modifier = modifier
            .height(74.dp)
            .clip(CardShape),
        cornerRadius = 22.dp,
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
                        color = Color.White.copy(alpha = 0.35f),
                        shape = CardShape
                    )
                    .padding(start = 10.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BloomIconMedal(
                    iconResId = iconeResId,
                    contentDescription = rotulo,
                    outerSize = 42.dp,
                    innerSize = 32.dp,
                    iconSize = 17.dp
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = rotulo,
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

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = valor,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer()
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Canvas(modifier = Modifier.size(14.dp)) {
                    val w = size.width
                    val h = size.height
                    val chevron = Path().apply {
                        moveTo(w * 0.32f, h * 0.22f)
                        lineTo(w * 0.68f, h * 0.50f)
                        lineTo(w * 0.32f, h * 0.78f)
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
 * Caixa de seleção em Liquid Glass puro para "Onde aconteceu" (gatilho para popup).
 */
@Composable
fun CaixaOndeAconteceu(
    texto: String,
    possuiSelecao: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val PillShape = RoundedCornerShape(29.dp)

    LiquidGlassSurface(
        modifier = modifier
            .height(58.dp)
            .clip(PillShape),
        cornerRadius = 29.dp,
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
                        color = Color.White.copy(alpha = 0.35f),
                        shape = PillShape
                    )
                    .padding(start = 10.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BloomIconMedal(
                    iconResId = R.drawable.localizacao,
                    contentDescription = "Onde aconteceu",
                    outerSize = 40.dp,
                    innerSize = 30.dp,
                    iconSize = 16.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = texto,
                    color = if (possuiSelecao) DeepForestGreen else MediumForestGreen,
                    style = TextStyle(
                        color = if (possuiSelecao) DeepForestGreen else MediumForestGreen,
                        fontWeight = if (possuiSelecao) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 14.5.sp,
                        letterSpacing = 0.1.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer()
                )

                Spacer(modifier = Modifier.width(10.dp))

                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    val downChevron = Path().apply {
                        moveTo(w * 0.22f, h * 0.36f)
                        lineTo(w * 0.50f, h * 0.66f)
                        lineTo(w * 0.78f, h * 0.36f)
                    }
                    drawPath(
                        path = downChevron,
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
 * Overlay modal em Liquid Glass puro para escolha de Mês e Dia delimitado
 * exclusivamente ao ano atual.
 */
@Composable
private fun SeletorDataAnoAtualOverlay(
    visivel: Boolean,
    anoAtual: Int,
    mesInicial: Int,
    diaInicial: Int,
    onDismiss: () -> Unit,
    onConfirmar: (Int, Int) -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }
    val mesesAbreviados = remember {
        listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")
    }
    val diasSemana = remember { listOf("D", "S", "T", "Q", "Q", "S", "S") }

    var mesTemp by remember(visivel, mesInicial) { mutableIntStateOf(mesInicial) }
    var diaTemp by remember(visivel, diaInicial) { mutableIntStateOf(diaInicial) }

    val yearMonth = remember(anoAtual, mesTemp) { YearMonth.of(anoAtual, mesTemp) }
    val totalDiasMes = yearMonth.lengthOfMonth()
    val diaValido = diaTemp.coerceIn(1, totalDiasMes)
    val primeiroDiaSemanaOffset = remember(yearMonth) {
        yearMonth.atDay(1).dayOfWeek.value % 7
    }

    AnimatedVisibility(
        visible = visivel,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.75f)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.94f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF142116).copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassDynamicBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                cornerRadius = 30.dp,
                showShadow = true
            ) {
                CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BloomIconMedal(
                                    iconResId = R.drawable.calendario,
                                    contentDescription = "Selecionar data",
                                    outerSize = 42.dp,
                                    innerSize = 32.dp,
                                    iconSize = 17.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Selecionar data",
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepForestGreen.copy(alpha = 0.12f))
                                    .border(1.dp, DeepForestGreen.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = anoAtual.toString(),
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (linha in 0 until 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (coluna in 0 until 4) {
                                        val indiceMes = linha * 4 + coluna + 1
                                        val selecionado = indiceMes == mesTemp
                                        val chipShape = RoundedCornerShape(14.dp)

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .clip(chipShape)
                                                .then(
                                                    if (selecionado) {
                                                        Modifier.background(ActiveGreenGradient)
                                                    } else {
                                                        Modifier
                                                            .background(Color.White.copy(alpha = 0.28f))
                                                            .border(1.dp, Color.White.copy(alpha = 0.45f), chipShape)
                                                    }
                                                )
                                                .clickable {
                                                    mesTemp = indiceMes
                                                    val maxDias = YearMonth.of(anoAtual, indiceMes).lengthOfMonth()
                                                    if (diaTemp > maxDias) diaTemp = maxDias
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mesesAbreviados[indiceMes - 1],
                                                color = if (selecionado) Color.White else DeepForestGreen,
                                                style = TextStyle(
                                                    color = if (selecionado) Color.White else DeepForestGreen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp
                                                ),
                                                modifier = Modifier.graphicsLayer()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            diasSemana.forEach { letra ->
                                Text(
                                    text = letra,
                                    color = MediumForestGreen,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(
                                        color = MediumForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val totalCelulas = primeiroDiaSemanaOffset + totalDiasMes
                        val totalSemanas = (totalCelulas + 6) / 7

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (semana in 0 until totalSemanas) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (diaSemana in 0 until 7) {
                                        val indiceCelula = semana * 7 + diaSemana
                                        val numeroDia = indiceCelula - primeiroDiaSemanaOffset + 1

                                        if (numeroDia in 1..totalDiasMes) {
                                            val diaEstaSelecionado = numeroDia == diaValido
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(CircleShape)
                                                    .then(
                                                        if (diaEstaSelecionado) {
                                                            Modifier.background(ActiveGreenGradient)
                                                        } else {
                                                            Modifier.background(Color.White.copy(alpha = 0.18f))
                                                        }
                                                    )
                                                    .clickable { diaTemp = numeroDia },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = numeroDia.toString(),
                                                    color = if (diaEstaSelecionado) Color.White else DeepForestGreen,
                                                    style = TextStyle(
                                                        color = if (diaEstaSelecionado) Color.White else DeepForestGreen,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    ),
                                                    modifier = Modifier.graphicsLayer()
                                                )
                                            }
                                        } else {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.35f))
                                    .border(1.dp, DeepForestGreen.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                                    .clickable {
                                        val now = LocalDate.now()
                                        mesTemp = now.monthValue
                                        diaTemp = now.dayOfMonth
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Hoje",
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(ActiveGreenGradient)
                                    .clickable { onConfirmar(mesTemp, diaValido) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Confirmar",
                                    color = Color.White,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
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

/**
 * Overlay modal em Liquid Glass puro para escolha de Horário (Hora e Minuto)
 * seguindo a identidade visual e gradiente verde do Bloom.
 */
@Composable
private fun SeletorHorarioLiquidOverlay(
    visivel: Boolean,
    horaInicial: Int,
    minutoInicial: Int,
    onDismiss: () -> Unit,
    onConfirmar: (Int, Int) -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }

    var horaTemp by remember(visivel, horaInicial) { mutableIntStateOf(horaInicial) }
    var minutoTemp by remember(visivel, minutoInicial) { mutableIntStateOf(minutoInicial) }

    val horasListState = rememberLazyListState()
    val minutosListState = rememberLazyListState()

    LaunchedEffect(visivel) {
        if (visivel) {
            horasListState.scrollToItem((horaTemp - 1).coerceAtLeast(0))
            minutosListState.scrollToItem((minutoTemp - 1).coerceAtLeast(0))
        }
    }

    AnimatedVisibility(
        visible = visivel,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.75f)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.94f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF142116).copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassDynamicBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                cornerRadius = 30.dp,
                showShadow = true
            ) {
                CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BloomIconMedal(
                                iconResId = R.drawable.horario,
                                contentDescription = "Selecionar horário",
                                outerSize = 42.dp,
                                innerSize = 32.dp,
                                iconSize = 17.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Selecionar horário",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.30f))
                                .border(1.dp, Color.White.copy(alpha = 0.50f), RoundedCornerShape(20.dp))
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%02d : %02d", horaTemp, minutoTemp),
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 28.sp,
                                    letterSpacing = 2.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Hora",
                                color = MediumForestGreen,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    color = MediumForestGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer()
                            )
                            Text(
                                text = "Minuto",
                                color = MediumForestGreen,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    color = MediumForestGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LazyColumn(
                                state = horasListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(24) { hora ->
                                    val selecionada = hora == horaTemp
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .then(
                                                if (selecionada) {
                                                    Modifier.background(ActiveGreenGradient)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { horaTemp = hora },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = String.format(Locale.getDefault(), "%02d", hora),
                                            color = if (selecionada) Color.White else DeepForestGreen,
                                            style = TextStyle(
                                                color = if (selecionada) Color.White else DeepForestGreen,
                                                fontWeight = if (selecionada) FontWeight.Black else FontWeight.Bold,
                                                fontSize = 16.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }
                                }
                            }

                            LazyColumn(
                                state = minutosListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(60) { minuto ->
                                    val selecionado = minuto == minutoTemp
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .then(
                                                if (selecionado) {
                                                    Modifier.background(ActiveGreenGradient)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { minutoTemp = minuto },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = String.format(Locale.getDefault(), "%02d", minuto),
                                            color = if (selecionado) Color.White else DeepForestGreen,
                                            style = TextStyle(
                                                color = if (selecionado) Color.White else DeepForestGreen,
                                                fontWeight = if (selecionado) FontWeight.Black else FontWeight.Bold,
                                                fontSize = 16.sp
                                            ),
                                            modifier = Modifier.graphicsLayer()
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.35f))
                                    .border(1.dp, DeepForestGreen.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                                    .clickable {
                                        val now = LocalTime.now()
                                        horaTemp = now.hour
                                        minutoTemp = now.minute
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Agora",
                                    color = DeepForestGreen,
                                    style = TextStyle(
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier.graphicsLayer()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(ActiveGreenGradient)
                                    .clickable { onConfirmar(horaTemp, minutoTemp) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Confirmar",
                                    color = Color.White,
                                    style = TextStyle(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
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

/**
 * Componente reutilizável em Liquid Glass puro para cada pílula de seleção
 * de Tipo de denúncia (Bullying, Assédio, Ameaça, Cyberbullying, Outro).
 */
@Composable
fun OpcaoDenunciaItem(
    @DrawableRes iconeResId: Int,
    titulo: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val SelectedGreen = Color(0xFF364E32)
    val ActiveGreenGradient = remember {
        Brush.verticalGradient(
            0.0f to Color(0xFF8D8C53),
            1.0f to Color(0xFF555C32)
        )
    }
    val PillShape = RoundedCornerShape(29.dp)

    val selectionProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "opcao_denuncia_selection"
    )

    val checkStrokeProgress by animateFloatAsState(
        targetValue = if (selecionado) 1f else 0f,
        animationSpec = tween(durationMillis = 280, delayMillis = if (selecionado) 60 else 0),
        label = "opcao_denuncia_check_stroke"
    )

    val medalScale by animateFloatAsState(
        targetValue = if (selecionado) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = 0.52f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "opcao_denuncia_medal_scale"
    )

    val textColor by animateColorAsState(
        targetValue = if (selecionado) DeepForestGreen else MediumForestGreen,
        animationSpec = tween(durationMillis = 200),
        label = "opcao_denuncia_text_color"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selecionado) {
            SelectedGreen.copy(alpha = 0.72f)
        } else {
            Color.White.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "opcao_denuncia_border_color"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                val cardScale = 1f + (0.014f * selectionProgress)
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(PillShape),
        cornerRadius = 29.dp,
        isInteractive = true,
        showShadow = false,
        onClick = onClick
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF8D8C53).copy(alpha = 0.16f * selectionProgress.coerceIn(0f, 1f)),
                                Color(0xFF555C32).copy(alpha = 0.10f * selectionProgress.coerceIn(0f, 1f))
                            )
                        )
                    )
                    .border(
                        width = if (selecionado) 1.6.dp else 1.dp,
                        color = borderColor,
                        shape = PillShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = medalScale
                            scaleY = medalScale
                        }
                    ) {
                        BloomIconMedal(
                            iconResId = iconeResId,
                            contentDescription = titulo,
                            outerSize = 40.dp,
                            innerSize = 30.dp,
                            iconSize = 16.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = titulo,
                        color = textColor,
                        style = TextStyle(
                            color = textColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                translationX = 2.dp.toPx() * selectionProgress.coerceIn(0f, 1f)
                            }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.6.dp,
                                color = if (selecionado) {
                                    SelectedGreen
                                } else {
                                    MediumForestGreen.copy(alpha = 0.55f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val fillScale = selectionProgress.coerceIn(0f, 1.15f)
                        if (fillScale > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = fillScale
                                        scaleY = fillScale
                                        alpha = selectionProgress.coerceIn(0f, 1f)
                                    }
                                    .clip(CircleShape)
                                    .background(ActiveGreenGradient)
                            )
                        }

                        if (checkStrokeProgress > 0.01f) {
                            Canvas(modifier = Modifier.size(13.dp)) {
                                val w = size.width
                                val h = size.height
                                val fullCheckPath = Path().apply {
                                    moveTo(w * 0.16f, h * 0.53f)
                                    lineTo(w * 0.41f, h * 0.77f)
                                    lineTo(w * 0.85f, h * 0.25f)
                                }
                                val animatedCheckPath = Path()
                                val pathMeasure = PathMeasure()
                                pathMeasure.setPath(fullCheckPath, false)
                                pathMeasure.getSegment(
                                    startDistance = 0f,
                                    stopDistance = pathMeasure.length * checkStrokeProgress.coerceIn(0f, 1f),
                                    destination = animatedCheckPath,
                                    startWithMoveTo = true
                                )
                                drawPath(
                                    path = animatedCheckPath,
                                    color = Color.White,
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
    }
}

/**
 * Componente reutilizável em Liquid Glass puro para os 3 cards informativos
 * de segurança e privacidade da denúncia, utilizando o BloomIconMedal oficial.
 */
@Composable
fun CardSeguranca(
    @DrawableRes iconeResId: Int,
    titulo: String,
    descricao: String,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)

    LiquidGlassDynamicBox(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BloomIconMedal(
                    iconResId = iconeResId,
                    contentDescription = titulo,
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
                        text = titulo,
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = descricao,
                        color = MediumForestGreen,
                        style = TextStyle(
                            color = MediumForestGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }
            }
        }
    }
}

/**
 * Wrapper local que mede a altura real do conteúdo dinâmico e entrega uma altura
 * explícita ao LiquidGlassSurface (igual ao padrão do HomeScreen), garantindo que o
 * efeito de refração, bisel luminoso e sombra renderizem sem alterar o LiquidGlassSurface.kt.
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