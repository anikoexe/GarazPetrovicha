package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.model.ActiveGarageHazard
import com.example.game.model.ActiveRepairMiniGame
import com.example.game.model.GarageHazardType
import com.example.game.model.RepairMiniGameMode
import com.example.game.viewmodel.formatRubles
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.CopperOrangeDark
import com.example.ui.theme.DefectCoral
import com.example.ui.theme.DefectCoralDark
import com.example.ui.theme.GarageCard
import com.example.ui.theme.GarageCardElevated
import com.example.ui.theme.GarageNight
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.InkCream
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LampAmber
import com.example.ui.theme.LampAmberDark
import com.example.ui.theme.TuningViolet
import com.example.ui.theme.VaporMint
import com.example.ui.theme.VaporMintDark
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Urgent pulsing HUD Banner for Dynamic Garage Interferences ("Помехи" & Hazards!):
 * Power Outage, Oil Spill, Still Overpressure, Radio Scanner Static, Seized Bolt.
 */
@Composable
fun ActiveHazardAlertBanner(
    hazard: ActiveGarageHazard,
    onFixTap: () -> Unit,
    onGoTo3D: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(hazard.type.accentHex)
    val icon = when (hazard.type) {
        GarageHazardType.POWER_OUTAGE -> Icons.Filled.Bolt
        GarageHazardType.STILL_OVERPRESSURE -> Icons.Filled.LocalFireDepartment
        GarageHazardType.SCANNER_STATIC -> Icons.Filled.GraphicEq
        else -> Icons.Filled.Warning
    }
    val doneFraction = 1f - (hazard.remainingClicks.toFloat() / hazard.maxClicks.coerceAtLeast(1))

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GarageNight.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, accent),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .testTag("hazard_alert_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "ПОМЕХА: ${hazard.type.title}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = accent
                        )
                        Text(
                            text = hazard.type.shortAlert,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = InkCream,
                            maxLines = 2
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onFixTap)
                        .testTag("btn_fix_hazard_quick")
                ) {
                    Text(
                        text = "${hazard.type.fixButtonText} (${hazard.remainingClicks})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                        color = GarageNight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { doneFraction.coerceIn(0.08f, 1f) },
                    color = accent,
                    trackColor = GarageCard,
                    modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(6.dp))
                )
                Text(
                    text = "+${formatRubles(hazard.type.rewardRubles)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    color = CashGreen
                )
                if (hazard.type == GarageHazardType.POWER_OUTAGE ||
                    hazard.type == GarageHazardType.OIL_SPILL ||
                    hazard.type == GarageHazardType.STILL_OVERPRESSURE
                ) {
                    Text(
                        text = "Подойти ›",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = VaporMint,
                        modifier = Modifier.clickable(onClick = onGoTo3D)
                    )
                }
            }
        }
    }
}

/**
 * Tactile Skill-Based Repair Micro-Games Dialog:
 * - TORQUE_WRENCH: Spinning Timing Ring with Seized Bolt WD-40 Jam interference!
 * - WELD_OR_GRIND: Pulsing Thermal Fusion Bar without overheating metal!
 * - ENGINE_TUNER: Live Neon Sine-Wave Carburetor Resonance Tuner!
 */
