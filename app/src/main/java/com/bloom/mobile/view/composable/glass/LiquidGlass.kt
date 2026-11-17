package com.bloom.mobile.view.composable.glass

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.Rect as AndroidRect

// ============================================================================
// PROVEDOR GLOBAL DO BACKDROP (EVITA DUPLICIDADE ENTRE TELAS E COMPONENTES)
// ============================================================================

val LocalLiquidBackdrop = compositionLocalOf<LiquidBackdropEngine?> { null }

/**
 * Envolva sua tela base (onde fica a imagem de fundo startscreen) com este componente.
 * Ele processa o blur uma única vez e compartilha com todos os LiquidGlassSurface filhos.
 */
@Composable
fun ProvideLiquidBackdrop(
    @DrawableRes backdropResId: Int,
    blurRadius: Float = 7.5f,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    val screenW = with(density) { configuration.screenWidthDp.dp.roundToPx().coerceAtLeast(1) }
    val screenH = with(density) { configuration.screenHeightDp.dp.roundToPx().coerceAtLeast(1) }

    val engine = remember(screenW, screenH, backdropResId, blurRadius) {
        val bmp = BitmapFactory.decodeResource(context.resources, backdropResId)
        if (bmp != null) {
            LiquidBackdropEngine(
                screenWidth = screenW,
                screenHeight = screenH,
                density = density.density,
                sourcePhoto = bmp,
                bodyBlurDp = blurRadius
            )
        } else null
    }

    CompositionLocalProvider(LocalLiquidBackdrop provides engine) {
        content()
    }
}

