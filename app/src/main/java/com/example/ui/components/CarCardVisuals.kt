package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.model.BodyStyle
import com.example.game.model.MarketListing
import com.example.game.viewmodel.formatRubles
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.DefectCoral
import com.example.ui.theme.GarageNight
import com.example.ui.theme.LampAmber
import com.example.ui.theme.MarketBlue
import com.example.ui.theme.MarketBlueDark
import com.example.ui.theme.MarketInk
import com.example.ui.theme.MarketSubInk
import kotlin.random.Random

/**
 * Stylized Cel-Shaded Cartoon Car Photo Card Illustration for «Тачкито»!
 * Draws the exact silhouette of all 14 BodyStyles, custom seller yard backdrop,
 * dynamic rust blotches, comic dents, headlights, taillights, and alloy/steel wheels!
 */
@Composable
fun StylizedCarPhotoCanvas(
    listing: MarketListing,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ink = Color(0xFF141822)

        // 1. Stylized Seller Photo Backdrop Scene
        drawSellerPhotoBackdrop(listing.photoSceneId, w, h)

        val baseColor = Color(listing.bodyColorHex)
        val rustTint = Color(0xFF9E4B22)
        val rustRatio = (listing.rustPercent / 100f).coerceIn(0f, 0.85f)
        val bodyPaint = Color(
            red = baseColor.red + (rustTint.red - baseColor.red) * rustRatio * 0.42f,
            green = baseColor.green + (rustTint.green - baseColor.green) * rustRatio * 0.42f,
            blue = baseColor.blue + (rustTint.blue - baseColor.blue) * rustRatio * 0.42f,
            alpha = 1f
        )

        val groundY = h * 0.84f
        val carW = when (listing.bodyStyle) {
            BodyStyle.MICRO_HATCH -> w * 0.48f
            BodyStyle.REAR_BOX_PYRIK -> w * 0.56f
            BodyStyle.LONG_VOLGA, BodyStyle.PICKUP_TRUCK, BodyStyle.MODERN_LIFTBACK -> w * 0.72f
            else -> w * 0.64f
        }
        val leftX = (w - carW) * 0.5f
        val rightX = leftX + carW

        // Ground shadow
        drawOval(
            color = Color(0xFF0E131E).copy(alpha = 0.35f),
            topLeft = Offset(leftX - 8f, groundY - 6f),
            size = Size(carW + 16f, 16f)
        )

        val liftOffset = when (listing.bodyStyle) {
            BodyStyle.LIFTED_SUV, BodyStyle.BREAD_VAN_BUHANKA, BodyStyle.LUXURY_G_WAGON, BodyStyle.PICKUP_TRUCK -> 10f
            BodyStyle.JDM_COUPE, BodyStyle.SPORT_SEDAN_E34 -> -3f
            else -> 2f
        }
        val bodyBottomY = groundY - 16f - liftOffset

        // 2. Sculpted Body Silhouette Path per BodyStyle (facing right!)
        val bodyPath = Path()
        val windowPath = Path()
        when (listing.bodyStyle) {
            BodyStyle.REAR_BOX_PYRIK -> {
                bodyPath.moveTo(leftX + carW * 0.04f, bodyBottomY)
                bodyPath.lineTo(leftX + carW * 0.02f, bodyBottomY - h * 0.22f)
                bodyPath.lineTo(leftX + carW * 0.20f, bodyBottomY - h * 0.25f)
                bodyPath.lineTo(leftX + carW * 0.30f, bodyBottomY - h * 0.46f)
                bodyPath.lineTo(leftX + carW * 0.66f, bodyBottomY - h * 0.46f)
                bodyPath.lineTo(leftX + carW * 0.78f, bodyBottomY - h * 0.24f)
                bodyPath.lineTo(rightX - carW * 0.02f, bodyBottomY - h * 0.19f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.32f, bodyBottomY - h * 0.42f)
                windowPath.lineTo(leftX + carW * 0.64f, bodyBottomY - h * 0.42f)
                windowPath.lineTo(leftX + carW * 0.73f, bodyBottomY - h * 0.25f)
                windowPath.lineTo(leftX + carW * 0.24f, bodyBottomY - h * 0.25f)
                windowPath.close()
            }
            BodyStyle.MICRO_HATCH -> {
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX + carW * 0.03f, bodyBottomY - h * 0.50f)
                bodyPath.lineTo(leftX + carW * 0.62f, bodyBottomY - h * 0.52f)
                bodyPath.lineTo(leftX + carW * 0.78f, bodyBottomY - h * 0.26f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.20f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.10f, bodyBottomY - h * 0.46f)
                windowPath.lineTo(leftX + carW * 0.58f, bodyBottomY - h * 0.47f)
                windowPath.lineTo(leftX + carW * 0.72f, bodyBottomY - h * 0.27f)
                windowPath.lineTo(leftX + carW * 0.10f, bodyBottomY - h * 0.27f)
                windowPath.close()
            }
            BodyStyle.CARGO_VAN_KABLUK -> {
                // Iconic Kabluk: tall rear box + compact front cab!
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX, bodyBottomY - h * 0.60f)
                bodyPath.lineTo(leftX + carW * 0.52f, bodyBottomY - h * 0.60f)
                bodyPath.lineTo(leftX + carW * 0.52f, bodyBottomY - h * 0.46f)
                bodyPath.lineTo(leftX + carW * 0.70f, bodyBottomY - h * 0.46f)
                bodyPath.lineTo(leftX + carW * 0.80f, bodyBottomY - h * 0.25f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.22f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.55f, bodyBottomY - h * 0.42f)
                windowPath.lineTo(leftX + carW * 0.68f, bodyBottomY - h * 0.42f)
                windowPath.lineTo(leftX + carW * 0.76f, bodyBottomY - h * 0.26f)
                windowPath.lineTo(leftX + carW * 0.55f, bodyBottomY - h * 0.26f)
                windowPath.close()
            }
            BodyStyle.BREAD_VAN_BUHANKA -> {
                // Rounded loaf cab-over van!
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX, bodyBottomY - h * 0.54f)
                bodyPath.lineTo(leftX + carW * 0.08f, bodyBottomY - h * 0.60f)
                bodyPath.lineTo(rightX - carW * 0.10f, bodyBottomY - h * 0.60f)
                bodyPath.lineTo(rightX - carW * 0.02f, bodyBottomY - h * 0.46f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.10f, bodyBottomY - h * 0.52f)
                windowPath.lineTo(rightX - carW * 0.08f, bodyBottomY - h * 0.52f)
                windowPath.lineTo(rightX - carW * 0.05f, bodyBottomY - h * 0.31f)
                windowPath.lineTo(leftX + carW * 0.10f, bodyBottomY - h * 0.31f)
                windowPath.close()
            }
            BodyStyle.PICKUP_TRUCK -> {
                // Open truck flatbed + forward cab!
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX, bodyBottomY - h * 0.26f)
                bodyPath.lineTo(leftX + carW * 0.42f, bodyBottomY - h * 0.26f)
                bodyPath.lineTo(leftX + carW * 0.44f, bodyBottomY - h * 0.52f)
                bodyPath.lineTo(leftX + carW * 0.70f, bodyBottomY - h * 0.52f)
                bodyPath.lineTo(leftX + carW * 0.80f, bodyBottomY - h * 0.28f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.25f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.47f, bodyBottomY - h * 0.47f)
                windowPath.lineTo(leftX + carW * 0.67f, bodyBottomY - h * 0.47f)
                windowPath.lineTo(leftX + carW * 0.76f, bodyBottomY - h * 0.29f)
                windowPath.lineTo(leftX + carW * 0.47f, bodyBottomY - h * 0.29f)
                windowPath.close()
            }
            BodyStyle.LUXURY_G_WAGON -> {
                // Tall square luxury G-Wagon!
                bodyPath.moveTo(leftX + carW * 0.05f, bodyBottomY)
                bodyPath.lineTo(leftX + carW * 0.05f, bodyBottomY - h * 0.58f)
                bodyPath.lineTo(leftX + carW * 0.68f, bodyBottomY - h * 0.58f)
                bodyPath.lineTo(leftX + carW * 0.74f, bodyBottomY - h * 0.30f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.30f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.11f, bodyBottomY - h * 0.53f)
                windowPath.lineTo(leftX + carW * 0.64f, bodyBottomY - h * 0.53f)
                windowPath.lineTo(leftX + carW * 0.69f, bodyBottomY - h * 0.32f)
                windowPath.lineTo(leftX + carW * 0.11f, bodyBottomY - h * 0.32f)
                windowPath.close()
            }
            BodyStyle.LIFTED_SUV, BodyStyle.EURO_HATCH, BodyStyle.WEDGE_HATCH -> {
                val slope = if (listing.bodyStyle == BodyStyle.WEDGE_HATCH) 0.16f else 0.08f
                val roofH = if (listing.bodyStyle == BodyStyle.LIFTED_SUV) 0.52f else 0.47f
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX + carW * 0.02f, bodyBottomY - h * 0.26f)
                bodyPath.lineTo(leftX + carW * slope, bodyBottomY - h * roofH)
                bodyPath.lineTo(leftX + carW * 0.62f, bodyBottomY - h * roofH)
                bodyPath.lineTo(leftX + carW * 0.76f, bodyBottomY - h * 0.25f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.21f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * (slope + 0.04f), bodyBottomY - h * (roofH - 0.05f))
                windowPath.lineTo(leftX + carW * 0.59f, bodyBottomY - h * (roofH - 0.05f))
                windowPath.lineTo(leftX + carW * 0.71f, bodyBottomY - h * 0.26f)
                windowPath.lineTo(leftX + carW * 0.12f, bodyBottomY - h * 0.26f)
                windowPath.close()
            }
            else -> {
                // Sleek 3-box Sedan / Volga / E34 / JDM Coupe / Modern Liftback!
                val lowRoof = listing.bodyStyle == BodyStyle.JDM_COUPE || listing.bodyStyle == BodyStyle.SPORT_SEDAN_E34
                val roofH = if (lowRoof) 0.43f else 0.47f
                val rearSlopeX = if (listing.bodyStyle == BodyStyle.MODERN_LIFTBACK) 0.14f else 0.22f
                bodyPath.moveTo(leftX, bodyBottomY)
                bodyPath.lineTo(leftX, bodyBottomY - h * 0.24f)
                bodyPath.lineTo(leftX + carW * rearSlopeX, bodyBottomY - h * 0.26f)
                bodyPath.lineTo(leftX + carW * 0.30f, bodyBottomY - h * roofH)
                bodyPath.lineTo(leftX + carW * 0.64f, bodyBottomY - h * roofH)
                bodyPath.lineTo(leftX + carW * 0.78f, bodyBottomY - h * 0.24f)
                bodyPath.lineTo(rightX, bodyBottomY - h * 0.20f)
                bodyPath.lineTo(rightX, bodyBottomY)
                bodyPath.close()

                windowPath.moveTo(leftX + carW * 0.32f, bodyBottomY - h * (roofH - 0.04f))
                windowPath.lineTo(leftX + carW * 0.61f, bodyBottomY - h * (roofH - 0.04f))
                windowPath.lineTo(leftX + carW * 0.73f, bodyBottomY - h * 0.25f)
                windowPath.lineTo(leftX + carW * 0.25f, bodyBottomY - h * 0.25f)
                windowPath.close()
            }
        }

        // Fill body + soft cel-highlight top sheen + crisp comic ink outline
        drawPath(bodyPath, color = bodyPaint, style = Fill)
        drawPath(
            bodyPath,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.28f), Color.Transparent, Color.Black.copy(alpha = 0.22f))
            ),
            style = Fill
        )
        drawPath(bodyPath, color = ink, style = Stroke(width = 4.2f, join = StrokeJoin.Round, cap = StrokeCap.Round))

        // Windows + diagonal reflection streak
        drawPath(windowPath, color = Color(0xFF7FD5F2), style = Fill)
        drawPath(windowPath, color = ink, style = Stroke(width = 3f, join = StrokeJoin.Round))

        // Special visual details per BodyStyle!
        when (listing.bodyStyle) {
            BodyStyle.REAR_BOX_PYRIK -> {
                // Iconic rear "ear" air scoop!
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(leftX + carW * 0.14f, bodyBottomY - h * 0.20f),
                    size = Size(carW * 0.10f, h * 0.09f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            BodyStyle.LUXURY_G_WAGON, BodyStyle.BREAD_VAN_BUHANKA -> {
                // Rear-mounted spare tire!
                drawRoundRect(
                    color = Color(0xFF232833),
                    topLeft = Offset(leftX - 8f, bodyBottomY - h * 0.36f),
                    size = Size(13f, h * 0.24f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(leftX - 8f, bodyBottomY - h * 0.36f),
                    size = Size(13f, h * 0.24f),
                    cornerRadius = CornerRadius(5f, 5f),
                    style = Stroke(2.5f)
                )
            }
            BodyStyle.JDM_COUPE -> {
                // Sport drift spoiler on trunk!
                drawLine(ink, Offset(leftX + 10f, bodyBottomY - h * 0.24f), Offset(leftX + 4f, bodyBottomY - h * 0.36f), strokeWidth = 5f)
                drawLine(Color(0xFF1F2430), Offset(leftX - 6f, bodyBottomY - h * 0.36f), Offset(leftX + 18f, bodyBottomY - h * 0.36f), strokeWidth = 6f, cap = StrokeCap.Round)
            }
            BodyStyle.PICKUP_TRUCK -> {
                // Chrome rollbar in bed!
                drawLine(Color(0xFFE4EEF8), Offset(leftX + carW * 0.42f, bodyBottomY - h * 0.26f), Offset(leftX + carW * 0.35f, bodyBottomY - h * 0.49f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            BodyStyle.LIFTED_SUV -> {
                // Roof expedition rack + front bullbar!
                drawLine(Color(0xFF232934), Offset(leftX + carW * 0.14f, bodyBottomY - h * 0.56f), Offset(leftX + carW * 0.58f, bodyBottomY - h * 0.56f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF232934), Offset(rightX + 4f, bodyBottomY - h * 0.24f), Offset(rightX + 4f, bodyBottomY - 4f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            else -> Unit
        }

        // Dynamic Rust Spots scaled by listing.rustPercent!
        val rng = Random(listing.id.hashCode())
        val rustCount = (listing.rustPercent / 12).coerceIn(1, 8)
        for (i in 0 until rustCount) {
            val rx = leftX + carW * (0.12f + rng.nextFloat() * 0.76f)
            val ry = bodyBottomY - h * (0.04f + rng.nextFloat() * 0.17f)
            val rad = 5f + rng.nextFloat() * 8f
            drawCircle(Color(0xFF8C3B1A).copy(alpha = 0.78f), radius = rad, center = Offset(rx, ry))
            drawCircle(Color(0xFFC96024).copy(alpha = 0.55f), radius = rad * 0.55f, center = Offset(rx + 2f, ry - 1f))
        }

        // Headlight & Red Taillight
        drawRoundRect(
            color = Color(0xFFFFEE88),
            topLeft = Offset(rightX - 10f, bodyBottomY - h * 0.17f),
            size = Size(11f, h * 0.09f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFFE82B3E),
            topLeft = Offset(leftX, bodyBottomY - h * 0.18f),
            size = Size(10f, h * 0.10f),
            cornerRadius = CornerRadius(3f, 3f)
        )

        // Chunky Cartoon Wheels
        val wheelR = when (listing.bodyStyle) {
            BodyStyle.LIFTED_SUV, BodyStyle.LUXURY_G_WAGON, BodyStyle.PICKUP_TRUCK -> h * 0.175f
            BodyStyle.MICRO_HATCH -> h * 0.135f
            else -> h * 0.155f
        }
        val rearWx = leftX + carW * 0.22f
        val frontWx = leftX + carW * 0.78f
        val wy = groundY - wheelR + 1f
        for (wx in floatArrayOf(rearWx, frontWx)) {
            drawCircle(Color(0xFF1E222B), radius = wheelR, center = Offset(wx, wy))
            drawCircle(ink, radius = wheelR, center = Offset(wx, wy), style = Stroke(3.5f))
            drawCircle(Color(0xFFD2DCE8), radius = wheelR * 0.56f, center = Offset(wx, wy))
            drawCircle(ink, radius = wheelR * 0.56f, center = Offset(wx, wy), style = Stroke(2.2f))
            drawCircle(Color(0xFF3E485C), radius = wheelR * 0.18f, center = Offset(wx, wy))
        }
    }
}

private fun DrawScope.drawSellerPhotoBackdrop(sceneId: Int, w: Float, h: Float) {
    when (sceneId % 4) {
        0 -> {
            // Classic Russian Garage Co-op (Blue sky + corrugated steel boxes + asphalt)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF72B5E8), Color(0xFFBFE3FA))), size = Size(w, h * 0.68f))
            drawRect(Color(0xFF8C9AAD), topLeft = Offset(0f, h * 0.26f), size = Size(w, h * 0.42f))
            for (i in 0..3) {
                val gx = i * (w * 0.26f) + 8f
                drawRect(Color(0xFF4F6680), topLeft = Offset(gx, h * 0.34f), size = Size(w * 0.20f, h * 0.34f))
            }
            drawRect(Color(0xFF565E6B), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
        }
        1 -> {
            // Apple Orchard Backyard ("Стояла в огороде под яблоней")
            drawRect(Brush.verticalGradient(listOf(Color(0xFF85C8F2), Color(0xFFD8F3DC))), size = Size(w, h * 0.66f))
            drawCircle(Color(0xFF479A5A), radius = h * 0.42f, center = Offset(w * 0.14f, h * 0.28f))
            drawCircle(Color(0xFF3B854E), radius = h * 0.38f, center = Offset(w * 0.86f, h * 0.24f))
            drawRect(Color(0xFF5B9949), topLeft = Offset(0f, h * 0.66f), size = Size(w, h * 0.34f))
        }
        2 -> {
            // Industrial Sunset Zone ("Промзона")
            drawRect(Brush.verticalGradient(listOf(Color(0xFFF29D52), Color(0xFFFFD599))), size = Size(w, h * 0.68f))
            drawRect(Color(0xFF5A4E60), topLeft = Offset(w * 0.08f, h * 0.22f), size = Size(w * 0.26f, h * 0.46f))
            drawRect(Color(0xFF4C4354), topLeft = Offset(w * 0.68f, h * 0.30f), size = Size(w * 0.28f, h * 0.38f))
            drawRect(Color(0xFF4E5460), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
        }
        else -> {
            // Crisp Winter/Concrete Courtyard
            drawRect(Brush.verticalGradient(listOf(Color(0xFF9BB4CC), Color(0xFFDCE7F2))), size = Size(w, h * 0.66f))
            drawRect(Color(0xFFC2CFD9), topLeft = Offset(w * 0.06f, h * 0.18f), size = Size(w * 0.35f, h * 0.48f))
            drawRect(Color(0xFFB5C4D2), topLeft = Offset(w * 0.56f, h * 0.24f), size = Size(w * 0.38f, h * 0.42f))
            drawRect(Color(0xFF7B8896), topLeft = Offset(0f, h * 0.66f), size = Size(w, h * 0.34f))
        }
    }
}

/**
 * Detailed Car Inspection Card Modal («Карточка авто» в «Тачкито»)
 * Shows full illustrated photo, specs, potential restored profit, history report, and actions!
 */
@Composable
fun CarDetailInspectionDialog(
    listing: MarketListing,
    canAfford: Boolean,
    hasCarInGarage: Boolean,
    onHaggle: () -> Unit,
    onBuy: () -> Unit,
    onDismiss: () -> Unit
) {
    val estimatedProfit = (listing.estimatedRestoredValue - listing.currentOfferPrice).coerceAtLeast(15000)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(2.dp, MarketBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Big Stylized Car Photo Header
                Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
                    StylizedCarPhotoCanvas(
                        listing = listing,
                        modifier = Modifier.fillMaxWidth().height(152.dp)
                    )
                    // Russian License Plate Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, MarketInk),
                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                    ) {
                        Text(
                            text = listing.licensePlate,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                            color = MarketInk,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GarageNight.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                    ) {
                        Text(
                            text = "ТИР ${listing.tier} • ${listing.bodyStyle.shapeLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LampAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("btn_close_car_card")
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.88f)) {
                            Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MarketInk, modifier = Modifier.padding(4.dp))
                        }
                    }
                }

                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Title & Price
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${listing.carName}, ${listing.year}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = MarketInk
                            )
                            Text(
                                text = "${listing.mileageKm / 1000} тыс. км • ${listing.sellerCity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MarketSubInk
                            )
                        }
                        Text(
                            text = formatRubles(listing.currentOfferPrice),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MarketBlueDark
                        )
                    }

                    // Profit Forecast Banner!
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CashGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, CashGreenDark.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.TrendingUp, null, tint = CashGreenDark, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text("После реставрации:", style = MaterialTheme.typography.labelSmall, color = MarketSubInk)
                                    Text(
                                        text = "до ${formatRubles(listing.estimatedRestoredValue)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = CashGreenDark
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = CashGreenDark) {
                                Text(
                                    text = "Потенциал +${formatRubles(estimatedProfit)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Technical Specifications Grid
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        SpecMiniCell(Icons.Filled.Build, "Мотор", listing.engineSpec, Modifier.weight(1f))
                        SpecMiniCell(Icons.Filled.Speed, "Мощность", "${listing.horsepower} л.с.", Modifier.weight(0.85f))
                        SpecMiniCell(Icons.Filled.DirectionsCar, "Привод", listing.driveType, Modifier.weight(0.85f))
                    }

                    // Condition & Rust Diagnostics
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF4F6FA),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Verified, null, tint = MarketBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Тачкито-Отчёт перед покупкой", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MarketInk)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ржавчина кузова: ${listing.rustPercent}%", style = MaterialTheme.typography.bodySmall, color = DefectCoral)
                                Text(
                                    text = if (listing.floorHoles) "Днище: сквозные дыры!" else "Днище: крепкое",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (listing.floorHoles) CopperOrange else CashGreenDark
                                )
                            }
                            LinearProgressIndicator(
                                progress = { listing.rustPercent / 100f },
                                color = DefectCoral,
                                trackColor = Color(0xFFDCE1EA),
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp))
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, null, tint = CopperOrange, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Скрытых поломок по мотору/подвеске: ~${listing.hiddenFaultCount} узлов",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MarketSubInk
                                )
                            }
                            // Funny Classifieds Badges
                            if (listing.historyBadges.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                    listing.historyBadges.take(3).forEach { badge ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, Color(0xFFD9E0EB))
                                        ) {
                                            Text(
                                                text = badge,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MarketInk,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "Комментарий ${listing.sellerName}: «${listing.description}»",
                        style = MaterialTheme.typography.bodySmall,
                        color = MarketInk
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JuicyCartoonButton(
                            text = "Торговаться",
                            icon = Icons.Filled.ChatBubble,
                            containerColor = MarketBlue,
                            lipColor = MarketBlueDark,
                            contentColor = Color.White,
                            onClick = onHaggle,
                            modifier = Modifier.weight(1f)
                        )
                        JuicyCartoonButton(
                            text = if (hasCarInGarage) "Бокс занят" else if (canAfford) "Купить!" else "Мало ₽",
                            icon = Icons.Filled.Handshake,
                            containerColor = if (canAfford && !hasCarInGarage) CashGreen else Color(0xFFB5BDC9),
                            lipColor = if (canAfford && !hasCarInGarage) CashGreenDark else MarketSubInk,
                            contentColor = if (canAfford && !hasCarInGarage) GarageNight else Color.White,
                            enabled = canAfford && !hasCarInGarage,
                            onClick = onBuy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecMiniCell(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF4F6FA),
        border = BorderStroke(1.dp, Color(0xFFE1E6EF)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MarketBlue, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = MarketSubInk)
            }
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = MarketInk, maxLines = 1)
        }
    }
}
