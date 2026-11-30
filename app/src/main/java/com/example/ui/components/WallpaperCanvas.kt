package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.example.data.ClickEffectType
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.engine.InteractiveParticleSystem
import com.example.engine.WallpaperSceneEngine
import kotlinx.coroutines.isActive

@Composable
fun InteractiveWallpaperCanvas(
    item: WallpaperItem,
    clickEffect: ClickEffectType,
    snowEnabled: Boolean,
    snowIntensity: Float,
    animateContinuously: Boolean,
    interactiveTouch: Boolean,
    modifier: Modifier = Modifier,
    onBackgroundTap: (() -> Unit)? = null
) {
    val densityPx = LocalDensity.current.density
    val particleSystem = remember(item.seed) { InteractiveParticleSystem(item.seed) }
    var elapsedSec by remember(item.id) { mutableFloatStateOf((item.seed % 80) * 0.25f) }
    var pointerXNorm by remember { mutableFloatStateOf(0.5f) }
    var pointerYNorm by remember { mutableFloatStateOf(0.45f) }
    var frameTick by remember { mutableIntStateOf(0) }

    val shouldAnimate = animateContinuously &&
        (item.category != WallpaperCategory.STATIC || snowEnabled || interactiveTouch)

    LaunchedEffect(item.id, shouldAnimate, snowEnabled, snowIntensity) {
        if (!shouldAnimate) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                if (item.category != WallpaperCategory.STATIC) {
                    elapsedSec += dt
                }
                particleSystem.step(dt, snowEnabled, snowIntensity)
                frameTick++
            }
        }
    }

    val touchMod = if (interactiveTouch) {
        Modifier.pointerInput(item.id, clickEffect, densityPx) {
            detectTapGestures { offset ->
                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                pointerXNorm = (offset.x / w).coerceIn(0f, 1f)
                pointerYNorm = (offset.y / h).coerceIn(0f, 1f)
                particleSystem.spawnClickAnimation(
                    x = offset.x,
                    y = offset.y,
                    effect = clickEffect,
                    accentColor = item.accentColor.toInt(),
                    density = densityPx
                )
                onBackgroundTap?.invoke()
            }
        }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.fillMaxSize().then(touchMod)) {
        // Read frameTick so Compose redraws on animation frames
        val currentTick = frameTick
        val drawTime = if (currentTick >= 0) elapsedSec else elapsedSec
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            WallpaperSceneEngine.drawScene(
                canvas = native,
                width = size.width,
                height = size.height,
                item = item,
                timeSec = drawTime,
                pointerXNorm = pointerXNorm,
                pointerYNorm = pointerYNorm,
                isInteractiveHighlight = item.category == WallpaperCategory.LIVE
            )
            if (snowEnabled) {
                particleSystem.drawSnowLayer(native, size.width, size.height, densityPx, snowIntensity)
            }
            if (interactiveTouch) {
                particleSystem.drawClickBursts(native, densityPx)
            }
        }
    }
}