// ============================================================================
// COMPONENTE LIQUID GLASS (COM SUPORTE A TINTCOLOR E BACKDROP GLOBAL)
// ============================================================================

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    @DrawableRes overrideBackdropResId: Int? = null,
    tintColor: Color = Color.White,
    cornerRadius: Dp = 20.dp,
    refractionHeight: Dp = 22.dp,
    refractionAmount: Dp = 22.dp,
    isInteractive: Boolean = true,
    onClick: (() -> Unit)? = null,
    positionOverride: Offset? = null,
    showRim: Boolean = true,
    showShadow: Boolean = true,
    glassOpacity: Float = 0.72f,
    centerFill: Float = 0f,
    edgeFill: Float = 0.12f,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()

    val globalEngine = LocalLiquidBackdrop.current

    val engine = if (overrideBackdropResId != null) {
        val screenW = with(density) { configuration.screenWidthDp.dp.roundToPx().coerceAtLeast(1) }
        val screenH = with(density) { configuration.screenHeightDp.dp.roundToPx().coerceAtLeast(1) }
        remember(screenW, screenH, overrideBackdropResId) {
            BitmapFactory.decodeResource(context.resources, overrideBackdropResId)?.let { bmp ->
                LiquidBackdropEngine(screenW, screenH, density.density, bmp, bodyBlurDp = 7.5f)
            }
        }
    } else {
        globalEngine
    }

    var cardPos by remember { mutableStateOf(Offset.Zero) }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }

    val pressProgress = remember { Animatable(0f) }
    var touchOffset by remember { mutableStateOf(Offset.Zero) }
    var lastTouchLocal by remember { mutableStateOf(Offset.Unspecified) }

    val cornerPx = with(density) { cornerRadius.toPx() }
    val refHeightPx = with(density) { refractionHeight.toPx() }
    val refAmountPx = with(density) { refractionAmount.toPx() }
    val shadowPadPx = with(density) { 32.dp.roundToPx() }
    val tintColorArgb = tintColor.toArgb()

    val glassAssets = remember(
        cardSize,
        cornerPx,
        refHeightPx,
        refAmountPx,
        tintColorArgb,
        showRim,
        showShadow,
        glassOpacity,
        density,
        centerFill,
        edgeFill,
        engine != null
    ) {
        if (cardSize.width > 0 && cardSize.height > 0) {
            GlassCardAssets.build(
                cardW = cardSize.width,
                cardH = cardSize.height,
                cornerRadiusPx = cornerPx,
                refractionHeightPx = refHeightPx,
                refractionAmountPx = refAmountPx,
                tintColorArgb = tintColorArgb,
                hasRefraction = engine != null,
                showRim = showRim,
                glassOpacity = glassOpacity,
                centerFill = centerFill,
                edgeFill = edgeFill,
                shadowPadPx = shadowPadPx,
                density = density.density,
                bufferScale = engine?.scaleFactor ?: 3
            )
        } else null
    }

    val dstRect = remember { AndroidRect() }
    val bitmapPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG)
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                cardPos = positionOverride ?: coords.positionInRoot()
                cardSize = coords.size
            }
            .then(
                if (isInteractive) {
                    Modifier.pointerInput(onClick) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startPos = down.position
                            lastTouchLocal = startPos

                            scope.launch {
                                pressProgress.animateTo(
                                    1f,
                                    spring(dampingRatio = 0.65f, stiffness = 380f)
                                )
                            }

                            var dragged = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break

                                if (!change.pressed) {
                                    if (!dragged) {
                                        onClick?.invoke()
                                    }
                                    break
                                }

                                val delta = change.position - startPos
                                if (delta.getDistance() > 8f) {
                                    dragged = true
                                }

                                touchOffset = delta
                                lastTouchLocal = change.position
                            }

                            touchOffset = Offset.Zero

                            scope.launch {
                                pressProgress.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.6f, stiffness = 300f)
                                )
                            }
                        }
                    }
                } else Modifier
            )
            .graphicsLayer {
                if (isInteractive && size.width > 0f && size.height > 0f) {
                    val p = pressProgress.value
                    val baseScale = 1f + (4.dp.toPx() / size.height) * p
                    val maxOffset = size.minDimension
                    val k = 0.04f

                    translationX = maxOffset * tanh(k * touchOffset.x / maxOffset)
                    translationY = maxOffset * tanh(k * touchOffset.y / maxOffset)

                    val maxDragScale = 4.dp.toPx() / size.height
                    val angle = atan2(touchOffset.y, touchOffset.x)
                    val distRatio = (touchOffset.getDistance() / size.maxDimension).coerceAtMost(1f)

                    scaleX = baseScale + maxDragScale * abs(cos(angle)) * distRatio
                    scaleY = baseScale + maxDragScale * abs(sin(angle)) * distRatio
                }
            }
    ) {
        if (showShadow) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val assets = glassAssets ?: return@Canvas
                drawImage(
                    image = assets.outerShadowBitmap,
                    topLeft = Offset(-shadowPadPx.toFloat(), -shadowPadPx.toFloat())
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val assets = glassAssets ?: return@Canvas

                if (engine != null) {
                    val refractedBmp = assets.updateRefractedBitmap(
                        engine = engine,
                        cardX = cardPos.x,
                        cardY = cardPos.y
                    )

                    drawIntoCanvas { canvas ->
                        dstRect.set(0, 0, size.width.roundToInt(), size.height.roundToInt())
                        canvas.nativeCanvas.drawBitmap(
                            refractedBmp,
                            null,
                            dstRect,
                            bitmapPaint
                        )
                    }
                }

                if (pressProgress.value > 0.01f && lastTouchLocal != Offset.Unspecified) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                tintColor.copy(alpha = 0.22f * pressProgress.value),
                                Color.Transparent
                            ),
                            center = lastTouchLocal,
                            radius = size.maxDimension * 0.6f
                        )
                    )
                }

                drawImage(
                    image = assets.innerGlassOverlayBitmap,
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                )
            }

            content()
        }
    }
}

// ============================================================================
// MOTOR DE AMOSTRAGEM E BLUR DO BACKDROP
// ============================================================================

