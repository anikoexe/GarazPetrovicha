package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.CartoonHudPill
import com.example.ui.components.CartoonIconActionButton
import com.example.ui.components.CartoonRoundIconButton
import com.example.ui.components.ComicInk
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
    var showQuickWalk by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. FULL-SCREEN HORIZONTAL 3D WALKABLE CARTOON GARAGE WORLD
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
            onPlayerMoved = {
                if (showQuickWalk) showQuickWalk = false
                viewModel.onPlayerMovedIn3D()
            },
            onFpsUpdated = { viewModel.onFpsUpdated(it) },
            modifier = Modifier.fillMaxSize()
        )

        // 2. CLEAN, DECLUTTERED CARTOON TOP BAR + SINGLE-SLOT SMART BANNER
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CleanCartoonTopBar(
                rubles = career.rubles,
                incomePerMin = incomePerMin,
                car = car,
                carName = spec?.name,
                deliveryCount = ui.activeDelivery?.items?.size,
                customerActive = ui.customerBay != null && !ui.customerBay.leaving,
                comboCount = ui.comboCount,
                showFps = career.empire.graphics.showFpsCounter,
                fps = ui.currentFps,
                quickWalkExpanded = showQuickWalk,
                onOpenMenu = { viewModel.openMainMenu() },
                onOpenPartsSheet = { viewModel.openPartSheet(ui.selectedPart) },
                onToggleQuickWalk = { showQuickWalk = !showQuickWalk },
                onOpenSettings = { viewModel.openGraphicsSettings() },
                onWalkToDelivery = { viewModel.walkTo(WalkWaypoint.DELIVERY_GATE) }
            )

            // SINGLE-SLOT SMART TOP-CENTER BANNER (never stacks 2-3 banners on top of each other!)
            if (!ui.showMainMenu) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when {
                        ui.activeHazard != null -> {
                            ActiveHazardAlertBanner(
                                hazard = ui.activeHazard,
                                onFixTap = { viewModel.workOnActiveHazard() },
                                onGoTo3D = { viewModel.walkToActiveHazard() }
                            )
                        }
                        ui.grandpaBannerVisible -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.dismissGrandpaBanner() }
                            ) {
                                GrandpaSpeechOverlay(dialogue = ui.grandpa)
                            }
                        }
                        career.empire.tutorialStep != TutorialStep.COMPLETED -> {
                            TutorialOverlayBanner(
                                step = career.empire.tutorialStep,
                                onSkip = { viewModel.skipTutorial() }
                            )
                        }
                    }
                }
            }
        }

        // 2B. COLLAPSIBLE FLOATING QUICK-WALK POPOVER (closed by default -> keeps 3D view clear!)
        AnimatedVisibility(
            visible = showQuickWalk && !ui.showMainMenu,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 60.dp, end = 12.dp)
        ) {
            QuickWalkCartoonPopover(
                customerActive = ui.customerBay != null && !ui.customerBay.leaving,
                deliveryCount = ui.activeDelivery?.items?.size,
                onWalk = { wp ->
                    showQuickWalk = false
                    viewModel.walkTo(wp)
                }
            )
        }

        // 3. SLIM SINGLE-COLUMN FAR-RIGHT CARTOON ACTION STRIP (only 3-4 buttons -> zero clutter!)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, top = 46.dp, bottom = 52.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.End
        ) {
            val readyToSell = car != null && car.isReadyForToast && car.toastedWithGrandpa
            CartoonIconActionButton(
                label = if (readyToSell) "Продать" else "Тачкито",
                icon = if (readyToSell) Icons.Filled.Sell else Icons.Filled.PhoneAndroid,
                accent = if (readyToSell) CashGreen else MarketBlue,
                badge = when {
                    car == null -> "АВТО"
                    readyToSell -> "ПРОД"
                    else -> null
                },
                filled = car == null || readyToSell,
                onClick = { viewModel.openTachkitoPhone(startSelling = readyToSell) },
                testTag = "btn_open_tachkito"
            )
            CartoonIconActionButton(
                label = "Запчасти",
                icon = Icons.Filled.LocalShipping,
                accent = CopperOrange,
                badge = if (career.empire.partsInventory.isNotEmpty()) "${career.empire.partsInventory.size}" else null,
                onClick = { viewModel.openPartsMarket(0) },
                testTag = "btn_open_parts_market"
            )
            CartoonIconActionButton(
                label = "Бизнес",
                icon = Icons.Filled.Business,
                accent = CashGreen,
                badge = "${career.empire.properties.size}/5",
                onClick = { viewModel.openBusinessEmpire(0) },
                testTag = "btn_open_business"
            )
            if (car != null) {
                if (car.isReadyForToast && !car.toastedWithGrandpa) {
                    CartoonIconActionButton(
                        label = "Тост!",
                        icon = Icons.Filled.Celebration,
                        accent = LampAmber,
                        badge = "+10%",
                        filled = true,
                        onClick = { viewModel.openToastCelebration() },
                        testTag = "btn_toast_grandpa"
                    )
                } else {
                    CartoonIconActionButton(
                        label = if (ui.engineRunning) "Стоп" else "Мотор",
                        icon = Icons.Filled.Key,
                        accent = if (ui.engineRunning) DefectCoral else VaporMint,
                        filled = ui.engineRunning,
                        onClick = { viewModel.toggleIgnition() },
                        testTag = "btn_ignition"
                    )
                }
            }
        }

        // 4. BOTTOM-CENTER CARTOON TOOL DOCK & CONTEXT CTA (well clear of joystick & right strip)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 122.dp, end = 78.dp, bottom = 6.dp)
                .widthIn(max = 450.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (ui.engineRunning && car != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ComicInk)
                        .border(2.2.dp, ComicInk, RoundedCornerShape(16.dp))
                        .padding(bottom = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GarageNight.copy(alpha = 0.92f))
                            .border(1.5.dp, VaporMint.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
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
                            Text(
                                "ГАЗ",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = LampAmber
                            )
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
                                border = BorderStroke(1.5.dp, ComicInk),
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
                                    Text(
                                        "Волна",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                        color = Color.White
                                    )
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
                    text = "Забрать ящик у ворот (${ui.activeDelivery.items.size} шт.)",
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

            // 6-Slot Tactile Cartoon Tool Dock (selected tool bounces upward!)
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
private fun CleanCartoonTopBar(
    rubles: Int,
    incomePerMin: Int,
    car: CarProject?,
    carName: String?,
    deliveryCount: Int?,
    customerActive: Boolean,
    comboCount: Int,
    showFps: Boolean,
    fps: Int,
    quickWalkExpanded: Boolean,
    onOpenMenu: () -> Unit,
    onOpenPartsSheet: () -> Unit,
    onToggleQuickWalk: () -> Unit,
    onOpenSettings: () -> Unit,
    onWalkToDelivery: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left cluster: Menu + Cash Pill + Clickable Car Progress Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            CartoonRoundIconButton(
                icon = Icons.Filled.Menu,
                contentDescription = "Меню",
                accent = LampAmber,
                onClick = onOpenMenu,
                testTag = "btn_hud_menu"
            )

            CartoonHudPill(
                accent = CashGreen,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp)
            ) {
                Column {
                    Text(
                        text = formatRubles(rubles),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            lineHeight = 16.sp
                        ),
                        color = CashGreen,
                        maxLines = 1
                    )
                    Text(
                        text = "+${formatRubles(incomePerMin)}/мин",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = InkMuted,
                        maxLines = 1
                    )
                }
            }

            // Clickable Car Progress Pill -> opens Parts Sheet directly in 1 tap!
            if (car != null && carName != null) {
                val progressAccent = if (car.isReadyForToast) CashGreen else LampAmber
                CartoonHudPill(
                    accent = progressAccent,
                    onClick = onOpenPartsSheet,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                    modifier = Modifier.testTag("btn_open_parts_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = "Открыть детали авто",
                        tint = progressAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(modifier = Modifier.widthIn(max = 145.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = carName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                ),
                                color = InkCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "${car.restorationPercent}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                ),
                                color = progressAccent
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { (car.restorationPercent / 100f).coerceIn(0f, 1f) },
                            color = progressAccent,
                            trackColor = GarageCardElevated,
                            modifier = Modifier
                                .width(105.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        // Right cluster: Delivery alert (only if active) + Combo + FPS + Quick-Walk Popover Toggle + Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (deliveryCount != null) {
                CartoonHudPill(
                    accent = CashGreen,
                    containerColor = CashGreen,
                    onClick = onWalkToDelivery,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_top_delivery_crate")
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = "К ящику у ворот", tint = ComicInk, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Ящик ($deliveryCount)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 11.sp),
                        color = ComicInk
                    )
                }
            }

            if (comboCount >= 2) {
                CartoonHudPill(
                    accent = LampAmber,
                    containerColor = LampAmber,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = ComicInk, modifier = Modifier.size(14.dp))
                    Text(
                        text = "×$comboCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = ComicInk
                    )
                }
            }

            if (showFps) {
                CartoonHudPill(
                    accent = VaporMint,
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$fps FPS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = VaporMint
                    )
                }
            }

            CartoonRoundIconButton(
                icon = Icons.Filled.Explore,
                contentDescription = "Быстрый переход по гаражу",
                accent = if (customerActive) CashGreen else VaporMint,
                active = quickWalkExpanded,
                badge = if (customerActive) "!" else null,
                onClick = onToggleQuickWalk,
                testTag = "btn_toggle_quick_walk"
            )

            CartoonRoundIconButton(
                icon = Icons.Filled.Settings,
                contentDescription = "Настройки графики",
                accent = MarketBlue,
                onClick = onOpenSettings,
                testTag = "btn_hud_settings"
            )
        }
    }
}

