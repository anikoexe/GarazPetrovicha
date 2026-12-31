package com.example.game.render3d

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * World-space 3D perspective-mapped texture descriptor.
 * Uses Android BitmapShader + per-quad 3x3 projective homography (Matrix.setPolyToPoly)
 * so every brick, floor tile, wood plank, and rust patch stays 100% locked to its 3D surface!
 */
class WorldTexture(
    val bitmap: Bitmap,
    val tileMeters: Float = 1.4f
) {
    val width: Float = bitmap.width.toFloat()
    val height: Float = bitmap.height.toFloat()
    val shader: BitmapShader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
}

/**
 * High-resolution (256x256) crisp stylized cartoon procedural textures for Grandpa's 3D Garage.
 */
class CartoonTexturePack {
    val brickWall: WorldTexture = WorldTexture(createBrickTexture(), tileMeters = 1.35f)
    val concreteFloor: WorldTexture = WorldTexture(createConcreteFloorTexture(), tileMeters = 1.6f)
    val corrugatedGate: WorldTexture = WorldTexture(createCorrugatedGateTexture(), tileMeters = 1.1f)
    val woodBench: WorldTexture = WorldTexture(createWoodGrainTexture(), tileMeters = 1.0f)
    val rustOverlay: WorldTexture = WorldTexture(createRustTexture(), tileMeters = 0.95f)
    val diamondPlate: WorldTexture = WorldTexture(createDiamondPlateTexture(), tileMeters = 0.85f)
    val carbonEngine: WorldTexture = WorldTexture(createEngineMetalTexture(), tileMeters = 0.65f)
    val comicHatch: WorldTexture = WorldTexture(createComicHatchTexture(), tileMeters = 0.75f)
    val metallicSheen: WorldTexture = WorldTexture(createMetallicSheenTexture(), tileMeters = 1.5f)
    val chameleonSheen: WorldTexture = WorldTexture(createChameleonSheenTexture(), tileMeters = 1.6f)
    val hazardStripe: WorldTexture = WorldTexture(createHazardStripeTexture(), tileMeters = 0.85f)
    val oilSlick: WorldTexture = WorldTexture(createOilSlickTexture(), tileMeters = 1.1f)
    val pegboard: WorldTexture = WorldTexture(createPegboardTexture(), tileMeters = 0.8f)

