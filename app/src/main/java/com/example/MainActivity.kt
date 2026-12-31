package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.viewmodel.GameViewModel
import com.example.ui.components.DopamineParticleOverlay
import com.example.ui.components.RepairMiniGameOverlayDialog
import com.example.ui.screens.BusinessEmpireOverlay
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.GraphicsSettingsDialog
import com.example.ui.screens.MainMenuOverlay
import com.example.ui.screens.PartsMarketOverlay
import com.example.ui.screens.TachkitoPhoneOverlay
import com.example.ui.screens.ToastCelebrationDialog
import com.example.ui.screens.WorkbenchOverlaySheet
import com.example.ui.theme.GarageNight
import com.example.ui.theme.GarazhUDedaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GarazhUDedaTheme {
                GarazhUDedaApp()
            }
        }
    }
}

@Composable
fun GarazhUDedaApp(
    viewModel: GameViewModel = viewModel()
) {
    val career by viewModel.career.collectAsStateWithLifecycle()
    val soldHistory by viewModel.soldCars.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    val anyOverlayOpen = ui.showTachkitoPhone || ui.showWorkbenchOverlay || ui.showPartSheet ||
        ui.showBusinessEmpire || ui.showPartsMarket || ui.showGraphicsSettings || ui.showToastCelebration ||
        ui.activeMiniGame != null
    BackHandler(enabled = anyOverlayOpen || !ui.showMainMenu) {
        if (anyOverlayOpen) {
            viewModel.closeAllOverlays()
        } else {
            viewModel.openMainMenu()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GarageNight)
    ) {
        // Primary Full-Screen Vertical First-Person 3D Walk-Around Garage Simulator!
        GarageScreen(
            career = career,
            ui = ui,
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )

        // Smartphone «Тачкито» (Avito Clone for Cars)
        AnimatedVisibility(
            visible = ui.showTachkitoPhone,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            TachkitoPhoneOverlay(
                career = career,
                ui = ui,
                soldHistory = soldHistory,
                viewModel = viewModel,
                onClose = { viewModel.closeTachkitoPhone() }
            )
        }

        // «ЗапчастИто» Parts Flea Market & Warehouse + 3D Delivery Truck / Courier!
        AnimatedVisibility(
            visible = ui.showPartsMarket,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            PartsMarketOverlay(
                career = career,
                ui = ui,
                viewModel = viewModel,
                onClose = { viewModel.closePartsMarket() }
            )
        }

        // «Автоимперия» Business Overlay (Story, Buy & Renovate Garages, Equipment, Staff!)
        AnimatedVisibility(
            visible = ui.showBusinessEmpire,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            BusinessEmpireOverlay(
                career = career,
                ui = ui,
                viewModel = viewModel,
                onClose = { viewModel.closeBusinessEmpire() }
            )
        }

        // Workbench Overlay (Tuning + Upgrades + Still & Summon Neighbors)
        AnimatedVisibility(
            visible = ui.showWorkbenchOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            WorkbenchOverlaySheet(
                career = career,
                ui = ui,
                viewModel = viewModel,
                onClose = { viewModel.closeWorkbenchOverlay() }
            )
        }

        // Live Portrait Main Menu floating over the animated 3D garage!
        AnimatedVisibility(
            visible = ui.showMainMenu,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            MainMenuOverlay(
                career = career,
                onPlayResume = { viewModel.resumeGameFromMenu() },
                onOpenSettings = { viewModel.openGraphicsSettings() },
                onOpenEmpire = { viewModel.openBusinessEmpire(0) },
                onRestartTutorial = { viewModel.restartTutorial() },
                onNewGame = { viewModel.startNewGame() }
            )
        }

        // Global Dopamine Particle Overlay
        DopamineParticleOverlay(burst = ui.visualBurst)

        // Graphics & Controls Settings Dialog
        if (ui.showGraphicsSettings) {
            GraphicsSettingsDialog(
                settings = career.empire.graphics,
                muted = ui.muted,
                onSelectPreset = { viewModel.applyGraphicsPreset(it) },
                onUpdate = { viewModel.updateGraphics(it) },
                onToggleMute = { viewModel.toggleMute() },
                onClose = { viewModel.closeGraphicsSettings() }
            )
        }

        // Interactive Toast Celebration with Grandpa Petrovich!
        if (ui.showToastCelebration) {
            ToastCelebrationDialog(
                clinked = ui.toastClinked,
                quote = ui.toastQuote,
                onClink = { viewModel.clinkGlassesWithGrandpa() },
                onClose = { viewModel.closeToastCelebration() }
            )
        }

        // Tactile Skill-Based Repair & Engine Wave Mini-Game Dialog!
        val activeMg = ui.activeMiniGame
        if (activeMg != null) {
            RepairMiniGameOverlayDialog(
                miniGame = activeMg,
                comboCount = ui.comboCount,
                onResultTap = { perfect -> viewModel.onMiniGameTap(perfect) },
                onClearSeizedJam = { viewModel.clearMiniGameSeizedJam() },
                onTunerLocked = { viewModel.completeEngineTunerMiniGame() },
                onDismiss = { viewModel.dismissMiniGame() }
            )
        }
    }
}