@Composable
private fun QuickWalkCartoonPopover(
    customerActive: Boolean,
    deliveryCount: Int?,
    onWalk: (WalkWaypoint) -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .width(214.dp)
            .clip(shape)
            .background(ComicInk)
            .border(2.4.dp, ComicInk, shape)
            .padding(bottom = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(GarageNight.copy(alpha = 0.95f))
                .border(1.6.dp, VaporMint.copy(alpha = 0.85f), shape)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "ПОДОЙТИ К...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                ),
                color = VaporMint,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                QuickWalkTile("Мотор", Icons.Filled.Build, LampAmber, Modifier.weight(1f)) {
                    onWalk(WalkWaypoint.ENGINE_BAY)
                }
                QuickWalkTile("Днище", Icons.Filled.Construction, CopperOrange, Modifier.weight(1f)) {
                    onWalk(WalkWaypoint.UNDER_CAR)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                QuickWalkTile(
                    label = if (customerActive) "Сосед!" else "Бокс 2",
                    icon = Icons.Filled.DirectionsWalk,
                    accent = if (customerActive) CashGreen else VaporMint,
                    modifier = Modifier.weight(1f)
                ) {
                    onWalk(WalkWaypoint.CUSTOMER_BAY)
                }
                QuickWalkTile("Дед", Icons.Filled.LocalFireDepartment, LampAmber, Modifier.weight(1f)) {
                    onWalk(WalkWaypoint.GRANDPA)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                QuickWalkTile("Верстак", Icons.Filled.Handyman, TuningViolet, Modifier.weight(1f)) {
                    onWalk(WalkWaypoint.WORKBENCH)
                }
                QuickWalkTile(
                    label = if (deliveryCount != null) "Ящик ($deliveryCount)" else "Ворота",
                    icon = Icons.Filled.LocalShipping,
                    accent = if (deliveryCount != null) CashGreen else MarketBlue,
                    modifier = Modifier.weight(1f)
                ) {
                    onWalk(WalkWaypoint.DELIVERY_GATE)
                }
            }
        }
    }
}

