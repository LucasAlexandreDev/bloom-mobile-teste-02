package com.bloom.mobile.view.screen.diario

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class DiaryEntry(
    val id: String,
    val date: String,
    val dayOfWeek: String,
    val moodBadgeRes: Int? = null,
    val institutionBadgeRes: Int? = null,
    val text: String,
    @DrawableRes val photoRes: Int? = null,
    val audioCurrentTime: String = "1:30",
    val audioTotalTime: String = "3:00",
    val audioProgress: Float = 0.5f
)

@Composable
fun DiaryBookScreen(
    entries: List<DiaryEntry>
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0) { entries.size }
    val coroutineScope = rememberCoroutineScope()

    // =========================================================
    // SENSOR DE GIROSCÓPIO (BALANÇAR PARA VIRAR A PÁGINA)
    // =========================================================
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        var lastFlipTimestamp = 0L
        val flipThreshold = 2.5f // Sensibilidade do giroscópio (rad/s)
        val cooldownMs = 800L    // Evita pular várias páginas de uma vez

        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null || entries.isEmpty()) return

                // Eixo Y do giroscópio detecta inclinação lateral (esquerda/direita)
                val rotationYSpeed = event.values[1]
                val now = System.currentTimeMillis()
                if (now - lastFlipTimestamp < cooldownMs) return

                when {
                    // Balançou para a ESQUERDA -> Vira para a PRÓXIMA página
                    rotationYSpeed < -flipThreshold -> {
                        val nextPage = pagerState.currentPage + 1
                        if (nextPage < entries.size && !pagerState.isScrollInProgress) {
                            lastFlipTimestamp = now
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = nextPage,
                                    animationSpec = tween(
                                        durationMillis = 750,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    }

                    // Balançou para a DIREITA -> Volta para a página ANTERIOR
                    rotationYSpeed > flipThreshold -> {
                        val prevPage = pagerState.currentPage - 1
                        if (prevPage >= 0 && !pagerState.isScrollInProgress) {
                            lastFlipTimestamp = now
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    page = prevPage,
                                    animationSpec = tween(
                                        durationMillis = 750,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        gyroscope?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }

    // =========================================================
    // ESTRUTURA DO CADERNO
    // =========================================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF9EB39C), Color(0xFFD5C597))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. CAPA DO CADERNO
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    20.dp,
                    RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp, topStart = 8.dp, bottomStart = 8.dp)
                )
                .background(
                    color = Color(0xFF88A38E),
                    shape = RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp, topStart = 8.dp, bottomStart = 8.dp)
                )
                .padding(end = 10.dp, top = 6.dp, bottom = 6.dp, start = 14.dp)
        ) {
            // Aba marcadora verde na borda direita
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 130.dp)
                    .offset(x = 10.dp)
                    .width(14.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                    .background(Color(0xFF558B6E))
            )

            // Espessura da pilha de folhas nas bordas
            PaperStackThicknessLayer(modifier = Modifier.fillMaxSize())

            // 2. MOTOR DE FOLHA COM DOBRA DIAGONAL REAL (IGUAL AO REACT-PAGEFLIP)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // A página atual fica por cima enquanto dobra em diagonal revelando a de baixo
                        .zIndex(if (pageOffset <= 0f) 2f else 1f)
                ) {
                    if (pageOffset < 0f) {
                        // FOLHA ATIVA SENDO PUXADA/DOBRADA EM DIAGONAL COM VERSO VISÍVEL
                        val flipProgress = (-pageOffset).coerceIn(0f, 1f)

                        DiagonalPeelPage(
                            progress = flipProgress,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // Mantém a folha ancorada no caderno enquanto o HorizontalPager avança
                                    translationX = flipProgress * size.width
                                }
                        ) {
                            DiaryPaperPage(entry = entries[page])
                        }
                    } else {
                        // PRÓXIMA FOLHA PARADA POR BAIXO SENDO REVELADA PELO CORTE DIAGONAL
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = -pageOffset * size.width
                                }
                        ) {
                            DiaryPaperPage(entry = entries[page])
                        }
                    }
                }
            }
        }

        // 3. ESPIRAL METÁLICO FIXO NA ESQUERDA
        SpiralBindingColumn(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .padding(vertical = 24.dp)
        )
    }
}

/* =========================================================
   MOTOR DE DOBRA DIAGONAL REAL (STPAGEFLIP / REACT-PAGEFLIP)
   Recorta a folha atual em diagonal, projeta sombra na página
   de baixo e desenha o verso da folha dobrada por cima!
   ========================================================= */