class LiquidBackdropEngine(
    val screenWidth: Int,
    val screenHeight: Int,
    val density: Float,
    sourcePhoto: Bitmap,
    bodyBlurDp: Float = 7.5f
) {
    val scaleFactor = 3

    val bufW = (screenWidth / scaleFactor).coerceAtLeast(64)
    val bufH = (screenHeight / scaleFactor).coerceAtLeast(64)

    val sharpVibrantPixels = IntArray(bufW * bufH)
    val blurredVibrantPixels = IntArray(bufW * bufH)

    init {
        val fullBmp = Bitmap.createBitmap(screenWidth, screenHeight, Bitmap.Config.ARGB_8888)
        val fullCanvas = AndroidCanvas(fullBmp)

        drawBitmapCenterCrop(fullCanvas, sourcePhoto, screenWidth.toFloat(), screenHeight.toFloat())

        val smallBmp = Bitmap.createScaledBitmap(fullBmp, bufW, bufH, true)
        smallBmp.getPixels(sharpVibrantPixels, 0, bufW, 0, 0, bufW, bufH)

        fullBmp.recycle()
        smallBmp.recycle()

        applyVibrancyInPlace(sharpVibrantPixels, saturation = 1.45f, brightness = 1.02f)

        System.arraycopy(sharpVibrantPixels, 0, blurredVibrantPixels, 0, sharpVibrantPixels.size)

        val edgeBlurRadius = ((1.5f * density) / scaleFactor).roundToInt().coerceAtLeast(1)
        gaussianBlur3Pass(sharpVibrantPixels, bufW, bufH, edgeBlurRadius)

        val bodyBlurRadius = ((bodyBlurDp * density) / scaleFactor).roundToInt().coerceAtLeast(2)
        gaussianBlur3Pass(blurredVibrantPixels, bufW, bufH, bodyBlurRadius)
    }

    private fun drawBitmapCenterCrop(
        canvas: AndroidCanvas,
        src: Bitmap,
        dstW: Float,
        dstH: Float
    ) {
        val srcW = src.width.toFloat()
        val srcH = src.height.toFloat()
        val scale = max(dstW / srcW, dstH / srcH)
        val dx = (dstW - srcW * scale) * 0.5f
        val dy = (dstH - srcH * scale) * 0.5f

        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }

        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(src, matrix, paint)
    }
}

// ============================================================================
// GERADOR ÓPTICO E VISUAL DO VIDRO
// ============================================================================

