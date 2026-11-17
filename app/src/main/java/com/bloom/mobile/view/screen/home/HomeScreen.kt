package com.bloom.mobile.view.screen.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.CardSessao
import com.bloom.mobile.view.composable.Header
import com.bloom.mobile.view.composable.MenuNavegation
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import kotlinx.coroutines.delay

// ============================================================================
// MODELOS DE DADOS DA TELA HOME
// ============================================================================

data class DiaCalendario(
    val diaNumero: Int,
    val diaSemanaCurto: String,
    val diaSemanaCompleto: String,
    val feriado: String? = null,
    val temTarefas: Boolean = false
)

data class TarefaItem(
    val id: Int,
    val titulo: String,
    val atual: Int,
    val total: Int,
    val diaNumero: Int
) {
    val progresso: Float
        get() = if (total > 0) (atual.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    val restante: Int
        get() = (total - atual).coerceAtLeast(0)

    val concluida: Boolean
        get() = atual >= total
}

data class NoticiaItem(
    val id: Int,
    val tag: String,
    val horario: String,
    val titulo: String,
    @DrawableRes val imagemResId: Int
)

// ============================================================================
// TELA PRINCIPAL: HOME
// ============================================================================

@Composable
fun HomeScreen(
    nomeUsuario: String = "Manoel",
    onNavigateToPomodoro: () -> Unit = {},
    onNavigateToSos: () -> Unit = {},
    onNavigateToTab: (Int) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ProvideLiquidBackdrop(
        backdropResId = R.drawable.background_start_screen,
        blurRadius = 7.5f
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Imagem de fundo padrão de todas as telas
            Image(
                painter = painterResource(id = R.drawable.background_start_screen),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    Box(modifier = Modifier.statusBarsPadding()) {
                        Header(onSosClick = onNavigateToSos)
                    }
                },
                bottomBar = {
                    MenuNavegation(
                        selectedIndex = selectedTab,
                        onSelectTab = { index ->
                            selectedTab = index
                            onNavigateToTab(index)
                        }
                    )
                }
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Saudação com CardSessao + Mascote Capivara
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                        ) {
                            CardSessao(
                                titulo = "Eai $nomeUsuario!",
                                subtitulo = "Que bom ter você aqui.",
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth(0.73f)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.sos),
                                contentDescription = "Mascote Bloom",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(104.dp)
                                    .offset(x = 4.dp, y = 6.dp)
                            )
                        }
                    }

                    // 2. Continue de onde parou
                    item {
                        UltimaAcao(
                            tituloAtividade = "Pomodoro",
                            detalheCiclo = "Ciclo 4 de 5",
                            tempoRestante = "18 min restantes",
                            onContinuarClick = onNavigateToPomodoro
                        )
                    }

                    // 3. Momento Bloom (Frases automáticas)
                    item {
                        MomentoBloom()
                    }

                    // 4. Calendário + Tarefas integradas
                    item {
                        Calendario()
                    }

                    // 5. Notícias
                    item {
                        Noticia()
                    }
                }
            }
        }
    }
}

// ============================================================================
// FUNÇÃO: ULTIMA ACAO ("Continue de onde parou")
// ============================================================================