@Composable
private fun DiagonalPeelPage(
    progress: Float, // 0f (plana) -> 1f (totalmente virada)
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val paperShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 4.dp, bottomStart = 4.dp)

    Box(
        modifier = modifier
            .padding(end = 6.dp, bottom = 4.dp)
            .clip(paperShape)
            .drawWithContent {
                val w = size.width
                val h = size.height

                if (progress <= 0.001f) {
                    drawContent()
                    return@drawWithContent
                }
                if (progress >= 0.999f) {
                    return@drawWithContent
                }

                // Geometria da linha de dobra diagonal (exatamente como no React PageFlip):
                // A dobra começa no canto inferior direito (w, h) e varre até a lombada esquerda (0, 0)
                val curlCurve = sin(progress * PI).toFloat()

                // Ponto onde a linha de dobra corta a borda INFERIOR (xBottom) e a borda SUPERIOR (xTop)
                // A inclinação diagonal é máxima no meio do movimento e endireita no final
                val diagonalSpread = w * 0.42f * curlCurve
                val baseFoldX = w * (1f - progress * 1.18f)

                val xBottom = (baseFoldX - diagonalSpread * 0.45f).coerceIn(-w * 0.5f, w)
                val xTop = (baseFoldX + diagonalSpread * 0.75f).coerceIn(-w * 0.5f, w * 1.35f)

                // Caminho (Path) da área que AINDA NÃO FOI VIRADA (lado esquerdo da linha diagonal)
                val visibleFrontPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(xTop.coerceAtLeast(0f), 0f)
                    if (xTop > w) {
                        // Quando a linha diagonal ainda corta a borda direita em vez do topo
                        val tRight = (w - xBottom) / (xTop - xBottom).coerceAtLeast(1f)
                        val yRight = h * (1f - tRight)
                        lineTo(w, yRight.coerceIn(0f, h))
                    }
                    if (xBottom > 0f) {
                        lineTo(xBottom, h)
                    } else {
                        // Quando a linha diagonal já passou do canto inferior esquerdo e sobe pela lombada
                        val tLeft = (0f - xBottom) / (xTop - xBottom).coerceAtLeast(1f)
                        val yLeft = h * (1f - tLeft)
                        lineTo(0f, yLeft.coerceIn(0f, h))
                    }
                    lineTo(0f, h)
                    close()
                }

                // 1. DESENHA A FRENTE DA FOLHA ATUAL RECORTADA PELA DIAGONAL
                clipPath(visibleFrontPath) {
                    this@drawWithContent.drawContent()

                    // Sombra suave na frente da página perto da dobra
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF1F1B14).copy(alpha = 0.14f * curlCurve)
                            ),
                            start = Offset(xBottom - 90f, h * 0.5f),
                            end = Offset(xBottom + 20f, h * 0.5f)
                        )
                    )
                }

                // 2. DESENHA O VERSO DA FOLHA DOBRADA (A ABA BRANCA INCLINADA DA IMAGEM!)
                // Calculamos o polígono espelhado da ponta dobrada sobre a página
                val pBottom = Offset(xBottom, h)
                val pTop = if (xTop <= w) {
                    Offset(xTop, 0f)
                } else {
                    val tRight = (w - xBottom) / (xTop - xBottom).coerceAtLeast(1f)
                    Offset(w, (h * (1f - tRight)).coerceIn(0f, h))
                }

                // Vetor da linha de dobra
                val dx = pTop.x - pBottom.x
                val dy = pTop.y - pBottom.y
                val foldLen = hypot(dx, dy).coerceAtLeast(1f)
                // Normal apontando para a esquerda (direção em que a folha está virando)
                val nx = dy / foldLen
                val ny = -dx / foldLen

                // Largura da aba dobrada visível (cresce até o meio da virada e depois recolhe para a esquerda)
                val flapDepth = (w - xBottom).coerceAtLeast(0f) * (0.65f + 0.35f * curlCurve)

                val reflectedBottom = Offset(
                    x = pBottom.x + nx * flapDepth,
                    y = pBottom.y + ny * flapDepth
                )
                val reflectedTop = Offset(
                    x = pTop.x + nx * flapDepth * 0.88f,
                    y = pTop.y + ny * flapDepth * 0.88f
                )

                val backFlapPath = Path().apply {
                    moveTo(pBottom.x, pBottom.y)
                    lineTo(pTop.x, pTop.y)
                    lineTo(reflectedTop.x, reflectedTop.y)
                    lineTo(reflectedBottom.x, reflectedBottom.y)
                    close()
                }

                // Sombra projetada pela aba dobrada sobre a página
                val shadowFlapPath = Path().apply {
                    moveTo(pBottom.x, pBottom.y)
                    lineTo(pTop.x, pTop.y)
                    lineTo(reflectedTop.x + nx * 28f * curlCurve, reflectedTop.y + ny * 18f * curlCurve)
                    lineTo(reflectedBottom.x + nx * 36f * curlCurve, reflectedBottom.y + ny * 22f * curlCurve)
                    close()
                }
                drawPath(
                    path = shadowFlapPath,
                    color = Color(0xFF1A1610).copy(alpha = 0.24f * curlCurve)
                )

                // Preenchimento do verso do papel com gradiente cilíndrico (luz + sombra da dobra)
                drawPath(
                    path = backFlapPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFDAD3C5), // Sombra profunda bem na linha da dobra
                            Color(0xFFFDFBF7), // Brilho claro na crista curva do papel
                            Color(0xFFEFEAE0)  // Tom natural do verso da folha na borda
                        ),
                        start = pBottom,
                        end = reflectedBottom
                    )
                )

                // Contorno sutil na borda da folha virada para nitidez
                drawPath(
                    path = backFlapPath,
                    color = Color(0xFFC8C0B0).copy(alpha = 0.6f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
            }
    ) {
        content()
    }
}

