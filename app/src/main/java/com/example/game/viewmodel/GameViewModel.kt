package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.GarageAudioEngine
import com.example.game.audio.GarageSfx
import com.example.game.data.BusinessCatalog
import com.example.game.data.GameCatalog
import com.example.game.data.GameDatabase
import com.example.game.data.GameRepository
import com.example.game.data.SoldCarEntity
import com.example.game.model.ActiveDelivery
import com.example.game.model.ActiveGarageHazard
import com.example.game.model.ActiveRepairMiniGame
import com.example.game.model.BuyerOffer
import com.example.game.model.CarProject
import com.example.game.model.CarZone
import com.example.game.model.CareerState
import com.example.game.model.EquippedTool
import com.example.game.model.GarageEquipmentType
import com.example.game.model.GarageHazardType
import com.example.game.model.GrandpaDialogue
import com.example.game.model.GrandpaMood
import com.example.game.model.GraphicsQuality
import com.example.game.model.GraphicsSettings
import com.example.game.model.HiredWorker
import com.example.game.model.InventoryPartItem
import com.example.game.model.MarketListing
import com.example.game.model.OwnedProperty
import com.example.game.model.PaintFinish
import com.example.game.model.PartDeliveryMode
import com.example.game.model.PartMarketListing
import com.example.game.model.PartType
import com.example.game.model.ParticleType
import com.example.game.model.RepairMiniGameMode
import com.example.game.model.SideJob
import com.example.game.model.StanceStyle
import com.example.game.model.TutorialStep
import com.example.game.model.UpgradeType
import com.example.game.model.VisualBurst
import com.example.game.model.WheelStyle
import com.example.game.model.WorkerTask
import com.example.game.model.WorldCallout
import com.example.game.render3d.CustomerBayState
import com.example.game.render3d.FocusedTarget
import com.example.game.render3d.WalkWaypoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class GarageUiState(
    // Main Menu & Settings
    val showMainMenu: Boolean = true,
    val showGraphicsSettings: Boolean = false,
    val currentFps: Int = 60,
    // First-Person 3D Controls
    val activeZone: CarZone = CarZone.BODY,
    val selectedPart: PartType? = null,
    val equippedTool: EquippedTool = EquippedTool.WRENCH,
    val toolSwingNonce: Long = 0L,
    val focusedTarget: FocusedTarget? = null,
    val teleportRequest: Pair<Long, WalkWaypoint>? = null,
    val engineRunning: Boolean = false,
    val engineRpm: Float = 950f,
    val scannerActive: Boolean = false,
    val muted: Boolean = false,
    val grandpa: GrandpaDialogue = GrandpaDialogue(
        mood = GrandpaMood.HAPPY,
        text = "Ходи по гаражу джойстиком слева, крути камеру справа! Построим автоимперию с нуля!"
    ),
    val grandpaBannerVisible: Boolean = true,
    // Overlays on top of full-screen portrait 3D walkable garage
    val showTachkitoPhone: Boolean = false,
    val showWorkbenchOverlay: Boolean = false,
    val workbenchTab: Int = 0, // 0 = Tuning, 1 = Upgrades, 2 = Still & Neighbors
    val showPartSheet: Boolean = false,
    val showBusinessEmpire: Boolean = false,
    val businessTab: Int = 0, // 0 = Properties & Story, 1 = Equipment, 2 = Workers
    val showPartsMarket: Boolean = false,
    val partsMarketTab: Int = 0, // 0 = Parts Flea Market, 1 = Warehouse Inventory
    // Тачкито (Avito-clone) state
    val listings: List<MarketListing> = emptyList(),
    val favoriteListingIds: Set<String> = emptySet(),
    val hagglingListingId: String? = null,
    val sellingMode: Boolean = false,
    val buyerOffers: List<BuyerOffer> = emptyList(),
    val selectedBuyerIndex: Int = 0,
    // Барахолка запчастей + 3D Delivery Truck / Courier
    val partListings: List<PartMarketListing> = emptyList(),
    val activeDelivery: ActiveDelivery? = null,
    // Toast with Grandpa
    val showToastCelebration: Boolean = false,
    val toastClinked: Boolean = false,
    val toastQuote: String = GameCatalog.grandpaToastQuotes.first(),
    // Living Bay #2 Drive-In Customer Job!
    val customerBay: CustomerBayState? = null,
    val sideJobs: List<SideJob> = GameCatalog.sideJobsCatalog,
    // Dynamic Interferences ("Помехи"), Tactile Repair Mini-Games & 3D Diegetic Callouts
    val activeHazard: ActiveGarageHazard? = null,
    val activeMiniGame: ActiveRepairMiniGame? = null,
    val worldCallout: WorldCallout? = null,
    val comboCount: Int = 0,
    // Particles & Audio Oscilloscope
    val visualBurst: VisualBurst? = null,
    val waveform: FloatArray = FloatArray(48)
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GameRepository(GameDatabase.getInstance(application).garageDao())
    val audio = GarageAudioEngine()

    val career: StateFlow<CareerState> = repo.careerFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CareerState()
    )

    val soldCars: StateFlow<List<SoldCarEntity>> = repo.soldCarsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _ui = MutableStateFlow(GarageUiState())
    val ui: StateFlow<GarageUiState> = _ui.asStateFlow()

    private val customerCarPalette = listOf(
        0xFF3E92CC, 0xFF42B883, 0xFFE66757, 0xFFE6B422, 0xFF8C6CE6, 0xFF37B7C3
    )
    private val customerShirtPalette = listOf(
        0xFFFF7A33, 0xFF38A3F1, 0xFF46C96E, 0xFFF25C78, 0xFFFFB020
    )

    init {
        audio.start()
        viewModelScope.launch {
            repo.ensureInitialized()
        }
        viewModelScope.launch {
            career.collect { c ->
                if (_ui.value.listings.isEmpty()) {
                    _ui.update { it.copy(listings = GameCatalog.generateListings(c.reputation)) }
                }
                if (_ui.value.partListings.isEmpty()) {
                    _ui.update { it.copy(partListings = BusinessCatalog.generatePartsMarketListings(c)) }
                }
                audio.updateFromCar(c.activeCar, _ui.value.engineRunning, _ui.value.engineRpm)
            }
        }
        // Automatically roll in the first neighbor's car into Bay #2 so the garage feels alive!
        viewModelScope.launch {
            delay(2000)
            if (_ui.value.customerBay == null) {
                summonCustomerCar(GameCatalog.sideJobsCatalog.first(), silent = true)
            }
        }
        // Passive business income + still recharge + worker Bay #2 assist + waveform loop
        viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(80)
                tick++
                if (_ui.value.engineRunning) {
                    _ui.update { it.copy(waveform = audio.latestWaveform) }
                }
                // Every ~2.6s recharge vapor & still batch
                if (tick % 32 == 0 && !_ui.value.showMainMenu) {
                    val cur = career.value
                    val vaporGain = 4 + cur.stillLevel * 2
                    val batchGain = 2 + cur.stillLevel
                    if (cur.vaporCharge < 100 || cur.stillBatchProgress < 100) {
                        persistCareer(
                            cur.copy(
                                vaporCharge = (cur.vaporCharge + vaporGain).coerceAtMost(100),
                                stillBatchProgress = (cur.stillBatchProgress + batchGain).coerceAtMost(100)
                            )
                        )
                    }
                }
                // Every ~10s pay passive Business Empire income (properties + equipment + hired workers!)
                if (tick % 125 == 0 && !_ui.value.showMainMenu) {
                    val cur = career.value
                    val perMin = BusinessCatalog.calculateTotalIncomePerMin(cur)
                    val payout = (perMin / 6).coerceAtLeast(100)
                    persistCareer(
                        cur.copy(
                            rubles = cur.rubles + payout,
                            empire = cur.empire.copy(totalPassiveEarned = cur.empire.totalPassiveEarned + payout)
                        )
                    )
                    // If hired worker is set to REPAIR_CLIENTS, they automatically chip away at Bay #2!
                    val repairWorkers = cur.empire.workers.count { it.task == WorkerTask.REPAIR_CLIENTS }
                    val bay = _ui.value.customerBay
                    if (repairWorkers > 0 && bay != null && !bay.leaving && bay.progress < bay.job.requiredTaps - 1) {
                        _ui.update {
                            it.copy(customerBay = bay.copy(progress = (bay.progress + 1).coerceAtMost(bay.job.requiredTaps - 1)))
                        }
                    }
                }
                // Every ~48s spawn a dynamic Garage Interference ("Помеха" — power outage, oil spill, still pressure, radio static!)
                if (tick % 600 == 360 && !_ui.value.showMainMenu &&
                    career.value.empire.graphics.hazardsEnabled &&
                    _ui.value.activeHazard == null &&
                    _ui.value.activeMiniGame == null
                ) {
                    spawnRandomHazard()
                }
            }
        }
    }

    override fun onCleared() {
        audio.stop()
        super.onCleared()
    }

    private fun persistCareer(updated: CareerState) {
        viewModelScope.launch {
            repo.saveCareer(updated)
        }
    }

    private fun triggerBurst(type: ParticleType, label: String? = null) {
        if (!career.value.empire.graphics.particlesEnabled) return
        _ui.update {
            it.copy(visualBurst = VisualBurst(System.nanoTime(), type, label))
        }
    }

    private fun swingHandTool() {
        _ui.update { it.copy(toolSwingNonce = System.nanoTime()) }
    }

    private fun showGrandpa(dialogue: GrandpaDialogue) {
        _ui.update { it.copy(grandpa = dialogue, grandpaBannerVisible = true) }
    }

    fun dismissGrandpaBanner() {
        _ui.update { it.copy(grandpaBannerVisible = false) }
    }

    fun toggleMute() {
        val next = !_ui.value.muted
        audio.muted = next
        _ui.update { it.copy(muted = next) }
    }

    fun onFpsUpdated(fps: Int) {
        if (_ui.value.currentFps != fps) {
            _ui.update { it.copy(currentFps = fps) }
        }
    }

    // ===================== MAIN MENU, GRAPHICS SETTINGS & TUTORIAL =====================

    fun openMainMenu() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(showMainMenu = true, showGraphicsSettings = false) }
    }

    fun resumeGameFromMenu() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(showMainMenu = false, showGraphicsSettings = false) }
    }

    fun openGraphicsSettings() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(showGraphicsSettings = true) }
    }

    fun closeGraphicsSettings() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(showGraphicsSettings = false) }
    }

    fun applyGraphicsPreset(quality: GraphicsQuality) {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value.empire.graphics
        val preset = when (quality) {
            GraphicsQuality.LOW -> GraphicsSettings(
                qualityName = quality.name,
                texturesEnabled = false,
                outlinesEnabled = false,
                streetNpcEnabled = false,
                particlesEnabled = false,
                shadersEnabled = false,
                hazardsEnabled = cur.hazardsEnabled,
                miniGamesEnabled = cur.miniGamesEnabled,
                fovScale = cur.fovScale,
                lookSensitivity = cur.lookSensitivity,
                showFpsCounter = cur.showFpsCounter
            )
            GraphicsQuality.MEDIUM -> GraphicsSettings(
                qualityName = quality.name,
                texturesEnabled = true,
                outlinesEnabled = true,
                streetNpcEnabled = false,
                particlesEnabled = true,
                shadersEnabled = true,
                hazardsEnabled = cur.hazardsEnabled,
                miniGamesEnabled = cur.miniGamesEnabled,
                fovScale = cur.fovScale,
                lookSensitivity = cur.lookSensitivity,
                showFpsCounter = cur.showFpsCounter
            )
            GraphicsQuality.HIGH -> GraphicsSettings(
                qualityName = quality.name,
                texturesEnabled = true,
                outlinesEnabled = true,
                streetNpcEnabled = true,
                particlesEnabled = true,
                shadersEnabled = true,
                hazardsEnabled = cur.hazardsEnabled,
                miniGamesEnabled = cur.miniGamesEnabled,
                fovScale = cur.fovScale,
                lookSensitivity = cur.lookSensitivity,
                showFpsCounter = cur.showFpsCounter
            )
            GraphicsQuality.ULTRA -> GraphicsSettings(
                qualityName = quality.name,
                texturesEnabled = true,
                outlinesEnabled = true,
                streetNpcEnabled = true,
                particlesEnabled = true,
                shadersEnabled = true,
                hazardsEnabled = cur.hazardsEnabled,
                miniGamesEnabled = cur.miniGamesEnabled,
                fovScale = cur.fovScale,
                lookSensitivity = cur.lookSensitivity,
                showFpsCounter = cur.showFpsCounter
            )
        }
        updateGraphics { preset }
    }

    fun updateGraphics(transform: (GraphicsSettings) -> GraphicsSettings) {
        val cur = career.value
        val next = transform(cur.empire.graphics)
        persistCareer(cur.copy(empire = cur.empire.copy(graphics = next)))
    }

    fun startNewGame() {
        audio.playSfx(GarageSfx.CASH_CHIME)
        viewModelScope.launch {
            repo.resetCareer()
        }
        _ui.update {
            GarageUiState(
                showMainMenu = false,
                listings = GameCatalog.generateListings(0),
                partListings = BusinessCatalog.generatePartsMarketListings(CareerState())
            )
        }
    }

    fun onPlayerMovedIn3D() {
        advanceTutorialIf(TutorialStep.WALK_AROUND, TutorialStep.INSPECT_CAR)
    }

    fun skipTutorial() {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value
        persistCareer(
            cur.copy(
                empire = cur.empire.copy(
                    tutorialStepName = TutorialStep.COMPLETED.name,
                    tutorialRewardClaimed = true
                )
            )
        )
    }

    fun restartTutorial() {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value
        persistCareer(
            cur.copy(
                empire = cur.empire.copy(tutorialStepName = TutorialStep.WALK_AROUND.name)
            )
        )
        _ui.update { it.copy(showMainMenu = false) }
    }

    private fun advanceTutorialIf(expected: TutorialStep, next: TutorialStep) {
        val cur = career.value
        if (cur.empire.tutorialStep != expected) return
        val rewardBonus = if (next == TutorialStep.COMPLETED && !cur.empire.tutorialRewardClaimed) 5000 else 0
        if (rewardBonus > 0) {
            audio.playSfx(GarageSfx.CASH_CHIME)
            triggerBurst(ParticleType.CONFETTI, "ОБУЧЕНИЕ ПРОЙДЕНО! +5 000 ₽")
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "Молодец, внучок! Обучение позади — держи +5 000 ₽ на старт! Дальше полная свобода: строй свою автоимперию!"
                )
            )
        }
        persistCareer(
            cur.copy(
                rubles = cur.rubles + rewardBonus,
                empire = cur.empire.copy(
                    tutorialStepName = next.name,
                    tutorialRewardClaimed = cur.empire.tutorialRewardClaimed || rewardBonus > 0
                )
            )
        )
    }

    // ===================== FIRST-PERSON CONTROLS, TOOLS & OVERLAYS =====================

    fun equipTool(tool: EquippedTool) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(equippedTool = tool, toolSwingNonce = System.nanoTime()) }
        if (tool == EquippedTool.SCANNER && career.value.activeCar != null) {
            activateMoonshineScanner()
        }
    }

    fun onFocusedTargetChanged(target: FocusedTarget?) {
        if (_ui.value.focusedTarget != target) {
            _ui.update { it.copy(focusedTarget = target) }
        }
    }

    fun walkTo(waypoint: WalkWaypoint) {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value
        val car = cur.activeCar
        if (car != null) {
            val updatedCar = when (waypoint) {
                WalkWaypoint.ENGINE_BAY -> car.copy(hoodOpen = true, liftRaised = false)
                WalkWaypoint.UNDER_CAR -> car.copy(hoodOpen = false, liftRaised = true)
                else -> car
            }
            if (updatedCar != car) {
                persistCareer(cur.copy(activeCar = updatedCar))
            }
        }
        _ui.update { it.copy(teleportRequest = System.nanoTime() to waypoint) }
    }

    fun openTachkitoPhone(startSelling: Boolean = false) {
        audio.playSfx(GarageSfx.POP_CLICK)
        advanceTutorialIf(TutorialStep.INSPECT_CAR, TutorialStep.ORDER_PART_DELIVERY)
        if (startSelling && career.value.activeCar != null) {
            startSellingActiveCar()
            return
        }
        if (_ui.value.listings.isEmpty()) refreshListings()
        _ui.update {
            it.copy(
                showTachkitoPhone = true,
                showWorkbenchOverlay = false,
                showPartSheet = false,
                showBusinessEmpire = false,
                showPartsMarket = false,
                sellingMode = false,
                hagglingListingId = null
            )
        }
    }

    fun closeTachkitoPhone() {
        _ui.update { it.copy(showTachkitoPhone = false, hagglingListingId = null, sellingMode = false) }
    }

    fun openBusinessEmpire(tab: Int = 0) {
        audio.playSfx(GarageSfx.POP_CLICK)
        advanceTutorialIf(TutorialStep.OPEN_EMPIRE, TutorialStep.COMPLETED)
        _ui.update {
            it.copy(
                showBusinessEmpire = true,
                businessTab = tab,
                showTachkitoPhone = false,
                showWorkbenchOverlay = false,
                showPartSheet = false,
                showPartsMarket = false
            )
        }
    }

    fun setBusinessTab(tab: Int) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(businessTab = tab) }
    }

    fun closeBusinessEmpire() {
        _ui.update { it.copy(showBusinessEmpire = false) }
    }

    fun openPartsMarket(tab: Int = 0) {
        audio.playSfx(GarageSfx.POP_CLICK)
        if (_ui.value.partListings.isEmpty()) refreshPartsMarket()
        _ui.update {
            it.copy(
                showPartsMarket = true,
                partsMarketTab = tab,
                showTachkitoPhone = false,
                showWorkbenchOverlay = false,
                showPartSheet = false,
                showBusinessEmpire = false
            )
        }
    }

    fun setPartsMarketTab(tab: Int) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(partsMarketTab = tab) }
    }

    fun closePartsMarket() {
        _ui.update { it.copy(showPartsMarket = false) }
    }

    fun openWorkbenchOverlay(tab: Int = 0) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update {
            it.copy(
                showWorkbenchOverlay = true,
                workbenchTab = tab,
                showTachkitoPhone = false,
                showPartSheet = false,
                showBusinessEmpire = false,
                showPartsMarket = false
            )
        }
    }

    fun setWorkbenchTab(tab: Int) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(workbenchTab = tab) }
    }

    fun closeWorkbenchOverlay() {
        _ui.update { it.copy(showWorkbenchOverlay = false) }
    }

    fun openPartSheet(part: PartType? = null) {
        audio.playSfx(GarageSfx.POP_CLICK)
        advanceTutorialIf(TutorialStep.INSPECT_CAR, TutorialStep.ORDER_PART_DELIVERY)
        _ui.update {
            it.copy(
                showPartSheet = true,
                selectedPart = part ?: it.selectedPart ?: PartType.BODY_RUST_PANELS,
                activeZone = part?.zone ?: it.activeZone,
                showTachkitoPhone = false,
                showWorkbenchOverlay = false,
                showBusinessEmpire = false,
                showPartsMarket = false
            )
        }
    }

    fun closePartSheet() {
        _ui.update { it.copy(showPartSheet = false) }
    }

    fun closeAllOverlays() {
        _ui.update {
            it.copy(
                showTachkitoPhone = false,
                showWorkbenchOverlay = false,
                showPartSheet = false,
                showBusinessEmpire = false,
                showPartsMarket = false,
                showGraphicsSettings = false,
                showToastCelebration = false,
                activeMiniGame = null,
                hagglingListingId = null,
                sellingMode = false
            )
        }
    }

    // ===================== DYNAMIC GARAGE HAZARDS («ПОМЕХИ»), MINI-GAMES & 3D CALLOUTS =====================

    private fun spawnCallout(
        text: String,
        worldX: Float = -1.65f,
        worldY: Float = 1.65f,
        worldZ: Float = -0.35f,
        colorHex: Long = 0xFFFFB020
    ) {
        val calloutId = System.nanoTime()
        _ui.update {
            it.copy(worldCallout = WorldCallout(calloutId, text, worldX, worldY, worldZ, colorHex))
        }
        viewModelScope.launch {
            delay(1650)
            _ui.update { st ->
                if (st.worldCallout?.id == calloutId) st.copy(worldCallout = null) else st
            }
        }
    }

    fun spawnRandomHazard(forcedType: GarageHazardType? = null) {
        val pool = listOf(
            GarageHazardType.POWER_OUTAGE,
            GarageHazardType.OIL_SPILL,
            GarageHazardType.STILL_OVERPRESSURE,
            GarageHazardType.SCANNER_STATIC
        )
        val type = forcedType ?: pool.random()
        val clicks = if (type == GarageHazardType.POWER_OUTAGE) 2 else 3
        val hazard = ActiveGarageHazard(
            id = UUID.randomUUID().toString(),
            type = type,
            severity = 1f,
            remainingClicks = clicks,
            maxClicks = clicks
        )
        audio.playSfx(if (type == GarageHazardType.STILL_OVERPRESSURE) GarageSfx.SCANNER_STEAM else GarageSfx.CENSOR_BEEP)
        val (cx, cy, cz) = when (type) {
            GarageHazardType.POWER_OUTAGE -> Triple(-4.3f, 1.85f, -4.4f)
            GarageHazardType.OIL_SPILL -> Triple(-0.25f, 0.45f, 1.85f)
            GarageHazardType.STILL_OVERPRESSURE -> Triple(3.8f, 1.8f, -3.5f)
            else -> Triple(0f, 1.6f, 0f)
        }
        spawnCallout("ПОМЕХА!", cx, cy, cz, type.accentHex)
        _ui.update {
            it.copy(
                activeHazard = hazard,
                grandpa = GrandpaDialogue(
                    mood = GrandpaMood.SHOCKED,
                    text = "${type.title} ${type.shortAlert}",
                    shakeNonce = System.nanoTime()
                ),
                grandpaBannerVisible = true
            )
        }
    }

    fun walkToActiveHazard() {
        val hazard = _ui.value.activeHazard ?: return
        val wp = when (hazard.type) {
            GarageHazardType.POWER_OUTAGE -> WalkWaypoint.FUSE_BOX
            GarageHazardType.OIL_SPILL -> WalkWaypoint.CENTER
            GarageHazardType.STILL_OVERPRESSURE -> WalkWaypoint.GRANDPA
            else -> WalkWaypoint.WORKBENCH
        }
        walkTo(wp)
    }

    fun workOnActiveHazard() {
        val hazard = _ui.value.activeHazard ?: return
        swingHandTool()
        val nextLeft = (hazard.remainingClicks - 1).coerceAtLeast(0)
        val (cx, cy, cz) = when (hazard.type) {
            GarageHazardType.POWER_OUTAGE -> Triple(-4.3f, 1.85f, -4.4f)
            GarageHazardType.OIL_SPILL -> Triple(-0.25f, 0.55f, 1.85f)
            GarageHazardType.STILL_OVERPRESSURE -> Triple(3.8f, 1.8f, -3.5f)
            else -> Triple(-1.65f, 1.7f, -0.35f)
        }
        if (nextLeft > 0) {
            audio.playSfx(
                when (hazard.type) {
                    GarageHazardType.STILL_OVERPRESSURE -> GarageSfx.SCANNER_STEAM
                    GarageHazardType.POWER_OUTAGE -> GarageSfx.BOLT_RATCHET
                    else -> GarageSfx.POP_CLICK
                }
            )
            spawnCallout("ЕЩЁ $nextLeft!", cx, cy, cz, hazard.type.accentHex)
            _ui.update { it.copy(activeHazard = hazard.copy(remainingClicks = nextLeft)) }
        } else {
            val cur = career.value
            val bonus = hazard.type.rewardRubles
            audio.playSfx(GarageSfx.CASH_CHIME)
            triggerBurst(ParticleType.POLISH_STARS, "УСТРАНЕНО! +${formatRubles(bonus)}")
            spawnCallout("+${formatRubles(bonus)}!", cx, cy, cz, 0xFF46E078)
            val nextCareer = when (hazard.type) {
                GarageHazardType.STILL_OVERPRESSURE -> cur.copy(
                    rubles = cur.rubles + bonus,
                    reputation = cur.reputation + 4,
                    vaporCharge = 100,
                    stillBatchProgress = 100
                )
                else -> cur.copy(
                    rubles = cur.rubles + bonus,
                    reputation = cur.reputation + 3
                )
            }
            persistCareer(nextCareer)
            _ui.update {
                it.copy(
                    activeHazard = null,
                    grandpa = GrandpaDialogue(
                        mood = GrandpaMood.HAPPY,
                        text = if (hazard.type == GarageHazardType.STILL_OVERPRESSURE) {
                            "Вовремя стравил! Аппарат выдал двойной первач 100% + ${formatRubles(bonus)}!"
                        } else {
                            "Красавчик! Помеху «${hazard.type.title}» устранили на раз-два! +${formatRubles(bonus)}!"
                        }
                    ),
                    grandpaBannerVisible = true
                )
            }
        }
    }

    fun launchRepairMiniGame(partType: PartType) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val part = car.parts.firstOrNull { it.partType == partType } ?: return

        if (partType.isWorkSurface) {
            if (part.workStage >= 3 && part.condition >= 98) return
            val stageCost = ((partType.usedPrice / 3) * cur.partDiscountMultiplier()).toInt().coerceAtLeast(500)
            if (cur.rubles < stageCost) {
                notEnoughMoneyMessage(stageCost)
                return
            }
            audio.playSfx(GarageSfx.POP_CLICK)
            val isWelding = partType == PartType.FLOOR_PAN || partType == PartType.SIDE_SILLS
            _ui.update {
                it.copy(
                    showPartSheet = false,
                    activeMiniGame = ActiveRepairMiniGame(
                        id = System.nanoTime(),
                        mode = RepairMiniGameMode.WELD_OR_GRIND,
                        partType = partType,
                        title = if (isWelding) "Сварка: ${partType.displayName}" else "Зачистка/Покраска: ${partType.displayName}",
                        subtitle = "Попади в зелёно-золотую дугу 3 раза — получишь комбо-бонус за идеальный шов!",
                        requiredHits = 3,
                        currentHits = 0
                    )
                )
            }
        } else {
            if (!part.installed) return
            val blocker = findBlockerPart(car, partType)
            if (blocker != null) {
                audio.playSfx(GarageSfx.POP_CLICK)
                _ui.update {
                    it.copy(
                        selectedPart = blocker,
                        grandpa = GrandpaDialogue(GrandpaMood.HAPPY, "Сначала скрути сверху «${blocker.displayName}»!"),
                        grandpaBannerVisible = true
                    )
                }
                return
            }
            audio.playSfx(GarageSfx.POP_CLICK)
            val hitsNeeded = (part.boltsTightened - (cur.wrenchLevel - 1)).coerceIn(2, 4)
            _ui.update {
                it.copy(
                    showPartSheet = false,
                    activeMiniGame = ActiveRepairMiniGame(
                        id = System.nanoTime(),
                        mode = RepairMiniGameMode.TORQUE_WRENCH,
                        partType = partType,
                        title = "Снятие: ${partType.displayName}",
                        subtitle = "Жми, когда стрелка в зелёной зоне! Промах может заклинить ржавый болт!",
                        requiredHits = hitsNeeded,
                        currentHits = 0
                    )
                )
            }
        }
    }

    fun launchEngineTunerMiniGame() {
        val car = career.value.activeCar ?: return
        if (!_ui.value.engineRunning) {
            toggleIgnition()
            if (!_ui.value.engineRunning) return
        }
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update {
            it.copy(
                activeMiniGame = ActiveRepairMiniGame(
                    id = System.nanoTime(),
                    mode = RepairMiniGameMode.ENGINE_TUNER,
                    partType = PartType.SPARK_PLUGS,
                    title = "Резонанс карбюратора и зажигания",
                    subtitle = "Совмести красную волну мотора с зелёным эталоном для +2 500 ₽ и +12% к мотору!",
                    requiredHits = 1,
                    currentHits = 0
                )
            )
        }
    }

    fun onMiniGameTap(perfect: Boolean) {
        val mg = _ui.value.activeMiniGame ?: return
        if (mg.seizedBoltJam) return
        swingHandTool()

        if (perfect) {
            val nextHits = mg.currentHits + 1
            val nextCombo = (_ui.value.comboCount + 1).coerceAtMost(25)
            audio.playSfx(if (mg.mode == RepairMiniGameMode.WELD_OR_GRIND) GarageSfx.WELD_ARC else GarageSfx.BOLT_RATCHET)
            spawnCallout(
                text = if (nextCombo >= 2) "В ТОЧКУ! ×$nextCombo" else "КЛАЦ!",
                colorHex = if (nextCombo >= 3) 0xFF46E078 else 0xFFFFB020
            )
            if (nextHits >= mg.requiredHits) {
                val comboBonus = 450 + nextCombo * 220
                _ui.update { it.copy(activeMiniGame = null, comboCount = nextCombo) }
                if (mg.mode == RepairMiniGameMode.WELD_OR_GRIND) {
                    advanceSurfaceWork(mg.partType)
                    val c = career.value
                    persistCareer(c.copy(rubles = c.rubles + comboBonus))
                    triggerBurst(ParticleType.POLISH_STARS, "КОМБО ×$nextCombo! +${formatRubles(comboBonus)}")
                } else {
                    forceRemovePartWithBonus(mg.partType, comboBonus)
                }
            } else {
                _ui.update {
                    it.copy(
                        comboCount = nextCombo,
                        activeMiniGame = mg.copy(currentHits = nextHits)
                    )
                }
            }
        } else {
            audio.playSfx(GarageSfx.CENSOR_BEEP)
            val jamChance = if (career.value.empire.graphics.hazardsEnabled && mg.mode == RepairMiniGameMode.TORQUE_WRENCH) 0.48f else 0.20f
            val jammed = Random.nextFloat() < jamChance
            spawnCallout(if (jammed) "ПРИКИПЕЛ!" else "МИМО!", colorHex = 0xFFFF4F63)
            _ui.update {
                it.copy(
                    comboCount = 0,
                    activeMiniGame = mg.copy(seizedBoltJam = jammed)
                )
            }
        }
    }

    fun clearMiniGameSeizedJam() {
        val mg = _ui.value.activeMiniGame ?: return
        swingHandTool()
        audio.playSfx(GarageSfx.SPRAY_MIST)
        triggerBurst(ParticleType.VAPOR_MINT, "WD-40 СРАБОТАЛ!")
        spawnCallout("WD-40!", colorHex = 0xFF2CE8B3)
        _ui.update { it.copy(activeMiniGame = mg.copy(seizedBoltJam = false)) }
    }

    fun completeEngineTunerMiniGame() {
        val cur = career.value
        val car = cur.activeCar ?: return
        val nextCombo = (_ui.value.comboCount + 1).coerceAtMost(25)
        val reward = 2500 + nextCombo * 200
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "РЕЗОНАНС 100%! +${formatRubles(reward)}")
        spawnCallout("РЕЗОНАНС 100%!", colorHex = 0xFF46E078)

        val weakest = car.parts
            .filter { it.partType.zone == CarZone.ENGINE && it.installed && it.condition < 100 }
            .minByOrNull { it.condition }
        val updatedParts = if (weakest != null) {
            car.parts.map {
                if (it.partType == weakest.partType) it.copy(condition = (it.condition + 12).coerceAtMost(100), diagnosed = true)
                else it
            }
        } else car.parts

        persistCareer(
            cur.copy(
                rubles = cur.rubles + reward,
                reputation = cur.reputation + 4,
                activeCar = car.copy(parts = updatedParts)
            )
        )
        _ui.update {
            it.copy(
                activeMiniGame = null,
                comboCount = nextCombo,
                grandpa = GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "Вот это настройка зажигания!! Мотор поёт, +${formatRubles(reward)} и подтянули «${weakest?.partType?.displayName ?: "движок"}»!"
                ),
                grandpaBannerVisible = true
            )
        }
    }

    fun dismissMiniGame() {
        _ui.update { it.copy(activeMiniGame = null) }
    }

    private fun forceRemovePartWithBonus(partType: PartType, bonusRubles: Int) {
        val cur = career.value
        val car = cur.activeCar ?: return
        if (_ui.value.engineRunning && partType.zone == CarZone.ENGINE) {
            _ui.update { it.copy(engineRunning = false) }
            audio.updateFromCar(car, false, _ui.value.engineRpm)
        }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.BOLT_POP, "СНЯТО ИДЕАЛЬНО! +${formatRubles(bonusRubles)}")
        val updatedParts = car.parts.map { p ->
            when {
                p.partType == partType -> p.copy(boltsTightened = 0, installed = false, diagnosed = true)
                partType.name in p.partType.blockedBy -> p.copy(diagnosed = true)
                else -> p
            }
        }
        persistCareer(
            cur.copy(
                rubles = cur.rubles + bonusRubles,
                activeCar = car.copy(parts = updatedParts)
            )
        )
        openPartSheet(partType)
        showGrandpa(
            GrandpaDialogue(
                mood = GrandpaMood.HAPPY,
                text = "Мастерски скрутил «${partType.displayName}»! +${formatRubles(bonusRubles)} за чистую работу — теперь ставь новую!"
            )
        )
    }

    /**
     * Master First-Person 3D Interaction Dispatcher!
     */
    fun interactWithTarget(target: FocusedTarget) {
        swingHandTool()
        val tool = _ui.value.equippedTool
        when (target) {
            is FocusedTarget.FuseBox -> {
                if (_ui.value.activeHazard?.type == GarageHazardType.POWER_OUTAGE) {
                    workOnActiveHazard()
                } else {
                    audio.playSfx(GarageSfx.POP_CLICK)
                    spawnCallout("220V OK!", -4.3f, 1.85f, -4.4f, 0xFF46E078)
                    showGrandpa(
                        GrandpaDialogue(
                            mood = GrandpaMood.HAPPY,
                            text = "Автоматы в щитке держат ровно! Если свет начнёт моргать — беги сюда щёлкать рубильник!"
                        )
                    )
                }
            }
            is FocusedTarget.OilSpill -> {
                if (_ui.value.activeHazard?.type == GarageHazardType.OIL_SPILL) {
                    workOnActiveHazard()
                } else {
                    audio.playSfx(GarageSfx.POP_CLICK)
                    showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, "Пол чистый, ни капли масла!"))
                }
            }
            is FocusedTarget.DeliveryCrate -> pickupDeliveryCrate()
            is FocusedTarget.HiredWorkerNpc -> {
                audio.playSfx(GarageSfx.POP_CLICK)
                showGrandpa(
                    GrandpaDialogue(
                        mood = GrandpaMood.HAPPY,
                        text = "${target.workerName} (${target.roleLabel}) трудится в поте лица! Нажми «Бизнес → Работники», чтобы менять ему задачи."
                    )
                )
            }
            is FocusedTarget.HoodLatch -> toggleHood()
            is FocusedTarget.LiftLever -> toggleLift()
            is FocusedTarget.Grandpa -> {
                val car = career.value.activeCar
                if (car != null && car.isReadyForToast) {
                    openToastCelebration()
                } else {
                    audio.playSfx(GarageSfx.POP_CLICK)
                    val tip = when {
                        _ui.value.activeDelivery != null -> "У ворот стоит доставка запчастей! Подойди к ящику и забери на склад!"
                        car == null -> "Бокс №1 пустой! Открой «Тачкито», купи ржавое корыто или зайди в «Бизнес» развивать автоимперию!"
                        car.floorHoleLevel > 0.35f -> "Подними тачку на подъёмнике и ввари латки в днище сваркой!"
                        car.rustLevel > 0.35f -> "Бери болгарку внизу и счищай рыжики с кузова, потом грунт и глянец!"
                        else -> "Открой капот, послушай мотор или дунь моим первач-сканером — всё как на рентгене!"
                    }
                    showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, tip))
                }
            }
            is FocusedTarget.MoonshineStill -> {
                if (_ui.value.activeHazard?.type == GarageHazardType.STILL_OVERPRESSURE) {
                    workOnActiveHazard()
                } else {
                    collectStillBatchIncome()
                }
            }
            is FocusedTarget.Workbench -> openWorkbenchOverlay(tab = 0)
            is FocusedTarget.GarageGate -> {
                val existing = _ui.value.customerBay
                if (existing == null || existing.leaving) {
                    summonCustomerCar(GameCatalog.sideJobsCatalog.random(), silent = false)
                } else {
                    audio.playSfx(GarageSfx.POP_CLICK)
                    showGrandpa(
                        GrandpaDialogue(
                            GrandpaMood.HAPPY,
                            "В Боксе №2 уже стоит ${existing.job.carLabel} (${existing.job.neighborName})! Подойди и почини!"
                        )
                    )
                }
            }
            is FocusedTarget.CustomerHotspot -> workOnCustomerBayCar()
            is FocusedTarget.CarPart -> {
                advanceTutorialIf(TutorialStep.INSPECT_CAR, TutorialStep.ORDER_PART_DELIVERY)
                val partType = target.partType
                if (tool == EquippedTool.SCANNER) {
                    activateMoonshineScanner()
                    return
                }
                if (partType.isWorkSurface && tool in setOf(EquippedTool.GRINDER, EquippedTool.WELDER, EquippedTool.SPRAY_POLISH)) {
                    val car = career.value.activeCar
                    val partState = car?.parts?.firstOrNull { it.partType == partType }
                    if (partState != null && partState.workStage < 3) {
                        if (career.value.empire.graphics.miniGamesEnabled) {
                            launchRepairMiniGame(partType)
                        } else {
                            advanceSurfaceWork(partType)
                        }
                        return
                    }
                }
                if (!partType.isWorkSurface && tool == EquippedTool.WRENCH) {
                    val car = career.value.activeCar
                    val partState = car?.parts?.firstOrNull { it.partType == partType }
                    if (partState != null && partState.installed && partState.condition < 85 && findBlockerPart(car, partType) == null) {
                        if (career.value.empire.graphics.miniGamesEnabled) {
                            launchRepairMiniGame(partType)
                        } else {
                            unboltOrRemovePart(partType)
                            val after = career.value.activeCar?.parts?.firstOrNull { it.partType == partType }
                            if (after != null && !after.installed) {
                                openPartSheet(partType)
                            }
                        }
                        return
                    }
                }
                openPartSheet(partType)
            }
        }
    }

    // ===================== BUSINESS EMPIRE: PROPERTIES, RENOVATION, EQUIPMENT & STAFF =====================

    fun buyProperty(propertyId: String) {
        val cur = career.value
        val spec = BusinessCatalog.propertyById(propertyId)
        if (cur.empire.properties.any { it.propertyId == propertyId }) return
        if (cur.rubles < spec.buyPrice) {
            notEnoughMoneyMessage(spec.buyPrice)
            return
        }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.CONFETTI, "КУПЛЕНО: ${spec.name}!")
        val updatedList = cur.empire.properties + OwnedProperty(propertyId = propertyId, renovationStage = 0)
        persistCareer(
            cur.copy(
                rubles = cur.rubles - spec.buyPrice,
                reputation = cur.reputation + 20,
                empire = cur.empire.copy(
                    activePropertyId = propertyId,
                    properties = updatedList
                )
            )
        )
        showGrandpa(
            GrandpaDialogue(
                mood = GrandpaMood.HAPPY,
                text = "Ого-го!! Мы купили «${spec.name}»! Отремонтируй стены и пол, поставь оборудование и найми мастеров!"
            )
        )
    }

    fun renovateProperty(propertyId: String) {
        val cur = career.value
        val owned = cur.empire.properties.firstOrNull { it.propertyId == propertyId } ?: return
        if (owned.renovationStage >= 4) return
        val spec = BusinessCatalog.propertyById(propertyId)
        val cost = (spec.renovationStepCost * (1f + owned.renovationStage * 0.35f)).toInt()
        if (cur.rubles < cost) {
            notEnoughMoneyMessage(cost)
            return
        }
        audio.playSfx(GarageSfx.WELD_ARC)
        val nextStage = owned.renovationStage + 1
        triggerBurst(ParticleType.POLISH_STARS, "РЕМОНТ ${nextStage * 25}%!")
        val updatedProps = cur.empire.properties.map {
            if (it.propertyId == propertyId) it.copy(renovationStage = nextStage) else it
        }
        persistCareer(
            cur.copy(
                rubles = cur.rubles - cost,
                reputation = cur.reputation + 8,
                empire = cur.empire.copy(properties = updatedProps)
            )
        )
        showGrandpa(
            GrandpaDialogue(
                mood = GrandpaMood.HAPPY,
                text = "Ремонт в «${spec.name}» уже на ${nextStage * 25}%! Светлее, чище и доход вырос!"
            )
        )
    }

    fun selectActiveProperty(propertyId: String) {
        val cur = career.value
        if (cur.empire.properties.none { it.propertyId == propertyId }) return
        audio.playSfx(GarageSfx.POP_CLICK)
        val spec = BusinessCatalog.propertyById(propertyId)
        persistCareer(cur.copy(empire = cur.empire.copy(activePropertyId = propertyId)))
        triggerBurst(ParticleType.BOLT_POP, spec.name)
    }

    fun installEquipment(propertyId: String, eq: GarageEquipmentType) {
        val cur = career.value
        val owned = cur.empire.properties.firstOrNull { it.propertyId == propertyId } ?: return
        val spec = BusinessCatalog.propertyById(propertyId)
        if (eq.name in owned.installedEquipment) return
        if (owned.installedEquipment.size >= spec.maxEquipmentSlots) {
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "В «${spec.name}» все ${spec.maxEquipmentSlots} слотов заняты! Купи помещение побольше в разделе «Базы»!"
                )
            )
            return
        }
        if (cur.rubles < eq.cost) {
            notEnoughMoneyMessage(eq.cost)
            return
        }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "УСТАНОВЛЕНО: ${eq.title}!")
        val updatedProps = cur.empire.properties.map {
            if (it.propertyId == propertyId) it.copy(installedEquipment = it.installedEquipment + eq.name)
            else it
        }
        persistCareer(
            cur.copy(
                rubles = cur.rubles - eq.cost,
                reputation = cur.reputation + 6,
                empire = cur.empire.copy(properties = updatedProps)
            )
        )
    }

    fun hireWorker(workerId: String) {
        val cur = career.value
        if (cur.empire.workers.any { it.workerId == workerId }) return
        val spec = BusinessCatalog.workerById(workerId)
        val totalSlots = cur.empire.properties.sumOf { BusinessCatalog.propertyById(it.propertyId).maxWorkers }
        if (cur.empire.workers.size >= totalSlots) {
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "Мест для работников больше нет ($totalSlots/$totalSlots)! Купи ещё один гараж или СТО!"
                )
            )
            return
        }
        if (cur.rubles < spec.hireCost) {
            notEnoughMoneyMessage(spec.hireCost)
            return
        }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.CONFETTI, "НАНЯТ: ${spec.name}!")
        val newWorker = HiredWorker(
            workerId = workerId,
            level = 1,
            assignedPropertyId = cur.empire.activePropertyId,
            taskName = WorkerTask.REPAIR_CLIENTS.name
        )
        persistCareer(
            cur.copy(
                rubles = cur.rubles - spec.hireCost,
                reputation = cur.reputation + 10,
                empire = cur.empire.copy(workers = cur.empire.workers + newWorker)
            )
        )
        showGrandpa(
            GrandpaDialogue(
                mood = GrandpaMood.HAPPY,
                text = "${spec.name} уже вышел на смену прямо в гараже! Будет приносить пассивный доход и помогать с клиентами!"
            )
        )
    }

    fun upgradeWorker(workerId: String) {
        val cur = career.value
        val worker = cur.empire.workers.firstOrNull { it.workerId == workerId } ?: return
        if (worker.level >= 5) return
        val spec = BusinessCatalog.workerById(workerId)
        val cost = (spec.hireCost * (0.65f + worker.level * 0.45f)).toInt()
        if (cur.rubles < cost) {
            notEnoughMoneyMessage(cost)
            return
        }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "${spec.name} УР.${worker.level + 1}!")
        val updated = cur.empire.workers.map {
            if (it.workerId == workerId) it.copy(level = it.level + 1) else it
        }
        persistCareer(cur.copy(rubles = cur.rubles - cost, empire = cur.empire.copy(workers = updated)))
    }

    fun setWorkerTask(workerId: String, task: WorkerTask) {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value
        val updated = cur.empire.workers.map {
            if (it.workerId == workerId) it.copy(taskName = task.name) else it
        }
        persistCareer(cur.copy(empire = cur.empire.copy(workers = updated)))
    }

    // ===================== PARTS FLEA MARKET («ЗАПЧАСТИТО») & 3D DELIVERY TRUCK / COURIER =====================

    fun refreshPartsMarket() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(partListings = BusinessCatalog.generatePartsMarketListings(career.value)) }
    }

    fun hagglePartListing(listingId: String) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { st ->
            val updated = st.partListings.map { item ->
                if (item.id != listingId || item.haggled) return@map item
                val discount = if (item.isNew) 0.06f else 0.14f
                val nextPrice = ((item.price * (1f - discount)) / 50).toInt() * 50
                item.copy(price = nextPrice.coerceAtLeast(300), haggled = true)
            }
            st.copy(partListings = updated)
        }
        triggerBurst(ParticleType.BOLT_POP, "СТОРГОВАЛИСЬ!")
    }

    fun orderPartFromMarket(listingId: String) {
        val cur = career.value
        val listing = _ui.value.partListings.firstOrNull { it.id == listingId } ?: return
        if (cur.rubles < listing.price) {
            notEnoughMoneyMessage(listing.price)
            return
        }

        val item = InventoryPartItem(
            id = UUID.randomUUID().toString(),
            partTypeName = listing.partTypeName,
            condition = listing.condition,
            isNew = listing.isNew
        )
        persistCareer(cur.copy(rubles = cur.rubles - listing.price))

        audio.playSfx(if (listing.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE) GarageSfx.BOLT_RATCHET else GarageSfx.POP_CLICK)
        val existingDeliv = _ui.value.activeDelivery
        val newDelivery = if (existingDeliv != null) {
            existingDeliv.copy(items = existingDeliv.items + item)
        } else {
            ActiveDelivery(
                id = UUID.randomUUID().toString(),
                deliveryModeName = listing.deliveryModeName,
                sellerName = listing.sellerName,
                items = listOf(item),
                arrived = true
            )
        }

        val arrivalMsg = if (listing.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE) {
            "Грузовик «${listing.sellerName}» уже подъезжает к воротам с «${listing.partType.displayName}»! Подойди к ящику и забери!"
        } else {
            "Частник ${listing.sellerName} несёт «${listing.partType.displayName}» прямо к воротам! Выйди и забери коробку!"
        }

        advanceTutorialIf(TutorialStep.ORDER_PART_DELIVERY, TutorialStep.HELP_NEIGHBOR)
        triggerBurst(ParticleType.BOLT_POP, if (listing.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE) "ЕДЕТ ГРУЗОВИК!" else "ИДЁТ КУРЬЕР!")
        _ui.update { st ->
            st.copy(
                showPartsMarket = false,
                partListings = st.partListings.filterNot { it.id == listingId },
                activeDelivery = newDelivery,
                teleportRequest = System.nanoTime() to WalkWaypoint.DELIVERY_GATE,
                grandpa = GrandpaDialogue(GrandpaMood.HAPPY, arrivalMsg),
                grandpaBannerVisible = true
            )
        }
    }

    fun pickupDeliveryCrate() {
        val delivery = _ui.value.activeDelivery ?: return
        val cur = career.value
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "НА СКЛАД: +${delivery.items.size} ШТ.")
        persistCareer(
            cur.copy(
                empire = cur.empire.copy(
                    partsInventory = cur.empire.partsInventory + delivery.items
                )
            )
        )
        advanceTutorialIf(TutorialStep.ORDER_PART_DELIVERY, TutorialStep.HELP_NEIGHBOR)
        _ui.update {
            it.copy(
                activeDelivery = null,
                grandpa = GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "Отлично! Запчасти (${delivery.items.size} шт.) убрали на склад — теперь ставь их на машину бесплатно!"
                ),
                grandpaBannerVisible = true
            )
        }
    }

    fun installPartFromWarehouse(partType: PartType, itemId: String) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val invItem = cur.empire.partsInventory.firstOrNull { it.id == itemId && it.partType == partType } ?: return

        val blocker = findBlockerPart(car, partType)
        if (blocker != null) {
            _ui.update {
                it.copy(
                    selectedPart = blocker,
                    grandpa = GrandpaDialogue(
                        mood = GrandpaMood.HAPPY,
                        text = "Сначала сними «${blocker.displayName}», чтобы поставить «${partType.displayName}» со склада!"
                    ),
                    grandpaBannerVisible = true
                )
            }
            return
        }

        swingHandTool()
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "СО СКЛАДА (${invItem.condition}%)!")

        val updatedParts = car.parts.map {
            if (it.partType == partType) {
                it.copy(
                    condition = invItem.condition,
                    installed = true,
                    boltsTightened = partType.maxBolts,
                    isUsedPart = !invItem.isNew,
                    diagnosed = true,
                    workStage = 3
                )
            } else it
        }
        val nextInv = cur.empire.partsInventory.filterNot { it.id == itemId }
        persistCareer(
            cur.copy(
                activeCar = car.copy(parts = updatedParts),
                empire = cur.empire.copy(partsInventory = nextInv)
            )
        )
        showGrandpa(
            GrandpaDialogue(
                mood = GrandpaMood.HAPPY,
                text = "Поставили «${partType.displayName}» (${invItem.condition}%) прямо со склада — сэкономили кучу денег!"
            )
        )
    }

    fun sellWarehousePart(itemId: String) {
        val cur = career.value
        val item = cur.empire.partsInventory.firstOrNull { it.id == itemId } ?: return
        val price = ((if (item.isNew) item.partType.newPrice else item.partType.usedPrice) * 0.65f).toInt()
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.CASH_COINS, "+${formatRubles(price)}")
        persistCareer(
            cur.copy(
                rubles = cur.rubles + price,
                empire = cur.empire.copy(partsInventory = cur.empire.partsInventory.filterNot { it.id == itemId })
            )
        )
    }

    // ===================== BAY #2 LIVING DRIVE-IN CUSTOMER CARS =====================

    fun summonCustomerCar(job: SideJob, silent: Boolean = false) {
        if (!silent) {
            audio.playSfx(GarageSfx.BOLT_RATCHET)
            triggerBurst(ParticleType.BOLT_POP, "ЗАКАТЫВАЕТСЯ ${job.carLabel.uppercase()}!")
        }
        _ui.update {
            it.copy(
                showWorkbenchOverlay = false,
                customerBay = CustomerBayState(
                    job = job,
                    progress = 0,
                    carRollProgress = 0f,
                    leaving = false,
                    bodyColorHex = customerCarPalette.random(),
                    shirtColorHex = customerShirtPalette.random()
                )
            )
        }
        if (!silent) {
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "${job.neighborName} закатил «${job.carLabel}» в Бокс №2! Подойди к нему и помоги (${job.title})!"
                )
            )
        }
    }

    fun workOnCustomerBayCar() {
        val bay = _ui.value.customerBay ?: return
        if (bay.leaving) return

        val idealTool = when (bay.job.iconType) {
            "WELD" -> EquippedTool.WELDER
            "GRIND" -> EquippedTool.GRINDER
            "POLISH" -> EquippedTool.SPRAY_POLISH
            else -> EquippedTool.WRENCH
        }
        val matchedBonus = _ui.value.equippedTool == idealTool
        if (_ui.value.equippedTool == EquippedTool.HANDS || _ui.value.equippedTool == EquippedTool.SCANNER) {
            _ui.update { it.copy(equippedTool = idealTool) }
        }
        swingHandTool()

        val (sfx, burst) = when (bay.job.iconType) {
            "WELD" -> GarageSfx.WELD_ARC to ParticleType.WELD_ARCS
            "GRIND" -> GarageSfx.GRINDER_SPARK to ParticleType.GRIND_SPARKS
            "POLISH" -> GarageSfx.SPRAY_MIST to ParticleType.POLISH_STARS
            else -> GarageSfx.BOLT_RATCHET to ParticleType.BOLT_POP
        }
        audio.playSfx(sfx)

        val nextProgress = (bay.progress + 1).coerceAtMost(bay.job.requiredTaps)
        val finished = nextProgress >= bay.job.requiredTaps

        if (finished) {
            val cur = career.value
            val toolMult = if (matchedBonus) 1.15f else 1.0f
            val reward = (bay.job.rewardRubles * (1f + (cur.wrenchLevel - 1) * 0.12f) * toolMult).toInt()
            audio.playSfx(GarageSfx.CASH_CHIME)
            triggerBurst(ParticleType.CASH_COINS, "+${formatRubles(reward)} ОТ СОСЕДА!")
            persistCareer(
                cur.copy(
                    rubles = cur.rubles + reward,
                    reputation = cur.reputation + 5,
                    stillBatchProgress = (cur.stillBatchProgress + 18).coerceAtMost(100)
                )
            )
            advanceTutorialIf(TutorialStep.HELP_NEIGHBOR, TutorialStep.OPEN_EMPIRE)
            _ui.update {
                it.copy(
                    customerBay = bay.copy(progress = nextProgress),
                    grandpa = GrandpaDialogue(
                        mood = GrandpaMood.HAPPY,
                        text = "${bay.job.neighborName} доволен как слон! +${formatRubles(reward)} в карман!"
                    ),
                    grandpaBannerVisible = true
                )
            }
            viewModelScope.launch {
                delay(1200)
                _ui.update { st -> st.copy(customerBay = st.customerBay?.copy(leaving = true)) }
                delay(2300)
                _ui.update { it.copy(customerBay = null) }
                delay(3200)
                if (_ui.value.customerBay == null) {
                    val others = GameCatalog.sideJobsCatalog.filter { it.id != bay.job.id }
                    summonCustomerCar(others.randomOrNull() ?: GameCatalog.sideJobsCatalog.first(), silent = true)
                }
            }
        } else {
            triggerBurst(burst, "${bay.job.actionVerb} ($nextProgress/${bay.job.requiredTaps})")
            _ui.update { it.copy(customerBay = bay.copy(progress = nextProgress)) }
        }
    }

    // ===================== GARAGE ZONES, HOOD, LIFT, IGNITION & SCANNER =====================

    fun selectZone(zone: CarZone) {
        audio.playSfx(GarageSfx.POP_CLICK)
        val cur = career.value
        val car = cur.activeCar
        if (car != null) {
            val updatedCar = when (zone) {
                CarZone.ENGINE -> car.copy(hoodOpen = true, liftRaised = false)
                CarZone.UNDERBODY -> car.copy(hoodOpen = false, liftRaised = true)
                CarZone.BODY, CarZone.TUNING -> car.copy(hoodOpen = false, liftRaised = false)
            }
            if (updatedCar != car) persistCareer(cur.copy(activeCar = updatedCar))
        }
        val wp = when (zone) {
            CarZone.ENGINE -> WalkWaypoint.ENGINE_BAY
            CarZone.UNDERBODY -> WalkWaypoint.UNDER_CAR
            else -> WalkWaypoint.CENTER
        }
        _ui.update { it.copy(activeZone = zone, teleportRequest = System.nanoTime() to wp) }
    }

    fun selectPartInSheet(part: PartType) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(selectedPart = part, activeZone = part.zone) }
    }

    fun toggleHood() {
        val cur = career.value
        val car = cur.activeCar ?: return
        val nextOpen = !car.hoodOpen
        audio.playSfx(GarageSfx.POP_CLICK)
        persistCareer(cur.copy(activeCar = car.copy(hoodOpen = nextOpen, liftRaised = false)))
        _ui.update { it.copy(activeZone = if (nextOpen) CarZone.ENGINE else CarZone.BODY) }
    }

    fun toggleLift() {
        val cur = career.value
        val car = cur.activeCar ?: return
        val nextLift = !car.liftRaised
        audio.playSfx(GarageSfx.BOLT_RATCHET)
        persistCareer(cur.copy(activeCar = car.copy(liftRaised = nextLift, hoodOpen = false)))
        if (nextLift && car.floorHoleLevel > 0.45f) {
            audio.playSfx(GarageSfx.CENSOR_BEEP)
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.SHOCKED,
                    text = "Глянь на это днище, #@%! Сплошное решето! Бери Сварку в руку и вари дыры!",
                    hasCensorBeep = true,
                    shakeNonce = System.nanoTime()
                )
            )
        }
        _ui.update { it.copy(activeZone = if (nextLift) CarZone.UNDERBODY else CarZone.BODY) }
    }

    fun toggleIgnition() {
        val car = career.value.activeCar ?: return
        if (_ui.value.engineRunning) {
            _ui.update { it.copy(engineRunning = false) }
            audio.updateFromCar(car, false, _ui.value.engineRpm)
            return
        }
        if (!car.canStartEngine) {
            audio.playSfx(GarageSfx.CENSOR_BEEP)
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.SHOCKED,
                    text = "Куда ты ключ крутишь, #@%! Полмотора на верстаке лежит — собери сначала поршни и ГБЦ!",
                    hasCensorBeep = true,
                    shakeNonce = System.nanoTime()
                )
            )
            return
        }
        _ui.update { it.copy(engineRunning = true, engineRpm = 950f) }
        audio.updateFromCar(car, true, 950f)
        val brokenEngine = car.parts.filter { it.partType.zone == CarZone.ENGINE && it.condition < 65 }
        val tip = if (brokenEngine.isEmpty()) {
            "Ух, шепчет как часики! Вот это звук — ни стука, ни свиста!"
        } else {
            "Слушай ушами и поддай газку! Слышишь ${brokenEngine.first().partType.faultSymptom.lowercase()}?"
        }
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, tip))
    }

    fun setEngineRpm(rpm: Float) {
        val clamped = rpm.coerceIn(850f, 5200f)
        _ui.update { it.copy(engineRpm = clamped) }
        audio.updateFromCar(career.value.activeCar, _ui.value.engineRunning, clamped)
    }

    fun activateMoonshineScanner() {
        val cur = career.value
        val car = cur.activeCar ?: return
        if (_ui.value.scannerActive) return
        if (cur.vaporCharge < 20) {
            showGrandpa(
                GrandpaDialogue(
                    mood = GrandpaMood.HAPPY,
                    text = "Погоди, внучок, змеевик ещё греется! Подойди к медному аппарату в углу и поддай жару!"
                )
            )
            return
        }
        swingHandTool()
        audio.playSfx(GarageSfx.SCANNER_STEAM)
        triggerBurst(ParticleType.VAPOR_MINT, "ПЕРВАЧ-РЕНТГЕН!")

        val revealLimit = 3 + cur.stillLevel * 2
        var revealed = 0
        val updatedParts = car.parts.map { part ->
            if (!part.diagnosed && part.condition < 68 && revealed < revealLimit) {
                revealed++
                part.copy(diagnosed = true)
            } else part
        }
        persistCareer(
            cur.copy(
                vaporCharge = (cur.vaporCharge - 25).coerceAtLeast(0),
                activeCar = car.copy(parts = updatedParts)
            )
        )
        val worst = updatedParts.filter { it.condition < 65 }.sortedBy { it.condition }.take(2)
        val hintText = if (worst.isEmpty()) {
            "Пар чистый как слеза! Все узлы в идеале — подойди ко мне, чокнемся за ремонт!"
        } else {
            "${GameCatalog.grandpaScannerIntroQuotes.random()} " +
                worst.joinToString("; ") { "${it.partType.displayName} (${it.condition}%)" }
        }
        _ui.update {
            it.copy(
                scannerActive = true,
                grandpa = GrandpaDialogue(GrandpaMood.SCANNER, hintText),
                grandpaBannerVisible = true
            )
        }
        val durationMs = 6000L + cur.stillLevel * 1000L
        viewModelScope.launch {
            delay(durationMs)
            _ui.update { it.copy(scannerActive = false) }
        }
    }

    // ===================== WHOLE-CAR & 4-LAYER ENGINE RESTORATION =====================

    fun findBlockerPart(car: CarProject, target: PartType): PartType? {
        val map = car.parts.associateBy { it.partType }
        for (blockerName in target.blockedBy) {
            val bType = PartType.entries.firstOrNull { it.name == blockerName } ?: continue
            if (map[bType]?.installed == true) return bType
        }
        return null
    }

    fun advanceSurfaceWork(partType: PartType) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val part = car.parts.firstOrNull { it.partType == partType } ?: return
        if (!partType.isWorkSurface || (part.workStage >= 3 && part.condition >= 98)) return

        val stageCost = ((partType.usedPrice / 3) * cur.partDiscountMultiplier()).toInt().coerceAtLeast(500)
        if (cur.rubles < stageCost) {
            notEnoughMoneyMessage(stageCost)
            return
        }
        swingHandTool()
        val nextStage = (part.workStage + 1).coerceAtMost(3)
        val nextCond = when (nextStage) { 1 -> 52; 2 -> 78; else -> 100 }
        val (sfx, burstType, label, quote) = when {
            partType == PartType.FLOOR_PAN || partType == PartType.SIDE_SILLS -> when (nextStage) {
                1 -> Quad(GarageSfx.WELD_ARC, ParticleType.WELD_ARCS, "СВАРКА ЛАТОК!", "Отлично вварил металл! Теперь обработай антикором!")
                2 -> Quad(GarageSfx.SPRAY_MIST, ParticleType.PAINT_MIST, "АНТИКОР!", "Жирненько залили мастикой! Ещё финишный слой!")
                else -> Quad(GarageSfx.CASH_CHIME, ParticleType.POLISH_STARS, "ДНИЩЕ 100%!", "Вот это броня! Лучше завода!")
            }
            else -> when (nextStage) {
                1 -> Quad(GarageSfx.GRINDER_SPARK, ParticleType.GRIND_SPARKS, "ЗАЧИСТКА РЖАВЧИНЫ!", "Рыжики срезали до чистого металла — давай грунт!")
                2 -> Quad(GarageSfx.SPRAY_MIST, ParticleType.PAINT_MIST, "ГРУНТОВКА!", "Ровненько легло! Осталось покрасить и отполировать!")
                else -> Quad(GarageSfx.CASH_CHIME, ParticleType.POLISH_STARS, "ГЛЯНЕЦ 100%!", "Ослепнуть можно от блеска! Красотища!")
            }
        }
        audio.playSfx(sfx)
        triggerBurst(burstType, label)
        val updatedParts = car.parts.map {
            if (it.partType == partType) it.copy(workStage = nextStage, condition = nextCond, diagnosed = true) else it
        }
        persistCareer(
            cur.copy(
                rubles = cur.rubles - stageCost,
                stillBatchProgress = (cur.stillBatchProgress + 8).coerceAtMost(100),
                activeCar = car.copy(parts = updatedParts, partsSpent = car.partsSpent + stageCost)
            )
        )
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, quote))
    }

    fun unboltOrRemovePart(partType: PartType) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val part = car.parts.firstOrNull { it.partType == partType } ?: return
        if (!part.installed) return

        val blocker = findBlockerPart(car, partType)
        if (blocker != null) {
            audio.playSfx(GarageSfx.POP_CLICK)
            _ui.update {
                it.copy(
                    selectedPart = blocker,
                    grandpa = GrandpaDialogue(GrandpaMood.HAPPY, "Сначала скрути сверху «${blocker.displayName}»!"),
                    grandpaBannerVisible = true
                )
            }
            return
        }
        if (_ui.value.engineRunning && partType.zone == CarZone.ENGINE) {
            _ui.update { it.copy(engineRunning = false) }
            audio.updateFromCar(car, false, _ui.value.engineRpm)
        }
        swingHandTool()
        val remainingBolts = (part.boltsTightened - cur.wrenchLevel.coerceAtLeast(1)).coerceAtLeast(0)
        val nowRemoved = remainingBolts == 0
        audio.playSfx(GarageSfx.BOLT_RATCHET)
        triggerBurst(ParticleType.BOLT_POP, if (nowRemoved) "СНЯТО!" else "Болты: $remainingBolts/${partType.maxBolts}")

        val updatedParts = car.parts.map { p ->
            when {
                p.partType == partType -> p.copy(boltsTightened = remainingBolts, installed = !nowRemoved, diagnosed = true)
                nowRemoved && partType.name in p.partType.blockedBy -> p.copy(diagnosed = true)
                else -> p
            }
        }
        persistCareer(cur.copy(activeCar = car.copy(parts = updatedParts)))
        if (nowRemoved) {
            showGrandpa(
                GrandpaDialogue(
                    GrandpaMood.HAPPY,
                    "Деталь снята! Ставь со склада, закажи грузовиком с Барахолки запчастей или купи срочно здесь."
                )
            )
        }
    }

    fun buyAndInstallPart(partType: PartType, buyNew: Boolean) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val blocker = findBlockerPart(car, partType)
        if (blocker != null) {
            _ui.update {
                it.copy(
                    selectedPart = blocker,
                    grandpa = GrandpaDialogue(GrandpaMood.HAPPY, "Сначала сними «${blocker.displayName}»!"),
                    grandpaBannerVisible = true
                )
            }
            return
        }
        val rawPrice = if (buyNew) partType.newPrice else partType.usedPrice
        val price = (rawPrice * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < price) {
            notEnoughMoneyMessage(price)
            return
        }
        swingHandTool()
        val newCond = if (buyNew) 100 else Random.nextInt(72, 85)
        audio.playSfx(if (buyNew) GarageSfx.CASH_CHIME else GarageSfx.BOLT_RATCHET)
        triggerBurst(ParticleType.POLISH_STARS, if (buyNew) "НОВАЯ 100%!" else "Б/У ${newCond}%!")

        val updatedParts = car.parts.map {
            if (it.partType == partType) {
                it.copy(condition = newCond, installed = true, boltsTightened = partType.maxBolts, isUsedPart = !buyNew, diagnosed = true, workStage = 3)
            } else it
        }
        val updatedCar = car.copy(parts = updatedParts, partsSpent = car.partsSpent + price)
        persistCareer(
            cur.copy(
                rubles = cur.rubles - price,
                stillBatchProgress = (cur.stillBatchProgress + 10).coerceAtMost(100),
                activeCar = updatedCar
            )
        )
        val quote = if (updatedCar.isReadyForToast && !updatedCar.toastedWithGrandpa) {
            "Ух, тачка готова (${updatedCar.restorationPercent}%)! Подойди ко мне — чокнемся за ремонт!"
        } else {
            "«${partType.displayName}» установлена ($newCond%)!"
        }
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, quote))
    }

    // ===================== TUNING STUDIO =====================

    fun applyPaint(name: String, hex: Long) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val cost = (3000 * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        audio.playSfx(GarageSfx.SPRAY_MIST)
        triggerBurst(ParticleType.PAINT_MIST, "ЦВЕТ: $name!")
        val updatedParts = car.parts.map {
            if (it.partType == PartType.BODY_RUST_PANELS && it.workStage < 3) it.copy(workStage = 3, condition = maxOf(it.condition, 90)) else it
        }
        persistCareer(cur.copy(rubles = cur.rubles - cost, activeCar = car.copy(parts = updatedParts, partsSpent = car.partsSpent + cost, tuning = car.tuning.copy(paintHex = hex, paintName = name))))
    }

    fun applyPaintFinish(finish: PaintFinish) {
        val cur = career.value
        val car = cur.activeCar ?: return
        if (car.tuning.paintFinish == finish) return
        val cost = (finish.price * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        audio.playSfx(GarageSfx.SPRAY_MIST)
        triggerBurst(ParticleType.POLISH_STARS, finish.label.uppercase())
        persistCareer(cur.copy(rubles = cur.rubles - cost, activeCar = car.copy(partsSpent = car.partsSpent + cost, tuning = car.tuning.copy(paintFinishName = finish.name))))
    }

    fun applyWheelStyle(style: WheelStyle) {
        val cur = career.value
        val car = cur.activeCar ?: return
        if (car.tuning.wheelStyle == style) return
        val cost = (style.price * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        audio.playSfx(GarageSfx.BOLT_RATCHET)
        triggerBurst(ParticleType.POLISH_STARS, style.label)
        persistCareer(cur.copy(rubles = cur.rubles - cost, activeCar = car.copy(partsSpent = car.partsSpent + cost, tuning = car.tuning.copy(wheelStyleName = style.name))))
    }

    fun applyStance(stance: StanceStyle) {
        val cur = career.value
        val car = cur.activeCar ?: return
        if (car.tuning.stance == stance) return
        val cost = (stance.price * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        audio.playSfx(GarageSfx.BOLT_RATCHET)
        triggerBurst(ParticleType.BOLT_POP, stance.label)
        persistCareer(cur.copy(rubles = cur.rubles - cost, activeCar = car.copy(partsSpent = car.partsSpent + cost, tuning = car.tuning.copy(stanceName = stance.name))))
    }

    fun toggleTuningAddon(addon: String, costRaw: Int) {
        val cur = career.value
        val car = cur.activeCar ?: return
        val t = car.tuning
        val owned = when (addon) {
            "STRIPES" -> t.hasRacingStripes; "SPOILER" -> t.hasSpoiler; "TINT" -> t.hasTintedGlass
            "XENON" -> t.hasXenonLights; "EXHAUST" -> t.hasSportExhaust; "TURBO" -> t.hasTurboKit
            else -> false
        }
        val cost = if (owned) 0 else (costRaw * cur.partDiscountMultiplier()).toInt()
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        val nextTuning = when (addon) {
            "STRIPES" -> t.copy(hasRacingStripes = !t.hasRacingStripes)
            "SPOILER" -> t.copy(hasSpoiler = !t.hasSpoiler)
            "TINT" -> t.copy(hasTintedGlass = !t.hasTintedGlass)
            "XENON" -> t.copy(hasXenonLights = !t.hasXenonLights)
            "EXHAUST" -> t.copy(hasSportExhaust = !t.hasSportExhaust)
            "TURBO" -> t.copy(hasTurboKit = !t.hasTurboKit)
            else -> t
        }
        audio.playSfx(if (addon == "TURBO" || addon == "EXHAUST") GarageSfx.WELD_ARC else GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "ТЮНИНГ!")
        val updatedCar = car.copy(partsSpent = car.partsSpent + cost, tuning = nextTuning)
        persistCareer(cur.copy(rubles = cur.rubles - cost, activeCar = updatedCar))
        audio.updateFromCar(updatedCar, _ui.value.engineRunning, _ui.value.engineRpm)
    }

    // ===================== TOAST WITH GRANDPA =====================

    fun openToastCelebration() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(showToastCelebration = true, toastClinked = false, toastQuote = GameCatalog.grandpaToastQuotes.random()) }
    }

    fun clinkGlassesWithGrandpa() {
        if (_ui.value.toastClinked) return
        audio.playSfx(GarageSfx.GLASS_CLINK)
        triggerBurst(ParticleType.CONFETTI, "ЗА УСПЕШНЫЙ РЕМОНТ!")
        val cur = career.value
        persistCareer(
            cur.copy(
                toastLuckBonusActive = true,
                reputation = cur.reputation + 8,
                activeCar = cur.activeCar?.copy(toastedWithGrandpa = true)
            )
        )
        _ui.update {
            it.copy(
                toastClinked = true,
                grandpa = GrandpaDialogue(GrandpaMood.TOAST, "Хорошо пошла! Бафф +10% к цене активен — выставляй в «Тачкито»!"),
                grandpaBannerVisible = true
            )
        }
    }

    fun closeToastCelebration() {
        _ui.update { it.copy(showToastCelebration = false) }
    }

    // ===================== «ТАЧКИТО» (AVITO CLONE) & HAGGLING =====================

    fun toggleFavoriteListing(listingId: String) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { st ->
            val next = st.favoriteListingIds.toMutableSet()
            if (!next.add(listingId)) next.remove(listingId)
            st.copy(favoriteListingIds = next)
        }
    }

    fun refreshListings() {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(listings = GameCatalog.generateListings(career.value.reputation), hagglingListingId = null) }
    }

    fun openBuyHaggle(listingId: String) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { it.copy(hagglingListingId = listingId) }
    }

    fun closeBuyHaggle() {
        _ui.update { it.copy(hagglingListingId = null) }
    }

    fun haggleWithSeller(listingId: String, tactic: String) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { state ->
            val updated = state.listings.map { item ->
                if (item.id != listingId || item.patience <= 0) return@map item
                val (dropPct, patienceHit, reply) = when (tactic) {
                    "POINT_RUST" -> if (Random.nextFloat() < 0.78f) Triple(0.08f, 18, "Ладно, рыжики есть, скину немного… бери!") else Triple(0.02f, 26, "Это не ржавчина, это патина! Почти не скину.")
                    "CASH_NOW" -> if (Random.nextFloat() < 0.85f) Triple(0.07f, 14, "Наличкой прямо щас? Заманчиво — уступлю!") else Triple(0.03f, 22, "Мне не горит, но чуть подвинусь.")
                    else -> if (Random.nextFloat() < 0.58f) Triple(0.14f, 34, "Стой, не уходи! Забирай дешевле!") else Triple(-0.04f, 45, "Ах так?! Цену ещё подниму!")
                }
                val clampedPrice = (((item.currentOfferPrice * (1f - dropPct)) / 500).toInt() * 500)
                    .coerceIn(item.minPrice, item.askingPrice + 5000)
                item.copy(currentOfferPrice = clampedPrice, patience = (item.patience - patienceHit).coerceAtLeast(0), sellerLastReply = reply)
            }
            state.copy(listings = updated)
        }
    }

    fun buyCarFromListing(listingId: String) {
        val cur = career.value
        if (cur.activeCar != null) {
            showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, "В Боксе №1 уже стоит машина! Сначала доделай и продай её."))
            return
        }
        val listing = _ui.value.listings.firstOrNull { it.id == listingId } ?: return
        if (cur.rubles < listing.currentOfferPrice) { notEnoughMoneyMessage(listing.currentOfferPrice); return }

        val project = GameCatalog.createCarProjectFromListing(listing, listing.currentOfferPrice)
        persistCareer(cur.copy(rubles = cur.rubles - listing.currentOfferPrice, activeCar = project))
        advanceTutorialIf(TutorialStep.INSPECT_CAR, TutorialStep.ORDER_PART_DELIVERY)

        audio.playSfx(GarageSfx.CENSOR_BEEP)
        triggerBurst(ParticleType.GRIND_SPARKS, "ЗАКАТЫВАЕМ В БОКС №1!")
        _ui.update {
            it.copy(
                showTachkitoPhone = false,
                activeZone = CarZone.BODY,
                hagglingListingId = null,
                sellingMode = false,
                engineRunning = false,
                selectedPart = PartType.BODY_RUST_PANELS,
                partListings = BusinessCatalog.generatePartsMarketListings(cur.copy(activeCar = project)),
                teleportRequest = System.nanoTime() to WalkWaypoint.CENTER,
                grandpa = GrandpaDialogue(GrandpaMood.SHOCKED, GameCatalog.grandpaShockQuotes.random(), hasCensorBeep = true, shakeNonce = System.nanoTime()),
                grandpaBannerVisible = true
            )
        }
    }

    fun startSellingActiveCar() {
        val cur = career.value
        val car = cur.activeCar ?: return
        val empireBonus = BusinessCatalog.calculateEmpireResaleBonus(cur)
        val est = GameCatalog.calculateEstimatedSaleValue(car, cur.resalePrestigeMultiplier(empireBonus))
        val buyers = GameCatalog.generateBuyerOffers(car, est)
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update {
            it.copy(
                showTachkitoPhone = true,
                showWorkbenchOverlay = false,
                showPartSheet = false,
                showBusinessEmpire = false,
                showPartsMarket = false,
                sellingMode = true,
                buyerOffers = buyers,
                selectedBuyerIndex = 0
            )
        }
    }

    fun exitSellingModeToFeed() {
        _ui.update { it.copy(sellingMode = false) }
    }

    fun selectBuyer(index: Int) {
        _ui.update { it.copy(selectedBuyerIndex = index.coerceIn(0, (it.buyerOffers.size - 1).coerceAtLeast(0))) }
    }

    fun haggleWithBuyer(tactic: String) {
        audio.playSfx(GarageSfx.POP_CLICK)
        _ui.update { state ->
            val idx = state.selectedBuyerIndex
            val buyer = state.buyerOffers.getOrNull(idx) ?: return@update state
            if (buyer.patience <= 0) return@update state
            val (raisePct, hit, msg) = when (tactic) {
                "SHOW_ENGINE" -> Triple(0.07f, 18, "Ого, поршни и прокладка новые?! Накину сверху!")
                "SHOW_FLOOR" -> Triple(0.08f, 20, "Днище реально переварено и в антикоре! Беру дороже!")
                else -> if (Random.nextFloat() < (if (career.value.toastLuckBonusActive) 0.78f else 0.55f)) {
                    Triple(0.12f, 30, "Ладно, уболтал! Даю максимум!")
                } else {
                    Triple(-0.04f, 40, "Э, не наглей! Подумаю ещё…")
                }
            }
            val nextOffer = (((buyer.currentOffer * (1f + raisePct)) / 500).toInt() * 500)
                .coerceIn(buyer.initialOffer - 5000, buyer.maxOffer)
            val updatedList = state.buyerOffers.toMutableList()
            updatedList[idx] = buyer.copy(currentOffer = nextOffer, patience = (buyer.patience - hit).coerceAtLeast(0), message = msg)
            state.copy(buyerOffers = updatedList)
        }
    }

    fun confirmSaleToSelectedBuyer() {
        val cur = career.value
        val car = cur.activeCar ?: return
        val buyer = _ui.value.buyerOffers.getOrNull(_ui.value.selectedBuyerIndex) ?: return
        val spec = GameCatalog.specById(car.specId)
        val salePrice = buyer.currentOffer
        val profit = salePrice - car.purchasePrice - car.partsSpent
        val repGain = (12 + spec.tier * 12 + (car.restorationPercent / 10)).coerceAtLeast(10)

        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.CASH_COINS, "+${formatRubles(salePrice)}")
        viewModelScope.launch {
            repo.recordSoldCar(
                SoldCarEntity(
                    carName = spec.name,
                    year = car.year,
                    boughtFor = car.purchasePrice,
                    partsSpent = car.partsSpent,
                    soldFor = salePrice,
                    profit = profit,
                    restorationPercent = car.restorationPercent
                )
            )
            repo.saveCareer(
                cur.copy(
                    rubles = cur.rubles + salePrice,
                    reputation = cur.reputation + repGain,
                    carsRestoredCount = cur.carsRestoredCount + 1,
                    toastLuckBonusActive = false,
                    activeCar = null
                )
            )
        }
        _ui.update {
            it.copy(
                engineRunning = false,
                sellingMode = false,
                buyerOffers = emptyList(),
                listings = GameCatalog.generateListings(cur.reputation + repGain),
                grandpa = GrandpaDialogue(GrandpaMood.HAPPY, "Продали «${spec.name}» за ${formatRubles(salePrice)}! Копи на новые гаражи в «Бизнес»!"),
                grandpaBannerVisible = true
            )
        }
    }

    // ===================== STILL INCOME & WORKSHOP UPGRADES =====================

    fun collectStillBatchIncome() {
        val cur = career.value
        swingHandTool()
        if (cur.stillBatchProgress < 100) {
            audio.playSfx(GarageSfx.SCANNER_STEAM)
            triggerBurst(ParticleType.VAPOR_MINT, "+15% ПЕРЕГОН")
            persistCareer(cur.copy(stillBatchProgress = (cur.stillBatchProgress + 15).coerceAtMost(100), vaporCharge = (cur.vaporCharge + 20).coerceAtMost(100)))
            return
        }
        val reward = cur.stillBatchReward()
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.CASH_COINS, "+${formatRubles(reward)}")
        persistCareer(cur.copy(rubles = cur.rubles + reward, vaporCharge = 100, stillBatchProgress = 0))
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, "Партия эликсира улетела соседям! +${formatRubles(reward)} и полный бак сканера!"))
    }

    fun buyUpgrade(type: UpgradeType) {
        val cur = career.value
        val lvl = cur.levelOf(type)
        if (lvl >= type.maxLevel) return
        val cost = cur.upgradeCost(type)
        if (cur.rubles < cost) { notEnoughMoneyMessage(cost); return }
        audio.playSfx(GarageSfx.CASH_CHIME)
        triggerBurst(ParticleType.POLISH_STARS, "УР. ${lvl + 1}!")
        val next = when (type) {
            UpgradeType.WRENCH -> cur.copy(rubles = cur.rubles - cost, wrenchLevel = lvl + 1)
            UpgradeType.MOONSHINE_STILL -> cur.copy(rubles = cur.rubles - cost, stillLevel = lvl + 1, vaporCharge = 100)
            UpgradeType.WELDER_GRINDER -> cur.copy(rubles = cur.rubles - cost, welderLevel = lvl + 1)
            UpgradeType.PAINT_POLISH -> cur.copy(rubles = cur.rubles - cost, paintLevel = lvl + 1)
            UpgradeType.GARAGE_LIFT -> cur.copy(rubles = cur.rubles - cost, liftLevel = lvl + 1)
            UpgradeType.JUNKYARD_TIES -> cur.copy(rubles = cur.rubles - cost, junkyardLevel = lvl + 1)
        }
        persistCareer(next)
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, "Огонь! Прокачали «${type.title}» до ${lvl + 1} уровня!"))
    }

    private fun notEnoughMoneyMessage(needed: Int) {
        audio.playSfx(GarageSfx.POP_CLICK)
        showGrandpa(GrandpaDialogue(GrandpaMood.HAPPY, "Нужно ${formatRubles(needed)}! Помоги соседу в Боксе №2, слей партию с аппарата или дождись пассивного дохода бизнеса!"))
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}

fun formatRubles(amount: Int): String {
    val neg = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val sb = StringBuilder()
    for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) sb.append(' ')
        sb.append(digits[i])
    }
    return (if (neg) "-" else "") + sb.toString() + " ₽"
}
