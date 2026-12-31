package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.GrandpaDialogue
import com.example.game.model.GrandpaMood
import com.example.game.model.ParticleType
import com.example.game.model.VisualBurst
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.DefectCoral
import com.example.ui.theme.GarageCard
import com.example.ui.theme.GarageCardElevated
import com.example.ui.theme.GarageNight
import com.example.ui.theme.GarageOutline
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.InkCream
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LampAmber
import com.example.ui.theme.LampAmberDark
import com.example.ui.theme.TuningViolet
import com.example.ui.theme.VaporMint
import com.example.game.viewmodel.formatRubles
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Tactile cartoon 3D-lipped plush button with bouncy spring squish on tap.
 */
@Composable
fun JuicyCartoonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LampAmber,
    lipColor: Color = LampAmberDark,
    contentColor: Color = GarageNight,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "btnScale"
    )
    val pressOffsetY = if (pressed && enabled) 3.dp else 0.dp
    val shape = RoundedCornerShape(18.dp)

    val actualBg = if (enabled) containerColor else GarageCardElevated
    val actualLip = if (enabled) lipColor else GarageSurface
    val actualContent = if (enabled) contentColor else InkMuted

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(actualLip)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffsetY)
                .defaultMinSize(minHeight = 44.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            actualBg.copy(alpha = 1f),
                            actualBg.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = if (enabled) 0.28f else 0.08f), shape)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = actualContent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = actualContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CartoonPanelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GarageCard,
    borderColor: Color = GarageOutline.copy(alpha = 0.65f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 6.dp
    ) {
        content()
    }
}