/* =========================================================
   ESPESSURA VISUAL DA PILHA DE FOLHAS NA BORDA DO CADERNO
   ========================================================= */

@Composable
private fun PaperStackThicknessLayer(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val layers = 4
        for (i in layers downTo 1) {
            val offsetPx = (i * 2.2f).dp.toPx()
            drawRoundRect(
                color = if (i % 2 == 0) Color(0xFFE5DFD2) else Color(0xFFD6CFC0),
                topLeft = Offset(offsetPx * 0.3f, offsetPx * 0.5f),
                size = Size(
                    width = size.width - ((layers - i) * 1.5f).dp.toPx(),
                    height = size.height - ((layers - i) * 1.2f).dp.toPx()
                ),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            )
        }
    }
}

/* =========================================================
   CONTEÚDO DE UMA FOLHA PAUTADA DO DIÁRIO
   ========================================================= */

@Composable
private fun DiaryPaperPage(entry: DiaryEntry) {
    val paperShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp, topStart = 4.dp, bottomStart = 4.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(paperShape)
            .background(Color(0xFFF6F2E9))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineSpacing = 32.dp.toPx()
            var currentY = 65.dp.toPx()
            while (currentY < size.height - 30.dp.toPx()) {
                drawLine(
                    color = Color(0xFFDCD6C8),
                    start = Offset(28.dp.toPx(), currentY),
                    end = Offset(size.width - 20.dp.toPx(), currentY),
                    strokeWidth = 1.dp.toPx()
                )
                currentY += lineSpacing
            }

            // Vinheta de profundidade perto da espiral esquerda
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF2B2418).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = 36.dp.toPx()
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 34.dp, end = 20.dp, top = 28.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = entry.date,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Cursive,
                        color = Color(0xFF2B2B2B)
                    )
                    Text(
                        text = entry.dayOfWeek,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        fontFamily = FontFamily.Cursive,
                        color = Color(0xFF3A3A3A)
                    )
                }

                entry.institutionBadgeRes?.let { badge ->
                    Image(
                        painter = painterResource(id = badge),
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .rotate(-6f)
                    )
                }

                entry.moodBadgeRes?.let { moodRes ->
                    Image(
                        painter = painterResource(id = moodRes),
                        contentDescription = null,
                        modifier = Modifier.size(76.dp)
                    )
                }
            }

            Text(
                text = entry.text,
                fontSize = 21.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Cursive,
                color = Color(0xFF26422C),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            entry.photoRes?.let { photo ->
                Box(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .rotate(-1.5f)
                            .shadow(6.dp, RoundedCornerShape(8.dp))
                            .background(Color(0xFFFDFBF7), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE0DBD0), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = photo),
                            contentDescription = "Foto do dia",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(195.dp)
                                .height(130.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    PaperClipGraphic()
                }
            }

            AudioNotePlayerBar(
                currentTime = entry.audioCurrentTime,
                totalTime = entry.audioTotalTime,
                progress = entry.audioProgress
            )
        }
    }
}

/* =========================================================
   PLAYER DE ÁUDIO COM ONDAS SONORAS
   ========================================================= */

@Composable
private fun AudioNotePlayerBar(
    currentTime: String,
    totalTime: String,
    progress: Float
) {
    var isPlaying by remember { mutableStateOf(false) }
    val waveHeights = remember {
        listOf(10, 18, 28, 14, 34, 22, 12, 30, 38, 18, 26, 36, 20, 14, 28, 34, 16, 24, 30, 14, 22, 12)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, CircleShape)
            .background(Color(0xFFF3EFE6), CircleShape)
            .border(1.dp, Color.White, CircleShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF4B6B43))
                .clickable { isPlaying = !isPlaying }
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.Mic,
                contentDescription = "Reproduzir áudio",
                tint = Color(0xFFF6F2E9),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.weight(1f)
        ) {
            waveHeights.forEachIndexed { index, barHeight ->
                val barRatio = index.toFloat() / waveHeights.size.toFloat()
                val isPlayed = barRatio <= progress

                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(barHeight.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPlayed) Color(0xFF4B6B43) else Color(0xFF9AA396)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "$currentTime/$totalTime",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3A4A38)
        )
    }
}

/* =========================================================
   ESPIRAL METÁLICO E CLIPE DE PAPEL
   ========================================================= */

@Composable
private fun SpiralBindingColumn(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(14) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(9.dp)
                        .shadow(2.dp, CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF7A7A7A), Color(0xFFE0E0E0), Color(0xFF555555))
                            ),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .offset(x = (-4).dp)
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF2B2B2B))
                )
            }
        }
    }
}

@Composable
private fun PaperClipGraphic() {
    Box(
        modifier = Modifier
            .width(14.dp)
            .height(30.dp)
            .border(2.dp, Color(0xFF7D857E), RoundedCornerShape(50))
    )
}