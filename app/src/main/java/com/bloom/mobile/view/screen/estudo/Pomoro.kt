package com.bloom.mobile.view.screen.estudo

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class PomodoroTaskItem(
    val id: Int,
    val title: String,
    val completedCycles: Int,
    val totalCycles: Int,
    val isDone: Boolean = false
)

private data class FallingPlantParticle(
    val xFraction: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float,
    val sizeDp: Float,
    val swayAmplitudeDp: Float,
    val initialRotation: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isFlower: Boolean
)

@Composable
fun HomeScreen(
    @DrawableRes backdropResId: Int = R.drawable.background_start_screen,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    onNavigateBack: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    // Paleta de cores do Bloom
    val DarkForestGreen = Color(0xFF284733)
    val DeepTextGreen = Color(0xFF1F3828)
    val MutedTextGreen = Color(0xFF425949)
    val SoftCreamTint = Color(0xFFF6EFE2)
    val SageGreenTint = Color(0xFFD5DFD2)
    val CoralBadgeBg = Color(0xFFE37872)
    val ProgressTrackGreen = Color(0xFF66BA8C)

    // =========================================================================
    // ESTADOS DO POMODORO E MODOS
    // =========================================================================
    val modeLabels = listOf("Pomodoro", "Pausa rápida", "Pausa rápida")
    var selectedModeIndex by remember { mutableIntStateOf(0) }

    var focusDurationSeconds by remember { mutableIntStateOf(25 * 60) }
    var shortBreakSeconds by remember { mutableIntStateOf(5 * 60) }
    var longBreakSeconds by remember { mutableIntStateOf(15 * 60) }

    // Inicia exatamente com 18:32 conforme a tela de referência
    var remainingSeconds by remember { mutableIntStateOf(18 * 60 + 32) }
    var isRunning by remember { mutableStateOf(false) }

    val totalCycles = 4
    var currentCycle by remember { mutableIntStateOf(1) }

    // Lista de tarefas do Pomodoro
    val tasks = remember {
        mutableStateListOf(
            PomodoroTaskItem(1, "Tarefa UM", completedCycles = 2, totalCycles = 4),
            PomodoroTaskItem(2, "Tarefa DOIS", completedCycles = 0, totalCycles = 4)
        )
    }
    var activeTaskId by remember { mutableIntStateOf(1) }
    var showNewTaskDialog by remember { mutableStateOf(false) }
    var showEditTimerDialog by remember { mutableStateOf(false) }

    val activeTaskTitle = tasks.firstOrNull { it.id == activeTaskId }?.title
        ?: "Restaurar o império mongol"

    val currentModeTotalSeconds = when (selectedModeIndex) {
        0 -> focusDurationSeconds
        1 -> shortBreakSeconds
        else -> longBreakSeconds
    }.coerceAtLeast(1)

    // Contagem regressiva real ao clicar em "Começar"
    LaunchedEffect(isRunning, selectedModeIndex) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                isRunning = false
                if (selectedModeIndex == 0 && currentCycle < totalCycles) {
                    currentCycle++
                }
            }
        }
    }

    // =========================================================================
    // PARTÍCULAS E ANIMAÇÕES DO CÍRCULO (PREENCHIMENTO LÍQUIDO + PLANTAS CAINDO)
    // =========================================================================
    val plantParticles = remember {
        val random = Random(42)
        val leafPalette = listOf(
            Color(0xFF4C8C4A),
            Color(0xFF66BA8C),
            Color(0xFF284733),
            Color(0xFF83B965),
            Color(0xFF9AC97D)
        )
        List(22) { idx ->
            FallingPlantParticle(
                xFraction = 0.12f + random.nextFloat() * 0.76f,
                phaseOffset = random.nextFloat(),
                speedMultiplier = 0.75f + random.nextFloat() * 0.65f,
                sizeDp = 10f + random.nextFloat() * 7f,
                swayAmplitudeDp = 8f + random.nextFloat() * 12f,
                initialRotation = random.nextFloat() * 360f,
                rotationSpeed = (if (random.nextBoolean()) 1f else -1f) * (120f + random.nextFloat() * 140f),
                color = leafPalette[idx % leafPalette.size],
                isFlower = idx % 5 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pomodoroCircleAnimations")

    val fallMasterProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fallMasterProgress"
    )

    // Fase da onda líquida na superfície do preenchimento do círculo
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val plantLayerAlpha by animateFloatAsState(
        targetValue = if (isRunning) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "plantLayerAlpha"
    )

    // Proporção de preenchimento do círculo (sobe de baixo para cima conforme o tempo avança)
    val rawFillRatio = (1f - (remainingSeconds.toFloat() / currentModeTotalSeconds.toFloat()))
        .coerceIn(0f, 1f)
    val animatedFillRatio by animateFloatAsState(
        targetValue = rawFillRatio,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "animatedFillRatio"
    )

    ProvideLiquidBackdrop(backdropResId = backdropResId, blurRadius = 8.5f) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Imagem de fundo (Floresta ensolarada)
            Image(
                painter = painterResource(id = backdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Conteúdo principal rolável
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // =============================================================
                // 1. TOP BAR (Avatar, Menu Central, Badge SOS)
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = avatarResId),
                            contentDescription = "Avatar do usuário",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.78f,
                        onClick = { }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Menu",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(CoralBadgeBg)
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(19.dp))
                            .clickable { }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Support,
                                contentDescription = "SOS",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "SOS",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // =============================================================
                // 2. BOTÃO VOLTAR
                // =============================================================
                LiquidGlassSurface(
                    modifier = Modifier
                        .height(42.dp)
                        .width(148.dp),
                    cornerRadius = 21.dp,
                    tintColor = SoftCreamTint,
                    glassOpacity = 0.80f,
                    onClick = onNavigateBack
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(DarkForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Voltar",
                            color = DeepTextGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // =============================================================
                // 3. CARD PRINCIPAL DO POMODORO (LIQUID GLASS)
                // =============================================================
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    tintColor = SageGreenTint,
                    glassOpacity = 0.82f,
                    isInteractive = false
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // -----------------------------------------------------
                        // 3.1 Seletor de Modo (Pomodoro | Pausa rápida | Pausa rápida)
                        // -----------------------------------------------------
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.55f))
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            modeLabels.forEachIndexed { index, label ->
                                val isSelected = index == selectedModeIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (isSelected) DarkForestGreen else Color.Transparent)
                                        .clickable {
                                            selectedModeIndex = index
                                            isRunning = false
                                            remainingSeconds = when (index) {
                                                0 -> focusDurationSeconds
                                                1 -> shortBreakSeconds
                                                else -> longBreakSeconds
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.White else DeepTextGreen,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // -----------------------------------------------------
                        // 3.2 CÍRCULO CENTRAL PREENCHIDO + PLANTAS CAINDO
                        // -----------------------------------------------------
                        Box(
                            modifier = Modifier
                                .size(216.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.68f),
                                            Color.White.copy(alpha = 0.42f)
                                        )
                                    )
                                )
                                .border(2.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val strokePx = 5.dp.toPx()
                                val radius = (size.minDimension - strokePx) / 2f

                                // Recorte interno do círculo para o preenchimento líquido e as plantas
                                val circleClip = Path().apply {
                                    addOval(Rect(0f, 0f, w, h))
                                }

                                clipPath(circleClip) {
                                    // 1. PREENCHIMENTO LÍQUIDO INTERNO DO CÍRCULO (ONDA VERDE BOTÂNICA)
                                    if (animatedFillRatio > 0.005f) {
                                        val surfaceY = h * (1f - animatedFillRatio)
                                        val waveAmp = if (isRunning) 6.dp.toPx() else 2.5.dp.toPx()

                                        // Onda secundária (fundo, mais suave para profundidade)
                                        val backWavePath = Path().apply {
                                            moveTo(0f, h)
                                            lineTo(0f, surfaceY)
                                            var x = 0f
                                            while (x <= w) {
                                                val y = surfaceY + sin((x / w) * 2f * PI.toFloat() + wavePhase + 1.4f) * (waveAmp * 0.8f)
                                                lineTo(x, y)
                                                x += 4f
                                            }
                                            lineTo(w, h)
                                            close()
                                        }
                                        drawPath(
                                            path = backWavePath,
                                            color = ProgressTrackGreen.copy(alpha = 0.22f)
                                        )

                                        // Onda principal com gradiente botânico
                                        val frontWavePath = Path().apply {
                                            moveTo(0f, h)
                                            lineTo(0f, surfaceY)
                                            var x = 0f
                                            while (x <= w) {
                                                val y = surfaceY + sin((x / w) * 2f * PI.toFloat() + wavePhase) * waveAmp
                                                lineTo(x, y)
                                                x += 4f
                                            }
                                            lineTo(w, h)
                                            close()
                                        }
                                        drawPath(
                                            path = frontWavePath,
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    ProgressTrackGreen.copy(alpha = 0.36f),
                                                    Color(0xFF4F9E72).copy(alpha = 0.48f)
                                                ),
                                                startY = surfaceY,
                                                endY = h
                                            )
                                        )
                                    }

                                    // 2. ANIMAÇÃO DAS PLANTAS/FOLHAS CAINDO DENTRO DO CÍRCULO
                                    if (plantLayerAlpha > 0.01f) {
                                        plantParticles.forEach { particle ->
                                            val cycleT = (fallMasterProgress * particle.speedMultiplier + particle.phaseOffset) % 1f
                                            val leafSizePx = particle.sizeDp.dp.toPx()

                                            val yPos = -leafSizePx + cycleT * (h + leafSizePx * 2f)
                                            val swayPx = sin(cycleT * 2f * PI.toFloat() + particle.phaseOffset * 6f) *
                                                    particle.swayAmplitudeDp.dp.toPx()
                                            val xPos = (particle.xFraction * w) + swayPx

                                            val edgeFade = when {
                                                cycleT < 0.15f -> cycleT / 0.15f
                                                cycleT > 0.85f -> (1f - cycleT) / 0.15f
                                                else -> 1f
                                            }.coerceIn(0f, 1f)

                                            val finalAlpha = (0.82f * edgeFade * plantLayerAlpha).coerceIn(0f, 1f)
                                            val currentAngle = particle.initialRotation + cycleT * particle.rotationSpeed

                                            translate(left = xPos, top = yPos) {
                                                rotate(degrees = currentAngle, pivot = Offset.Zero) {
                                                    if (particle.isFlower) {
                                                        val petalR = leafSizePx * 0.28f
                                                        val petalColor = Color(0xFFFFF8E1).copy(alpha = finalAlpha)
                                                        drawCircle(petalColor, petalR, Offset(-petalR, 0f))
                                                        drawCircle(petalColor, petalR, Offset(petalR, 0f))
                                                        drawCircle(petalColor, petalR, Offset(0f, -petalR))
                                                        drawCircle(petalColor, petalR, Offset(0f, petalR))
                                                        drawCircle(
                                                            Color(0xFFEBD475).copy(alpha = finalAlpha),
                                                            petalR * 0.7f,
                                                            Offset.Zero
                                                        )
                                                    } else {
                                                        val leafPath = Path().apply {
                                                            moveTo(0f, -leafSizePx * 0.55f)
                                                            quadraticTo(
                                                                leafSizePx * 0.55f,
                                                                0f,
                                                                0f,
                                                                leafSizePx * 0.55f
                                                            )
                                                            quadraticTo(
                                                                -leafSizePx * 0.55f,
                                                                0f,
                                                                0f,
                                                                -leafSizePx * 0.55f
                                                            )
                                                            close()
                                                        }
                                                        drawPath(
                                                            path = leafPath,
                                                            color = particle.color.copy(alpha = finalAlpha)
                                                        )
                                                        drawLine(
                                                            color = Color.White.copy(alpha = finalAlpha * 0.55f),
                                                            start = Offset(0f, -leafSizePx * 0.35f),
                                                            end = Offset(0f, leafSizePx * 0.35f),
                                                            strokeWidth = 1.dp.toPx()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3. TRILHA E ARCO EXTERNO DE PROGRESSO DO CÍRCULO
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.55f),
                                    radius = radius,
                                    style = Stroke(width = strokePx)
                                )

                                drawArc(
                                    color = ProgressTrackGreen.copy(alpha = 0.92f),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedFillRatio,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }

                            // Conteúdo central do círculo (Ícone, Relógio 18:32, Subtítulo)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(DarkForestGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = "Pomodoro",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = formatTimerSeconds(remainingSeconds),
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 36.sp,
                                    letterSpacing = 0.5.sp
                                )

                                Text(
                                    text = if (selectedModeIndex == 0) "Hora de focar" else "Hora de descansar",
                                    color = MutedTextGreen,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // -----------------------------------------------------
                        // 3.3 INDICADOR DE CICLOS (1 a 4 nós conectados)
                        // -----------------------------------------------------
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (cycle in 1..totalCycles) {
                                val isCompletedOrCurrent = cycle <= currentCycle
                                val isCurrent = cycle == currentCycle

                                Box(
                                    modifier = Modifier
                                        .size(if (isCurrent) 14.dp else 10.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) ProgressTrackGreen
                                            else if (isCompletedOrCurrent) DarkForestGreen
                                            else Color.White.copy(alpha = 0.7f)
                                        )
                                        .border(
                                            width = if (isCurrent) 2.5.dp else 1.dp,
                                            color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                        .clickable { currentCycle = cycle }
                                )

                                if (cycle < totalCycles) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(3.dp)
                                            .background(
                                                if (cycle < currentCycle) ProgressTrackGreen
                                                else Color.White.copy(alpha = 0.65f)
                                            )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Ciclo $currentCycle de $totalCycles",
                            color = DeepTextGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // -----------------------------------------------------
                        // 3.4 PÍLULA DA TAREFA EM FOCO ("Restaurar o império mongol")
                        // -----------------------------------------------------
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.62f))
                                .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Spa,
                                    contentDescription = null,
                                    tint = Color(0xFF4F8A4B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (activeTaskId == 1) "Restaurar o império mongol" else activeTaskTitle,
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // -----------------------------------------------------
                        // 3.5 BOTÕES DE CONTROLE: COMEÇAR / PAUSAR E EDITAR
                        // -----------------------------------------------------
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Botão Começar / Pausar (Dispara o preenchimento + plantas caindo)
                            Box(
                                modifier = Modifier
                                    .weight(1.12f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isRunning) CoralBadgeBg else DarkForestGreen)
                                    .clickable {
                                        if (remainingSeconds == 0) {
                                            remainingSeconds = currentModeTotalSeconds
                                        }
                                        isRunning = !isRunning
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isRunning) "Pausar" else "Começar",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRunning) "Pausar" else "Começar",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            // Botão Editar
                            Box(
                                modifier = Modifier
                                    .weight(0.88f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.65f))
                                    .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        isRunning = false
                                        showEditTimerDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Editar tempo",
                                        tint = DeepTextGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Editar",
                                        color = DeepTextGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // -----------------------------------------------------
                        // 3.6 SEÇÃO DE TAREFAS DO POMODORO
                        // -----------------------------------------------------
                        Text(
                            text = "Tarefas:",
                            color = DeepTextGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Botão "Nova tarefa"
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkForestGreen)
                                .clickable { showNewTaskDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Nova tarefa",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Lista de cards de tarefas
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            tasks.forEachIndexed { index, task ->
                                val isTaskActive = task.id == activeTaskId && isRunning
                                val progressFraction =
                                    (task.completedCycles.toFloat() / task.totalCycles.coerceAtLeast(1)).coerceIn(0f, 1f)

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.58f))
                                        .border(
                                            width = 1.dp,
                                            color = if (task.id == activeTaskId) DarkForestGreen.copy(alpha = 0.35f)
                                            else Color.White.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { activeTaskId = task.id }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (task.isDone) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                                contentDescription = "Concluir tarefa",
                                                tint = if (task.isDone) DarkForestGreen else MutedTextGreen,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clickable {
                                                        tasks[index] = task.copy(isDone = !task.isDone)
                                                    }
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = task.title,
                                                color = DeepTextGreen,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            // Botão Play / Pause da tarefa
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.75f))
                                                    .clickable {
                                                        if (activeTaskId == task.id) {
                                                            isRunning = !isRunning
                                                        } else {
                                                            activeTaskId = task.id
                                                            isRunning = true
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isTaskActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = if (isTaskActive) "Pausar tarefa" else "Iniciar tarefa",
                                                    tint = DeepTextGreen,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }

                                            // Botão Excluir tarefa
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.75f))
                                                    .clickable {
                                                        tasks.removeAt(index)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Remover tarefa",
                                                    tint = DeepTextGreen,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(Color.White.copy(alpha = 0.72f))
                                        ) {
                                            if (progressFraction > 0f) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(progressFraction)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(ProgressTrackGreen)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "${task.completedCycles} de ${task.totalCycles} ciclos",
                                            color = MutedTextGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Espaço extra para não ficar coberto pela Bottom Bar flutuante
                Spacer(modifier = Modifier.height(92.dp))
            }

            // =================================================================
            // 4. BOTTOM NAVIGATION BAR FLUTUANTE
            // =================================================================
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier.size(52.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToHome
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Início",
                                    tint = DarkForestGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(52.dp)
                            .width(142.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToExplore
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Explorar",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Explorar",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.size(52.dp),
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.85f,
                        onClick = onNavigateToSettings
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = DeepTextGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // =================================================================
            // 5. MODAL RÁPIDO: NOVA TAREFA DO POMODORO
            // =================================================================
            if (showNewTaskDialog) {
                var newTitle by remember { mutableStateOf("") }
                var newCycles by remember { mutableIntStateOf(4) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { showNewTaskDialog = false },
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .clickable(enabled = false) {},
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.94f,
                        isInteractive = false
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Nova tarefa de foco",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.75f))
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = newTitle,
                                    onValueChange = { newTitle = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = DeepTextGreen, fontSize = 14.sp),
                                    cursorBrush = SolidColor(DarkForestGreen),
                                    modifier = Modifier.fillMaxWidth(),
                                    decorationBox = { inner ->
                                        if (newTitle.isEmpty()) {
                                            Text(
                                                text = "Nome da tarefa...",
                                                color = MutedTextGreen.copy(alpha = 0.7f),
                                                fontSize = 14.sp
                                            )
                                        }
                                        inner()
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Quantidade de ciclos:",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(DarkForestGreen)
                                            .clickable { if (newCycles > 1) newCycles-- },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Remove, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = "$newCycles",
                                        color = DeepTextGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(DarkForestGreen)
                                            .clickable { if (newCycles < 10) newCycles++ },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DarkForestGreen)
                                    .clickable {
                                        if (newTitle.isNotBlank()) {
                                            val nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
                                            tasks.add(PomodoroTaskItem(nextId, newTitle.trim(), 0, newCycles))
                                            activeTaskId = nextId
                                            showNewTaskDialog = false
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Adicionar tarefa",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 6. MODAL RÁPIDO: EDITAR TEMPO DO POMODORO
            // =================================================================
            if (showEditTimerDialog) {
                var editMinutes by remember { mutableIntStateOf(remainingSeconds / 60) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { showEditTimerDialog = false },
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .clickable(enabled = false) {},
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.94f,
                        isInteractive = false
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Ajustar tempo (minutos)",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(DarkForestGreen)
                                        .clickable { if (editMinutes > 1) editMinutes-- },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Remove, null, tint = Color.White)
                                }

                                Text(
                                    text = "$editMinutes min",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    textAlign = TextAlign.Center
                                )

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(DarkForestGreen)
                                        .clickable { if (editMinutes < 90) editMinutes++ },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, null, tint = Color.White)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DarkForestGreen)
                                    .clickable {
                                        val newTotal = editMinutes * 60
                                        when (selectedModeIndex) {
                                            0 -> focusDurationSeconds = newTotal
                                            1 -> shortBreakSeconds = newTotal
                                            else -> longBreakSeconds = newTotal
                                        }
                                        remainingSeconds = newTotal
                                        showEditTimerDialog = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Salvar tempo",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimerSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}