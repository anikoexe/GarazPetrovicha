package com.example.game.render3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

/**
 * Rich procedural cartoon textures & surface shader brushes for Grandpa's 3D Garage:
 * brick walls, tiled epoxy/concrete floor, corrugated gate, wooden workbench,
 * flaking rust patches, diamond plate, machined engine metal, comic cel cross-hatching,
 * iridescent metallic sheen, hazard yellow-black warning stripes, and oil spill gloss!
 */
class CartoonTexturePack {
    val brickWallBrush: ShaderBrush = createBrickTexture().toRepeatedBrush()
    val concreteFloorBrush: ShaderBrush = createConcreteFloorTexture().toRepeatedBrush()
    val corrugatedGateBrush: ShaderBrush = createCorrugatedGateTexture().toRepeatedBrush()
    val woodBenchBrush: ShaderBrush = createWoodGrainTexture().toRepeatedBrush()
    val rustOverlayBrush: ShaderBrush = createRustTexture().toRepeatedBrush()
    val diamondPlateBrush: ShaderBrush = createDiamondPlateTexture().toRepeatedBrush()
    val carbonEngineBrush: ShaderBrush = createEngineMetalTexture().toRepeatedBrush()
    val comicHatchBrush: ShaderBrush = createComicHatchTexture().toRepeatedBrush()
    val metallicSheenBrush: ShaderBrush = createMetallicSheenTexture().toRepeatedBrush()
    val chameleonSheenBrush: ShaderBrush = createChameleonSheenTexture().toRepeatedBrush()
    val hazardStripeBrush: ShaderBrush = createHazardStripeTexture().toRepeatedBrush()
    val oilSlickBrush: ShaderBrush = createOilSlickTexture().toRepeatedBrush()

    private fun ImageBitmap.toRepeatedBrush(): ShaderBrush =
        ShaderBrush(ImageShader(this, TileMode.Repeated, TileMode.Repeated))