private class GlassCardAssets(
    val lensW: Int,
    val lensH: Int,
    val bufferScale: Int,
    val offsetX_R: FloatArray,
    val offsetY_R: FloatArray,
    val offsetX_G: FloatArray,
    val offsetY_G: FloatArray,
    val offsetX_B: FloatArray,
    val offsetY_B: FloatArray,
    val rimEdgeFactor: IntArray,
    val causticBoost: IntArray,
    val outerShadowBitmap: ImageBitmap,
    val innerGlassOverlayBitmap: ImageBitmap
) {
    private val outPixels = IntArray(lensW * lensH)
    private val outBitmap by lazy {
        Bitmap.createBitmap(lensW, lensH, Bitmap.Config.ARGB_8888)
    }

    fun updateRefractedBitmap(
        engine: LiquidBackdropEngine,
        cardX: Float,
        cardY: Float
    ): Bitmap {
        val bgW = engine.bufW
        val bgH = engine.bufH
        val blurred = engine.blurredVibrantPixels
        val sharp = engine.sharpVibrantPixels

        val baseBx = cardX / bufferScale
        val baseBy = cardY / bufferScale
        val total = lensW * lensH

        for (i in 0 until total) {
            val lx = i % lensW
            val ly = i / lensW

            val bx = baseBx + lx
            val by = baseBy + ly

            val rx = (bx + offsetX_R[i]).toInt().coerceIn(0, bgW - 1)
            val ry = (by + offsetY_R[i]).toInt().coerceIn(0, bgH - 1)

            val gx = (bx + offsetX_G[i]).toInt().coerceIn(0, bgW - 1)
            val gy = (by + offsetY_G[i]).toInt().coerceIn(0, bgH - 1)

            val blx = (bx + offsetX_B[i]).toInt().coerceIn(0, bgW - 1)
            val bly = (by + offsetY_B[i]).toInt().coerceIn(0, bgH - 1)

            val idxR = ry * bgW + rx
            val idxG = gy * bgW + gx
            val idxB = bly * bgW + blx

            val rimMix = rimEdgeFactor[i]
            val invMix = 255 - rimMix

            val r = (((blurred[idxR] shr 16 and 0xFF) * invMix + (sharp[idxR] shr 16 and 0xFF) * rimMix) shr 8)
            val g = (((blurred[idxG] shr 8 and 0xFF) * invMix + (sharp[idxG] shr 8 and 0xFF) * rimMix) shr 8)
            val b = (((blurred[idxB] and 0xFF) * invMix + (sharp[idxB] and 0xFF) * rimMix) shr 8)

            val boost = causticBoost[i]
            val finalR = (r + boost).coerceAtMost(255)
            val finalG = (g + boost).coerceAtMost(255)
            val finalB = (b + boost).coerceAtMost(255)

            outPixels[i] = (0xFF shl 24) or (finalR shl 16) or (finalG shl 8) or finalB
        }

        outBitmap.setPixels(outPixels, 0, lensW, 0, 0, lensW, lensH)
        return outBitmap
    }

    companion object {
        fun build(
            cardW: Int,
            cardH: Int,
            cornerRadiusPx: Float,
            refractionHeightPx: Float,
            refractionAmountPx: Float,
            tintColorArgb: Int,
            hasRefraction: Boolean,
            showRim: Boolean,
            glassOpacity: Float,
            centerFill: Float,
            edgeFill: Float,
            shadowPadPx: Int,
            density: Float,
            bufferScale: Int
        ): GlassCardAssets {
            val lensW = (cardW / bufferScale).coerceAtLeast(16)
            val lensH = (cardH / bufferScale).coerceAtLeast(16)
            val total = if (hasRefraction) lensW * lensH else 0

            val offsetX_R = FloatArray(total)
            val offsetY_R = FloatArray(total)
            val offsetX_G = FloatArray(total)
            val offsetY_G = FloatArray(total)
            val offsetX_B = FloatArray(total)
            val offsetY_B = FloatArray(total)
            val rimEdgeFactor = IntArray(total)
            val causticBoost = IntArray(total)

            if (hasRefraction) {
                val halfW = lensW / 2f
                val halfH = lensH / 2f
                val rScaled = (cornerRadiusPx / bufferScale).coerceAtMost(min(halfW, halfH))
                val refHeightScaled = (refractionHeightPx / bufferScale).coerceAtLeast(1f)
                val refAmountScaled = refractionAmountPx / bufferScale

                fun sdfRoundedRect(px: Float, py: Float): Float {
                    val qx = abs(px - halfW) - (halfW - rScaled)
                    val qy = abs(py - halfH) - (halfH - rScaled)
                    val outDist = sqrt(max(qx, 0f) * max(qx, 0f) + max(qy, 0f) * max(qy, 0f))
                    val inDist = min(max(qx, qy), 0f)
                    return outDist + inDist - rScaled
                }

                for (y in 0 until lensH) {
                    for (x in 0 until lensW) {
                        val i = y * lensW + x
                        val px = x + 0.5f
                        val py = y + 0.5f

                        val sdf = sdfRoundedRect(px, py)
                        val distFromBorder = -sdf

                        if (distFromBorder in 0f..refHeightScaled) {
                            val gx = sdfRoundedRect(px + 1f, py) - sdfRoundedRect(px - 1f, py)
                            val gy = sdfRoundedRect(px, py + 1f) - sdfRoundedRect(px, py - 1f)
                            val len = sqrt(gx * gx + gy * gy).coerceAtLeast(0.0001f)

                            val nx = gx / len
                            val ny = gy / len
                            val u = (1f - (distFromBorder / refHeightScaled)).coerceIn(0f, 1f)
                            val lensCurve = u * u * (2.05f - 1.05f * u)
                            val disp = -refAmountScaled * lensCurve

                            offsetX_R[i] = nx * disp * 1.04f
                            offsetY_R[i] = ny * disp * 1.04f

                            offsetX_G[i] = nx * disp * 1.00f
                            offsetY_G[i] = ny * disp * 1.00f

                            offsetX_B[i] = nx * disp * 0.96f
                            offsetY_B[i] = ny * disp * 0.96f

                            if (showRim) {
                                rimEdgeFactor[i] = (u * u * 115f).toInt().coerceIn(0, 115)
                                val ring = sin(u * Math.PI.toFloat())
                                causticBoost[i] = (ring * ring * 7f).toInt()
                            }
                        }
                    }
                }
            }

            val outerShadowBmp = buildOuterShadowBitmap(cardW, cardH, cornerRadiusPx, shadowPadPx, density)
            val innerOverlayBmp = buildInnerGlassOverlayBitmap(
                cardW = cardW,
                cardH = cardH,
                cornerRadiusPx = cornerRadiusPx,
                density = density,
                tintColorArgb = tintColorArgb,
                drawVectorRim = showRim && !hasRefraction,
                glassOpacity = glassOpacity,
                centerFill = centerFill,
                edgeFill = edgeFill
            )

            return GlassCardAssets(
                lensW = lensW,
                lensH = lensH,
                bufferScale = bufferScale,
                offsetX_R = offsetX_R,
                offsetY_R = offsetY_R,
                offsetX_G = offsetX_G,
                offsetY_G = offsetY_G,
                offsetX_B = offsetX_B,
                offsetY_B = offsetY_B,
                rimEdgeFactor = rimEdgeFactor,
                causticBoost = causticBoost,
                outerShadowBitmap = outerShadowBmp.asImageBitmap(),
                innerGlassOverlayBitmap = innerOverlayBmp.asImageBitmap()
            )
        }

        private fun buildOuterShadowBitmap(
            cardW: Int,
            cardH: Int,
            cornerRadiusPx: Float,
            padPx: Int,
            density: Float
        ): Bitmap {
            val fullW = cardW + padPx * 2
            val fullH = cardH + padPx * 2
            val scale = 2
            val sw = (fullW / scale).coerceAtLeast(8)
            val sh = (fullH / scale).coerceAtLeast(8)

            val shadowBmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(shadowBmp)
            val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG)

            val spread1 = -6f * density / scale
            val offY1 = 12f * density / scale
            val rect1 = RectF(
                (padPx / scale) - spread1,
                (padPx / scale) - spread1 + offY1,
                ((padPx + cardW) / scale) + spread1,
                ((padPx + cardH) / scale) + spread1 + offY1
            )
            paint.color = 0x220F2012
            val r1 = (cornerRadiusPx / scale + spread1).coerceAtLeast(0f)
            canvas.drawRoundRect(rect1, r1, r1, paint)

            val pixels1 = IntArray(sw * sh)
            shadowBmp.getPixels(pixels1, 0, sw, 0, 0, sw, sh)
            gaussianBlur3Pass(pixels1, sw, sh, ((12f * density) / scale).roundToInt().coerceAtLeast(2))

            shadowBmp.eraseColor(0)

            val spread2 = -2f * density / scale
            val offY2 = 3f * density / scale
            val rect2 = RectF(
                (padPx / scale) - spread2,
                (padPx / scale) - spread2 + offY2,
                ((padPx + cardW) / scale) + spread2,
                ((padPx + cardH) / scale) + spread2 + offY2
            )
            paint.color = 0x10000000
            val r2 = (cornerRadiusPx / scale + spread2).coerceAtLeast(0f)
            canvas.drawRoundRect(rect2, r2, r2, paint)

            val pixels2 = IntArray(sw * sh)
            shadowBmp.getPixels(pixels2, 0, sw, 0, 0, sw, sh)
            gaussianBlur3Pass(pixels2, sw, sh, ((4f * density) / scale).roundToInt().coerceAtLeast(1))

            val finalSmallBmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
            finalSmallBmp.setPixels(pixels1, 0, sw, 0, 0, sw, sh)

            val combineCanvas = AndroidCanvas(finalSmallBmp)
            shadowBmp.setPixels(pixels2, 0, sw, 0, 0, sw, sh)
            combineCanvas.drawBitmap(shadowBmp, 0f, 0f, null)

            val fullShadowBmp = Bitmap.createScaledBitmap(finalSmallBmp, fullW, fullH, true)
            val fullCanvas = AndroidCanvas(fullShadowBmp)

            val clearPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            }

            fullCanvas.drawRoundRect(
                RectF(padPx.toFloat(), padPx.toFloat(), (padPx + cardW).toFloat(), (padPx + cardH).toFloat()),
                cornerRadiusPx,
                cornerRadiusPx,
                clearPaint
            )

            return fullShadowBmp
        }

        private fun buildInnerGlassOverlayBitmap(
            cardW: Int,
            cardH: Int,
            cornerRadiusPx: Float,
            density: Float,
            tintColorArgb: Int,
            drawVectorRim: Boolean,
            glassOpacity: Float,
            centerFill: Float,
            edgeFill: Float
        ): Bitmap {
            val resultBmp = Bitmap.createBitmap(cardW, cardH, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(resultBmp)
            val w = cardW.toFloat()
            val h = cardH.toFloat()
            val innerR = cornerRadiusPx

            val paddingBoxPath = AndroidPath().apply {
                addRoundRect(RectF(0f, 0f, w, h), innerR, innerR, AndroidPath.Direction.CW)
            }

            canvas.save()
            canvas.clipPath(paddingBoxPath)

            val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG)
            val baseRgb = tintColorArgb and 0x00FFFFFF

            fun applyTint(alphaHex: Int): Int {
                val alpha = (((alphaHex ushr 24) * glassOpacity).toInt()).coerceIn(0, 255)
                return baseRgb or (alpha shl 24)
            }

            if (edgeFill > 0f) {
                val ringW = 8f * density
                val ringPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = ringW * 2f
                    color = ((255 * edgeFill).toInt().coerceIn(0, 255) shl 24) or baseRgb
                    maskFilter = BlurMaskFilter(ringW * 0.6f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawRoundRect(RectF(0f, 0f, w, h), innerR, innerR, ringPaint)
            }

            // Camada de base com tonalidade dinâmica (tintColor)
            paint.shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    applyTint(0x38000000),
                    applyTint(0x28000000),
                    applyTint(0x38000000)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, paint)

            // Reflexo especular radial superior com a tonalidade dinâmica
            val cx = w * 0.30f
            val cy = 0f
            val rx = (w * 1.30f).coerceAtLeast(1f)
            val ry = (h * 0.85f).coerceAtLeast(1f)

            val radialShader = RadialGradient(
                cx, cy, rx,
                intArrayOf(
                    applyTint(0x55000000),
                    applyTint(0x28000000),
                    applyTint(0x50000000)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )

            val ellipseMatrix = Matrix().apply { setScale(1f, ry / rx, cx, cy) }
            radialShader.setLocalMatrix(ellipseMatrix)

            paint.shader = radialShader
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null

            if (centerFill > 0f) {
                val inset = min(w, h) * 0.22f
                val fillPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = ((255 * centerFill).toInt().coerceIn(0, 255) shl 24) or baseRgb
                    maskFilter = BlurMaskFilter(inset * 0.8f, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawRoundRect(RectF(inset, inset, w - inset, h - inset), innerR, innerR, fillPaint)
            }

            if (drawVectorRim) {
                val rimStroke = 1.5f * density
                val rimPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = rimStroke
                    shader = LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(
                            applyTint(0xCC000000.toInt()),
                            applyTint(0x33000000),
                            applyTint(0x99000000.toInt())
                        ),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                val halfStroke = rimStroke / 2f
                canvas.drawRoundRect(
                    RectF(halfStroke, halfStroke, w - halfStroke, h - halfStroke),
                    innerR,
                    innerR,
                    rimPaint
                )
            }

            return resultBmp
        }
    }
}

