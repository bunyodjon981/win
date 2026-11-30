package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.example.data.ClickEffectType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class SnowFlake(
    var xNorm: Float,
    var yNorm: Float,
    var radiusDp: Float,
    var speedY: Float,
    var driftPhase: Float,
    var driftAmp: Float,
    var alpha: Int
)

data class BurstParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    var color: Int,
    var rotation: Float,
    var spin: Float,
    val effectType: ClickEffectType
)

data class RingWave(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var life: Float,
    val maxLife: Float,
    val color: Int,
    val doubleRing: Boolean
)

class InteractiveParticleSystem(seed: Int = 42) {
    private val rng = Random(seed)
    private val flakes = MutableList(110) { createFlake(randomY = true) }
    private val particles = mutableListOf<BurstParticle>()
    private val rings = mutableListOf<RingWave>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    private fun createFlake(randomY: Boolean): SnowFlake {
        return SnowFlake(
            xNorm = rng.nextFloat(),
            yNorm = if (randomY) rng.nextFloat() else -0.04f,
            radiusDp = 1.6f + rng.nextFloat() * 3.8f,
            speedY = 0.06f + rng.nextFloat() * 0.14f,
            driftPhase = rng.nextFloat() * (2f * PI.toFloat()),
            driftAmp = 0.008f + rng.nextFloat() * 0.02f,
            alpha = 140 + rng.nextInt(115)
        )
    }

