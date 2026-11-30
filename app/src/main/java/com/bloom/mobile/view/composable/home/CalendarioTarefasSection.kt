/*
    Arquivo: CalendarioTarefasSection.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Container geral em Liquid Glass 100% puro com altura explícita para
               renderização garantida do shader, navegação responsiva entre meses,
               feriados/datas comemorativas no carrossel e popup de seleção de ano
               com animação fluida e natural.
*/

package com.bloom.mobile.view.composable.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.data.local.DataComemorativaBrasil
import com.bloom.mobile.model.home.TarefaBloom
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

@Composable
fun CalendarioTarefasSection(
    mesAtual: YearMonth,
    diaSelecionado: LocalDate,
    tarefasDoDia: List<TarefaBloom>,
    diasComTarefas: Set<LocalDate>,
    feriadosDoMes: Map<LocalDate, DataComemorativaBrasil> = emptyMap(),
    dataComemorativaAtual: DataComemorativaBrasil? = null,
    onSelecionarDia: (LocalDate) -> Unit,
    onMesAnterior: () -> Unit,
    onProximoMes: () -> Unit,
    onAbrirSeletorAno: () -> Unit,
    onAbrirNovaTarefa: () -> Unit,
    onIncrementarTarefa: (String) -> Unit,
    onDecrementarTarefa: (String) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes calendarioIconResId: Int = R.drawable.calendario
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val IconDarkGreen = Color(0xFF364E32)
    val HolidayGold = Color(0xFFC58A28)
    val ContainerShape = RoundedCornerShape(28.dp)

    val diasDoMes = remember(mesAtual) {
        (1..mesAtual.lengthOfMonth()).map { dia -> mesAtual.atDay(dia) }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(mesAtual, diaSelecionado) {
        val indice = diasDoMes.indexOf(diaSelecionado)
        if (indice >= 0) {
            listState.animateScrollToItem((indice - 2).coerceAtLeast(0))
        }
    }

    val alturaBadgeFeriado = if (dataComemorativaAtual != null) 38.dp else 0.dp
    val alturaAreaTarefas = if (tarefasDoDia.isEmpty()) {
        58.dp
    } else {
        (76.dp * tarefasDoDia.size) + (12.dp * (tarefasDoDia.size - 1))
    }
    val alturaAlvoContainer = 310.dp + alturaBadgeFeriado + alturaAreaTarefas

    val alturaContainerAnimada by animateDpAsState(
        targetValue = alturaAlvoContainer,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
        label = "calendario_container_altura"
    )

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(alturaContainerAnimada)
            .clip(ContainerShape),
        cornerRadius = 28.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = calendarioIconResId,
                        contentDescription = "Calendário",
                        outerSize = 48.dp,
                        innerSize = 36.dp,
                        iconSize = 20.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onAbrirSeletorAno)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatarNomeMes(mesAtual.month)} ${mesAtual.year}",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "⌄",
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            modifier = Modifier
                                .offset(y = (-3).dp)
                                .graphicsLayer()
                        )
                    }

                    BotaoNavegacaoMes(
                        simbolo = "‹",
                        onClick = onMesAnterior
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    BotaoNavegacaoMes(
                        simbolo = "›",
                        onClick = onProximoMes
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = diasDoMes,
                        key = { it.toString() }
                    ) { data ->
                        val selecionado = data == diaSelecionado
                        val temTarefa = data in diasComTarefas
                        val dataComemorativa = feriadosDoMes[data]

                        DiaCalendarioCard(
                            data = data,
                            selecionado = selecionado,
                            temTarefa = temTarefa,
                            ehFeriadoOuComemorativa = dataComemorativa != null,
                            onClick = { onSelecionarDia(data) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Suas tarefas",
                    color = DeepForestGreen,
                    style = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.graphicsLayer()
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = formatarDataPorExtenso(diaSelecionado),
                    color = MediumForestGreen,
                    style = TextStyle(
                        color = MediumForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    modifier = Modifier.graphicsLayer()
                )

                if (dataComemorativaAtual != null) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.42f))
                            .border(
                                width = 1.dp,
                                color = HolidayGold.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (dataComemorativaAtual.ehFeriadoNacional) {
                                        HolidayGold
                                    } else {
                                        IconDarkGreen
                                    }
                                )
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        Text(
                            text = if (dataComemorativaAtual.ehFeriadoNacional) {
                                "Feriado Nacional • ${dataComemorativaAtual.titulo}"
                            } else {
                                "Data Comemorativa • ${dataComemorativaAtual.titulo}"
                            },
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (tarefasDoDia.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                            .border(1.dp, Color.White.copy(alpha = 0.50f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhuma tarefa registrada para este dia.",
                            color = MediumForestGreen,
                            style = TextStyle(
                                color = MediumForestGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            modifier = Modifier.graphicsLayer()
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        tarefasDoDia.forEach { tarefa ->
                            key(tarefa.id) {
                                TarefaItemCard(
                                    tarefa = tarefa,
                                    onIncrementar = { onIncrementarTarefa(tarefa.id) },
                                    onDecrementar = { onDecrementarTarefa(tarefa.id) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(IconDarkGreen)
                        .clickable(onClick = onAbrirNovaTarefa),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "+",
                        color = Color.White,
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 23.sp,
                            lineHeight = 23.sp
                        ),
                        modifier = Modifier
                            .offset(y = (-0.5).dp)
                            .graphicsLayer()
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Nova tarefa",
                        color = Color.White,
                        style = TextStyle(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }
            }
        }
    }
}

@Composable
private fun BotaoNavegacaoMes(
    simbolo: String,
    onClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = simbolo,
            color = DeepForestGreen,
            style = TextStyle(
                color = DeepForestGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                lineHeight = 21.sp
            ),
            modifier = Modifier
                .offset(y = (-1).dp)
                .graphicsLayer()
        )
    }
}

@Composable
private fun DiaCalendarioCard(
    data: LocalDate,
    selecionado: Boolean,
    temTarefa: Boolean,
    ehFeriadoOuComemorativa: Boolean,
    onClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val SelectedGreen = Color(0xFF364E32)
    val HolidayGold = Color(0xFFD99B26)
    val CardShape = RoundedCornerShape(18.dp)

    val textoCor by animateColorAsState(
        targetValue = if (selecionado) Color.White else DeepForestGreen,
        animationSpec = tween(180),
        label = "dia_texto_cor"
    )

    val fundoCor by animateColorAsState(
        targetValue = if (selecionado) SelectedGreen else Color.White.copy(alpha = 0.34f),
        animationSpec = tween(180),
        label = "dia_fundo_cor"
    )

    val numeroDia = data.dayOfMonth.toString().padStart(2, '0')
    val siglaSemana = formatarSiglaDiaSemana(data.dayOfWeek)

    Box(
        modifier = Modifier
            .width(50.dp)
            .height(74.dp)
            .clip(CardShape)
            .background(fundoCor)
            .border(
                width = 1.dp,
                color = if (selecionado) {
                    Color.White.copy(alpha = 0.35f)
                } else {
                    Color.White.copy(alpha = 0.62f)
                },
                shape = CardShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = numeroDia,
                color = textoCor,
                style = TextStyle(
                    color = textoCor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                modifier = Modifier.graphicsLayer()
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = siglaSemana,
                color = textoCor,
                style = TextStyle(
                    color = textoCor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                modifier = Modifier.graphicsLayer()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (temTarefa) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (selecionado) Color.White else DeepForestGreen)
                    )
                }
                if (ehFeriadoOuComemorativa) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(HolidayGold)
                    )
                }
                if (!temTarefa && !ehFeriadoOuComemorativa) {
                    Spacer(modifier = Modifier.size(5.dp))
                }
            }
        }
    }
}

