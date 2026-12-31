package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.game.model.CareerState
import com.example.game.model.PartDeliveryMode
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
import com.example.ui.theme.MarketBlue
import com.example.ui.theme.TuningViolet
import com.example.ui.theme.VaporMint
import com.example.ui.theme.VaporMintDark

/**
 * «ЗапчастИто» — Parts Flea Market & Warehouse!
 * Order Wholesale New parts (delivered by 3D Truck!) OR Used Private Seller parts (delivered by 3D Person!).
 */
@Composable
fun PartsMarketOverlay(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    var filterMode by remember { mutableStateOf("ALL") }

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
            border = BorderStroke(2.dp, CopperOrange.copy(alpha = 0.8f)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalShipping, null, tint = CopperOrange, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("ЗапчастИто • Барахолка", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = InkCream)
                            Text("Новые привозит 3D-грузовик, Б/У — частник с рук!", style = MaterialTheme.typography.labelSmall, color = LampAmber)
                        }
                    }
                    Row {
                        IconButton(onClick = { viewModel.refreshPartsMarket() }, modifier = Modifier.testTag("btn_refresh_parts_market")) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Обновить", tint = VaporMint)
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("btn_close_parts_market")) {
                            Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = InkCream)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 2 Main Tabs: Барахолка / Мой Склад
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to "Барахолка (${ui.partListings.size})",
                        1 to "Мой Склад (${career.empire.partsInventory.size})"
                    ).forEach { (idx, label) ->
                        val active = ui.partsMarketTab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) CopperOrange else GarageCard,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.setPartsMarketTab(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) GarageNight else InkCream
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (ui.partsMarketTab == 0) {
                    // Delivery Type Filter Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            "ALL" to "Все",
                            "TRUCK" to "Грузовик (100%)",
                            "COURIER" to "С рук (Б/У)"
                        ).forEach { (key, title) ->
                            val sel = filterMode == key
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) VaporMint else GarageCard,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { filterMode = key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (sel) GarageNight else InkCream
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val filtered = ui.partListings.filter {
                        when (filterMode) {
                            "TRUCK" -> it.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE
                            "COURIER" -> it.deliveryMode == PartDeliveryMode.COURIER_PERSON
                            else -> true
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { lot ->
                            val isTruck = lot.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE
                            val accent = if (isTruck) MarketBlue else LampAmber
                            val canAfford = career.rubles >= lot.price

                            CartoonPanelCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = accent.copy(alpha = 0.65f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(lot.partType.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = InkCream)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (isTruck) Icons.Filled.LocalShipping else Icons.Filled.DirectionsWalk,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "${lot.deliveryMode.label} • ${lot.sellerName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = accent
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(formatRubles(lot.price), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = CashGreen)
                                            Text(
                                                text = if (lot.isNew) "НОВАЯ 100%" else "Б/У ${lot.condition}%",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = if (lot.isNew) VaporMint else CopperOrange
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!lot.haggled) {
                                            JuicyCartoonButton(
                                                text = "Торг!",
                                                icon = Icons.Filled.Handshake,
                                                containerColor = LampAmber,
                                                lipColor = LampAmberDark,
                                                onClick = { viewModel.hagglePartListing(lot.id) },
                                                modifier = Modifier.weight(0.7f)
                                            )
                                        }
                                        JuicyCartoonButton(
                                            text = if (isTruck) "Заказать грузовиком!" else "Вызвать курьера!",
                                            icon = if (isTruck) Icons.Filled.LocalShipping else Icons.Filled.DirectionsWalk,
                                            containerColor = if (canAfford) CashGreen else GarageCardElevated,
                                            lipColor = if (canAfford) CashGreenDark else GarageNight,
                                            contentColor = if (canAfford) GarageNight else InkMuted,
                                            enabled = canAfford,
                                            onClick = { viewModel.orderPartFromMarket(lot.id) },
                                            testTag = "btn_order_part_${lot.partTypeName}",
                                            modifier = Modifier.weight(1.3f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // WAREHOUSE INVENTORY TAB
                    val inv = career.empire.partsInventory
                    if (inv.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Inventory2, null, tint = InkMuted, modifier = Modifier.size(48.dp))
                                Text("На складе пока пусто", style = MaterialTheme.typography.titleMedium, color = InkCream)
                                Text("Закажи детали на Барахолке и забери ящик у ворот!", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(inv, key = { it.id }) { item ->
                                val activeCar = career.activeCar
                                val sellPrice = ((if (item.isNew) item.partType.newPrice else item.partType.usedPrice) * 0.65f).toInt()
                                CartoonPanelCard(modifier = Modifier.fillMaxWidth(), borderColor = VaporMint.copy(alpha = 0.55f)) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(item.partType.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = InkCream)
                                            Text(
                                                text = if (item.isNew) "НОВАЯ 100%" else "Б/У ${item.condition}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (item.isNew) VaporMint else LampAmber
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (activeCar != null) {
                                                JuicyCartoonButton(
                                                    text = "Поставить на авто (0 ₽)",
                                                    icon = Icons.Filled.Build,
                                                    containerColor = VaporMint,
                                                    lipColor = VaporMintDark,
                                                    onClick = {
                                                        viewModel.installPartFromWarehouse(item.partType, item.id)
                                                        onClose()
                                                    },
                                                    modifier = Modifier.weight(1.3f)
                                                )
                                            }
                                            JuicyCartoonButton(
                                                text = "Продать (${formatRubles(sellPrice)})",
                                                icon = Icons.Filled.Sell,
                                                containerColor = GarageCardElevated,
                                                lipColor = GarageNight,
                                                contentColor = InkCream,
                                                onClick = { viewModel.sellWarehousePart(item.id) },
                                                modifier = Modifier.weight(0.9f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