    fun spawnClickAnimation(
        x: Float,
        y: Float,
        effect: ClickEffectType,
        accentColor: Int,
        density: Float
    ) {
        val maxRadius = (90f + rng.nextFloat() * 55f) * density
        when (effect) {
            ClickEffectType.RIPPLE_WAVE -> {
                rings.add(RingWave(x, y, 6f * density, maxRadius, 0f, 0.75f, accentColor, false))
                rings.add(RingWave(x, y, 2f * density, maxRadius * 0.65f, 0f, 0.55f, Color.WHITE, false))
            }
            ClickEffectType.NEON_RING -> {
                rings.add(RingWave(x, y, 8f * density, maxRadius * 1.15f, 0f, 0.8f, accentColor, true))
                spawnSparks(x, y, 12, accentColor, density, effect, 170f)
            }
            ClickEffectType.STARBURST -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.7f, 0f, 0.45f, Color.WHITE, false))
                spawnSparks(x, y, 24, accentColor, density, effect, 280f)
            }
            ClickEffectType.SNOW_BURST -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.6f, 0f, 0.5f, 0xFFE0F2FE.toInt(), false))
                spawnSparks(x, y, 22, Color.WHITE, density, effect, 190f)
            }
            ClickEffectType.SAKURA_PETALS -> {
                spawnSparks(x, y, 18, 0xFFF9A8D4.toInt(), density, effect, 150f)
            }
            ClickEffectType.FIREFLY_SWARM -> {
                spawnSparks(x, y, 16, 0xFFFDE047.toInt(), density, effect, 130f)
            }
            ClickEffectType.CYBER_PULSE -> {
                rings.add(RingWave(x, y, 6f * density, maxRadius * 1.2f, 0f, 0.65f, 0xFF22D3EE.toInt(), true))
                spawnSparks(x, y, 16, 0xFF818CF8.toInt(), density, effect, 240f)
            }
            ClickEffectType.CRYSTAL_SHARDS -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.8f, 0f, 0.55f, 0xFFBAE6FD.toInt(), false))
                spawnSparks(x, y, 20, accentColor, density, effect, 230f)
            }
        }
        if (particles.size > 220) {
            particles.subList(0, particles.size - 220).clear()
        }
        if (rings.size > 24) {
            rings.subList(0, rings.size - 24).clear()
        }
    }

    private fun spawnSparks(
        x: Float,
        y: Float,
        count: Int,
        baseColor: Int,
        density: Float,
        effect: ClickEffectType,
        baseSpeed: Float
    ) {
        for (i in 0 until count) {
            val angle = (2f * PI.toFloat() * i / count) + (rng.nextFloat() - 0.5f) * 0.45f
            val speed = (baseSpeed * (0.45f + rng.nextFloat() * 0.75f)) * density
            val pColor = if (i % 3 == 0) Color.WHITE else baseColor
            particles.add(
                BurstParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = (3.5f + rng.nextFloat() * 4.5f) * density,
                    life = 0f,
                    maxLife = 0.55f + rng.nextFloat() * 0.5f,
                    color = pColor,
                    rotation = rng.nextFloat() * 360f,
                    spin = (rng.nextFloat() - 0.5f) * 280f,
                    effectType = effect
                )
            )
        }
    }

    fun step(dtSec: Float, snowActive: Boolean, snowIntensity: Float) {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        if (snowActive) {
            val activeCount = (flakes.size * snowIntensity.coerceIn(0.25f, 1.0f)).toInt()
            for (i in 0 until activeCount) {
                val f = flakes[i]
                f.yNorm += f.speedY * dt * (0.65f + snowIntensity * 0.6f)
                f.driftPhase += dt * 1.8f
                f.xNorm += sin(f.driftPhase) * f.driftAmp * dt * 8f
                if (f.yNorm > 1.04f) {
                    f.yNorm = -0.04f
                    f.xNorm = rng.nextFloat()
                }
                if (f.xNorm < -0.02f) f.xNorm = 1.02f
                if (f.xNorm > 1.02f) f.xNorm = -0.02f
            }
        }

        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.life += dt
            if (p.life >= p.maxLife) {
                pIter.remove()
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= 0.96f
            p.vy *= 0.96f
            if (p.effectType == ClickEffectType.SNOW_BURST || p.effectType == ClickEffectType.SAKURA_PETALS) {
                p.vy += 90f * dt
            }
            p.rotation += p.spin * dt
        }

        val rIter = rings.iterator()
        while (rIter.hasNext()) {
            val r = rIter.next()
            r.life += dt
            if (r.life >= r.maxLife) {
                rIter.remove()
                continue
            }
            val t = r.life / r.maxLife
            r.radius = r.maxRadius * (1f - (1f - t) * (1f - t))
        }
    }

    fun drawSnowLayer(canvas: Canvas, width: Float, height: Float, density: Float, snowIntensity: Float) {
        val activeCount = (flakes.size * snowIntensity.coerceIn(0.25f, 1.0f)).toInt()
        paint.style = Paint.Style.FILL
        for (i in 0 until activeCount) {
            val f = flakes[i]
            val px = f.xNorm * width
            val py = f.yNorm * height
            val r = f.radiusDp * density
            paint.color = Color.argb(f.alpha / 3, 200, 235, 255)
            canvas.drawCircle(px, py, r * 1.9f, paint)
            paint.color = Color.argb(f.alpha, 255, 255, 255)
            canvas.drawCircle(px, py, r, paint)
        }
    }

    fun drawClickBursts(canvas: Canvas, density: Float) {
        for (r in rings) {
            val alpha = ((1f - r.life / r.maxLife) * 230).toInt().coerceIn(0, 255)
            strokePaint.color = Color.argb(
                alpha,
                Color.red(r.color),
                Color.green(r.color),
                Color.blue(r.color)
            )
            strokePaint.strokeWidth = (2.6f * density) * (1f - r.life / r.maxLife * 0.5f)
            canvas.drawCircle(r.x, r.y, r.radius, strokePaint)
            if (r.doubleRing) {
                strokePaint.alpha = alpha / 2
                canvas.drawCircle(r.x, r.y, r.radius * 0.65f, strokePaint)
            }
        }

        paint.style = Paint.Style.FILL
        for (p in particles) {
            val progress = p.life / p.maxLife
            val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
            paint.color = Color.argb(
                alpha,
                Color.red(p.color),
                Color.green(p.color),
                Color.blue(p.color)
            )
            val s = p.size * (1f - progress * 0.45f)
            when (p.effectType) {
                ClickEffectType.CRYSTAL_SHARDS, ClickEffectType.CYBER_PULSE -> {
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.rotation)
                    val path = Path().apply {
                        moveTo(0f, -s * 1.4f)
                        lineTo(s * 0.8f, 0f)
                        lineTo(0f, s * 1.4f)
                        lineTo(-s * 0.8f, 0f)
                        close()
                    }
                    canvas.drawPath(path, paint)
                    canvas.restore()
                }
                ClickEffectType.SAKURA_PETALS -> {
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.rotation)
                    canvas.drawOval(-s * 1.3f, -s * 0.7f, s * 1.3f, s * 0.7f, paint)
                    canvas.restore()
                }
                else -> {
                    canvas.drawCircle(p.x, p.y, s, paint)
                }
            }
        }
    }
}
