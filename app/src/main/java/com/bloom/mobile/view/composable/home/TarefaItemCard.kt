/*
    Arquivo: TarefaItemCard.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Card de tarefa em Liquid Glass 100% puro, otimizado para alta taxa
               de quadros, com botões + (proporcional) e -, barra de progresso com
               animação spring + shimmer + pulso, risco preto exatamente no centro
               do título e modal de Nova Tarefa em Liquid Glass puro com animação fluida.
*/

package com.bloom.mobile.view.composable.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bloom.mobile.R
import com.bloom.mobile.model.home.TarefaBloom
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import kotlinx.coroutines.delay

@Composable
fun TarefaItemCard(
    tarefa: TarefaBloom,
    onIncrementar: () -> Unit,
    onDecrementar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val IconDarkGreen = Color(0xFF364E32)
    val ProgressStart = Color(0xFF2EA960)
    val ProgressMid = Color(0xFF56D184)
    val ProgressEnd = Color(0xFF98EBB4)
    val TrackBackground = Color.White.copy(alpha = 0.45f)
    val CardShape = RoundedCornerShape(20.dp)

    // 1. Animação elástica (spring) de alto impacto para a barra de progresso
    val progressoAnimado by animateFloatAsState(
        targetValue = tarefa.progresso,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tarefa_progresso_spring"
    )

    // 2. Pulso na barra sempre que o ciclo atual muda
    var pulsandoBarra by remember { mutableStateOf(false) }
    LaunchedEffect(tarefa.atual) {
        pulsandoBarra = true
        delay(180L)
        pulsandoBarra = false
    }
    val escalaBarraY by animateFloatAsState(
        targetValue = if (pulsandoBarra) 1.32f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 380f),
        label = "tarefa_barra_pulso"
    )

    // 3. Brilho contínuo (shimmer) apenas enquanto a tarefa está em andamento
    val shimmerOffset = if (!tarefa.concluida && tarefa.atual > 0) {
        val infiniteTransition = rememberInfiniteTransition(label = "barra_shimmer_transition")
        val anim by infiniteTransition.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "barra_shimmer_offset"
        )
        anim
    } else {
        -1f
    }

    // 4. Risco preto reto animado exatamente no centro do nome quando todos os ciclos terminam
    val riscoProgresso by animateFloatAsState(
        targetValue = if (tarefa.concluida) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "tarefa_risco_titulo"
    )

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(CardShape),
        cornerRadius = 20.dp,
        isInteractive = false,
        showShadow = false
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 11.dp)
                    .graphicsLayer {
                        alpha = if (tarefa.concluida) 0.72f else 1f
                    },
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Linha superior: Indicador circular + Ícone + Título (com risco centralizado) + (+) e (-)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bolinha indicadora de conclusão (preenchida somente quando atual >= meta)
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(
                                if (tarefa.concluida) IconDarkGreen else Color.Transparent
                            )
                            .border(
                                width = 1.6.dp,
                                color = IconDarkGreen,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (tarefa.concluida) {
                            Text(
                                text = "✓",
                                color = Color.White,
                                style = TextStyle(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.graphicsLayer()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Ícone da tarefa (galeria, URL da API ou recurso drawable)
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            tarefa.iconeUri != null -> {
                                AsyncImage(
                                    model = tarefa.iconeUri,
                                    contentDescription = tarefa.titulo,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            !tarefa.iconeUrl.isNullOrBlank() -> {
                                AsyncImage(
                                    model = tarefa.iconeUrl,
                                    contentDescription = tarefa.titulo,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Image(
                                    painter = painterResource(id = tarefa.iconeResId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(DeepForestGreen),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Título da tarefa com o risco preto reto exatamente no centro vertical do texto
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = tarefa.titulo,
                            color = DeepForestGreen,
                            style = TextStyle(
                                color = DeepForestGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .wrapContentWidth()
                                .drawWithContent {
                                    drawContent()
                                    if (riscoProgresso > 0f) {
                                        val yCentroTexto = size.height / 2f
                                        drawLine(
                                            color = Color.Black,
                                            start = Offset(0f, yCentroTexto),
                                            end = Offset(size.width * riscoProgresso, yCentroTexto),
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                                .graphicsLayer()
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Botão (+) leve e instantâneo
                    BotaoCicloTarefa(
                        simbolo = "+",
                        tamanhoFonteSp = 17f,
                        habilitado = tarefa.atual < tarefa.meta,
                        onClick = onIncrementar
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Botão (-)
                    BotaoCicloTarefa(
                        simbolo = "−",
                        tamanhoFonteSp = 17f,
                        habilitado = tarefa.atual > 0,
                        onClick = onDecrementar
                    )
                }

                // Linha inferior: Barrinha verde animada (spring + shimmer + pulso) + "8/10"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .graphicsLayer {
                                scaleY = escalaBarraY
                            }
                            .clip(CircleShape)
                            .background(TrackBackground)
                    ) {
                        if (progressoAnimado > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressoAnimado)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(ProgressStart, ProgressMid, ProgressEnd)
                                        )
                                    )
                                    .drawWithContent {
                                        drawContent()
                                        if (shimmerOffset >= -0.4f) {
                                            val larguraBrilho = size.width * 0.35f
                                            val inicioX =
                                                (size.width + larguraBrilho) * shimmerOffset - larguraBrilho
                                            drawRect(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        Color.White.copy(alpha = 0.48f),
                                                        Color.Transparent
                                                    ),
                                                    startX = inicioX,
                                                    endX = inicioX + larguraBrilho
                                                )
                                            )
                                        }
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "${tarefa.atual}/${tarefa.meta}",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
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

@Composable
private fun BotaoCicloTarefa(
    simbolo: String,
    tamanhoFonteSp: Float,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (habilitado) 0.46f else 0.20f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.65f),
                shape = CircleShape
            )
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = simbolo,
            color = DeepForestGreen.copy(alpha = if (habilitado) 1f else 0.42f),
            style = TextStyle(
                fontWeight = FontWeight.ExtraBold,
                fontSize = tamanhoFonteSp.sp,
                lineHeight = tamanhoFonteSp.sp
            ),
            modifier = Modifier.graphicsLayer()
        )
    }
}

/**
 * Popup de Nova Tarefa em Liquid Glass 100% puro com animação fluida de entrada/saída,
 * altura proporcional centralizada e os dois campos de entrada 100% padronizados.
 */
@Composable
fun NovaTarefaLiquidOverlay(
    visivel: Boolean,
    onDismiss: () -> Unit,
    onConfirmar: (titulo: String, meta: Int, iconeUri: Uri?) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var metaTexto by remember { mutableStateOf("") }
    var iconeSelecionadoUri by remember { mutableStateOf<Uri?>(null) }

    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val IconDarkGreen = Color(0xFF364E32)
    val ModalShape = RoundedCornerShape(28.dp)
    val InputShape = RoundedCornerShape(16.dp)

    val seletorGaleriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            iconeSelecionadoUri = uri
        }
    }

    val campoCoresPadronizadas = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = IconDarkGreen,
        unfocusedBorderColor = DeepForestGreen.copy(alpha = 0.45f),
        focusedTextColor = DeepForestGreen,
        unfocusedTextColor = DeepForestGreen,
        focusedLabelColor = DeepForestGreen,
        unfocusedLabelColor = DeepForestGreen.copy(alpha = 0.8f),
        cursorColor = IconDarkGreen
    )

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
                        .height(392.dp)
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
                                text = "Nova tarefa",
                                color = DeepForestGreen,
                                style = TextStyle(
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                ),
                                modifier = Modifier.graphicsLayer()
                            )

                            // Seletor de ícone da galeria
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(66.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.34f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.60f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable { seletorGaleriaLauncher.launch("image/*") }
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(IconDarkGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (iconeSelecionadoUri != null) {
                                        AsyncImage(
                                            model = iconeSelecionadoUri,
                                            contentDescription = "Ícone escolhido da galeria",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.tarefas),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            colorFilter = ColorFilter.tint(Color.White),
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (iconeSelecionadoUri != null) {
                                            "Ícone selecionado!"
                                        } else {
                                            "Selecionar ícone da galeria"
                                        },
                                        color = DeepForestGreen,
                                        style = TextStyle(
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        modifier = Modifier.graphicsLayer()
                                    )
                                    Text(
                                        text = "Toque para escolher uma imagem",
                                        color = MediumForestGreen,
                                        style = TextStyle(
                                            color = MediumForestGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        modifier = Modifier.graphicsLayer()
                                    )
                                }
                            }

                            // Input 1 padronizado: Nome da tarefa
                            OutlinedTextField(
                                value = titulo,
                                onValueChange = { titulo = it },
                                label = { Text("Nome da tarefa") },
                                singleLine = true,
                                shape = InputShape,
                                colors = campoCoresPadronizadas,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Input 2 padronizado: Quantidade de ciclos
                            OutlinedTextField(
                                value = metaTexto,
                                onValueChange = { novo ->
                                    metaTexto = novo.filter { it.isDigit() }.take(3)
                                },
                                label = { Text("Quantidade de ciclos") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = InputShape,
                                colors = campoCoresPadronizadas,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onDismiss)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Cancelar",
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                val formularioValido =
                                    titulo.isNotBlank() && (metaTexto.toIntOrNull() ?: 0) > 0
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (formularioValido) {
                                                IconDarkGreen
                                            } else {
                                                IconDarkGreen.copy(alpha = 0.45f)
                                            }
                                        )
                                        .clickable(enabled = formularioValido) {
                                            val meta = metaTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                            onConfirmar(titulo.trim(), meta, iconeSelecionadoUri)
                                            titulo = ""
                                            metaTexto = ""
                                            iconeSelecionadoUri = null
                                            onDismiss()
                                        }
                                        .padding(horizontal = 20.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Adicionar",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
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