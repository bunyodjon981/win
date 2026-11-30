package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.data.VisualStyle
import com.example.data.WallpaperItem
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object WallpaperSceneEngine {

    fun renderStaticBitmap(item: WallpaperItem, width: Int, height: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawScene(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            item = item,
            timeSec = (item.seed % 100) * 0.37f,
            pointerXNorm = 0.5f,
            pointerYNorm = 0.42f,
            isInteractiveHighlight = false
        )
        if (item.isSnowy) {
            val particles = InteractiveParticleSystem(item.seed)
            particles.drawSnowLayer(canvas, width.toFloat(), height.toFloat(), width / 400f, 0.85f)
        }
        return bmp
    }

    fun drawScene(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: WallpaperItem,
        timeSec: Float,
        pointerXNorm: Float = 0.5f,
        pointerYNorm: Float = 0.5f,
        isInteractiveHighlight: Boolean = true
    ) {
        if (width <= 1f || height <= 1f) return
        val pColor = item.primaryColor.toInt()
        val sColor = item.secondaryColor.toInt()
        val aColor = item.accentColor.toInt()
        val t = timeSec * item.speedMultiplier
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Base gradient sky/backdrop
        paint.shader = LinearGradient(
            0f, 0f, width * 0.35f, height,
            pColor, sColor, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null

        // Subtle pointer glow for LIVE wallpapers
        if (isInteractiveHighlight) {
            val gx = pointerXNorm * width
            val gy = pointerYNorm * height
            val glowR = min(width, height) * 0.55f
            paint.shader = RadialGradient(
                gx, gy, glowR.coerceAtLeast(10f),
                withAlpha(aColor, 72), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(gx, gy, glowR, paint)
            paint.shader = null
        }

        // Starry backdrop for night/sky themes
        drawStars(canvas, width, height, item.seed, t, paint)

        when (item.style) {
            VisualStyle.AURORA_BOREALIS -> drawAurora(canvas, width, height, t, aColor, sColor, item.seed, paint)
            VisualStyle.WINTER_SNOWSCAPE -> drawWinterMountains(canvas, width, height, t, aColor, pColor, item.seed, paint)
            VisualStyle.NEON_CYBER_GRID -> drawCyberGrid(canvas, width, height, t, aColor, pointerXNorm, paint)
            VisualStyle.DEEP_OCEAN_WAVE -> drawOceanWaves(canvas, width, height, t, aColor, sColor, paint)
            VisualStyle.COSMIC_NEBULA -> drawNebula(canvas, width, height, t, aColor, sColor, item.seed, paint)
            VisualStyle.MATRIX_RAIN -> drawMatrixRain(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.SAKURA_BLOSSOM -> drawSakura(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.FIREFLY_FOREST -> drawFireflies(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.AERO_GLASS_ORB -> drawAeroOrbs(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.LIQUID_PLASMA -> drawPlasma(canvas, width, height, t, aColor, sColor, paint)
            VisualStyle.STARFIELD_WARP -> drawStarfieldWarp(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.MOUNTAIN_SUNSET -> drawMountainSunset(canvas, width, height, t, aColor, pColor, item.seed, paint)
            VisualStyle.CRYSTAL_GEOMETRY -> drawCrystals(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.RAIN_RIPPLES -> drawRainRipples(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.SOLAR_FLARE -> drawSolarFlare(canvas, width, height, t, aColor, pointerXNorm, pointerYNorm, paint)
            VisualStyle.EMERALD_VALLEY -> drawEmeraldHills(canvas, width, height, t, aColor, pColor, paint)
            VisualStyle.MIDNIGHT_CITY -> drawMidnightCity(canvas, width, height, t, aColor, item.seed, paint)
            VisualStyle.ARCTIC_GLACIER -> drawArcticGlacier(canvas, width, height, t, aColor, pColor, item.seed, paint)
            VisualStyle.GOLDEN_DUNES -> drawGoldenDunes(canvas, width, height, t, aColor, pColor, paint)
            VisualStyle.PRISM_WAVES -> drawPrismWaves(canvas, width, height, t, aColor, sColor, paint)
        }
    }

    private fun drawStars(canvas: Canvas, w: Float, h: Float, seed: Int, t: Float, paint: Paint) {
        val rng = Random(seed)
        paint.style = Paint.Style.FILL
        for (i in 0 until 45) {
            val sx = rng.nextFloat() * w
            val sy = rng.nextFloat() * h * 0.68f
            val baseR = 0.8f + rng.nextFloat() * 1.9f
            val twinkle = 0.45f + 0.55f * sin(t * 2.1f + i * 1.3f)
            paint.color = Color.argb((180 * twinkle).toInt().coerceIn(30, 220), 240, 248, 255)
            canvas.drawCircle(sx, sy, baseR * (w / 420f).coerceIn(0.6f, 2.2f), paint)
        }
    }

    private fun drawAurora(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, sec: Int, seed: Int, paint: Paint) {
        for (band in 0 until 4) {
            val path = Path()
            val yBase = h * (0.18f + band * 0.09f)
            path.moveTo(0f, yBase)
            val steps = 16
            for (s in 0..steps) {
                val x = w * s / steps
                val wave = sin(s * 0.55f + t * (0.7f + band * 0.2f) + band + (seed % 7)) * h * 0.06f
                path.lineTo(x, yBase + wave)
            }
            path.lineTo(w, yBase + h * 0.28f)
            path.lineTo(0f, yBase + h * 0.28f)
            path.close()
            val c1 = if (band % 2 == 0) withAlpha(accent, 115) else withAlpha(0xFF818CF8.toInt(), 90)
            paint.shader = LinearGradient(0f, yBase - h * 0.06f, 0f, yBase + h * 0.25f, c1, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawPath(path, paint)
            paint.shader = null
        }
        drawSilhouettedMountains(canvas, w, h, seed, Color.argb(210, 8, 16, 32), withAlpha(accent, 75), paint)
    }

    private fun drawWinterMountains(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, primary: Int, seed: Int, paint: Paint) {
        // Moon glow
        val mx = w * 0.74f
        val my = h * 0.22f
        val mr = min(w, h) * 0.12f
        paint.shader = RadialGradient(mx, my, mr * 2.2f, withAlpha(accent, 120), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(mx, my, mr * 2.2f, paint)
        paint.shader = null
        paint.color = 0xFFF0F9FF.toInt()
        canvas.drawCircle(mx, my, mr * 0.45f, paint)

        drawSilhouettedMountains(canvas, w, h, seed, darken(primary, 0.7f), 0xFFDCEEFB.toInt(), paint)
        //Pine trees foreground
        val rng = Random(seed + 19)
        paint.color = 0xFF061524.toInt()
        for (i in 0 until 14) {
            val tx = (i / 13f) * w + (rng.nextFloat() - 0.5f) * w * 0.05f
            val th = h * (0.10f + rng.nextFloat() * 0.11f)
            val tw = th * 0.48f
            val path = Path().apply {
                moveTo(tx, h - th)
                lineTo(tx + tw, h)
                lineTo(tx - tw, h)
                close()
            }
            canvas.drawPath(path, paint)
        }
    }

    private fun drawSilhouettedMountains(canvas: Canvas, w: Float, h: Float, seed: Int, bodyColor: Int, capColor: Int, paint: Paint) {
        val rng = Random(seed + 5)
        for (layer in 0 until 2) {
            val path = Path()
            val baseY = h * (0.64f + layer * 0.11f)
            path.moveTo(0f, h)
            path.lineTo(0f, baseY)
            val peaks = 5 + layer * 2
            for (p in 1..peaks) {
                val px = w * p / peaks
                val py = baseY - (0.08f + rng.nextFloat() * 0.14f) * h * (if (p % 2 == 1) 1f else 0.45f)
                path.lineTo(px, py)
            }
            path.lineTo(w, h)
            path.close()
            paint.color = if (layer == 0) withAlpha(bodyColor, 185) else bodyColor
            canvas.drawPath(path, paint)

            // Snow ridge shimmer
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = (w / 180f).coerceAtLeast(2f)
            paint.color = withAlpha(capColor, 120)
            canvas.drawPath(path, paint)
            paint.style = Paint.Style.FILL
        }
    }

    private fun drawCyberGrid(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, pointerX: Float, paint: Paint) {
        val horizonY = h * 0.52f
        val sunR = min(w, h) * 0.18f
        paint.shader = LinearGradient(0f, horizonY - sunR, 0f, horizonY + sunR * 0.2f, accent, 0xFFFB7185.toInt(), Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.5f, horizonY - sunR * 0.15f, sunR, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (w / 240f).coerceAtLeast(1.5f)
        paint.color = withAlpha(accent, 150)
        val vpX = w * (0.35f + pointerX * 0.3f)
        for (i in -8..8) {
            canvas.drawLine(vpX, horizonY, w * 0.5f + i * w * 0.16f, h, paint)
        }
        val scroll = (t * 0.65f) % 1f
        for (j in 0..10) {
            val f = ((j + scroll) / 11f)
            val y = horizonY + (h - horizonY) * (f * f)
            paint.alpha = (40 + f * 180).toInt().coerceIn(20, 220)
            canvas.drawLine(0f, y, w, y, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawOceanWaves(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, sec: Int, paint: Paint) {
        for (layer in 0 until 5) {
            val path = Path()
            val y0 = h * (0.48f + layer * 0.09f)
            path.moveTo(0f, h)
            path.lineTo(0f, y0)
            val steps = 20
            for (s in 0..steps) {
                val x = w * s / steps
                val dy = sin(s * 0.45f + t * (1.1f + layer * 0.25f) + layer * 1.4f) * h * 0.032f
                path.lineTo(x, y0 + dy)
            }
            path.lineTo(w, h)
            path.close()
            paint.color = withAlpha(if (layer % 2 == 0) accent else sec, 70 + layer * 30)
            canvas.drawPath(path, paint)
        }
    }

    private fun drawNebula(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, sec: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 31)
        for (i in 0 until 6) {
            val cx = w * (0.2f + rng.nextFloat() * 0.6f) + sin(t * 0.4f + i) * w * 0.05f
            val cy = h * (0.2f + rng.nextFloat() * 0.6f) + cos(t * 0.35f + i) * h * 0.05f
            val r = min(w, h) * (0.22f + rng.nextFloat() * 0.22f)
            val col = if (i % 2 == 0) accent else sec
            paint.shader = RadialGradient(cx, cy, r, withAlpha(col, 110), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, r, paint)
            paint.shader = null
        }
    }

    private fun drawMatrixRain(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val cols = 20
        val rng = Random(seed)
        val colW = w / cols
        for (c in 0 until cols) {
            val speed = 0.25f + rng.nextFloat() * 0.55f
            val offset = rng.nextFloat()
            val headY = ((t * speed + offset) % 1.2f) * h
            val len = h * (0.16f + rng.nextFloat() * 0.22f)
            paint.shader = LinearGradient(
                c * colW, headY - len, c * colW, headY,
                Color.TRANSPARENT, accent, Shader.TileMode.CLAMP
            )
            canvas.drawRect(c * colW + colW * 0.25f, headY - len, c * colW + colW * 0.65f, headY, paint)
            paint.shader = null
            paint.color = Color.WHITE
            canvas.drawCircle(c * colW + colW * 0.45f, headY, (colW * 0.16f).coerceAtLeast(2f), paint)
        }
    }

    private fun drawSakura(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 77)
        paint.style = Paint.Style.FILL
        for (i in 0 until 26) {
            val x = ((rng.nextFloat() + t * (0.04f + (i % 4) * 0.015f)) % 1.1f) * w
            val y = ((rng.nextFloat() + t * (0.08f + (i % 5) * 0.02f)) % 1.1f) * h
            val r = (w / 70f).coerceIn(4f, 14f)
            paint.color = withAlpha(accent, 140 + (i % 4) * 25)
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate((t * 50f + i * 37f) % 360f)
            canvas.drawOval(-r, -r * 0.55f, r, r * 0.55f, paint)
            canvas.restore()
        }
    }

    private fun drawFireflies(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 11)
        for (i in 0 until 24) {
            val bx = rng.nextFloat() * w + sin(t * (0.8f + (i % 3) * 0.3f) + i) * w * 0.08f
            val by = rng.nextFloat() * h + cos(t * (0.7f + (i % 4) * 0.2f) + i * 2) * h * 0.07f
            val pulse = 0.35f + 0.65f * abs(sin(t * 1.9f + i * 1.7f))
            val r = min(w, h) * 0.045f * pulse
            paint.shader = RadialGradient(bx, by, r.coerceAtLeast(3f), withAlpha(accent, 210), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawCircle(bx, by, r, paint)
            paint.shader = null
        }
    }

    private fun drawAeroOrbs(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 9)
        for (i in 0 until 10) {
            val cx = w * (0.12f + rng.nextFloat() * 0.76f) + sin(t * 0.5f + i) * w * 0.04f
            val cy = h * (0.14f + rng.nextFloat() * 0.72f) + cos(t * 0.45f + i * 1.3f) * h * 0.04f
            val r = min(w, h) * (0.07f + rng.nextFloat() * 0.11f)
            paint.shader = RadialGradient(
                cx - r * 0.3f, cy - r * 0.3f, r * 1.2f,
                withAlpha(Color.WHITE, 145), withAlpha(accent, 35), Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, r, paint)
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
            paint.color = withAlpha(Color.WHITE, 95)
            canvas.drawCircle(cx, cy, r, paint)
            paint.style = Paint.Style.FILL
        }
    }

    private fun drawPlasma(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, sec: Int, paint: Paint) {
        for (i in 0 until 5) {
            val cx = w * (0.5f + 0.32f * sin(t * 0.6f + i * 1.3f))
            val cy = h * (0.5f + 0.32f * cos(t * 0.5f + i * 1.7f))
            val r = min(w, h) * (0.34f + 0.08f * sin(t + i))
            val col = if (i % 2 == 0) accent else sec
            paint.shader = RadialGradient(cx, cy, r, withAlpha(col, 130), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, r, paint)
            paint.shader = null
        }
    }

    private fun drawStarfieldWarp(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 41)
        val cx = w * 0.5f
        val cy = h * 0.5f
        paint.style = Paint.Style.STROKE
        for (i in 0 until 55) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val progress = (rng.nextFloat() + t * 0.45f) % 1f
            val r1 = progress * min(w, h) * 0.65f
            val r2 = (progress + 0.07f) * min(w, h) * 0.68f
            paint.strokeWidth = (0.8f + progress * 2.5f) * (w / 420f).coerceIn(0.6f, 2f)
            paint.color = withAlpha(if (i % 3 == 0) accent else Color.WHITE, (progress * 235).toInt())
            canvas.drawLine(cx + cos(angle) * r1, cy + sin(angle) * r1, cx + cos(angle) * r2, cy + sin(angle) * r2, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawMountainSunset(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, primary: Int, seed: Int, paint: Paint) {
        val sy = h * (0.42f + 0.02f * sin(t * 0.5f))
        val sr = min(w, h) * 0.19f
        paint.shader = RadialGradient(w * 0.5f, sy, sr * 2.1f, accent, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(w * 0.5f, sy, sr * 2.1f, paint)
        paint.shader = null
        paint.color = 0xFFFEF3C7.toInt()
        canvas.drawCircle(w * 0.5f, sy, sr * 0.55f, paint)
        drawSilhouettedMountains(canvas, w, h, seed, darken(primary, 0.55f), accent, paint)
    }

    private fun drawCrystals(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 63)
        for (i in 0 until 14) {
            val cx = rng.nextFloat() * w
            val cy = rng.nextFloat() * h
            val sz = min(w, h) * (0.06f + rng.nextFloat() * 0.09f)
            val rot = (t * 14f + i * 28f) % 360f
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(rot)
            val path = Path().apply {
                moveTo(0f, -sz)
                lineTo(sz * 0.65f, 0f)
                lineTo(0f, sz)
                lineTo(-sz * 0.65f, 0f)
                close()
            }
            paint.color = withAlpha(accent, 45 + (i % 5) * 18)
            canvas.drawPath(path, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.4f
            paint.color = withAlpha(Color.WHITE, 110)
            canvas.drawPath(path, paint)
            paint.style = Paint.Style.FILL
            canvas.restore()
        }
    }

    private fun drawRainRipples(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 88)
        paint.style = Paint.Style.STROKE
        for (i in 0 until 12) {
            val cx = rng.nextFloat() * w
            val cy = h * 0.35f + rng.nextFloat() * h * 0.6f
            val phase = (rng.nextFloat() + t * 0.55f) % 1f
            val r = phase * min(w, h) * 0.14f
            paint.strokeWidth = (2.2f * (1f - phase)).coerceAtLeast(0.8f)
            paint.color = withAlpha(accent, ((1f - phase) * 200).toInt())
            canvas.drawOval(cx - r, cy - r * 0.45f, cx + r, cy + r * 0.45f, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawSolarFlare(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, px: Float, py: Float, paint: Paint) {
        val cx = w * (0.3f + px * 0.4f)
        val cy = h * (0.25f + py * 0.3f)
        val r = min(w, h) * 0.48f
        paint.shader = RadialGradient(cx, cy, r, withAlpha(accent, 190), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null
        for (i in 1..4) {
            val fx = cx + (w * 0.5f - cx) * (i * 0.4f) + sin(t + i) * 12f
            val fy = cy + (h * 0.65f - cy) * (i * 0.4f)
            paint.color = withAlpha(accent, 45)
            canvas.drawCircle(fx, fy, r * (0.14f / i), paint)
        }
    }

    private fun drawEmeraldHills(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, primary: Int, paint: Paint) {
        for (i in 0 until 3) {
            val path = Path()
            val yBase = h * (0.58f + i * 0.12f)
            path.moveTo(0f, h)
            path.lineTo(0f, yBase)
            path.cubicTo(
                w * 0.33f, yBase - h * 0.08f + sin(t * 0.6f + i) * 10f,
                w * 0.66f, yBase + h * 0.07f - cos(t * 0.5f + i) * 10f,
                w, yBase - h * 0.03f
            )
            path.lineTo(w, h)
            path.close()
            paint.color = if (i == 2) darken(primary, 0.7f) else withAlpha(accent, 75 + i * 45)
            canvas.drawPath(path, paint)
        }
    }

    private fun drawMidnightCity(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, seed: Int, paint: Paint) {
        val rng = Random(seed + 55)
        val count = 11
        val bw = w / count
        for (i in 0 until count) {
            val bh = h * (0.22f + rng.nextFloat() * 0.28f)
            val left = i * bw
            val top = h - bh
            paint.color = 0xFF070B14.toInt()
            canvas.drawRect(left + 1f, top, left + bw - 1f, h, paint)

            // Lit windows
            val rows = 6
            val cols = 3
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (rng.nextFloat() > 0.45f) {
                        val flicker = 0.7f + 0.3f * sin(t * 1.5f + r + c + i)
                        paint.color = withAlpha(accent, (170 * flicker).toInt())
                        val wx = left + bw * (0.2f + c * 0.24f)
                        val wy = top + bh * (0.1f + r * 0.13f)
                        canvas.drawRect(wx, wy, wx + bw * 0.14f, wy + bh * 0.06f, paint)
                    }
                }
            }
        }
    }

    private fun drawArcticGlacier(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, primary: Int, seed: Int, paint: Paint) {
        drawSilhouettedMountains(canvas, w, h, seed + 17, 0xFF0C4A6E.toInt(), accent, paint)
        paint.shader = LinearGradient(0f, h * 0.75f, 0f, h, withAlpha(accent, 95), darken(primary, 0.7f), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.78f, w, h, paint)
        paint.shader = null
    }

    private fun drawGoldenDunes(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, primary: Int, paint: Paint) {
        drawEmeraldHills(canvas, w, h, t * 0.5f, accent, primary, paint)
    }

    private fun drawPrismWaves(canvas: Canvas, w: Float, h: Float, t: Float, accent: Int, sec: Int, paint: Paint) {
        val colors = intArrayOf(accent, 0xFF818CF8.toInt(), 0xFFFB7185.toInt(), sec)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = (w / 95f).coerceAtLeast(3f)
        for (i in colors.indices) {
            val path = Path()
            val y0 = h * (0.32f + i * 0.11f)
            path.moveTo(0f, y0)
            for (s in 0..20) {
                val x = w * s / 20f
                val y = y0 + sin(s * 0.45f + t * 1.1f + i * 0.9f) * h * 0.065f
                path.lineTo(x, y)
            }
            paint.color = withAlpha(colors[i], 185)
            canvas.drawPath(path, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun darken(color: Int, factor: Float): Int {
        return Color.argb(
            Color.alpha(color),
            (Color.red(color) * factor).toInt().coerceIn(0, 255),
            (Color.green(color) * factor).toInt().coerceIn(0, 255),
            (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        )
    }
}
