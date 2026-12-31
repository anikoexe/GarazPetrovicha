package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.BusinessCatalog
import com.example.game.model.CareerState
import com.example.game.model.GarageEquipmentType
import com.example.game.model.WorkerTask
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
 * «Автоимперия Петровича» — Story progression, buying & renovating garages/premises,
 * free equipment customization, and hiring/managing 3D workers!
 */
@Composable
fun BusinessEmpireOverlay(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    val (chapterTitle, chapterSub) = BusinessCatalog.storyChapterTitle(career)
    val incomePerMin = BusinessCatalog.calculateTotalIncomePerMin(career)
    val resalePct = (BusinessCatalog.calculateEmpireResaleBonus(career) * 100).toInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GarageSurface,
            border = BorderStroke(2.dp, LampAmber.copy(alpha = 0.75f)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Business, null, tint = LampAmber, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Автоимперия", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = InkCream)
                            Text("Доход: +${formatRubles(incomePerMin)}/мин • Наценка +$resalePct%", style = MaterialTheme.typography.labelSmall, color = CashGreen)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("btn_close_empire")) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                    }
                }

                // Story Chapter Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GarageNight,
                    border = BorderStroke(1.2.dp, VaporMint.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(chapterTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = VaporMint)
                        Text(chapterSub, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }

                // 3 Tabs: Базы и Ремонт / Оборудование / Работники
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to "Базы (${career.empire.properties.size}/5)",
                        1 to "Оборудование",
                        2 to "Штат (${career.empire.workers.size}/6)"
                    ).forEach { (idx, label) ->
                        val active = ui.businessTab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LampAmber else GarageCard,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.setBusinessTab(idx) }
                                .testTag("tab_empire_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) GarageNight else InkCream,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (ui.businessTab) {
                    0 -> PropertiesTab(career = career, viewModel = viewModel)
                    1 -> EquipmentBuilderTab(career = career, viewModel = viewModel)
                    else -> StaffManagerTab(career = career, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun PropertiesTab(
    career: CareerState,
    viewModel: GameViewModel
) {
    val ownedMap = career.empire.properties.associateBy { it.propertyId }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(BusinessCatalog.properties, key = { it.id }) { spec ->
            val owned = ownedMap[spec.id]
            val isActive = career.empire.activePropertyId == spec.id
            val accent = Color(spec.accentHex)

            CartoonPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isActive) CashGreen else accent.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.HomeWork, null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(spec.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkCream)
                                Text("Глава ${spec.storyChapter} • +${formatRubles(spec.baseIncomePerMin)}/мин • До ${spec.maxWorkers} раб.", style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                        }
                        if (isActive) {
                            Surface(shape = RoundedCornerShape(10.dp), color = CashGreen) {
                                Text(
                                    text = "ТУТ",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = GarageNight,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)

                    if (owned != null) {
                        Text(
                            text = "Ремонт помещения: ${owned.renovationPercent}% • Оборудование: ${owned.installedEquipment.size}/${spec.maxEquipmentSlots}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkCream
                        )
                        LinearProgressIndicator(
                            progress = { owned.renovationPercent / 100f },
                            color = if (owned.renovationStage >= 4) CashGreen else accent,
                            trackColor = GarageNight,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isActive) {
                                JuicyCartoonButton(
                                    text = "Переехать",
                                    containerColor = MarketBlue,
                                    lipColor = Color(0xFF1558B0),
                                    contentColor = Color.White,
                                    onClick = { viewModel.selectActiveProperty(spec.id) },
                                    modifier = Modifier.weight(0.85f)
                                )
                            }
                            val renoCost = (spec.renovationStepCost * (1f + owned.renovationStage * 0.35f)).toInt()
                            JuicyCartoonButton(
                                text = if (owned.renovationStage >= 4) "Евроремонт 100%!" else "Ремонт (${formatRubles(renoCost)})",
                                icon = Icons.Filled.Construction,
                                containerColor = if (owned.renovationStage >= 4) CashGreen else CopperOrange,
                                lipColor = if (owned.renovationStage >= 4) CashGreenDark else CopperOrangeDark,
                                contentColor = if (owned.renovationStage >= 4) GarageNight else InkCream,
                                enabled = owned.renovationStage < 4 && career.rubles >= renoCost,
                                onClick = { viewModel.renovateProperty(spec.id) },
                                testTag = "btn_renovate_${spec.id}",
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    } else {
                        val canBuy = career.rubles >= spec.buyPrice
                        JuicyCartoonButton(
                            text = "Купить помещение (${formatRubles(spec.buyPrice)})",
                            icon = Icons.Filled.Business,
                            containerColor = if (canBuy) CashGreen else GarageCardElevated,
                            lipColor = if (canBuy) CashGreenDark else GarageNight,
                            contentColor = if (canBuy) GarageNight else InkMuted,
                            enabled = canBuy,
                            onClick = { viewModel.buyProperty(spec.id) },
                            testTag = "btn_buy_prop_${spec.id}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentBuilderTab(
    career: CareerState,
    viewModel: GameViewModel
) {
    var selectedPropId by remember(career.empire.activePropertyId) { mutableStateOf(career.empire.activePropertyId) }
    val owned = career.empire.properties.firstOrNull { it.propertyId == selectedPropId } ?: career.empire.activeProperty
    val spec = BusinessCatalog.propertyById(owned.propertyId)

    Column(modifier = Modifier.fillMaxSize()) {
        // Property Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            career.empire.properties.forEach { p ->
                val pSpec = BusinessCatalog.propertyById(p.propertyId)
                val sel = p.propertyId == owned.propertyId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) TuningViolet else GarageCard,
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedPropId = p.propertyId }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = "${pSpec.name} (${p.installedEquipment.size}/${pSpec.maxEquipmentSlots})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkCream
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Ставь любое оборудование — оно сразу появится в 3D-гараже!",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GarageEquipmentType.entries) { eq ->
                val installed = eq.name in owned.installedEquipment
                val slotsFull = owned.installedEquipment.size >= spec.maxEquipmentSlots
                val canAfford = career.rubles >= eq.cost

                CartoonPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (installed) CashGreen else TuningViolet.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(eq.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkCream)
                            Text("+${formatRubles(eq.incomePerMinBonus)}/мин", style = MaterialTheme.typography.labelMedium, color = CashGreen)
                        }
                        Text("${eq.subtitle} • +${eq.resaleBonusPct}% к цене авто", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        Spacer(Modifier.height(2.dp))
                        JuicyCartoonButton(
                            text = when {
                                installed -> "Установлено в этом помещении ✓"
                                slotsFull -> "Нет свободных слотов (${spec.maxEquipmentSlots}/${spec.maxEquipmentSlots})"
                                else -> "Установить (${formatRubles(eq.cost)})"
                            },
                            icon = if (installed) Icons.Filled.CheckCircle else Icons.Filled.Build,
                            containerColor = if (installed) CashGreen else if (canAfford && !slotsFull) TuningViolet else GarageCardElevated,
                            lipColor = if (installed) CashGreenDark else if (canAfford && !slotsFull) Color(0xFF6A3CC7) else GarageNight,
                            contentColor = if (installed) GarageNight else if (canAfford && !slotsFull) Color.White else InkMuted,
                            enabled = !installed && !slotsFull && canAfford,
                            onClick = { viewModel.installEquipment(owned.propertyId, eq) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffManagerTab(
    career: CareerState,
    viewModel: GameViewModel
) {
    val hiredMap = career.empire.workers.associateBy { it.workerId }
    val maxSlots = career.empire.properties.sumOf { BusinessCatalog.propertyById(it.propertyId).maxWorkers }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GarageNight,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Groups, null, tint = VaporMint, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Работники в 3D-гараже и СТО", style = MaterialTheme.typography.titleSmall, color = InkCream)
                    }
                    Text("${career.empire.workers.size} / $maxSlots мест", style = MaterialTheme.typography.labelMedium, color = LampAmber)
                }
            }
        }

        items(BusinessCatalog.workers, key = { it.id }) { spec ->
            val hired = hiredMap[spec.id]
            val roleCol = Color(spec.role.shirtHex)

            CartoonPanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (hired != null) CashGreen else roleCol.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(roleCol),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(spec.name.take(1), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = Color.White)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(spec.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkCream)
                                Text(spec.role.label, style = MaterialTheme.typography.labelSmall, color = roleCol)
                            }
                        }
                        val income = if (hired != null) (spec.baseIncomePerMin * (1f + (hired.level - 1) * 0.35f)).toInt() else spec.baseIncomePerMin
                        Text("+${formatRubles(income)}/мин", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = CashGreen)
                    }

                    Text(spec.bio, style = MaterialTheme.typography.bodySmall, color = InkMuted)

                    if (hired != null) {
                        // Worker Level Stars
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Уровень ${hired.level}/5 ", style = MaterialTheme.typography.labelSmall, color = LampAmber)
                            repeat(5) { idx ->
                                Icon(Icons.Filled.Star, null, tint = if (idx < hired.level) LampAmber else GarageCardElevated, modifier = Modifier.size(14.dp))
                            }
                        }
                        // Free Task Selector Chips
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            WorkerTask.entries.forEach { t ->
                                val activeTask = hired.task == t
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (activeTask) VaporMint else GarageNight,
                                    border = BorderStroke(1.dp, if (activeTask) VaporMint else GarageOutline),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setWorkerTask(spec.id, t) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = t.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = if (activeTask) GarageNight else InkCream
                                        )
                                    }
                                }
                            }
                        }
                        val upgCost = (spec.hireCost * (0.65f + hired.level * 0.45f)).toInt()
                        JuicyCartoonButton(
                            text = if (hired.level >= 5) "МАСТЕР МАКС. УРОВНЯ!" else "Обучить до ур. ${hired.level + 1} (${formatRubles(upgCost)})",
                            icon = Icons.Filled.Upgrade,
                            containerColor = if (hired.level >= 5) CashGreen else LampAmber,
                            lipColor = if (hired.level >= 5) CashGreenDark else LampAmberDark,
                            enabled = hired.level < 5 && career.rubles >= upgCost,
                            onClick = { viewModel.upgradeWorker(spec.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        val canHire = career.rubles >= spec.hireCost && career.empire.workers.size < maxSlots
                        JuicyCartoonButton(
                            text = if (career.empire.workers.size >= maxSlots) "Купи ещё базу для места!" else "Нанять в команду (${formatRubles(spec.hireCost)})",
                            icon = Icons.Filled.Groups,
                            containerColor = if (canHire) CashGreen else GarageCardElevated,
                            lipColor = if (canHire) CashGreenDark else GarageNight,
                            contentColor = if (canHire) GarageNight else InkMuted,
                            enabled = canHire,
                            onClick = { viewModel.hireWorker(spec.id) },
                            testTag = "btn_hire_${spec.id}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