// ============================================================================
// PROCESSAMENTO DE PIXELS: VIBRANCY E GAUSSIAN BLUR
// ============================================================================

private fun applyVibrancyInPlace(
    pixels: IntArray,
    saturation: Float,
    brightness: Float
) {
    for (i in pixels.indices) {
        val c = pixels[i]
        val a = c ushr 24

        var r = (c shr 16 and 0xFF).toFloat()
        var g = (c shr 8 and 0xFF).toFloat()
        var b = (c and 0xFF).toFloat()

        val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b

        r = (lum + (r - lum) * saturation) * brightness
        g = (lum + (g - lum) * saturation) * brightness
        b = (lum + (b - lum) * saturation) * brightness

        val ir = r.toInt().coerceIn(0, 255)
        val ig = g.toInt().coerceIn(0, 255)
        val ib = b.toInt().coerceIn(0, 255)

        pixels[i] = (a shl 24) or (ir shl 16) or (ig shl 8) or ib
    }
}

private fun gaussianBlur3Pass(
    pixels: IntArray,
    w: Int,
    h: Int,
    radius: Int
) {
    if (radius < 1) return
    val temp = IntArray(w * h)

    repeat(3) {
        boxBlurHorizontal(pixels, temp, w, h, radius)
        boxBlurVertical(temp, pixels, w, h, radius)
    }
}

