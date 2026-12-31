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
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.GrandpaDialogue
import com.example.game.model.GrandpaMood
import com.example.game.model.ParticleType
import com.example.game.model.VisualBurst
import com.example.game.viewmodel.formatRubles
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Bold comic-book ink outline used across all stylized cartoon UI controls. */
val ComicInk = Color(0xFF181122)

/**
 * Tactile stylized cartoon 3D-lipped plush button with thick comic ink border,
 * glossy top highlight pill, and bouncy spring squish on tap.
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
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMediumLow),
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
            .border(2.4.dp, ComicInk, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffsetY)
                .defaultMinSize(minHeight = 44.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            actualBg,
                            actualBg.copy(alpha = 0.88f)
                        )
                    )
                )
                .border(1.4.dp, Color.White.copy(alpha = if (enabled) 0.34f else 0.08f), shape)
        ) {
            // Glossy cartoon top specular bar
            if (enabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.86f)
                        .padding(top = 3.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.28f))
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = actualContent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = actualContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Stylized cartoon HUD capsule with thick ComicInk contour, inner color accent rim,
 * and subtle 3D bottom lip.
 */
@Composable
fun CartoonHudPill(
    accent: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = GarageNight.copy(alpha = 0.90f),
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickModifier = if (onClick != null) {
        Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(ComicInk)
            .border(2.2.dp, ComicInk, shape)
            .then(clickModifier)
            .padding(bottom = 2.5.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(containerColor)
                .border(1.5.dp, accent.copy(alpha = 0.85f), shape)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(0.76f)
                    .padding(top = 2.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
            )
            Row(
                modifier = Modifier.padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                content = content
            )
        }
    }
}

/**
 * Compact 48x48dp stylized cartoon rounded-square icon button (Menu, Settings, Quick-Walk).
 */
@Composable
fun CartoonRoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    badge: String? = null,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "roundIconScale"
    )
    val shape = RoundedCornerShape(15.dp)
    val faceColor = if (active) accent else GarageCard.copy(alpha = 0.94f)
    val iconColor = if (active) ComicInk else accent

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(ComicInk)
                .border(2.2.dp, ComicInk, shape)
                .padding(bottom = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = if (pressed) 2.dp else 0.dp)
                    .clip(shape)
                    .background(faceColor)
                    .border(1.5.dp, if (active) Color.White.copy(alpha = 0.55f) else accent.copy(alpha = 0.8f), shape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.70f)
                        .padding(top = 2.5.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (active) 0.34f else 0.14f))
                )
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
                    .border(1.6.dp, ComicInk, RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Black),
                    color = ComicInk,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Chunky stylized cartoon action button for the slim right gameplay strip.
 * Guarantees >= 48dp touch target, spring press bounce, glossy highlight, and comic ink contour.
 */
@Composable
fun CartoonIconActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    filled: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMediumLow),
        label = "dockBtnScale"
    )
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (filled) accent else GarageCard.copy(alpha = 0.94f)
    val iconTint = if (filled) ComicInk else accent
    val labelColor = if (filled) ComicInk else InkCream

    Box(
        modifier = modifier
            .testTag(testTag)
            .scale(scale)
            .size(width = 58.dp, height = 50.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(ComicInk)
                .border(2.2.dp, ComicInk, shape)
                .padding(bottom = 3.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = if (pressed) 2.5.dp else 0.dp)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            listOf(bgColor, bgColor.copy(alpha = 0.88f))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (filled) Color.White.copy(alpha = 0.48f) else accent.copy(alpha = 0.82f),
                        shape = shape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Glossy top shine pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.72f)
                        .padding(top = 2.5.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (filled) 0.34f else 0.14f))
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 2.dp, start = 2.dp, end = 2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.8.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 10.sp
                        ),
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (filled) Color.White else accent)
                    .border(1.6.dp, ComicInk, RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.8.sp, fontWeight = FontWeight.Black),
                    color = ComicInk,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CartoonPanelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GarageCard,
    borderColor: Color = GarageOutline.copy(alpha = 0.72f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.border(2.2.dp, ComicInk, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.6.dp, borderColor),
        shadowElevation = 8.dp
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
        CartoonHudPill(
            accent = CashGreen,
            modifier = Modifier.testTag("hud_rubles_badge")
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = null,
                tint = CashGreen,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = formatRubles(animatedRubles),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                color = InkCream
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CartoonHudPill(accent = LampAmber) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = LampAmber,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$reputation",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkCream
                )
            }

            CartoonHudPill(accent = VaporMint) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = VaporMint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$vaporCharge%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = VaporMint
                )
            }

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

