package com.example.game.render3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

/**
 * Custom procedurally generated cartoon textures for Grandpa's 3D Garage:
 * brick walls, tiled concrete floor, corrugated roll-up gate, wood workbench,
 * rusted flaking metal, glossy brushed paint, and checkered workshop mats.
 */
class CartoonTexturePack {
    val brickWallBrush: ShaderBrush = createBrickTexture().toRepeatedBrush()
    val concreteFloorBrush: ShaderBrush = createConcreteFloorTexture().toRepeatedBrush()
    val corrugatedGateBrush: ShaderBrush = createCorrugatedGateTexture().toRepeatedBrush()
    val woodBenchBrush: ShaderBrush = createWoodGrainTexture().toRepeatedBrush()
    val rustOverlayBrush: ShaderBrush = createRustTexture().toRepeatedBrush()
    val diamondPlateBrush: ShaderBrush = createDiamondPlateTexture().toRepeatedBrush()
    val carbonEngineBrush: ShaderBrush = createEngineMetalTexture().toRepeatedBrush()

    private fun ImageBitmap.toRepeatedBrush(): ShaderBrush =
        ShaderBrush(ImageShader(this, TileMode.Repeated, TileMode.Repeated))

    private fun createBrickTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        // Warm cozy cartoon brick mortar
        c.drawColor(AndroidColor.rgb(44, 48, 60))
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
                val shade = rng.nextInt(-14, 16)
                paint.color = AndroidColor.rgb(
                    (118 + shade).coerceIn(70, 160),
                    (64 + shade / 2).coerceIn(40, 100),
                    (58 + shade / 2).coerceIn(38, 92)
                )
                c.drawRoundRect(RectF(x + 3f, y + 3f, x + bw - 3f, y + bh - 3f), 5f, 5f, paint)
                // Soft cartoon top highlight on brick
                paint.color = AndroidColor.argb(38, 255, 220, 180)
                c.drawRect(x + 6f, y + 5f, x + bw - 6f, y + 9f, paint)
            }
        }
        return bmp.asImageBitmap()
    }

    private fun createConcreteFloorTexture(): ImageBitmap {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AndroidColor.rgb(54, 62, 78))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Subtle workshop tile grid
        p.color = AndroidColor.rgb(62, 71, 90)
        c.drawRect(2f, 2f, 62f, 62f, p)
        c.drawRect(66f, 66f, 126f, 126f, p)
        p.color = AndroidColor.rgb(48, 56, 72)
        c.drawRect(66f, 2f, 126f, 62f, p)
        c.drawRect(2f, 66f, 62f, 126f, p)
        // Cartoon oil flecks & concrete speckles
        val rng = Random(202)
        for (i in 0..24) {
            p.color = if (i % 5 == 0) AndroidColor.argb(55, 24, 28, 36) else AndroidColor.argb(35, 165, 180, 205)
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
            p.color = AndroidColor.rgb(98, 114, 140)
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 6).toFloat(), p)
            p.color = AndroidColor.rgb(52, 62, 82)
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
            p.color = AndroidColor.rgb(162, 108, 64)
            c.drawRect(0f, y + 2f, w.toFloat(), y + 21f, p)
            p.color = AndroidColor.rgb(104, 64, 34)
            c.drawRect(0f, y + 21f, w.toFloat(), y + 24f, p)
            p.color = AndroidColor.argb(45, 78, 42, 18)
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
        for (i in 0..28) {
            val rx = rng.nextFloat() * w
            val ry = rng.nextFloat() * h
            val rad = rng.nextFloat() * 14f + 4f
            p.color = when (i % 3) {
                0 -> AndroidColor.argb(175, 138, 56, 22)
                1 -> AndroidColor.argb(150, 178, 86, 30)
                else -> AndroidColor.argb(140, 88, 36, 18)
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
        p.color = AndroidColor.rgb(132, 148, 172)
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
            p.color = if ((y / 8) % 2 == 0) AndroidColor.argb(30, 255, 255, 255) else AndroidColor.argb(35, 20, 24, 34)
            c.drawRect(0f, y.toFloat(), w.toFloat(), (y + 3).toFloat(), p)
        }
        return bmp.asImageBitmap()
    }
}
