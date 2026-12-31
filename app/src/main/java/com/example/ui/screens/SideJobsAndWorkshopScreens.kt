package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upgrade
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.CarProject
import com.example.game.model.CareerState
import com.example.game.model.PaintFinish
import com.example.game.model.StanceStyle
import com.example.game.model.UpgradeType
import com.example.game.model.WheelStyle
import com.example.game.viewmodel.GameViewModel
import com.example.game.viewmodel.GarageUiState
import com.example.game.viewmodel.formatRubles
import com.example.ui.components.CartoonPanelCard
import com.example.ui.components.JuicyCartoonButton
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.CopperOrangeDark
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

/**
 * Full Workbench Overlay opened from 3D Workbench or HUD:
 * Tab 0: Тюнинг-ателье (Paint, Finish, Wheels, Stance, Turbo, Sport Exhaust, Spoiler, Tint, Xenon)
 * Tab 1: Прокачка гаража и инструментов
 * Tab 2: Медный аппарат Деда + Вызов соседей в Бокс №2 (машина реально заезжает через ворота!)
 */
@Composable
fun WorkbenchOverlaySheet(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = GarageSurface,
            border = BorderStroke(2.dp, TuningViolet.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .clickable(enabled = false) {}
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Верстак и Мастерская Деда",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkCream
                    )
                    IconButton(onClick = onClose, modifier = Modifier.testTag("btn_close_workbench")) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                    }
                }

                // 3 Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to "Тюнинг",
                        1 to "Апгрейды",
                        2 to "Соседи и Аппарат"
                    ).forEach { (idx, title) ->
                        val sel = ui.workbenchTab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (sel) TuningViolet else GarageCard,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.setWorkbenchTab(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkCream
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (ui.workbenchTab) {
                    0 -> TuningTabContent(car = career.activeCar, career = career, viewModel = viewModel)
                    1 -> WorkshopUpgradesTab(career = career, viewModel = viewModel)
                    else -> StillAndNeighborsTab(career = career, ui = ui, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun TuningTabContent(
    car: CarProject?,
    career: CareerState,
    viewModel: GameViewModel
) {
    if (car == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Сначала купи машину в «Тачкито», чтобы тюнинговать её в Боксе №1!",
                style = MaterialTheme.typography.titleMedium,
                color = InkMuted
            )
        }
        return
    }
    val t = car.tuning
    val mult = career.partDiscountMultiplier()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            CartoonPanelCard(modifier = Modifier.fillMaxWidth(), borderColor = TuningViolet.copy(alpha = 0.65f)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, null, tint = TuningViolet, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Покраска кузова (${formatRubles((3000 * mult).toInt())})", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GameCatalog.paintCatalog.take(5).forEach { (name, hex) ->
                            val active = t.paintHex == hex
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (active) 3.dp else 1.5.dp, if (active) LampAmber else Color.White.copy(alpha = 0.4f), CircleShape)
                                    .clickable { viewModel.applyPaint(name, hex) }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GameCatalog.paintCatalog.drop(5).forEach { (name, hex) ->
                            val active = t.paintHex == hex
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (active) 3.dp else 1.5.dp, if (active) LampAmber else Color.White.copy(alpha = 0.4f), CircleShape)
                                    .clickable { viewModel.applyPaint(name, hex) }
                            )
                        }
                    }
                }
            }
        }

        item {
            CartoonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Покрытие ЛКП", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        PaintFinish.entries.forEach { fin ->
                            val sel = t.paintFinish == fin
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) TuningViolet else GarageCardElevated,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.applyPaintFinish(fin) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                    Text(fin.label, style = MaterialTheme.typography.labelSmall, color = InkCream)
                                }
                            }
                        }
                    }

                    Text("Диски и литьё", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        WheelStyle.entries.forEach { ws ->
                            val sel = t.wheelStyle == ws
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) LampAmber else GarageCardElevated,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.applyWheelStyle(ws) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                    Text(ws.label, style = MaterialTheme.typography.labelSmall, color = if (sel) GarageNight else InkCream)
                                }
                            }
                        }
                    }

                    Text("Посадка (Stance)", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        StanceStyle.entries.forEach { st ->
                            val sel = t.stance == st
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) CopperOrange else GarageCardElevated,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.applyStance(st) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                    Text(st.label, style = MaterialTheme.typography.labelSmall, color = InkCream)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            CartoonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Обвес и Спорт-тюнинг", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    val addons = listOf(
                        Triple("STRIPES", "Гоночные полосы", t.hasRacingStripes to 2500),
                        Triple("SPOILER", "Антикрыло / Спойлер", t.hasSpoiler to 5000),
                        Triple("TINT", "Тонировка в круг", t.hasTintedGlass to 3000),
                        Triple("XENON", "Ксенон-фары", t.hasXenonLights to 4500),
                        Triple("EXHAUST", "Спорт-выхлоп (басит!)", t.hasSportExhaust to 7000),
                        Triple("TURBO", "Турбо-кит (+свист!)", t.hasTurboKit to 14000)
                    )
                    addons.forEach { (key, title, pair) ->
                        val (owned, rawCost) = pair
                        val cost = (rawCost * mult).toInt()
                        JuicyCartoonButton(
                            text = if (owned) "$title ✓ (Снять)" else "$title (+${formatRubles(cost)})",
                            containerColor = if (owned) CashGreen else GarageCardElevated,
                            lipColor = if (owned) CashGreenDark else GarageNight,
                            contentColor = if (owned) GarageNight else InkCream,
                            onClick = { viewModel.toggleTuningAddon(key, rawCost) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopUpgradesTab(
    career: CareerState,
    viewModel: GameViewModel
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            CartoonPanelCard(modifier = Modifier.fillMaxWidth(), borderColor = LampAmber.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Прокачка Гаража Деда", style = MaterialTheme.typography.titleMedium, color = InkCream)
                        Text(
                            text = "Восстановлено машин: ${career.carsRestoredCount} • Престиж: ×${"%.2f".format(career.resalePrestigeMultiplier())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LampAmber
                        )
                    }
                    Icon(Icons.Filled.Upgrade, null, tint = LampAmber, modifier = Modifier.size(30.dp))
                }
            }
        }

        items(UpgradeType.entries) { upg ->
            val lvl = career.levelOf(upg)
            val isMax = lvl >= upg.maxLevel
            val cost = career.upgradeCost(upg)
            val canAfford = career.rubles >= cost

            CartoonPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isMax) CashGreen else TuningViolet.copy(alpha = 0.5f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(upg.title, style = MaterialTheme.typography.titleMedium, color = InkCream)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(upg.maxLevel) { idx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx < lvl) LampAmber else GarageCardElevated,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(upg.subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    Spacer(Modifier.height(8.dp))
                    JuicyCartoonButton(
                        text = if (isMax) "МАКСИМАЛЬНЫЙ УРОВЕНЬ!" else "Улучшить до ур. ${lvl + 1} (${formatRubles(cost)})",
                        icon = Icons.Filled.Upgrade,
                        containerColor = if (isMax) CashGreen else if (canAfford) LampAmber else GarageCardElevated,
                        lipColor = if (isMax) CashGreenDark else if (canAfford) LampAmberDark else GarageSurface,
                        contentColor = if (isMax || canAfford) GarageNight else InkMuted,
                        enabled = !isMax && canAfford,
                        onClick = { viewModel.buyUpgrade(upg) },
                        testTag = "btn_upgrade_${upg.name.lowercase()}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun StillAndNeighborsTab(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel
) {
    val stillReady = career.stillBatchProgress >= 100
    val stillImgRes = R.drawable.img_moonshine_still_1798734899995
    val previewStill = if (LocalInspectionMode.current) painterResource(stillImgRes) else null

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            CartoonPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (stillReady) VaporMint else CopperOrange
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = stillImgRes,
                        contentDescription = stringResource(R.string.cd_moonshine_still),
                        placeholder = previewStill,
                        error = previewStill,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(82.dp).clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Аппарат Деда • Ур. ${career.stillLevel}", style = MaterialTheme.typography.titleMedium, color = InkCream)
                        Text("Даёт пар сканеру и +${formatRubles(career.stillBatchReward())} за партию!", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { career.stillBatchProgress / 100f },
                            color = if (stillReady) CashGreen else VaporMint,
                            trackColor = GarageSurface,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        JuicyCartoonButton(
                            text = if (stillReady) "Слить партию (+${formatRubles(career.stillBatchReward())})" else "Поддать жару (${career.stillBatchProgress}%)",
                            icon = Icons.Filled.LocalFireDepartment,
                            containerColor = if (stillReady) CashGreen else CopperOrange,
                            lipColor = if (stillReady) CashGreenDark else CopperOrangeDark,
                            contentColor = if (stillReady) GarageNight else InkCream,
                            onClick = { viewModel.collectStillBatchIncome() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            Text("Вызвать соседа в Бокс №2 (заедет в 3D!)", style = MaterialTheme.typography.titleMedium, color = InkCream)
            Text("Машина реально закатится в правый бокс — подойди к ней в 3D и почини инструментом!", style = MaterialTheme.typography.bodySmall, color = InkMuted)
        }

        items(ui.sideJobs, key = { it.id }) { job ->
            val boostedReward = (job.rewardRubles * (1f + (career.wrenchLevel - 1) * 0.12f)).toInt()
            CartoonPanelCard(modifier = Modifier.fillMaxWidth(), borderColor = Color(job.accentHex).copy(alpha = 0.6f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(job.title, style = MaterialTheme.typography.titleSmall, color = InkCream)
                            Text("${job.neighborName} • ${job.carLabel}", style = MaterialTheme.typography.bodySmall, color = Color(job.accentHex))
                        }
                        Text("+${formatRubles(boostedReward)}", style = MaterialTheme.typography.titleSmall, color = CashGreen)
                    }
                    Spacer(Modifier.height(6.dp))
                    JuicyCartoonButton(
                        text = "Загнать в Бокс №2!",
                        icon = Icons.Filled.DirectionsCar,
                        containerColor = Color(job.accentHex),
                        lipColor = Color(job.accentHex).copy(alpha = 0.65f),
                        contentColor = GarageNight,
                        onClick = { viewModel.summonCustomerCar(job) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun ToastCelebrationDialog(
    clinked: Boolean,
    quote: String,
    onClink: () -> Unit,
    onClose: () -> Unit
) {
    val toastRes = R.drawable.img_toast_celebration_1798734900678
    val previewToast = if (LocalInspectionMode.current) painterResource(toastRes) else null

    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GarageCard,
            border = BorderStroke(2.5.dp, LampAmber)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GarageNight)
                ) {
                    AsyncImage(
                        model = toastRes,
                        contentDescription = stringResource(R.string.cd_toast_scene),
                        placeholder = previewToast,
                        error = previewToast,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = if (clinked) "ДЗЫНЬ!! ЗА УСПЕШНЫЙ РЕМОНТ!" else "Чокнемся с Дедом Петровичем!",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = LampAmber
                )

                Text(
                    text = "«$quote»",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkCream
                )

                if (!clinked) {
                    JuicyCartoonButton(
                        text = "ЧОКНУТЬСЯ С ДЕДОМ! (+10% К ПРОДАЖЕ)",
                        icon = Icons.Filled.Celebration,
                        containerColor = LampAmber,
                        lipColor = LampAmberDark,
                        onClick = onClink,
                        testTag = "btn_clink_mugs",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    JuicyCartoonButton(
                        text = "Класс! Погнали в «Тачкито»!",
                        containerColor = CashGreen,
                        lipColor = CashGreenDark,
                        onClick = onClose,
                        testTag = "btn_close_toast",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
