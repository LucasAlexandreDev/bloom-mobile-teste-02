package com.bloom.mobile.view.screen.organizacao

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen4(
    @DrawableRes backdropResId: Int = R.drawable.background_start_screen,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes moodVeryGoodResId: Int = R.drawable.muito_bem,
    @DrawableRes moodGoodResId: Int = R.drawable.bem,
    @DrawableRes moodNormalResId: Int = R.drawable.normal,
    @DrawableRes moodNotGoodResId: Int = R.drawable.nao_muito_bem,
    @DrawableRes moodOverwhelmedResId: Int = R.drawable.sobrecarregado,
    onNavigateBack: () -> Unit = {},
    onSubmitRegister: (
        moodIndex: Int,
        diaryText: String,
        imageUri: Uri?,
        audioFilePath: String?,
        impacts: List<String>
    ) -> Unit = { _, _, _, _, _ -> },
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Paleta de cores do Bloom
    val DarkForestGreen = Color(0xFF284733)
    val DeepTextGreen = Color(0xFF1F3828)
    val MutedTextGreen = Color(0xFF425949)
    val SoftCreamTint = Color(0xFFF6EFE2)
    val SageGreenTint = Color(0xFFD5DFD2)
    val CoralBadgeBg = Color(0xFFE37872)
    val SelectedMoodYellow = Color(0xFFEBD475)

    // =========================================================================
    // ESTADOS DO FORMULÁRIO
    // =========================================================================
    var selectedMoodIndex by remember { mutableIntStateOf(2) }
    var diaryText by remember { mutableStateOf("") }
    val maxDiaryChars = 1000
    val selectedImpacts = remember { mutableStateListOf(0) }

    // =========================================================================
    // 1. ESTADOS E LAUNCHERS DE IMAGEM (GALERIA E CÂMERA REAL)
    // =========================================================================
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val loadedImageBitmap: ImageBitmap? = remember(selectedImageUri) {
        selectedImageUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedImageUri = pendingCameraUri
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempImageUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Permissão da câmera negada", Toast.LENGTH_SHORT).show()
        }
    }

    // =========================================================================
    // 2. ESTADOS E ENGINE DE ÁUDIO REAL (GRAVAÇÃO, AMPLITUDE E PLAYBACK)
    // =========================================================================
    var isRecordingAudio by remember { mutableStateOf(false) }
    var isPlayingAudio by remember { mutableStateOf(false) }
    var recordedAudioFile by remember { mutableStateOf<File?>(null) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var playbackSeconds by remember { mutableIntStateOf(0) }
    val maxRecordingSeconds = 180 // 3:00

    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Lista dinâmica de amplitudes para a forma de onda (28 barras)
    val waveformBars = remember {
        mutableStateListOf<Float>().apply {
            repeat(28) { add(0.18f) }
        }
    }

    fun stopAudioPlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        isPlayingAudio = false
        playbackSeconds = 0
    }

    fun stopAudioRecording() {
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        isRecordingAudio = false
    }

    fun startAudioRecording() {
        stopAudioPlayback()
        val audioFile = File(context.cacheDir, "bloom_daily_audio_${System.currentTimeMillis()}.m4a")
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(audioFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordedAudioFile = audioFile
            recordingSeconds = 0
            isRecordingAudio = true
        } catch (e: Exception) {
            Toast.makeText(context, "Erro ao iniciar microfone", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleAudioPlayback() {
        val file = recordedAudioFile ?: return
        if (!file.exists()) return

        if (isPlayingAudio) {
            stopAudioPlayback()
        } else {
            try {
                val player = MediaPlayer().apply {
                    setDataSource(file.absolutePath)
                    prepare()
                    setOnCompletionListener {
                        isPlayingAudio = false
                        playbackSeconds = 0
                    }
                    start()
                }
                mediaPlayer = player
                isPlayingAudio = true
            } catch (e: Exception) {
                Toast.makeText(context, "Não foi possível reproduzir o áudio", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAudioRecording()
        } else {
            Toast.makeText(context, "Permissão de microfone necessária", Toast.LENGTH_SHORT).show()
        }
    }

    // Loop de captura de amplitude real e contador de segundos durante gravação
    LaunchedEffect(isRecordingAudio) {
        if (isRecordingAudio) {
            var tickMs = 0
            while (isRecordingAudio) {
                delay(100L)
                tickMs += 100

                val amp = try {
                    mediaRecorder?.maxAmplitude ?: 0
                } catch (_: Exception) {
                    0
                }
                // Normaliza amplitude (0..32767) para barra visual (0.15f..1.0f)
                val normalized = (amp / 14000f).coerceIn(0.15f, 1.0f)
                waveformBars.removeAt(0)
                waveformBars.add(normalized)

                if (tickMs >= 1000) {
                    tickMs = 0
                    recordingSeconds++
                    if (recordingSeconds >= maxRecordingSeconds) {
                        stopAudioRecording()
                    }
                }
            }
        }
    }

    // Loop de progresso durante reprodução do áudio gravado
    LaunchedEffect(isPlayingAudio) {
        if (isPlayingAudio) {
            while (isPlayingAudio) {
                delay(200L)
                val currentPosMs = try {
                    mediaPlayer?.currentPosition ?: 0
                } catch (_: Exception) {
                    0
                }
                playbackSeconds = currentPosMs / 1000
            }
        }
    }

    // Libera recursos nativos ao sair da tela
    DisposableEffect(Unit) {
        onDispose {
            stopAudioRecording()
            stopAudioPlayback()
        }
    }

    // =========================================================================
    // 3. CARROSSEL INTERATIVO DE HUMOR (COM SNAP E DETECÇÃO CENTRAL REAL)
    // =========================================================================
    val moodsList = listOf(
        Triple("Muito bem", moodVeryGoodResId, Color(0xFF81B979)),
        Triple("Bem", moodGoodResId, Color(0xFFA2C98A)),
        Triple("Normal", moodNormalResId, SelectedMoodYellow),
        Triple("Não muito\nbem", moodNotGoodResId, Color(0xFFE49D72)),
        Triple("Sobrecarregado", moodOverwhelmedResId, Color(0xFFE27C78))
    )

    val moodListState = rememberLazyListState(initialFirstVisibleItemIndex = 2)
    val moodSnapBehavior = rememberSnapFlingBehavior(lazyListState = moodListState)

    // Atualiza o humor selecionado automaticamente conforme o usuário desliza o carrossel
    val centeredMoodIndex by remember {
        derivedStateOf {
            val layoutInfo = moodListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                selectedMoodIndex
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { item ->
                    abs((item.offset + item.size / 2) - viewportCenter)
                }?.index ?: selectedMoodIndex
            }
        }
    }

    LaunchedEffect(centeredMoodIndex) {
        selectedMoodIndex = centeredMoodIndex
    }

    val impactFactors: List<Pair<String, ImageVector>> = listOf(
        Pair("Sobrecarga acadêmica", Icons.Default.School),
        Pair("Qualidade de sono", Icons.Default.Bedtime),
        Pair("Ansiedade", Icons.Default.Psychology),
        Pair("Organização", Icons.Default.AutoAwesomeMosaic),
        Pair("Falta de pertencimento", Icons.Default.Groups)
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
                // TOP BAR (Avatar, Menu Central, Badge SOS)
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
                // BARRA DE AÇÃO: VOLTAR + BOTÃO LIMPAR REGISTRO
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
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

                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.82f,
                        onClick = {
                            stopAudioRecording()
                            stopAudioPlayback()
                            recordedAudioFile = null
                            recordingSeconds = 0
                            waveformBars.indices.forEach { waveformBars[it] = 0.18f }
                            selectedImageUri = null
                            diaryText = ""
                            selectedImpacts.clear()
                            scope.launch { moodListState.animateScrollToItem(2) }
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Limpar registro",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // =============================================================
                // CARD PRINCIPAL: FAZER REGISTRO DIÁRIO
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
                            .padding(16.dp)
                    ) {
                        // Cabeçalho: Como você está hoje?
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Como você está hoje?",
                                    color = DeepTextGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Conte um pouco sobre seu dia",
                                    color = MutedTextGreen,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // =====================================================
                        // CARROSSEL DE HUMOR CENTRALIZADO COM SNAP E ESCALA
                        // =====================================================
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val itemWidth = 76.dp
                            val horizontalPadding = ((maxWidth - itemWidth) / 2).coerceAtLeast(0.dp)

                            LazyRow(
                                state = moodListState,
                                flingBehavior = moodSnapBehavior,
                                contentPadding = PaddingValues(horizontal = horizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(114.dp)
                            ) {
                                items(moodsList.size) { index ->
                                    val (label, iconRes, _) = moodsList[index]
                                    val isSelected = index == selectedMoodIndex

                                    val boxSize by animateDpAsState(
                                        targetValue = if (isSelected) 66.dp else 46.dp,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow
                                        ),
                                        label = "moodBoxSize"
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .width(itemWidth)
                                            .clickable {
                                                scope.launch {
                                                    moodListState.animateScrollToItem(index)
                                                }
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(boxSize)
                                                .clip(RoundedCornerShape(if (isSelected) 18.dp else 14.dp))
                                                .background(
                                                    if (isSelected) Color.White.copy(alpha = 0.85f)
                                                    else Color.White.copy(alpha = 0.45f)
                                                )
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                                                    shape = RoundedCornerShape(if (isSelected) 18.dp else 14.dp)
                                                )
                                                .graphicsLayer {
                                                    alpha = if (isSelected) 1f else 0.78f
                                                }
                                                .padding(if (isSelected) 6.dp else 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = label,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(SelectedMoodYellow)
                                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = label.replace("\n", " "),
                                                    color = DeepTextGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = label,
                                                color = DeepTextGreen,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                                lineHeight = 12.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Indicador de paginação interativo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(moodsList.size) { idx ->
                                val active = idx == selectedMoodIndex
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(5.dp)
                                        .width(if (active) 14.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) DarkForestGreen
                                            else DarkForestGreen.copy(alpha = 0.3f)
                                        )
                                        .clickable {
                                            scope.launch {
                                                moodListState.animateScrollToItem(idx)
                                            }
                                        }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Como está se sentindo?",
                            color = MutedTextGreen,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Seção: Como vai indo o dia?
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Como vai indo o dia?",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Campo de texto do diário
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            BasicTextField(
                                value = diaryText,
                                onValueChange = {
                                    if (it.length <= maxDiaryChars) diaryText = it
                                },
                                textStyle = TextStyle(
                                    color = DeepTextGreen,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                cursorBrush = SolidColor(DarkForestGreen),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 16.dp),
                                decorationBox = { innerTextField ->
                                    if (diaryText.isEmpty()) {
                                        Text(
                                            text = "Como está sendo o seu dia? O que aconteceu hoje?",
                                            color = MutedTextGreen.copy(alpha = 0.75f),
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )

                            Text(
                                text = "${diaryText.length}/$maxDiaryChars",
                                color = MutedTextGreen,
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // =====================================================
                        // ÁREA DE UPLOAD REAL: ADICIONAR / VISUALIZAR FOTO
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (loadedImageBitmap != null) 190.dp else 136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                .clickable { showPhotoSourceDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (loadedImageBitmap != null) {
                                // Preview real da imagem escolhida/fotografada
                                Image(
                                    bitmap = loadedImageBitmap,
                                    contentDescription = "Foto do dia",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Botões flutuantes para trocar ou remover foto
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(DarkForestGreen.copy(alpha = 0.85f))
                                            .clickable { showPhotoSourceDialog = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Trocar foto",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(CoralBadgeBg.copy(alpha = 0.9f))
                                            .clickable { selectedImageUri = null },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remover foto",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.65f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(DarkForestGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PhotoCamera,
                                                contentDescription = "Adicionar foto",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Adicionar foto",
                                        color = DeepTextGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Registre um momento do seu dia.",
                                        color = MutedTextGreen,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // =====================================================
                        // GRAVADOR E PLAYER DE ÁUDIO REAL COM ONDAS SONORAS
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.58f))
                                .border(
                                    width = 1.dp,
                                    color = if (isRecordingAudio) CoralBadgeBg else Color.White.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Botão principal: Gravar / Parar gravação
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isRecordingAudio) CoralBadgeBg else DarkForestGreen)
                                        .clickable {
                                            if (isRecordingAudio) {
                                                stopAudioRecording()
                                            } else {
                                                val hasPermission = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED

                                                if (hasPermission) {
                                                    startAudioRecording()
                                                } else {
                                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = if (isRecordingAudio) "Parar gravação" else "Gravar áudio",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Botão de Play/Pause se houver áudio gravado
                                if (recordedAudioFile != null && !isRecordingAudio) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(DarkForestGreen.copy(alpha = 0.15f))
                                            .clickable { toggleAudioPlayback() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isPlayingAudio) "Pausar" else "Ouvir áudio",
                                            tint = DarkForestGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Visualização das ondas sonoras dinâmicas
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                ) {
                                    waveformBars.forEachIndexed { idx, level ->
                                        val barHeight = (level * 30f).coerceIn(6f, 30f)
                                        val isPlayed = if (isPlayingAudio && recordingSeconds > 0) {
                                            val progress = playbackSeconds.toFloat() / recordingSeconds.toFloat()
                                            idx <= (waveformBars.size * progress).toInt()
                                        } else false

                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(barHeight.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(
                                                    when {
                                                        isRecordingAudio -> CoralBadgeBg
                                                        isPlayed -> DarkForestGreen
                                                        else -> DarkForestGreen.copy(alpha = 0.45f)
                                                    }
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxHeight().padding(vertical = 6.dp)
                                ) {
                                    if (recordedAudioFile != null && !isRecordingAudio) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Apagar áudio",
                                            tint = CoralBadgeBg,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable {
                                                    stopAudioPlayback()
                                                    recordedAudioFile?.delete()
                                                    recordedAudioFile = null
                                                    recordingSeconds = 0
                                                    waveformBars.indices.forEach { waveformBars[it] = 0.18f }
                                                }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(14.dp))
                                    }

                                    val displaySec = if (isPlayingAudio) playbackSeconds else recordingSeconds
                                    Text(
                                        text = "${formatSeconds(displaySec)}/3:00",
                                        color = if (isRecordingAudio) CoralBadgeBg else MutedTextGreen,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // =====================================================
                        // SEÇÃO: O QUE MAIS TE IMPACTOU HOJE?
                        // =====================================================
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(DarkForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Spa,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "O que mais te impactou hoje?",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            impactFactors.forEachIndexed { index, (title, icon) ->
                                val isChecked = selectedImpacts.contains(index)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.58f))
                                        .border(
                                            width = 1.dp,
                                            color = if (isChecked) DarkForestGreen.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            if (isChecked) selectedImpacts.remove(index)
                                            else selectedImpacts.add(index)
                                        }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(DarkForestGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = title,
                                            color = DeepTextGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }

                                    if (isChecked) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(DarkForestGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selecionado",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Circle,
                                            contentDescription = "Não selecionado",
                                            tint = MutedTextGreen.copy(alpha = 0.7f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // =====================================================
                        // BOTÃO FINAL: FAZER REGISTRO
                        // =====================================================
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(DarkForestGreen)
                                .clickable {
                                    if (isRecordingAudio) stopAudioRecording()
                                    val chosenImpactNames = selectedImpacts.map { impactFactors[it].first }
                                    onSubmitRegister(
                                        selectedMoodIndex,
                                        diaryText,
                                        selectedImageUri,
                                        recordedAudioFile?.absolutePath,
                                        chosenImpactNames
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Fazer registro",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // Espaço extra para não ficar coberto pela Bottom Bar flutuante
                Spacer(modifier = Modifier.height(92.dp))
            }

            // =================================================================
            // BOTTOM NAVIGATION BAR FLUTUANTE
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
            // SELETOR DE ORIGEM DA FOTO (CÂMERA OU GALERIA) EM LIQUID GLASS
            // =================================================================
            if (showPhotoSourceDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { showPhotoSourceDialog = false },
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .clickable(enabled = false) {},
                        cornerRadius = 26.dp,
                        tintColor = SoftCreamTint,
                        glassOpacity = 0.92f,
                        isInteractive = false
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Adicionar foto do dia",
                                color = DeepTextGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            // Opção Câmera
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DarkForestGreen)
                                    .clickable {
                                        showPhotoSourceDialog = false
                                        val hasCamPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED

                                        if (hasCamPerm) {
                                            val uri = createTempImageUri(context)
                                            pendingCameraUri = uri
                                            cameraLauncher.launch(uri)
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Tirar foto agora",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            // Opção Galeria
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.75f))
                                    .border(1.dp, DarkForestGreen.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        showPhotoSourceDialog = false
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = DeepTextGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Escolher da galeria",
                                    color = DeepTextGreen,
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

// ============================================================================
// FUNÇÕES AUXILIARES DE ARQUIVO E FORMATAÇÃO
// ============================================================================

private fun createTempImageUri(context: Context): Uri {
    val imageDir = File(context.cacheDir, "daily_photos").apply { mkdirs() }
    val file = File(imageDir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

private fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", mins, secs)
}