@Composable
fun RepairMiniGameOverlayDialog(
    miniGame: ActiveRepairMiniGame,
    comboCount: Int,
    onResultTap: (perfect: Boolean) -> Unit,
    onClearSeizedJam: () -> Unit,
    onTunerLocked: () -> Unit,
    onDismiss: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "minigame")
    val ringAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (miniGame.mode == RepairMiniGameMode.TORQUE_WRENCH) 1350 else 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAngle"
    )
    val heatCursor by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heatCursor"
    )

    // For Engine Tuner mode: target pitch in 0.25..0.82
    val targetPitch = remember(miniGame.id) { 0.30f + ((miniGame.id % 50L).toFloat() / 100f) }
    var userPitch by remember(miniGame.id) { mutableFloatStateOf(0.12f) }
    var lastFeedback by remember(miniGame.id) { mutableStateOf("Попади в зелёную зону для комбо!") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = GarageSurface,
            border = BorderStroke(2.2.dp, if (miniGame.seizedBoltJam) DefectCoral else LampAmber),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = miniGame.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = LampAmber
                        )
                        Text(
                            text = miniGame.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    if (comboCount > 1) {
                        Surface(shape = RoundedCornerShape(10.dp), color = CashGreen) {
                            Text(
                                text = "COMBO ×$comboCount",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = GarageNight,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                    }
                }

                // Progress Dots / Bar
                if (miniGame.mode != RepairMiniGameMode.ENGINE_TUNER) {
                    LinearProgressIndicator(
                        progress = { (miniGame.currentHits.toFloat() / miniGame.requiredHits.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = CashGreen,
                        trackColor = GarageCard,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = "Прогресс: ${miniGame.currentHits} / ${miniGame.requiredHits} • $lastFeedback",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (miniGame.seizedBoltJam) DefectCoral else VaporMint
                    )
                }

                // Mode-Specific Interactive Canvas!
                when {
                    miniGame.seizedBoltJam -> {
                        // INTERFERENCE: Seized Rusted Bolt Jam!
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DefectCoral.copy(alpha = 0.16f),
                            border = BorderStroke(1.8.dp, DefectCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Warning, null, tint = DefectCoral, modifier = Modifier.size(38.dp))
                                Text(
                                    text = "ПОМЕХА! БОЛТ ПРИКИПЕЛ НАМЕРТВО!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                    color = DefectCoral
                                )
                                Text(
                                    text = "Ржавчина заклинила резьбу — залей жидким ключом WD-40!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkCream
                                )
                                JuicyCartoonButton(
                                    text = "ПШИКНУТЬ WD-40 И СОРВАТЬ!",
                                    icon = Icons.Filled.AutoAwesome,
                                    containerColor = VaporMint,
                                    lipColor = VaporMintDark,
                                    contentColor = GarageNight,
                                    onClick = {
                                        lastFeedback = "Отмокло! Крути дальше!"
                                        onClearSeizedJam()
                                    },
                                    testTag = "btn_minigame_wd40",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    miniGame.mode == RepairMiniGameMode.TORQUE_WRENCH -> {
                        // Spinning Torque Ring Canvas!
                        Box(
                            modifier = Modifier.size(168.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(164.dp)) {
                                val r = size.minDimension * 0.42f
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val topLeft = Offset(center.x - r, center.y - r)
                                val arcSize = Size(r * 2f, r * 2f)

                                // Base ring
                                drawArc(GarageCardElevated, 0f, 360f, false, topLeft, arcSize, style = Stroke(24f))
                                // Green sweet spot (top 230..310 deg)
                                drawArc(CashGreen, 230f, 80f, false, topLeft, arcSize, style = Stroke(24f, cap = StrokeCap.Round))
                                // Gold PERFECT core (256..284 deg)
                                drawArc(LampAmber, 256f, 28f, false, topLeft, arcSize, style = Stroke(26f, cap = StrokeCap.Round))

                                // Spinning Needle
                                val rad = (ringAngle - 90f) * (PI.toFloat() / 180f)
                                val tip = Offset(center.x + cos(rad) * (r + 14f), center.y + sin(rad) * (r + 14f))
                                drawLine(Color.White, center, tip, strokeWidth = 9f, cap = StrokeCap.Round)
                                drawCircle(LampAmber, radius = 14f, center = center)
                                drawCircle(GarageNight, radius = 6f, center = center)
                            }
                            Text(
                                text = "ГАЙКА",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = InkMuted,
                                modifier = Modifier.padding(top = 68.dp)
                            )
                        }

                        JuicyCartoonButton(
                            text = "КРУТИТЬ ГАЙКОВЁРТОМ!",
                            icon = Icons.Filled.Build,
                            containerColor = LampAmber,
                            lipColor = LampAmberDark,
                            contentColor = GarageNight,
                            onClick = {
                                // Sweet zone is near top (ringAngle around 320..360 or 0..40)
                                val distFromTop = minOf(abs(ringAngle - 0f), abs(ringAngle - 360f))
                                val hit = distFromTop <= 44f
                                lastFeedback = if (hit) "ИДЕАЛЬНО! Момент в точку!" else "Сорвалась грань — осторожнее!"
                                onResultTap(hit)
                            },
                            testTag = "btn_minigame_torque",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    miniGame.mode == RepairMiniGameMode.WELD_OR_GRIND -> {
                        // Pulsing Thermal Seam / Grinding Precision Bar!
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            // Track
                            drawRoundRect(GarageCard, Offset(0f, 14f), Size(w, 34f), CornerRadius(16f, 16f))
                            // Red overheat edges
                            drawRoundRect(DefectCoral.copy(alpha = 0.5f), Offset(0f, 14f), Size(w * 0.22f, 34f), CornerRadius(16f, 16f))
                            drawRoundRect(DefectCoral.copy(alpha = 0.5f), Offset(w * 0.78f, 14f), Size(w * 0.22f, 34f), CornerRadius(16f, 16f))
                            // Sweet cyan/green weld zone (0.34..0.66)
                            drawRoundRect(VaporMint, Offset(w * 0.34f, 14f), Size(w * 0.32f, 34f), CornerRadius(10f, 10f))
                            // Gold ideal core (0.44..0.56)
                            drawRoundRect(LampAmber, Offset(w * 0.44f, 12f), Size(w * 0.12f, 38f), CornerRadius(8f, 8f))

                            // Moving spark cursor
                            val cx = w * heatCursor
                            drawLine(Color.White, Offset(cx, 4f), Offset(cx, h - 4f), strokeWidth = 8f, cap = StrokeCap.Round)
                            drawCircle(Color(0xFF66E5FF), radius = 10f, center = Offset(cx, h * 0.5f))
                        }

                        JuicyCartoonButton(
                            text = "ДАТЬ ИСКРУ / ПОЛОЖИТЬ ШОВ!",
                            icon = Icons.Filled.Construction,
                            containerColor = CopperOrange,
                            lipColor = CopperOrangeDark,
                            contentColor = InkCream,
                            onClick = {
                                val hit = heatCursor in 0.32f..0.68f
                                lastFeedback = if (hit) "ШОВ КАК С ЗАВОДА!" else "Перегрев! Держи дугу в центре!"
                                onResultTap(hit)
                            },
                            testTag = "btn_minigame_weld",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    miniGame.mode == RepairMiniGameMode.ENGINE_TUNER -> {
                        val diff = abs(userPitch - targetPitch)
                        val inSync = diff < 0.055f
                        // Live Dual Neon Wave Alignment Oscilloscope!
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val mid = h * 0.5f
                            drawRoundRect(GarageNight, Offset.Zero, size, CornerRadius(16f, 16f))

                            val targetPath = Path()
                            val userPath = Path()
                            val steps = 64
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val x = t * w
                                val ty = mid + sin(t * 2f * PI.toFloat() * (2.5f + targetPitch * 5f)) * (h * 0.32f)
                                val uy = mid + sin(t * 2f * PI.toFloat() * (2.5f + userPitch * 5f) + ringAngle * 0.05f) * (h * 0.32f)
                                if (i == 0) {
                                    targetPath.moveTo(x, ty)
                                    userPath.moveTo(x, uy)
                                } else {
                                    targetPath.lineTo(x, ty)
                                    userPath.lineTo(x, uy)
                                }
                            }
                            drawPath(targetPath, color = VaporMint.copy(alpha = 0.45f), style = Stroke(6f, cap = StrokeCap.Round))
                            drawPath(
                                userPath,
                                color = if (inSync) CashGreen else DefectCoral,
                                style = Stroke(5f, cap = StrokeCap.Round)
                            )
                        }

                        Text(
                            text = if (inSync) "РЕЗОНАНС 100%! ЗАФИКСИРУЙ ЗАЖИГАНИЕ!" else "Подгони красную волну под зелёный эталон!",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (inSync) CashGreen else LampAmber
                        )

                        Slider(
                            value = userPitch,
                            onValueChange = { userPitch = it },
                            valueRange = 0.05f..0.95f,
                            colors = SliderDefaults.colors(
                                thumbColor = if (inSync) CashGreen else LampAmber,
                                activeTrackColor = if (inSync) CashGreen else TuningViolet
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        JuicyCartoonButton(
                            text = if (inSync) "ЗАФИКСИРОВАТЬ (+2 500 ₽ БОНУС!)" else "Подстрой волну точнее...",
                            icon = Icons.Filled.GraphicEq,
                            containerColor = if (inSync) CashGreen else GarageCardElevated,
                            lipColor = if (inSync) CashGreenDark else GarageSurface,
                            contentColor = if (inSync) GarageNight else InkMuted,
                            enabled = inSync,
                            onClick = onTunerLocked,
                            testTag = "btn_minigame_tuner_lock",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
