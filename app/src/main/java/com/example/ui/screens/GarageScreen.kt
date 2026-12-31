package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.BusinessCatalog
import com.example.game.data.GameCatalog
import com.example.game.model.CarProject
import com.example.game.model.CarZone
import com.example.game.model.CareerState
import com.example.game.model.EquippedTool
import com.example.game.model.InventoryPartItem
import com.example.game.model.PartState
import com.example.game.model.PartType
import com.example.game.model.TutorialStep
import com.example.game.render3d.FirstPersonGarageWorld
import com.example.game.render3d.FirstPersonWorldSnapshot
import com.example.game.render3d.FocusedTarget
import com.example.game.render3d.WalkWaypoint
import com.example.game.viewmodel.GameViewModel
import com.example.game.viewmodel.GarageUiState
import com.example.game.viewmodel.formatRubles
import com.example.ui.components.AcousticOscilloscopeBar
import com.example.ui.components.ActiveHazardAlertBanner
import com.example.ui.components.GrandpaSpeechOverlay
import com.example.ui.components.JuicyCartoonButton
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.CopperOrangeDark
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
import com.example.ui.theme.MarketBlue
import com.example.ui.theme.TuningViolet
import com.example.ui.theme.VaporMint
import com.example.ui.theme.VaporMintDark