@Composable
private fun QuickWalkTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(ComicInk)
            .border(1.8.dp, ComicInk, shape)
            .clickable(onClick = onClick)
            .padding(bottom = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(GarageCard)
                .border(1.2.dp, accent.copy(alpha = 0.72f), shape)
                .padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp),
                color = InkCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
        is FocusedTarget.FuseBox -> "ЩИТОК: Включить автомат света!"
        is FocusedTarget.OilSpill -> "МАСЛО: Засыпать лужу опилками!"
        is FocusedTarget.DeliveryCrate -> "ЗАБРАТЬ: ${target.title}"
        is FocusedTarget.CustomerHotspot -> "КЛИЕНТ: ${target.actionHint}"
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
        contentColor = ComicInk,
        onClick = onInteract,
        testTag = "btn_fps_interact",
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Stylized 6-Slot Cartoon Tool Dock:
 * Bold comic ink frame + active tool springs upward with glossy highlight!
 */
@Composable
private fun ToolHotbarRow(
    equipped: EquippedTool,
    vaporCharge: Int,
    onEquip: (EquippedTool) -> Unit
) {
    val trayShape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trayShape)
            .background(ComicInk)
            .border(2.4.dp, ComicInk, trayShape)
            .padding(bottom = 3.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(trayShape)
                .background(GarageNight.copy(alpha = 0.92f))
                .border(1.5.dp, GarageOutline.copy(alpha = 0.85f), trayShape)
                .padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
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
                val liftY by animateDpAsState(
                    targetValue = if (selected) (-4).dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
                    label = "toolPop_${tool.name}"
                )
                val slotShape = RoundedCornerShape(14.dp)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .offset(y = liftY)
                        .testTag("tool_${tool.name.lowercase()}")
                        .clip(slotShape)
                        .background(if (selected) ComicInk else Color.Transparent)
                        .border(
                            width = if (selected) 2.dp else 1.2.dp,
                            color = if (selected) ComicInk else GarageOutline.copy(alpha = 0.35f),
                            shape = slotShape
                        )
                        .clickable { onEquip(tool) }
                        .padding(bottom = if (selected) 2.5.dp else 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(slotShape)
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.86f)))
                                } else {
                                    Brush.verticalGradient(listOf(GarageCard.copy(alpha = 0.82f), GarageCard.copy(alpha = 0.68f)))
                                }
                            )
                            .border(
                                width = if (selected) 1.3.dp else 0.dp,
                                color = if (selected) Color.White.copy(alpha = 0.45f) else Color.Transparent,
                                shape = slotShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth(0.72f)
                                    .padding(top = 2.dp)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.36f))
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tool.label,
                                tint = if (selected) ComicInk else accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (tool == EquippedTool.SCANNER) "${vaporCharge}%" else tool.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.8.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                                ),
                                color = if (selected) ComicInk else InkMuted,
                                maxLines = 1
                            )
                        }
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
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Surface(
        shape = sheetShape,
        color = GarageSurface,
        border = BorderStroke(2.5.dp, ComicInk),
        shadowElevation = 18.dp,
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 780.dp)
            .fillMaxHeight(0.86f)
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(1.6.dp, LampAmber.copy(alpha = 0.7f), sheetShape)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Детали авто • ${car.restorationPercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = InkCream
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        CarZone.BODY to "Кузов",
                        CarZone.UNDERBODY to "Днище",
                        CarZone.ENGINE to "Мотор"
                    ).forEach { (zone, title) ->
                        val sel = activeZone == zone
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) LampAmber else GarageCard,
                            border = BorderStroke(1.8.dp, ComicInk),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectZone(zone) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (sel) ComicInk else InkCream
                                )
                            }
                        }
                    }

                    // 1-tap shortcut to Paint & Tuning Workbench!
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TuningViolet,
                        border = BorderStroke(1.8.dp, ComicInk),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onClose()
                                viewModel.openWorkbenchOverlay(0)
                            }
                            .testTag("btn_open_tuning")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = "Тюнинг", tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Тюнинг",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }

                    // 1-tap Sell shortcut
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CashGreen,
                        border = BorderStroke(1.8.dp, ComicInk),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onClose()
                                viewModel.openTachkitoPhone(startSelling = true)
                            }
                            .testTag("btn_sell_car")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp)
                        ) {
                            Icon(Icons.Filled.Sell, contentDescription = "Продать авто", tint = ComicInk, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Продать",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                color = ComicInk
                            )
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
                            border = BorderStroke(if (isSel) 2.dp else 1.5.dp, if (isSel) LampAmber else ComicInk),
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
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    color = condColor
                                )
                            }
                        }
                    }
                }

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
        border = BorderStroke(2.2.dp, if (part.condition < 60) DefectCoral else VaporMint.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(type.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = InkCream)
                Text(
                    text = if (!part.installed) "СНЯТО" else "Состояние ${part.condition}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                        contentColor = if (part.workStage >= 3) ComicInk else InkCream,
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
                        text = "Заказать дешевле на «ЗапчастИто»",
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
