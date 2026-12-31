package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.BusinessCatalog
import com.example.game.model.CareerState
import com.example.game.model.GraphicsQuality
import com.example.game.model.GraphicsSettings
import com.example.game.model.TutorialStep
import com.example.game.viewmodel.formatRubles
import com.example.ui.components.ComicInk
import com.example.ui.components.JuicyCartoonButton
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.DefectCoral
import com.example.ui.theme.DefectCoralDark
import com.example.ui.theme.GarageCard
import com.example.ui.theme.GarageCardElevated
import com.example.ui.theme.GarageNight
import com.example.ui.theme.GarageOutline
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.InkCream
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LampAmber
import com.example.ui.theme.LampAmberDark
import com.example.ui.theme.MarketBlue
import com.example.ui.theme.TuningViolet
import com.example.ui.theme.VaporMint

/**
 * Full-Screen Horizontal Landscape Main Menu floating over the live animated 3D garage!
 */
@Composable
fun MainMenuOverlay(
    career: CareerState,
    onPlayResume: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEmpire: () -> Unit,
    onRestartTutorial: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmReset by remember { mutableStateOf(false) }
    val (chapterTitle, chapterSub) = BusinessCatalog.storyChapterTitle(career)
    val incomePerMin = BusinessCatalog.calculateTotalIncomePerMin(career)
    val avatarRes = R.drawable.img_grandpa_happy_1798734898443
    val previewAvatar = if (LocalInspectionMode.current) painterResource(avatarRes) else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        GarageNight.copy(alpha = 0.88f),
                        GarageNight.copy(alpha = 0.72f),
                        GarageNight.copy(alpha = 0.90f)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 780.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Grandpa Emblem + Title + Empire Status Card
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(3.dp, LampAmber, CircleShape)
                            .background(GarageCard)
                    ) {
                        AsyncImage(
                            model = avatarRes,
                            contentDescription = stringResource(R.string.cd_grandpa_avatar),
                            placeholder = previewAvatar,
                            error = previewAvatar,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ГАРАЖ У ДЕДА 3D",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = LampAmber
                        )
                        Text(
                            text = "От ржавого Пырика до своей Автоимперии",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkCream
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GarageCard.copy(alpha = 0.95f),
                    border = BorderStroke(2.4.dp, ComicInk),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.6.dp, VaporMint.copy(alpha = 0.78f), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(chapterTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = VaporMint)
                        Text(chapterSub, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Баланс: ${formatRubles(career.rubles)}", style = MaterialTheme.typography.labelMedium, color = CashGreen)
                            Text("Баз: ${career.empire.properties.size}/5 • Штат: ${career.empire.workers.size}", style = MaterialTheme.typography.labelMedium, color = LampAmber)
                        }
                        Text(
                            text = "Пассивный доход: +${formatRubles(incomePerMin)}/мин",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkCream
                        )
                    }
                }
            }

            // Right Column: Main Action Buttons
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JuicyCartoonButton(
                    text = if (career.carsRestoredCount > 0 || career.activeCar != null) "ПРОДОЛЖИТЬ ИГРУ" else "НАЧАТЬ КАРЬЕРУ!",
                    icon = Icons.Filled.PlayArrow,
                    containerColor = CashGreen,
                    lipColor = CashGreenDark,
                    contentColor = GarageNight,
                    onClick = onPlayResume,
                    testTag = "btn_menu_play",
                    modifier = Modifier.fillMaxWidth()
                )

                JuicyCartoonButton(
                    text = "МОЯ АВТОИМПЕРИЯ",
                    icon = Icons.Filled.Business,
                    containerColor = LampAmber,
                    lipColor = LampAmberDark,
                    contentColor = GarageNight,
                    onClick = {
                        onPlayResume()
                        onOpenEmpire()
                    },
                    testTag = "btn_menu_empire",
                    modifier = Modifier.fillMaxWidth()
                )

                JuicyCartoonButton(
                    text = "ГРАФИКА И УПРАВЛЕНИЕ",
                    icon = Icons.Filled.Settings,
                    containerColor = MarketBlue,
                    lipColor = Color(0xFF1558B0),
                    contentColor = Color.White,
                    onClick = onOpenSettings,
                    testTag = "btn_menu_graphics",
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    JuicyCartoonButton(
                        text = "Обучение",
                        icon = Icons.Filled.School,
                        containerColor = TuningViolet,
                        lipColor = Color(0xFF6A3CC7),
                        contentColor = Color.White,
                        onClick = onRestartTutorial,
                        testTag = "btn_menu_tutorial",
                        modifier = Modifier.weight(1f)
                    )
                    if (!confirmReset) {
                        JuicyCartoonButton(
                            text = "Сброс",
                            icon = Icons.Filled.Refresh,
                            containerColor = GarageCardElevated,
                            lipColor = GarageSurface,
                            contentColor = InkMuted,
                            onClick = { confirmReset = true },
                            testTag = "btn_menu_reset_ask",
                            modifier = Modifier.weight(0.9f)
                        )
                    } else {
                        JuicyCartoonButton(
                            text = "Сбросить!",
                            containerColor = DefectCoral,
                            lipColor = DefectCoralDark,
                            contentColor = Color.White,
                            onClick = {
                                confirmReset = false
                                onNewGame()
                            },
                            testTag = "btn_menu_reset_confirm",
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Graphics & Controls Settings Dialog (2-column landscape layout, applies live to 3D renderer!).
 */
@Composable
fun GraphicsSettingsDialog(
    settings: GraphicsSettings,
    muted: Boolean,
    onSelectPreset: (GraphicsQuality) -> Unit,
    onUpdate: ((GraphicsSettings) -> GraphicsSettings) -> Unit,
    onToggleMute: () -> Unit,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = GarageSurface,
            border = BorderStroke(2.6.dp, ComicInk),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 700.dp)
                .fillMaxHeight(0.90f)
                .border(1.6.dp, MarketBlue.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Настройки графики и управления",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkCream
                    )
                    IconButton(onClick = onClose, modifier = Modifier.testTag("btn_close_settings")) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                    }
                }

                // 2-column settings body for landscape ergonomics
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left column: Quality presets + FOV/Sensitivity sliders
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Пресет качества 3D", style = MaterialTheme.typography.labelLarge, color = LampAmber)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                            GraphicsQuality.entries.forEach { q ->
                                val active = settings.quality == q
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) MarketBlue else GarageCard,
                                    border = BorderStroke(1.2.dp, if (active) Color.White else GarageOutline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectPreset(q) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
                                        Text(
                                            text = q.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                            color = InkCream,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Поле зрения (FOV): ${(settings.fovScale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkCream
                            )
                            Slider(
                                value = settings.fovScale,
                                onValueChange = { v -> onUpdate { it.copy(fovScale = v) } },
                                valueRange = 0.78f..1.22f,
                                colors = SliderDefaults.colors(thumbColor = LampAmber, activeTrackColor = MarketBlue)
                            )
                        }

                        Column {
                            Text(
                                text = "Чувствительность обзора: ${"%.1f".format(settings.lookSensitivity)}×",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkCream
                            )
                            Slider(
                                value = settings.lookSensitivity,
                                onValueChange = { v -> onUpdate { it.copy(lookSensitivity = v) } },
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = VaporMint, activeTrackColor = VaporMint)
                            )
                        }
                    }

                    // Right column: Toggle switches
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SettingSwitchRow(
                            label = "AGSL Шейдеры, лучи и штриховка",
                            checked = settings.shadersEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(shadersEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "3D-текстуры стен, пола и ржавчины",
                            checked = settings.texturesEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(texturesEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Мультяшная обводка (Cel-Shading)",
                            checked = settings.outlinesEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(outlinesEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Прохожие на улице за воротами",
                            checked = settings.streetNpcEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(streetNpcEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Искры, сварка и пар (частицы)",
                            checked = settings.particlesEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(particlesEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Помехи и события в гараже",
                            checked = settings.hazardsEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(hazardsEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Мини-игры ремонта (+комбо)",
                            checked = settings.miniGamesEnabled,
                            onCheckedChange = { v -> onUpdate { it.copy(miniGamesEnabled = v) } }
                        )
                        SettingSwitchRow(
                            label = "Счётчик FPS на экране",
                            checked = settings.showFpsCounter,
                            onCheckedChange = { v -> onUpdate { it.copy(showFpsCounter = v) } }
                        )
                        SettingSwitchRow(
                            label = "Звук мотора и эффекты",
                            checked = !muted,
                            onCheckedChange = { onToggleMute() }
                        )
                    }
                }

                JuicyCartoonButton(
                    text = "Применить и закрыть",
                    containerColor = CashGreen,
                    lipColor = CashGreenDark,
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkCream, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GarageNight,
                checkedTrackColor = VaporMint
            )
        )
    }
}

/**
 * Compact Non-Blocking Interactive Tutorial Banner for Landscape Gameplay!
 */
@Composable
fun TutorialOverlayBanner(
    step: TutorialStep,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (step == TutorialStep.COMPLETED) return
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(shape)
            .background(ComicInk)
            .border(2.2.dp, ComicInk, shape)
            .padding(bottom = 3.dp)
            .testTag("tutorial_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(GarageNight.copy(alpha = 0.94f))
                .border(1.6.dp, VaporMint, shape)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ШАГ ${step.stepIndex}/5 • ${step.title}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp
                        ),
                        color = VaporMint,
                        maxLines = 1
                    )
                    Text(
                        text = step.instruction,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 14.sp),
                        color = InkCream,
                        maxLines = 2
                    )
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GarageCardElevated,
                    border = BorderStroke(1.6.dp, ComicInk),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSkip)
                        .testTag("btn_skip_tutorial")
                ) {
                    Text(
                        text = "Скрыть",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkCream,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { step.stepIndex / 5f },
                color = VaporMint,
                trackColor = GarageCard,
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(6.dp))
            )
        }
    }
}