@Composable
fun GarageScreen(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val car = career.activeCar
    val spec = car?.let { GameCatalog.specById(it.specId) }
    val activeProp = career.empire.activeProperty
    val propSpec = BusinessCatalog.propertyById(activeProp.propertyId)
    val incomePerMin = BusinessCatalog.calculateTotalIncomePerMin(career)

    Box(modifier = modifier.fillMaxSize()) {
        // 1. FULL-SCREEN HORIZONTAL 3D WALKABLE GARAGE WORLD!
        FirstPersonGarageWorld(
            snapshot = FirstPersonWorldSnapshot(
                car = car,
                selectedPart = ui.selectedPart,
                equippedTool = ui.equippedTool,
                toolSwingNonce = ui.toolSwingNonce,
                scannerActive = ui.scannerActive,
                engineRunning = ui.engineRunning,
                engineRpm = ui.engineRpm,
                grandpaMood = ui.grandpa.mood,
                customerBay = ui.customerBay,
                activeProperty = activeProp,
                propertySpec = propSpec,
                hiredWorkers = career.empire.workers,
                activeDelivery = ui.activeDelivery,
                activeHazard = ui.activeHazard,
                worldCallout = ui.worldCallout,
                graphics = career.empire.graphics,
                teleportRequest = ui.teleportRequest
            ),
            onFocusedTargetChanged = { viewModel.onFocusedTargetChanged(it) },
            onDirectTapTarget = { viewModel.interactWithTarget(it) },
            onPlayerMoved = { viewModel.onPlayerMovedIn3D() },
            onFpsUpdated = { viewModel.onFpsUpdated(it) },
            modifier = Modifier.fillMaxSize()
        )

        // 2. LANDSCAPE SINGLE-ROW TOP HUD + COMPACT CENTERED ALERTS/SPEECH
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LandscapeTopBar(
                rubles = career.rubles,
                incomePerMin = incomePerMin,
                propertyName = propSpec.name,
                car = car,
                carName = spec?.name,
                deliveryCount = ui.activeDelivery?.items?.size,
                customerActive = ui.customerBay != null && !ui.customerBay.leaving,
                comboCount = ui.comboCount,
                showFps = career.empire.graphics.showFpsCounter,
                fps = ui.currentFps,
                onOpenMenu = { viewModel.openMainMenu() },
                onOpenSettings = { viewModel.openGraphicsSettings() },
                onWalkTo = { viewModel.walkTo(it) }
            )

            // Centered slim alert/tutorial/Grandpa stack (never overlaps side dock or joystick)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 470.dp)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (ui.activeHazard != null && !ui.showMainMenu) {
                    ActiveHazardAlertBanner(
                        hazard = ui.activeHazard,
                        onFixTap = { viewModel.workOnActiveHazard() },
                        onGoTo3D = { viewModel.walkToActiveHazard() }
                    )
                }

                if (career.empire.tutorialStep != TutorialStep.COMPLETED && !ui.showMainMenu) {
                    TutorialOverlayBanner(
                        step = career.empire.tutorialStep,
                        onSkip = { viewModel.skipTutorial() }
                    )
                }

                AnimatedVisibility(
                    visible = ui.grandpaBannerVisible && !ui.showMainMenu,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut() + slideOutVertically { -it / 2 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.dismissGrandpaBanner() }
                    ) {
                        GrandpaSpeechOverlay(dialogue = ui.grandpa)
                    }
                }
            }
        }

        // 3. RIGHT-SIDE 2-COLUMN LANDSCAPE FLOATING ACTION DOCK
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, top = 48.dp, bottom = 54.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FloatingDockButton(
                    label = "Тачкито",
                    icon = Icons.Filled.PhoneAndroid,
                    accent = MarketBlue,
                    badge = if (car == null) "АВТО" else null,
                    onClick = { viewModel.openTachkitoPhone(startSelling = false) },
                    testTag = "btn_open_tachkito"
                )
                FloatingDockButton(
                    label = "Запчасти",
                    icon = Icons.Filled.LocalShipping,
                    accent = CopperOrange,
                    badge = if (career.empire.partsInventory.isNotEmpty()) "${career.empire.partsInventory.size}" else null,
                    onClick = { viewModel.openPartsMarket(0) },
                    testTag = "btn_open_parts_market"
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FloatingDockButton(
                    label = "Бизнес",
                    icon = Icons.Filled.Business,
                    accent = CashGreen,
                    badge = "${career.empire.properties.size}/5",
                    onClick = { viewModel.openBusinessEmpire(0) },
                    testTag = "btn_open_business"
                )
                if (car != null) {
                    FloatingDockButton(
                        label = "Детали",
                        icon = Icons.Filled.Checklist,
                        accent = LampAmber,
                        badge = "${car.restorationPercent}%",
                        onClick = { viewModel.openPartSheet(ui.selectedPart) },
                        testTag = "btn_open_parts_sheet"
                    )
                }
            }
            if (car != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FloatingDockButton(
                        label = if (ui.engineRunning) "Стоп" else "Мотор",
                        icon = Icons.Filled.Key,
                        accent = if (ui.engineRunning) DefectCoral else VaporMint,
                        onClick = { viewModel.toggleIgnition() },
                        testTag = "btn_ignition"
                    )
                    FloatingDockButton(
                        label = "Тюнинг",
                        icon = Icons.Filled.Tune,
                        accent = TuningViolet,
                        onClick = { viewModel.openWorkbenchOverlay(0) },
                        testTag = "btn_open_tuning"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (car.isReadyForToast && !car.toastedWithGrandpa) {
                        FloatingDockButton(
                            label = "Тост!",
                            icon = Icons.Filled.Celebration,
                            accent = LampAmber,
                            badge = "+10%",
                            onClick = { viewModel.openToastCelebration() },
                            testTag = "btn_toast_grandpa",
                            wide = true
                        )
                    } else {
                        FloatingDockButton(
                            label = "Продать авто",
                            icon = Icons.Filled.Sell,
                            accent = CashGreen,
                            onClick = { viewModel.openTachkitoPhone(startSelling = true) },
                            testTag = "btn_sell_car",
                            wide = true
                        )
                    }
                }
            }
        }

        // 4. LANDSCAPE BOTTOM-CENTER HUD (Clear of bottom-left joystick & right dock!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 132.dp, end = 138.dp, bottom = 6.dp)
                .widthIn(max = 470.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (ui.engineRunning && car != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GarageNight.copy(alpha = 0.88f),
                    border = BorderStroke(1.4.dp, VaporMint.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        AcousticOscilloscopeBar(
                            waveform = ui.waveform,
                            running = ui.engineRunning,
                            rpm = ui.engineRpm
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ГАЗ", style = MaterialTheme.typography.labelSmall, color = LampAmber)
                            Slider(
                                value = ui.engineRpm,
                                onValueChange = { viewModel.setEngineRpm(it) },
                                valueRange = 850f..5200f,
                                colors = SliderDefaults.colors(
                                    thumbColor = LampAmber,
                                    activeTrackColor = CopperOrange,
                                    inactiveTrackColor = GarageCardElevated
                                ),
                                modifier = Modifier.weight(1f).height(24.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TuningViolet,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.launchEngineTunerMiniGame() }
                                    .testTag("btn_engine_tuner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = "Настройка волны", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Волна", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp), color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Context Interact Action Button (for 3D parts, Delivery Crate, Grandpa, Customer Car, Lift, Hood!)
            val focused = ui.focusedTarget
            if (focused != null) {
                ContextReticleActionBar(
                    target = focused,
                    equippedTool = ui.equippedTool,
                    onInteract = { viewModel.interactWithTarget(focused) }
                )
            } else if (ui.activeDelivery != null) {
                JuicyCartoonButton(
                    text = "Забрать запчасти у ворот (${ui.activeDelivery.items.size} шт.)",
                    icon = Icons.Filled.Inventory2,
                    containerColor = CashGreen,
                    lipColor = CashGreenDark,
                    onClick = { viewModel.pickupDeliveryCrate() },
                    testTag = "btn_quick_pickup_crate",
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (car == null) {
                JuicyCartoonButton(
                    text = "Открыть «Тачкито» и купить тачку!",
                    icon = Icons.Filled.PhoneAndroid,
                    containerColor = MarketBlue,
                    lipColor = Color(0xFF1558B0),
                    contentColor = Color.White,
                    onClick = { viewModel.openTachkitoPhone() },
                    testTag = "btn_empty_buy_car",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 6-Slot First-Person Tool Hotbar
            ToolHotbarRow(
                equipped = ui.equippedTool,
                vaporCharge = career.vaporCharge,
                onEquip = { viewModel.equipTool(it) }
            )
        }

        // 5. LANDSCAPE 2-PANE PART INSPECTOR & WAREHOUSE INSTALL SHEET
        AnimatedVisibility(
            visible = ui.showPartSheet && car != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (car != null) {
                PartInspectorBottomSheet(
                    car = car,
                    career = career,
                    ui = ui,
                    viewModel = viewModel,
                    onClose = { viewModel.closePartSheet() }
                )
            }
        }
    }
}

@Composable
private fun LandscapeTopBar(
    rubles: Int,
    incomePerMin: Int,
    propertyName: String,
    car: CarProject?,
    carName: String?,
    deliveryCount: Int?,
    customerActive: Boolean,
    comboCount: Int,
    showFps: Boolean,
    fps: Int,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onWalkTo: (WalkWaypoint) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Menu button (48dp)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GarageNight.copy(alpha = 0.88f),
            border = BorderStroke(1.5.dp, LampAmber.copy(alpha = 0.75f))
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("btn_hud_menu")
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "Меню", tint = LampAmber)
            }
        }

        // Cash & Passive Income Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GarageNight.copy(alpha = 0.90f),
            border = BorderStroke(1.5.dp, CashGreen.copy(alpha = 0.78f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(
                    text = formatRubles(rubles),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, fontSize = 13.5.sp),
                    color = CashGreen,
                    maxLines = 1
                )
                Text(
                    text = "+${formatRubles(incomePerMin)}/мин • $propertyName",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Scrollable Quick-Walk & Status Chips inline on the same top strip!
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (deliveryCount != null) {
                QuickWalkChip(
                    label = "ЯЩИК ($deliveryCount)",
                    icon = Icons.Filled.LocalShipping,
                    accent = CashGreen
                ) { onWalkTo(WalkWaypoint.DELIVERY_GATE) }
            }
            if (car != null && carName != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GarageNight.copy(alpha = 0.85f),
                    border = BorderStroke(1.3.dp, if (car.isReadyForToast) CashGreen else LampAmber)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.DirectionsCar, null, tint = LampAmber, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$carName ${car.restorationPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp),
                            color = InkCream,
                            maxLines = 1
                        )
                    }
                }
            }
            QuickWalkChip("Мотор", Icons.Filled.Build, LampAmber) { onWalkTo(WalkWaypoint.ENGINE_BAY) }
            QuickWalkChip("Днище", Icons.Filled.Construction, CopperOrange) { onWalkTo(WalkWaypoint.UNDER_CAR) }
            QuickWalkChip(
                label = if (customerActive) "Сосед!" else "Бокс 2",
                icon = Icons.Filled.DirectionsWalk,
                accent = if (customerActive) CashGreen else VaporMint
            ) { onWalkTo(WalkWaypoint.CUSTOMER_BAY) }
            QuickWalkChip("Дед", Icons.Filled.LocalFireDepartment, VaporMint) { onWalkTo(WalkWaypoint.GRANDPA) }
            QuickWalkChip("Верстак", Icons.Filled.Handyman, TuningViolet) { onWalkTo(WalkWaypoint.WORKBENCH) }
        }

        // Right: Combo Streak Badge + Optional FPS + Settings Button
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (comboCount >= 2) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LampAmber,
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = GarageNight, modifier = Modifier.size(13.dp))
                        Text(
                            text = "×$comboCount",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = GarageNight
                        )
                    }
                }
            }
            if (showFps) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GarageNight.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, VaporMint)
                ) {
                    Text(
                        text = "$fps FPS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VaporMint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GarageNight.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, MarketBlue.copy(alpha = 0.75f))
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("btn_hud_settings")
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "Настройки графики", tint = InkCream)
                }
            }
        }
    }
}