private fun boxBlurHorizontal(
    src: IntArray,
    dst: IntArray,
    w: Int,
    h: Int,
    r: Int
) {
    val div = 2 * r + 1

    for (y in 0 until h) {
        var sumA = 0
        var sumR = 0
        var sumG = 0
        var sumB = 0
        val rowOffset = y * w

        for (i in -r..r) {
            val c = src[rowOffset + i.coerceIn(0, w - 1)]
            sumA += (c ushr 24) and 0xFF
            sumR += (c shr 16) and 0xFF
            sumG += (c shr 8) and 0xFF
            sumB += c and 0xFF
        }

        for (x in 0 until w) {
            dst[rowOffset + x] =
                ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)

            val outIdx = (x - r).coerceIn(0, w - 1)
            val inIdx = (x + r + 1).coerceIn(0, w - 1)

            val cOut = src[rowOffset + outIdx]
            val cIn = src[rowOffset + inIdx]

            sumA += ((cIn ushr 24) and 0xFF) - ((cOut ushr 24) and 0xFF)
            sumR += ((cIn shr 16) and 0xFF) - ((cOut shr 16) and 0xFF)
            sumG += ((cIn shr 8) and 0xFF) - ((cOut shr 8) and 0xFF)
            sumB += (cIn and 0xFF) - (cOut and 0xFF)
        }
    }
}