    private fun createBrickTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(40, 44, 56))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(101)
        val rows = 4
        val cols = 2
        val bh = h / rows
        val bw = w / cols
        for (r in 0 until rows) {
            val offsetX = if (r % 2 == 0) 0 else bw / 2
            for (col in -1..cols) {
                val x = col * bw + offsetX
                val y = r * bh
                val shade = rng.nextInt(-16, 18)
                paint.color = AndroidColor.rgb(
                    (124 + shade).coerceIn(72, 168),
                    (66 + shade / 2).coerceIn(42, 102),
                    (58 + shade / 2).coerceIn(38, 94)
                )
                c.drawRoundRect(RectF(x + 3f, y + 3f, x + bw - 3f, y + bh - 3f), 5f, 5f, paint)
                paint.color = AndroidColor.argb(42, 255, 224, 184)
                c.drawRect(x + 6f, y + 5f, x + bw - 6f, y + 9f, paint)
                paint.color = AndroidColor.argb(38, 22, 18, 28)
                c.drawRect(x + 6f, y + bh - 7f, x + bw - 6f, y + bh - 4f, paint)
            }
        }
        return bmp.asImageBitmap()
    }

    private fun createConcreteFloorTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(52, 60, 76))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = AndroidColor.rgb(62, 72, 92)
        c.drawRect(2f, 2f, 62f, 62f, p)
        c.drawRect(66f, 66f, 126f, 126f, p)
        p.color = AndroidColor.rgb(46, 54, 70)
        c.drawRect(66f, 2f, 126f, 62f, p)
        c.drawRect(2f, 66f, 62f, 126f, p)
        val rng = Random(202)
        for (i in 0..28) {
            p.color = if (i % 5 == 0) AndroidColor.argb(58, 20, 24, 34) else AndroidColor.argb(36, 175, 190, 215)
            c.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, rng.nextFloat() * 4f + 1.5f, p)
        }
        return bmp.asImageBitmap()
    }

    private fun createCorrugatedGateTexture(): ImageBitmap {
        val w = 64; val h = 64
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(74, 88, 112))
        val p = Paint()
        for (y in 0 until h step 16) {
            p.color = AndroidColor.rgb(104, 122, 148)
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 6).toFloat(), p)
            p.color = AndroidColor.rgb(48, 58, 78)
            c.drawRect(0f, (y + 11).toFloat(), w.toFloat(), (y + 16).toFloat(), p)
        }
        return bmp.asImageBitmap()
    }

    private fun createWoodGrainTexture(): ImageBitmap {
        val w = 96; val h = 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(142, 92, 52))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (y in 0 until h step 24) {
            p.color = AndroidColor.rgb(164, 110, 66)
            c.drawRect(0f, y + 2f, w.toFloat(), y + 21f, p)
            p.color = AndroidColor.rgb(102, 62, 32)
            c.drawRect(0f, y + 21f, w.toFloat(), y + 24f, p)
            p.color = AndroidColor.argb(48, 78, 42, 18)
            c.drawRect(8f, y + 9f, 76f, y + 12f, p)
        }
        return bmp.asImageBitmap()
    }

    private fun createRustTexture(): ImageBitmap {
        val w = 96; val h = 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.TRANSPARENT)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(777)
        for (i in 0..32) {
            val rx = rng.nextFloat() * w
            val ry = rng.nextFloat() * h
            val rad = rng.nextFloat() * 14f + 4f
            p.color = when (i % 3) {
                0 -> AndroidColor.argb(182, 144, 56, 20)
                1 -> AndroidColor.argb(156, 188, 92, 30)
                else -> AndroidColor.argb(150, 86, 34, 16)
            }
            c.drawCircle(rx, ry, rad, p)
        }
        return bmp.asImageBitmap()
    }

    private fun createDiamondPlateTexture(): ImageBitmap {
        val w = 64; val h = 64
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(86, 98, 118))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = AndroidColor.rgb(138, 154, 178)
        p.strokeWidth = 3f
        for (y in 8 until h step 16) {
            for (x in 8 until w step 16) {
                c.drawLine(x - 4f, y - 2f, x + 4f, y + 2f, p)
            }
        }
        return bmp.asImageBitmap()
    }

    private fun createEngineMetalTexture(): ImageBitmap {
        val w = 64; val h = 64
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(104, 114, 132))
        val p = Paint()
        for (y in 0 until h step 8) {
            p.color = if ((y / 8) % 2 == 0) AndroidColor.argb(36, 255, 255, 255) else AndroidColor.argb(40, 20, 24, 34)
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 3).toFloat(), p)
        }
        return bmp.asImageBitmap()
    }

    private fun createComicHatchTexture(): ImageBitmap {
        val w = 48; val h = 48
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.TRANSPARENT)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(54, 16, 20, 32)
            strokeWidth = 2.2f
        }
        for (i in -h..w step 12) {
            c.drawLine(i.toFloat(), 0f, (i + h).toFloat(), h.toFloat(), p)
        }
        return bmp.asImageBitmap()
    }

    private fun createMetallicSheenTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.argb(0, 255, 255, 255),
                AndroidColor.argb(95, 235, 248, 255),
                AndroidColor.argb(0, 255, 255, 255),
                AndroidColor.argb(55, 195, 228, 255),
                AndroidColor.argb(0, 255, 255, 255)
            ),
            null,
            Shader.TileMode.REPEAT
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp.asImageBitmap()
    }

    private fun createChameleonSheenTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.argb(95, 44, 232, 179),
                AndroidColor.argb(105, 166, 107, 255),
                AndroidColor.argb(85, 255, 176, 32),
                AndroidColor.argb(95, 44, 232, 179)
            ),
            null,
            Shader.TileMode.REPEAT
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp.asImageBitmap()
    }

    private fun createHazardStripeTexture(): ImageBitmap {
        val w = 64; val h = 64
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(255, 184, 34))
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(24, 28, 36)
            strokeWidth = 14f
        }
        for (i in -h..w * 2 step 32) {
            c.drawLine(i.toFloat(), 0f, (i - h).toFloat(), h.toFloat(), p)
        }
        return bmp.asImageBitmap()
    }

    private fun createOilSlickTexture(): ImageBitmap {
        val w = 96; val h = 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                AndroidColor.rgb(22, 26, 36),
                AndroidColor.rgb(46, 36, 72),
                AndroidColor.rgb(24, 62, 64),
                AndroidColor.rgb(18, 22, 30)
            ),
            null,
            Shader.TileMode.MIRROR
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp.asImageBitmap()
    }
}