@Composable
fun UltimaAcao(
    tituloAtividade: String = "Pomodoro",
    detalheCiclo: String = "Ciclo 4 de 5",
    tempoRestante: String = "18 min restantes",
    onContinuarClick: () -> Unit = {}
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        cornerRadius = 24.dp,
        glassOpacity = 0.78f,
        onClick = onContinuarClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Detalhe botânico sutil no canto inferior esquerdo
            Image(
                painter = painterResource(id = R.drawable.planta_menor),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(42.dp)
                    .offset(x = (-4).dp, y = 6.dp)
                    .alpha(0.85f)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Ícone esquerdo em círculo branco
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF1F3822),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Textos centrais
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "Continue de onde parou",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1D291E)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tituloAtividade,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color(0xFF283A2A)
                        )
                        Text(
                            text = " • $detalheCiclo",
                            fontFamily = FontFamily.Serif,
                            fontSize = 12.sp,
                            color = Color(0xCC283A2A)
                        )
                    }
                    Text(
                        text = tempoRestante,
                        fontFamily = FontFamily.Serif,
                        fontSize = 10.sp,
                        color = Color(0xB3283A2A)
                    )
                }

                // Botão Play verde-oliva luminoso
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF9AC965),
                                    Color(0xFF6E9E40)
                                )
                            )
                        )
                        .border(1.dp, Color(0x99FFFFFF), CircleShape)
                        .clickable(onClick = onContinuarClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Continuar",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// FUNÇÃO: MOMENTO BLOOM (Frases motivacionais automáticas)
// ============================================================================

@Composable
fun MomentoBloom(
    intervaloTrocaMs: Long = 8000L
) {
    val frases = remember {
        listOf(
            "Se você mergulhar uma passa em um suco de uva ela vira uma uva?",
            "Pequenos passos todos os dias constroem grandes conquistas.",
            "Respire fundo: você não precisa resolver tudo neste exato minuto.",
            "Descansar também faz parte do processo de florescer."
        )
    }

    var indiceAtual by remember { mutableIntStateOf(0) }

    // Troca automática periódica das frases
    LaunchedEffect(Unit) {
        while (true) {
            delay(intervaloTrocaMs)
            indiceAtual = (indiceAtual + 1) % frases.size
        }
    }

    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp),
        cornerRadius = 24.dp,
        glassOpacity = 0.78f,
        onClick = {
            indiceAtual = (indiceAtual + 1) % frases.size
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Decoração botânica no canto superior e inferior direito
            Image(
                painter = painterResource(id = R.drawable.planta_media),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(72.dp)
                    .offset(x = 8.dp, y = (-8).dp)
                    .alpha(0.85f)
            )

            Image(
                painter = painterResource(id = R.drawable.planta_maior),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(110.dp)
                    .offset(x = 12.dp, y = 14.dp)
                    .alpha(0.90f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 96.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = Color(0xFF3E6B38),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Momento Bloom",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1D291E)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                    targetState = frases[indiceAtual],
                    transitionSpec = {
                        fadeIn(animationSpec = tween(500)) togetherWith
                                fadeOut(animationSpec = tween(400))
                    },
                    label = "MomentoBloomFrase"
                ) { frase ->
                    Text(
                        text = frase,
                        fontFamily = FontFamily.Serif,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color(0xE61D291E),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ============================================================================
// FUNÇÃO: CALENDARIO (Rolagem horizontal, feriados e integração com Tarefa)
// ============================================================================

@Composable
fun Calendario() {
    val diasNovembro2026 = remember {
        listOf(
            DiaCalendario(1, "Dom", "Domingo, 1 de Novembro", feriado = null, temTarefas = false),
            DiaCalendario(2, "Seg", "Segunda-feira, 2 de Novembro", feriado = "Finados (Feriado Nacional)", temTarefas = true),
            DiaCalendario(3, "Ter", "Terça-feira, 3 de Novembro", feriado = null, temTarefas = true),
            DiaCalendario(4, "Qua", "Quarta-feira, 4 de Novembro", feriado = null, temTarefas = false),
            DiaCalendario(5, "Qui", "Quinta-feira, 5 de Novembro", feriado = null, temTarefas = true),
            DiaCalendario(6, "Sex", "Sexta-feira, 6 de Novembro", feriado = null, temTarefas = true),
            DiaCalendario(7, "Sáb", "Sábado, 7 de Novembro", feriado = null, temTarefas = false),
            DiaCalendario(15, "Dom", "Domingo, 15 de Novembro", feriado = "Proclamação da República", temTarefas = false),
            DiaCalendario(20, "Sex", "Sexta-feira, 20 de Novembro", feriado = "Dia da Consciência Negra", temTarefas = true)
        )
    }

    var diaSelecionado by remember { mutableStateOf(diasNovembro2026[2]) } // 03 Ter selecionado inicialmente

    // Lista reativa de tarefas por dia
    val todasTarefas = remember {
        mutableStateListOf(
            TarefaItem(1, "Dar comida pro cachorro", atual = 8, total = 10, diaNumero = 3),
            TarefaItem(2, "Estudar redação ENEM", atual = 5, total = 10, diaNumero = 3),
            TarefaItem(3, "Beber 2L de água", atual = 3, total = 8, diaNumero = 3),
            TarefaItem(4, "Revisar slides do TCC Bloom", atual = 4, total = 5, diaNumero = 2),
            TarefaItem(5, "Praticar calistenia", atual = 2, total = 4, diaNumero = 5),
            TarefaItem(6, "Organizar backlog da sprint", atual = 6, total = 10, diaNumero = 6),
            TarefaItem(7, "Leitura tranquila antes de dormir", atual = 1, total = 3, diaNumero = 20)
        )
    }

    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        glassOpacity = 0.78f,
        isInteractive = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Cabeçalho do Calendário (Mês/Ano + Setas)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF28462B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Novembro 2026",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1D291E)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF1D291E),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0x55FFFFFF))
                            .clickable {
                                val idx = diasNovembro2026.indexOf(diaSelecionado)
                                if (idx > 0) diaSelecionado = diasNovembro2026[idx - 1]
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Anterior",
                            tint = Color(0xFF1D291E),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0x55FFFFFF))
                            .clickable {
                                val idx = diasNovembro2026.indexOf(diaSelecionado)
                                if (idx < diasNovembro2026.lastIndex) diaSelecionado = diasNovembro2026[idx + 1]
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Próximo",
                            tint = Color(0xFF1D291E),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Rolagem horizontal de dias
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(diasNovembro2026, key = { it.diaNumero }) { dia ->
                    val isSelected = dia.diaNumero == diaSelecionado.diaNumero
                    val bgColor = when {
                        isSelected -> Color(0xFF28462B)
                        dia.feriado != null -> Color(0x66F0C894)
                        else -> Color(0x55FFFFFF)
                    }
                    val textColor = if (isSelected) Color.White else Color(0xFF1D291E)

                    Column(
                        modifier = Modifier
                            .width(46.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color(0x80FFFFFF) else Color(0x33FFFFFF),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { diaSelecionado = dia }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dia.diaNumero.toString().padStart(2, '0'),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textColor
                        )
                        Text(
                            text = dia.diaSemanaCurto,
                            fontFamily = FontFamily.Serif,
                            fontSize = 10.sp,
                            color = textColor.copy(alpha = 0.85f)
                        )
                        // Indicador de tarefa ou feriado
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        dia.feriado != null -> Color(0xFFD95353)
                                        dia.temTarefas -> if (isSelected) Color.White else Color(0xFF28462B)
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }

            // Retorno dinâmico caso o dia selecionado tenha feriado
            AnimatedVisibility(visible = diaSelecionado.feriado != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x99F0C894))
                        .border(1.dp, Color(0x66D95353), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Feriado: ${diaSelecionado.feriado}",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color(0xFF5C2318)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Integração direta com a função Tarefa
            Tarefa(
                dataFormatada = diaSelecionado.diaSemanaCompleto,
                tarefasDoDia = todasTarefas.filter { it.diaNumero == diaSelecionado.diaNumero },
                onAlterarProgresso = { tarefaId, delta ->
                    val index = todasTarefas.indexOfFirst { it.id == tarefaId }
                    if (index != -1) {
                        val item = todasTarefas[index]
                        val novoValor = (item.atual + delta).coerceIn(0, item.total)
                        todasTarefas[index] = item.copy(atual = novoValor)
                    }
                },
                onAdicionarNovaTarefa = {
                    val novoId = (todasTarefas.maxOfOrNull { it.id } ?: 0) + 1
                    todasTarefas.add(
                        TarefaItem(
                            id = novoId,
                            titulo = "Nova atividade #$novoId",
                            atual = 1,
                            total = 5,
                            diaNumero = diaSelecionado.diaNumero
                        )
                    )
                }
            )
        }
    }
}

// ============================================================================
// FUNÇÃO: TAREFA (Barra verde animada + Reordenação dinâmica por proximidade)
// ============================================================================

@Composable
fun Tarefa(
    dataFormatada: String,
    tarefasDoDia: List<TarefaItem>,
    onAlterarProgresso: (tarefaId: Int, delta: Int) -> Unit,
    onAdicionarNovaTarefa: () -> Unit
) {
    // Ordena dinamicamente:
    // 1. Tarefas não concluídas que estão mais próximas de acabar (maior % de progresso) vêm primeiro!
    // 2. Tarefas já 100% concluídas vão para o final da lista.
    val tarefasOrdenadas = remember(tarefasDoDia) {
        tarefasDoDia.sortedWith(
            compareBy<TarefaItem> { it.concluida }
                .thenByDescending { it.progresso }
                .thenBy { it.restante }
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Suas tarefas",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF1D291E)
        )
        Text(
            text = dataFormatada,
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            color = Color(0xB31D291E)
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (tarefasOrdenadas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x44FFFFFF))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nenhuma tarefa agendada para este dia.",
                    fontFamily = FontFamily.Serif,
                    fontSize = 12.sp,
                    color = Color(0xCC1D291E),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Usamos Column + key + animateFloatAsState para animar tanto a barra quanto a troca de posição
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tarefasOrdenadas.forEach { tarefa ->
                    androidx.compose.runtime.key(tarefa.id) {
                        val progressoAnimado by animateFloatAsState(
                            targetValue = tarefa.progresso,
                            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                            label = "BarraProgressoTarefa"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x73FFFFFF))
                                .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (tarefa.concluida) Icons.Rounded.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = null,
                                        tint = if (tarefa.concluida) Color(0xFF3A8E58) else Color(0xFF28462B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = null,
                                        tint = Color(0xFF1D291E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tarefa.titulo,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1D291E),
                                        textDecoration = if (tarefa.concluida) TextDecoration.LineThrough else TextDecoration.None,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Botões + e -
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x88FFFFFF))
                                            .clickable { onAlterarProgresso(tarefa.id, +1) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Aumentar progresso",
                                            tint = Color(0xFF1D291E),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x88FFFFFF))
                                            .clickable { onAlterarProgresso(tarefa.id, -1) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Diminuir progresso",
                                            tint = Color(0xFF1D291E),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Barra progressiva verde + contador (ex: 8/10)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0x4DFFFFFF))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressoAnimado)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color(0xFF63C78B),
                                                        Color(0xFF3E9E66)
                                                    )
                                                )
                                            )
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = "${tarefa.atual}/${tarefa.total}",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color(0xFF1D291E)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Botão "+ Nova tarefa"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF28462B))
                .clickable(onClick = onAdicionarNovaTarefa),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Nova tarefa",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }
        }
    }
}

// ============================================================================
// FUNÇÃO: NOTICIA
// ============================================================================

@Composable
fun Noticia(
    noticias: List<NoticiaItem> = listOf(
        NoticiaItem(
            id = 1,
            tag = "SENAI",
            horario = "Hoje, 21:48",
            titulo = "Vai uma pizza aí? Festa da pizza na escola!",
            imagemResId = R.drawable.background_login_screen
        ),
        NoticiaItem(
            id = 2,
            tag = "BLOOM",
            horario = "Ontem, 16:20",
            titulo = "Dicas de respiração guiada para semana de provas.",
            imagemResId = R.drawable.background_start_screen
        )
    ),
    onNoticiaClick: (NoticiaItem) -> Unit = {}
) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        glassOpacity = 0.78f,
        isInteractive = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF28462B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Newspaper,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Notícias",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1D291E)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(noticias, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .width(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x66FFFFFF))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(18.dp))
                            .clickable { onNoticiaClick(item) }
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = item.imagemResId),
                            contentDescription = item.titulo,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFE06D6D))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.tag,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = item.horario,
                                fontFamily = FontFamily.Serif,
                                fontSize = 9.sp,
                                color = Color(0x991D291E)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.titulo,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF1D291E),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}