    private fun createBrickTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Clean mortar background
        c.drawColor(AndroidColor.rgb(52, 56, 68))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(101)
        val rows = 6
        val cols = 3
        val bh = h.toFloat() / rows
        val bw = w.toFloat() / cols
        for (r in 0 until rows) {
            val offsetX = if (r % 2 == 0) 0f else bw * 0.5f
            for (col in -1..cols) {
                val x = col * bw + offsetX
                val y = r * bh
                val shade = rng.nextInt(-18, 20)
                val rCol = (138 + shade).coerceIn(82, 186)
                val gCol = (74 + shade / 2).coerceIn(48, 114)
                val bCol = (62 + shade / 2).coerceIn(42, 100)
                paint.color = AndroidColor.rgb(rCol, gCol, bCol)
                c.drawRoundRect(RectF(x + 3.5f, y + 3.5f, x + bw - 3.5f, y + bh - 3.5f), 5f, 5f, paint)

                // Top bevel highlight
                paint.color = AndroidColor.argb(55, 255, 232, 200)
                c.drawRoundRect(RectF(x + 6f, y + 5f, x + bw - 6f, y + 10f), 2f, 2f, paint)
                // Bottom shadow groove
                paint.color = AndroidColor.argb(55, 20, 18, 28)
                c.drawRoundRect(RectF(x + 6f, y + bh - 9f, x + bw - 6f, y + bh - 4.5f), 2f, 2f, paint)
                // Subtle brick pore grain
                paint.color = AndroidColor.argb(26, 28, 18, 16)
                for (d in 0..2) {
                    c.drawCircle(
                        x + 12f + rng.nextFloat() * (bw - 24f),
                        y + 12f + rng.nextFloat() * (bh - 24f),
                        2.0f + rng.nextFloat() * 1.5f,
                        paint
                    )
                }
            }
        }
        return bmp
    }

    private fun createConcreteFloorTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(46, 54, 70))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // 2x2 smooth workshop epoxy/concrete tiles with crisp expansion joints
        val half = w * 0.5f
        p.color = AndroidColor.rgb(74, 86, 108)
        c.drawRoundRect(RectF(4f, 4f, half - 3f, half - 3f), 6f, 6f, p)
        c.drawRoundRect(RectF(half + 3f, half + 3f, w - 4f, h - 4f), 6f, 6f, p)
        p.color = AndroidColor.rgb(62, 72, 92)
        c.drawRoundRect(RectF(half + 3f, 4f, w - 4f, half - 3f), 6f, 6f, p)
        c.drawRoundRect(RectF(4f, half + 3f, half - 3f, h - 4f), 6f, 6f, p)

        // Subtle inner bevel highlight along tile edges
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = AndroidColor.argb(38, 220, 236, 255)
        c.drawRoundRect(RectF(6f, 6f, half - 5f, half - 5f), 4f, 4f, p)
        c.drawRoundRect(RectF(half + 5f, half + 5f, w - 6f, h - 6f), 4f, 4f, p)
        p.style = Paint.Style.FILL

        // Fine workshop concrete speckle & micro-scuffs
        val rng = Random(202)
        for (i in 0..72) {
            p.color = if (i % 4 == 0) AndroidColor.argb(46, 22, 26, 36) else AndroidColor.argb(34, 195, 212, 235)
            c.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, rng.nextFloat() * 3.5f + 1.2f, p)
        }
        return bmp
    }

    private fun createCorrugatedGateTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(74, 88, 112))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (y in 0 until h step 16) {
            p.shader = LinearGradient(
                0f, y.toFloat(), 0f, (y + 16).toFloat(),
                intArrayOf(
                    AndroidColor.rgb(122, 140, 168),
                    AndroidColor.rgb(92, 108, 134),
                    AndroidColor.rgb(44, 54, 72),
                    AndroidColor.rgb(66, 78, 100)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 16).toFloat(), p)
        }
        p.shader = null
        // Rivet rows
        p.color = AndroidColor.argb(95, 210, 226, 248)
        for (x in 16 until w step 32) {
            for (y in 8 until h step 32) {
                c.drawCircle(x.toFloat(), y.toFloat(), 2.5f, p)
            }
        }
        return bmp
    }

    private fun createWoodGrainTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(148, 96, 54))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(303)
        for (plank in 0 until 4) {
            val y = plank * 64f
            val tint = rng.nextInt(-10, 12)
            p.color = AndroidColor.rgb(168 + tint, 112 + tint / 2, 66 + tint / 2)
            c.drawRect(0f, y + 2f, w.toFloat(), y + 61f, p)
            // Plank seam
            p.color = AndroidColor.rgb(92, 54, 26)
            c.drawRect(0f, y + 61f, w.toFloat(), y + 64f, p)
            // Smooth wood grain waves
            p.color = AndroidColor.argb(42, 86, 46, 20)
            p.strokeWidth = 2.4f
            for (g in 0..4) {
                val gy = y + 10f + g * 10f
                c.drawLine(0f, gy, w.toFloat(), gy + rng.nextFloat() * 4f - 2f, p)
            }
            // Wood knot
            val kx = 40f + rng.nextFloat() * (w - 80f)
            val ky = y + 24f + rng.nextFloat() * 16f
            p.color = AndroidColor.argb(55, 80, 44, 20)
            c.drawOval(RectF(kx - 14f, ky - 5f, kx + 14f, ky + 5f), p)
        }
        return bmp
    }

    private fun createRustTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.TRANSPARENT)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(777)
        for (i in 0..56) {
            val rx = rng.nextFloat() * w
            val ry = rng.nextFloat() * h
            val rad = rng.nextFloat() * 24f + 6f
            p.color = when (i % 4) {
                0 -> AndroidColor.argb(180, 148, 58, 22)
                1 -> AndroidColor.argb(150, 194, 96, 32)
                2 -> AndroidColor.argb(162, 92, 36, 18)
                else -> AndroidColor.argb(120, 174, 78, 28)
            }
            c.drawCircle(rx, ry, rad, p)
        }
        return bmp
    }

    private fun createDiamondPlateTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(86, 98, 118))
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
        }
        for (y in 8 until h step 16) {
            for (x in 8 until w step 16) {
                val diag = ((x / 16 + y / 16) % 2 == 0)
                p.color = AndroidColor.rgb(154, 172, 198)
                if (diag) c.drawLine(x - 5f, y - 3f, x + 5f, y + 3f, p)
                else c.drawLine(x - 3f, y + 5f, x + 3f, y - 5f, p)
            }
        }
        return bmp
    }

    private fun createEngineMetalTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(108, 118, 136))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (y in 0 until h step 8) {
            p.color = if ((y / 8) % 2 == 0) AndroidColor.argb(46, 255, 255, 255) else AndroidColor.argb(46, 20, 24, 34)
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 3).toFloat(), p)
        }
        // Machined bolt heads
        p.color = AndroidColor.rgb(198, 210, 228)
        for (x in listOf(18f, 110f)) {
            for (y in listOf(18f, 64f, 110f)) {
                c.drawCircle(x, y, 5f, p)
            }
        }
        return bmp
    }

    private fun createComicHatchTexture(): Bitmap {
        val w = 96; val h = 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.TRANSPARENT)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(52, 14, 18, 28)
            strokeWidth = 2.4f
        }
        for (i in -h..w step 14) {
            c.drawLine(i.toFloat(), 0f, (i + h).toFloat(), h.toFloat(), p)
        }
        return bmp
    }

    private fun createMetallicSheenTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.argb(0, 255, 255, 255),
                AndroidColor.argb(90, 240, 250, 255),
                AndroidColor.argb(0, 255, 255, 255),
                AndroidColor.argb(52, 195, 232, 255),
                AndroidColor.argb(0, 255, 255, 255)
            ),
            null,
            Shader.TileMode.REPEAT
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = null
        // Subtle metallic sparkle flakes
        val rng = Random(515)
        p.color = AndroidColor.argb(85, 255, 255, 255)
        for (i in 0..90) {
            c.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, 1.4f, p)
        }
        return bmp
    }

    private fun createChameleonSheenTexture(): Bitmap {
        val w = 256; val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.argb(105, 44, 232, 179),
                AndroidColor.argb(115, 166, 107, 255),
                AndroidColor.argb(95, 255, 176, 32),
                AndroidColor.argb(105, 44, 232, 179)
            ),
            null,
            Shader.TileMode.REPEAT
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp
    }

    private fun createHazardStripeTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(255, 188, 34))
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(24, 28, 36)
            strokeWidth = 22f
        }
        for (i in -h..w * 2 step 48) {
            c.drawLine(i.toFloat(), 0f, (i - h).toFloat(), h.toFloat(), p)
        }
        return bmp
    }

    private fun createOilSlickTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.rgb(20, 24, 34),
                AndroidColor.rgb(52, 36, 86),
                AndroidColor.rgb(22, 74, 72),
                AndroidColor.rgb(18, 22, 30)
            ),
            null,
            Shader.TileMode.MIRROR
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp
    }

    private fun createPegboardTexture(): Bitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(58, 72, 96))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = AndroidColor.rgb(24, 30, 42)
        for (y in 8 until h step 16) {
            for (x in 8 until w step 16) {
                c.drawCircle(x.toFloat(), y.toFloat(), 2.5f, p)
            }
        }
        // Subtle metallic tool silhouettes printed on pegboard
        p.color = AndroidColor.argb(120, 200, 214, 232)
        p.strokeWidth = 4f
        p.strokeCap = Paint.Cap.ROUND
        for (i in 0..3) {
            val x = 22f + i * 28f
            c.drawLine(x, 22f, x, 92f - i * 10f, p)
            c.drawCircle(x, 20f, 6f, p)
        }
        return bmp
    }
}