@Composable
fun TopGarageHudBar(
    rubles: Int,
    reputation: Int,
    vaporCharge: Int,
    muted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedRubles by animateIntAsState(
        targetValue = rubles,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "rublesAnim"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Animated Ruble Pill
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = GarageCard,
            border = BorderStroke(1.5.dp, CashGreen.copy(alpha = 0.65f)),
            modifier = Modifier.testTag("hud_rubles_badge")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = CashGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formatRubles(animatedRubles),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkCream
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Reputation Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GarageCard,
                border = BorderStroke(1.5.dp, LampAmber.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = LampAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$reputation",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkCream
                    )
                }
            }

            // Moonshine Vapor Pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = GarageCard,
                border = BorderStroke(1.5.dp, VaporMint.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = VaporMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "$vaporCharge%",
                        style = MaterialTheme.typography.labelMedium,
                        color = VaporMint
                    )
                }
            }

            // Mute button (full 48dp IconButton target!)
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("hud_mute_button")
            ) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (muted) "Включить звук" else "Выключить звук",
                    tint = if (muted) InkMuted else LampAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun GrandpaSpeechOverlay(
    dialogue: GrandpaDialogue,
    modifier: Modifier = Modifier
) {
    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(dialogue.shakeNonce) {
        if (dialogue.shakeNonce != 0L) {
            repeat(5) { idx ->
                shakeAnim.animateTo(if (idx % 2 == 0) 9f else -9f, tween(45))
            }
            shakeAnim.animateTo(0f, spring(dampingRatio = 0.4f))
        }
    }

    val isShocked = dialogue.mood == GrandpaMood.SHOCKED
    val isScanner = dialogue.mood == GrandpaMood.SCANNER
    val avatarRes = if (isShocked) {
        R.drawable.img_grandpa_shocked_1798734900303
    } else {
        R.drawable.img_grandpa_happy_1798734898443
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(avatarRes) else null

    val borderCol = when (dialogue.mood) {
        GrandpaMood.SHOCKED -> DefectCoral
        GrandpaMood.SCANNER -> VaporMint
        GrandpaMood.TOAST -> LampAmber
        GrandpaMood.HAPPY -> LampAmber.copy(alpha = 0.7f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeAnim.value.roundToInt(), 0) }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cartoon Grandpa Portrait Circle
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(2.5.dp, borderCol, CircleShape)
                .background(GarageCard)
        ) {
            AsyncImage(
                model = avatarRes,
                contentDescription = stringResource(R.string.cd_grandpa_avatar),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
            color = GarageNight.copy(alpha = 0.88f),
            border = BorderStroke(1.8.dp, borderCol),
            shadowElevation = 6.dp,
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (dialogue.mood) {
                            GrandpaMood.SHOCKED -> "ДЕД ПЕТРОВИЧ В ШОКЕ! #@%!"
                            GrandpaMood.SCANNER -> "ПЕРВАЧ-СКАНЕР ДЕДА"
                            GrandpaMood.TOAST -> "ДЕД ПЕТРОВИЧ • ТОСТ!"
                            GrandpaMood.HAPPY -> "Дед Петрович"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = borderCol
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dialogue.text,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 16.sp),
                    color = InkCream,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AcousticOscilloscopeBar(
    waveform: FloatArray,
    running: Boolean,
    rpm: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp),
        shape = RoundedCornerShape(14.dp),
        color = GarageNight.copy(alpha = 0.9f),
        border = BorderStroke(1.2.dp, if (running) VaporMint.copy(alpha = 0.6f) else GarageOutline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
                val midY = size.height / 2f
                val path = Path()
                if (waveform.isNotEmpty()) {
                    val step = size.width / (waveform.size - 1).coerceAtLeast(1)
                    for (i in waveform.indices) {
                        val x = i * step
                        val amp = if (running) waveform[i] * (size.height * 0.44f) else 0f
                        val y = (midY - amp).coerceIn(2f, size.height - 2f)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = if (running) VaporMint else InkMuted.copy(alpha = 0.35f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = if (running) "${rpm.toInt()} RPM • СЛУШАЙ ЗВУК" else "МОТОР ЗАГЛУШЕН",
                style = MaterialTheme.typography.labelSmall,
                color = if (running) LampAmber else InkMuted,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
            )
        }
    }
}

private data class ParticleSeed(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun DopamineParticleOverlay(
    burst: VisualBurst?,
    modifier: Modifier = Modifier
) {
    if (burst == null) return
    val progress = remember(burst.id) { Animatable(0f) }
    val seeds = remember(burst.id) {
        val rng = Random(burst.id)
        val palette = when (burst.type) {
            ParticleType.GRIND_SPARKS -> listOf(LampAmber, CopperOrange, Color(0xFFFFF2B2))
            ParticleType.WELD_ARCS -> listOf(Color(0xFF7CE8FF), Color.White, Color(0xFF2EA8FF))
            ParticleType.PAINT_MIST -> listOf(TuningViolet, VaporMint, LampAmber, DefectCoral)
            ParticleType.POLISH_STARS -> listOf(LampAmber, Color.White, Color(0xFFFFEA85))
            ParticleType.VAPOR_MINT -> listOf(VaporMint, Color(0xFF8CFFDF), Color(0xFF1DB88B))
            ParticleType.BOLT_POP -> listOf(InkCream, LampAmber, Color(0xFF9EB0CC))
            ParticleType.CASH_COINS -> listOf(CashGreen, LampAmber, Color(0xFFFFE066))
            ParticleType.CONFETTI -> listOf(LampAmber, VaporMint, DefectCoral, TuningViolet, CashGreen)
        }
        List(28) {
            ParticleSeed(
                angle = rng.nextFloat() * (2f * PI.toFloat()),
                speed = 90f + rng.nextFloat() * 260f,
                radius = 5f + rng.nextFloat() * 9f,
                color = palette[it % palette.size]
            )
        }
    }

    LaunchedEffect(burst.id) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    if (p >= 0.99f) return

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.36f
            val alpha = (1f - p).coerceIn(0f, 1f)
            for (s in seeds) {
                val dist = s.speed * p * density
                val x = cx + cos(s.angle) * dist
                val y = cy + sin(s.angle) * dist + (p * p * 120f * density)
                drawCircle(
                    color = s.color.copy(alpha = alpha),
                    radius = s.radius * (1f - p * 0.45f) * (density / 2.2f),
                    center = Offset(x, y)
                )
            }
        }
        if (burst.label != null) {
            val rise = (-60f * p).dp
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 155.dp)
                    .offset(y = rise)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GarageNight.copy(alpha = (1f - p) * 0.92f),
                    border = BorderStroke(2.dp, LampAmber.copy(alpha = 1f - p))
                ) {
                    Text(
                        text = burst.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = LampAmber.copy(alpha = 1f - p),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