@Composable
fun SeletorAnoLiquidOverlay(
    visivel: Boolean,
    anoAtual: Int,
    onDismiss: () -> Unit,
    onAnoSelecionado: (Int) -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val SelectedGreen = Color(0xFF364E32)
    val ModalShape = RoundedCornerShape(28.dp)
    val anos = remember { (2020..2035).toList() }

    AnimatedVisibility(
        visible = visivel,
        enter = fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
        exit = fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visivel,
                enter = scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f)
                ) + fadeIn(animationSpec = tween(200)),
                exit = scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(160)
                ) + fadeOut(animationSpec = tween(160))
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(324.dp)
                        .clip(ModalShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    cornerRadius = 28.dp,
                    isInteractive = false,
                    showShadow = true
                ) {
                    CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(22.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Selecione o ano",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                anos.chunked(4).forEach { linhaAnos ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        linhaAnos.forEach { ano ->
                                            val ativo = ano == anoAtual
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(
                                                        if (ativo) {
                                                            SelectedGreen
                                                        } else {
                                                            Color.White.copy(alpha = 0.36f)
                                                        }
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = Color.White.copy(alpha = 0.55f),
                                                        shape = RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable {
                                                        onAnoSelecionado(ano)
                                                        onDismiss()
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = ano.toString(),
                                                    color = if (ativo) Color.White else DeepForestGreen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onDismiss)
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Fechar",
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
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

private fun formatarNomeMes(month: Month): String {
    val localePtBr = Locale("pt", "BR")
    val nome = month.getDisplayName(JavaTextStyle.FULL, localePtBr)
    return nome.replaceFirstChar { it.titlecase(localePtBr) }
}

private fun formatarSiglaDiaSemana(dayOfWeek: DayOfWeek): String {
    return when (dayOfWeek) {
        DayOfWeek.SUNDAY -> "Dom"
        DayOfWeek.MONDAY -> "Seg"
        DayOfWeek.TUESDAY -> "Ter"
        DayOfWeek.WEDNESDAY -> "Qua"
        DayOfWeek.THURSDAY -> "Qui"
        DayOfWeek.FRIDAY -> "Sex"
        DayOfWeek.SATURDAY -> "Sáb"
    }
}

private fun formatarDataPorExtenso(data: LocalDate): String {
    val diaSemana = when (data.dayOfWeek) {
        DayOfWeek.SUNDAY -> "Domingo"
        DayOfWeek.MONDAY -> "Segunda-feira"
        DayOfWeek.TUESDAY -> "Terça-feira"
        DayOfWeek.WEDNESDAY -> "Quarta-feira"
        DayOfWeek.THURSDAY -> "Quinta-feira"
        DayOfWeek.FRIDAY -> "Sexta-feira"
        DayOfWeek.SATURDAY -> "Sábado"
    }
    val nomeMes = formatarNomeMes(data.month)
    return "$diaSemana, ${data.dayOfMonth} de $nomeMes"
}