private fun boxBlurVertical(
    src: IntArray,
    dst: IntArray,
    w: Int,
    h: Int,
    r: Int
) {
    val div = 2 * r + 1

    for (x in 0 until w) {
        var sumA = 0
        var sumR = 0
        var sumG = 0
        var sumB = 0

        for (i in -r..r) {
            val c = src[i.coerceIn(0, h - 1) * w + x]
            sumA += (c ushr 24) and 0xFF
            sumR += (c shr 16) and 0xFF
            sumG += (c shr 8) and 0xFF
            sumB += c and 0xFF
        }

        for (y in 0 until h) {
            dst[y * w + x] =
                ((sumA / div) shl 24) or ((sumR / div) shl 16) or ((sumG / div) shl 8) or (sumB / div)

            val outIdx = (y - r).coerceIn(0, h - 1)
            val inIdx = (y + r + 1).coerceIn(0, h - 1)

            val cOut = src[outIdx * w + x]
            val cIn = src[inIdx * w + x]

            sumA += ((cIn ushr 24) and 0xFF) - ((cOut ushr 24) and 0xFF)
            sumR += ((cIn shr 16) and 0xFF) - ((cOut shr 16) and 0xFF)
            sumG += ((cIn shr 8) and 0xFF) - ((cOut shr 8) and 0xFF)
            sumB += (cIn and 0xFF) - (cOut and 0xFF)
        }
    }
}