@Composable
private fun QuickWalkChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GarageNight.copy(alpha = 0.84f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.5.sp), color = InkCream)
        }
    }
}

@Composable
private fun FloatingDockButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    badge: String? = null,
    onClick: () -> Unit,
    testTag: String,
    wide: Boolean = false
) {
    val btnWidth = if (wide) 122.dp else 58.dp
    Box(modifier = Modifier.testTag(testTag).size(width = btnWidth, height = 48.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GarageNight.copy(alpha = 0.88f),
            border = BorderStroke(1.6.dp, accent),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
        ) {
            if (wide) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                        color = InkCream,
                        maxLines = 1
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.8.sp, fontWeight = FontWeight.ExtraBold),
                        color = InkCream,
                        maxLines = 1
                    )
                }
            }
        }
        if (badge != null) {
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = accent,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.8.sp, fontWeight = FontWeight.Black),
                    color = GarageNight,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun ContextReticleActionBar(
    target: FocusedTarget,
    equippedTool: EquippedTool,
    onInteract: () -> Unit
) {
    val accent = when (target) {
        is FocusedTarget.FuseBox -> LampAmber
        is FocusedTarget.OilSpill -> CopperOrange
        is FocusedTarget.DeliveryCrate -> CashGreen
        is FocusedTarget.CustomerHotspot -> CashGreen
        is FocusedTarget.HiredWorkerNpc -> VaporMint
        is FocusedTarget.Grandpa -> LampAmber
        is FocusedTarget.MoonshineStill -> VaporMint
        is FocusedTarget.Workbench -> TuningViolet
        is FocusedTarget.GarageGate -> VaporMint
        is FocusedTarget.LiftLever -> CopperOrange
        is FocusedTarget.HoodLatch -> LampAmber
        is FocusedTarget.CarPart -> if (equippedTool == EquippedTool.SCANNER) VaporMint else LampAmber
    }
    val actionLabel = when (target) {
        is FocusedTarget.FuseBox -> "ЩИТОК: Переключить автомат света!"
        is FocusedTarget.OilSpill -> "МАСЛО: Засыпать лужу опилками!"
        is FocusedTarget.DeliveryCrate -> "ЗАБРАТЬ: ${target.title}"
        is FocusedTarget.CustomerHotspot -> "РАБОТАТЬ: ${target.actionHint}"
        is FocusedTarget.CarPart -> when {
            equippedTool == EquippedTool.SCANNER -> "ДУНУТЬ ПЕРВАЧ-СКАНЕРОМ!"
            target.partType.isWorkSurface && equippedTool == EquippedTool.GRINDER -> "ЗАЧИСТИТЬ: ${target.label}"
            target.partType.isWorkSurface && equippedTool == EquippedTool.WELDER -> "ВАРИТЬ: ${target.label}"
            target.partType.isWorkSurface && equippedTool == EquippedTool.SPRAY_POLISH -> "ПОКРАСИТЬ: ${target.label}"
            else -> "${target.label} • ${target.subLabel}"
        }
        else -> "${target.label} — ${target.subLabel}"
    }

    JuicyCartoonButton(
        text = actionLabel,
        icon = Icons.Filled.TouchApp,
        containerColor = accent,
        lipColor = accent.copy(alpha = 0.65f),
        contentColor = GarageNight,
        onClick = onInteract,
        testTag = "btn_fps_interact",
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ToolHotbarRow(
    equipped: EquippedTool,
    vaporCharge: Int,
    onEquip: (EquippedTool) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GarageNight.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, GarageOutline.copy(alpha = 0.85f)),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EquippedTool.entries.forEach { tool ->
                val selected = equipped == tool
                val (icon, accent) = when (tool) {
                    EquippedTool.HANDS -> Icons.Filled.PanTool to InkCream
                    EquippedTool.WRENCH -> Icons.Filled.Build to LampAmber
                    EquippedTool.GRINDER -> Icons.Filled.AutoAwesome to CopperOrange
                    EquippedTool.WELDER -> Icons.Filled.Construction to Color(0xFF4FD8FF)
                    EquippedTool.SPRAY_POLISH -> Icons.Filled.FormatPaint to TuningViolet
                    EquippedTool.SCANNER -> Icons.Filled.Science to VaporMint
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tool_${tool.name.lowercase()}")
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (selected) accent else GarageCard.copy(alpha = 0.72f))
                        .clickable { onEquip(tool) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tool.label,
                            tint = if (selected) GarageNight else accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (tool == EquippedTool.SCANNER) "${vaporCharge}%" else tool.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.8.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (selected) GarageNight else InkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PartInspectorBottomSheet(
    car: CarProject,
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    val activeZone = if (ui.activeZone == CarZone.TUNING) CarZone.BODY else ui.activeZone
    val zoneParts = car.parts.filter { it.partType.zone == activeZone }.sortedBy { it.partType.layer }
    val selectedState = car.parts.firstOrNull { it.partType == ui.selectedPart } ?: zoneParts.firstOrNull()
    val matchingWarehouseItem = selectedState?.let { sel ->
        career.empire.partsInventory.firstOrNull { it.partType == sel.partType }
    }

    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = GarageSurface,
        border = BorderStroke(2.dp, LampAmber.copy(alpha = 0.65f)),
        shadowElevation = 16.dp,
        modifier = Modifier
            .fillMaxWidth(0.90f)
            .widthIn(max = 760.dp)
            .fillMaxHeight(0.86f)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Детали и 4-слойный мотор (${car.restorationPercent}%)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkCream
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        CarZone.BODY to "Кузов",
                        CarZone.UNDERBODY to "Днище",
                        CarZone.ENGINE to "Мотор (4 сл.)"
                    ).forEach { (zone, title) ->
                        val sel = activeZone == zone
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) LampAmber else GarageCard,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectZone(zone) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (sel) GarageNight else InkCream
                                )
                            }
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("btn_close_part_sheet")) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Landscape List-Detail 2-pane layout!
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left pane: Zone parts list
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier.weight(0.95f).fillMaxHeight()
                ) {
                    items(zoneParts, key = { it.partType.name }) { part ->
                        val isSel = selectedState?.partType == part.partType
                        val blocker = viewModel.findBlockerPart(car, part.partType)
                        val inStock = career.empire.partsInventory.any { it.partType == part.partType }
                        val condColor = when {
                            !part.installed -> TuningViolet
                            part.condition < 45 -> DefectCoral
                            part.condition < 75 -> LampAmber
                            else -> CashGreen
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) GarageCardElevated else GarageCard,
                            border = BorderStroke(1.5.dp, if (isSel) LampAmber else GarageOutline.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.selectPartInSheet(part.partType) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (part.partType.zone == CarZone.ENGINE) "Слой ${part.partType.layer} • ${part.partType.displayName}" else part.partType.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkCream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = when {
                                        inStock -> "Есть на складе — ставь бесплатно!"
                                        !part.installed -> "Снята — поставь со склада или купи"
                                        blocker != null -> "Закрыта: сними «${blocker.displayName}»"
                                        part.condition < 65 -> part.partType.faultSymptom
                                        else -> "В порядке"
                                    }
                                    Text(sub, style = MaterialTheme.typography.bodySmall, color = if (inStock) VaporMint else InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    text = if (!part.installed) "СНЯТА" else "${part.condition}%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = condColor
                                )
                            }
                        }
                    }
                }

                // Right pane: Action card for selected part
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (selectedState != null) {
                        SelectedPartActionCard(
                            part = selectedState,
                            blocker = viewModel.findBlockerPart(car, selectedState.partType),
                            warehouseMatch = matchingWarehouseItem,
                            discountMult = career.partDiscountMultiplier(),
                            miniGamesEnabled = career.empire.graphics.miniGamesEnabled,
                            onAdvanceSurface = { viewModel.advanceSurfaceWork(selectedState.partType) },
                            onUnbolt = { viewModel.unboltOrRemovePart(selectedState.partType) },
                            onLaunchMiniGame = { viewModel.launchRepairMiniGame(selectedState.partType) },
                            onInstallFromWarehouse = { item -> viewModel.installPartFromWarehouse(selectedState.partType, item.id) },
                            onInstallNew = { viewModel.buyAndInstallPart(selectedState.partType, true) },
                            onInstallUsed = { viewModel.buyAndInstallPart(selectedState.partType, false) },
                            onOpenPartsMarket = { viewModel.openPartsMarket(0) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedPartActionCard(
    part: PartState,
    blocker: PartType?,
    warehouseMatch: InventoryPartItem?,
    discountMult: Float,
    miniGamesEnabled: Boolean,
    onAdvanceSurface: () -> Unit,
    onUnbolt: () -> Unit,
    onLaunchMiniGame: () -> Unit,
    onInstallFromWarehouse: (InventoryPartItem) -> Unit,
    onInstallNew: () -> Unit,
    onInstallUsed: () -> Unit,
    onOpenPartsMarket: () -> Unit
) {
    val type = part.partType
    val newCost = (type.newPrice * discountMult).toInt()
    val usedCost = (type.usedPrice * discountMult).toInt()
    val stageCost = ((type.usedPrice / 3) * discountMult).toInt().coerceAtLeast(500)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GarageNight,
        border = BorderStroke(1.8.dp, if (part.condition < 60) DefectCoral else VaporMint.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = InkCream)
                Text(
                    text = if (!part.installed) "СНЯТО" else "Состояние ${part.condition}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (part.condition < 60) DefectCoral else CashGreen
                )
            }
            LinearProgressIndicator(
                progress = { if (!part.installed) 0f else part.condition / 100f },
                color = if (part.condition < 55) DefectCoral else CashGreen,
                trackColor = GarageCard,
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp))
            )

            when {
                type.isWorkSurface -> {
                    val stageBtnText = when {
                        part.workStage >= 3 -> "Идеально восстановлено (100%)"
                        type == PartType.FLOOR_PAN || type == PartType.SIDE_SILLS -> when (part.workStage) {
                            0 -> "1/3 Вварить латки сваркой (${formatRubles(stageCost)})"
                            1 -> "2/3 Обработать антикором (${formatRubles(stageCost)})"
                            else -> "3/3 Финишная защита (${formatRubles(stageCost)})"
                        }
                        else -> when (part.workStage) {
                            0 -> "1/3 Зачистить ржавчину болгаркой (${formatRubles(stageCost)})"
                            1 -> "2/3 Загрунтовать кузов (${formatRubles(stageCost)})"
                            else -> "3/3 Покрасить и отполировать (${formatRubles(stageCost)})"
                        }
                    }
                    JuicyCartoonButton(
                        text = stageBtnText,
                        icon = Icons.Filled.Construction,
                        containerColor = if (part.workStage >= 3) CashGreen else CopperOrange,
                        lipColor = if (part.workStage >= 3) CashGreenDark else CopperOrangeDark,
                        contentColor = if (part.workStage >= 3) GarageNight else InkCream,
                        enabled = part.workStage < 3,
                        onClick = if (miniGamesEnabled) onLaunchMiniGame else onAdvanceSurface,
                        testTag = "btn_surface_work",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                blocker != null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = LampAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Сначала скрути сверху «${blocker.displayName}»!", style = MaterialTheme.typography.bodySmall, color = LampAmber)
                    }
                }
                part.installed -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JuicyCartoonButton(
                            text = "Болты (${part.boltsTightened}/${type.maxBolts})",
                            icon = Icons.Filled.Build,
                            containerColor = LampAmber,
                            lipColor = LampAmberDark,
                            onClick = onUnbolt,
                            testTag = "btn_unbolt_part",
                            modifier = Modifier.weight(1f)
                        )
                        if (miniGamesEnabled) {
                            JuicyCartoonButton(
                                text = "Снять комбо (+₽)",
                                icon = Icons.Filled.AutoAwesome,
                                containerColor = VaporMint,
                                lipColor = VaporMintDark,
                                onClick = onLaunchMiniGame,
                                testTag = "btn_minigame_unbolt",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                else -> {
                    if (warehouseMatch != null) {
                        JuicyCartoonButton(
                            text = "ПОСТАВИТЬ СО СКЛАДА (${warehouseMatch.condition}% • 0 ₽!)",
                            icon = Icons.Filled.Inventory2,
                            containerColor = VaporMint,
                            lipColor = VaporMintDark,
                            onClick = { onInstallFromWarehouse(warehouseMatch) },
                            testTag = "btn_install_from_warehouse",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JuicyCartoonButton(
                            text = "Б/У (${formatRubles(usedCost)})",
                            containerColor = CopperOrange,
                            lipColor = CopperOrangeDark,
                            contentColor = InkCream,
                            onClick = onInstallUsed,
                            testTag = "btn_buy_used_part",
                            modifier = Modifier.weight(1f)
                        )
                        JuicyCartoonButton(
                            text = "Новая (${formatRubles(newCost)})",
                            containerColor = CashGreen,
                            lipColor = CashGreenDark,
                            onClick = onInstallNew,
                            testTag = "btn_buy_new_part",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    JuicyCartoonButton(
                        text = "Заказать дешевле на «ЗапчастИто» (Грузовик/Курьер)",
                        icon = Icons.Filled.LocalShipping,
                        containerColor = GarageCardElevated,
                        lipColor = GarageSurface,
                        contentColor = VaporMint,
                        onClick = onOpenPartsMarket,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