/**
 * Compact comic-book Grandpa speech bubble (never blocks the center 3D garage!).
 */
@Composable
fun GrandpaSpeechOverlay(
    dialogue: GrandpaDialogue,
    modifier: Modifier = Modifier
) {
    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(dialogue.shakeNonce) {
        if (dialogue.shakeNonce != 0L) {
            repeat(5) { idx ->
                shakeAnim.animateTo(if (idx % 2 == 0) 8f else -8f, tween(42))
            }
            shakeAnim.animateTo(0f, spring(dampingRatio = 0.4f))
        }
    }

    val isShocked = dialogue.mood == GrandpaMood.SHOCKED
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
        GrandpaMood.HAPPY -> LampAmber
    }
    val bubbleShape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeAnim.value.roundToInt(), 0) }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Compact comic portrait circle with bold ink + colored double rim
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(ComicInk)
                .border(2.4.dp, ComicInk, CircleShape)
                .padding(2.dp)
                .clip(CircleShape)
                .border(2.dp, borderCol, CircleShape)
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
        Spacer(Modifier.width(7.dp))
        // Comic speech bubble with dark ink border + bottom drop lip
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(bubbleShape)
                .background(ComicInk)
                .border(2.2.dp, ComicInk, bubbleShape)
                .padding(bottom = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bubbleShape)
                    .background(GarageNight.copy(alpha = 0.93f))
                    .border(1.6.dp, borderCol, bubbleShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (dialogue.mood) {
                                GrandpaMood.SHOCKED -> "ДЕД В ШОКЕ! #@%!"
                                GrandpaMood.SCANNER -> "ПЕРВАЧ-СКАНЕР"
                                GrandpaMood.TOAST -> "ДЕД • ТОСТ!"
                                GrandpaMood.HAPPY -> "Дед Петрович"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            color = borderCol,
                            maxLines = 1
                        )
                        Text(
                            text = dialogue.text,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 14.5.sp
                            ),
                            color = InkCream,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Скрыть реплику",
                        tint = InkMuted.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }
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
            .height(30.dp),
        shape = RoundedCornerShape(12.dp),
        color = GarageNight.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, if (running) VaporMint.copy(alpha = 0.7f) else GarageOutline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 3.dp)) {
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
                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = if (running) "${rpm.toInt()} RPM" else "ЗАГЛУШЕН",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                color = if (running) LampAmber else InkMuted,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 9.dp)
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
                val r = s.radius * (1f - p * 0.45f) * (density / 2.2f)
                // Comic dark halo behind bright cartoon particle
                drawCircle(
                    color = ComicInk.copy(alpha = alpha * 0.7f),
                    radius = r + 1.5f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = s.color.copy(alpha = alpha),
                    radius = r,
                    center = Offset(x, y)
                )
            }
        }
        if (burst.label != null) {
            val rise = (-62f * p).dp
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 128.dp)
                    .offset(y = rise)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ComicInk.copy(alpha = (1f - p) * 0.94f),
                    border = BorderStroke(2.2.dp, LampAmber.copy(alpha = 1f - p))
                ) {
                    Text(
                        text = burst.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = LampAmber.copy(alpha = 1f - p),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
