package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.data.GameCatalog
import com.example.game.data.SoldCarEntity
import com.example.game.model.CareerState
import com.example.game.model.MarketListing
import com.example.game.viewmodel.GameViewModel
import com.example.game.viewmodel.GarageUiState
import com.example.game.viewmodel.formatRubles
import com.example.ui.components.CarDetailInspectionDialog
import com.example.ui.components.JuicyCartoonButton
import com.example.ui.components.StylizedCarPhotoCanvas
import com.example.ui.theme.CashGreen
import com.example.ui.theme.CashGreenDark
import com.example.ui.theme.CopperOrange
import com.example.ui.theme.CopperOrangeDark
import com.example.ui.theme.DefectCoral
import com.example.ui.theme.GarageCard
import com.example.ui.theme.GarageNight
import com.example.ui.theme.InkCream
import com.example.ui.theme.LampAmber
import com.example.ui.theme.LampAmberDark
import com.example.ui.theme.MarketBlue
import com.example.ui.theme.MarketBlueDark
import com.example.ui.theme.MarketCardBg
import com.example.ui.theme.MarketInk
import com.example.ui.theme.MarketPaper
import com.example.ui.theme.MarketSubInk

private val TachkitoCyan = Color(0xFF00AAFF)
private val TachkitoGreen = Color(0xFF02D15C)
private val TachkitoPurple = Color(0xFF965EEB)
private val TachkitoRed = Color(0xFFFF4053)
private val TachkitoBg = Color(0xFFF4F5F7)

/**
 * «Тачкито» — Sleek Avito-Clone Smartphone App overlay for buying rusty beaters & selling restored cars!
 */
@Composable
fun TachkitoPhoneOverlay(
    career: CareerState,
    ui: GarageUiState,
    soldHistory: List<SoldCarEntity>,
    viewModel: GameViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var inspectedListingId by remember { mutableStateOf<String?>(null) }
    val activeHaggle = ui.listings.firstOrNull { it.id == ui.hagglingListingId }
    val inspectedListing = ui.listings.firstOrNull { it.id == inspectedListingId }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        // Sleek Smartphone Bezel Frame!
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = TachkitoBg,
            border = BorderStroke(3.dp, Color(0xFF222836)),
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Phone Top Speaker Pill + «Тачкито» Avito-Style Header
                Surface(color = Color.White, shadowElevation = 2.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                        // Phone speaker bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(54.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFD5DAE2))
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TachkitoFourDotLogo(modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Тачкито",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-0.5).sp
                                        ),
                                        color = MarketInk
                                    )
                                    Text(
                                        text = "Бюджет: ${formatRubles(career.rubles)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CashGreenDark
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.refreshListings() },
                                    modifier = Modifier.testTag("btn_market_refresh")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Обновить", tint = TachkitoCyan)
                                }
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier.testTag("btn_close_tachkito")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "В гараж", tint = MarketInk)
                                }
                            }
                        }

                        if (!ui.sellingMode) {
                            Spacer(Modifier.height(6.dp))
                            // Avito-style search box
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Поиск в Тачкито (Пырик, ВАЗ, Шкода...)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MarketSubInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, contentDescription = null, tint = MarketSubInk, modifier = Modifier.size(20.dp))
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = TachkitoBg,
                                    unfocusedContainerColor = TachkitoBg,
                                    focusedBorderColor = TachkitoCyan,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = MarketInk,
                                    unfocusedTextColor = MarketInk
                                ),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            )

                            Spacer(Modifier.height(8.dp))
                            // Avito-style Category Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val cats = listOf(
                                    "ALL" to "Все (${ui.listings.size})",
                                    "RU" to "ВАЗ и Пырики",
                                    "VANS" to "Фургоны/4×4",
                                    "EURO" to "Иномарки и JDM",
                                    "TOP" to "Топ Тир 3–4",
                                    "FAV" to "Избранное (${ui.favoriteListingIds.size})"
                                )
                                cats.forEach { (key, label) ->
                                    val active = selectedCategory == key
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) MarketInk else TachkitoBg,
                                        modifier = Modifier
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedCategory = key }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (active) Color.White else MarketInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Body Content: Sell Mode vs Classifieds Feed
                if (ui.sellingMode && career.activeCar != null && ui.buyerOffers.isNotEmpty()) {
                    SellCarHaggleSection(
                        career = career,
                        ui = ui,
                        viewModel = viewModel,
                        onBackToFeed = { viewModel.exitSellingModeToFeed() }
                    )
                } else {
                    val filtered = ui.listings.filter { item ->
                        val q = searchQuery.trim()
                        val matchesQuery = q.isEmpty() ||
                            item.carName.contains(q, ignoreCase = true) ||
                            item.sellerCity.contains(q, ignoreCase = true) ||
                            item.description.contains(q, ignoreCase = true)
                        val matchesCat = when (selectedCategory) {
                            "RU" -> item.specId in setOf("pyrik_968", "oka_1111", "kopeyka_2101", "devyatka_2109", "volga_24")
                            "VANS" -> item.specId in setOf("iz_kabluk", "uaz_buhanka", "niva_taiga", "gazel_pickup", "gelik_500")
                            "EURO" -> item.specId in setOf("golfik_2", "audi_bochka", "bmw_e34", "mark_two", "skoda_oktavka", "skoda_superb")
                            "TOP" -> item.tier >= 3
                            "FAV" -> item.id in ui.favoriteListingIds
                            else -> true
                        }
                        matchesQuery && matchesCat
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Active Car Banner (Sell on Тачкито!)
                        if (career.activeCar != null) {
                            item {
                                val spec = GameCatalog.specById(career.activeCar.specId)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = GarageNight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "В Боксе №1: ${spec.name} (${career.activeCar.restorationPercent}%)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = InkCream
                                            )
                                            Text(
                                                text = "Выстави в «Тачкито» и торгуйся с покупателями!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LampAmber
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        JuicyCartoonButton(
                                            text = "Продать",
                                            icon = Icons.Filled.Sell,
                                            containerColor = TachkitoGreen,
                                            lipColor = CashGreenDark,
                                            contentColor = GarageNight,
                                            onClick = { viewModel.startSellingActiveCar() },
                                            testTag = "btn_market_list_my_car",
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.width(118.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("По фильтру объявлений нет — обнови ленту!", color = MarketSubInk)
                                }
                            }
                        }

                        items(filtered, key = { it.id }) { listing ->
                            TachkitoListingCard(
                                listing = listing,
                                isFavorite = listing.id in ui.favoriteListingIds,
                                canAfford = career.rubles >= listing.currentOfferPrice,
                                hasCarInGarage = career.activeCar != null,
                                onInspectCard = { inspectedListingId = listing.id },
                                onToggleFav = { viewModel.toggleFavoriteListing(listing.id) },
                                onHaggle = { viewModel.openBuyHaggle(listing.id) },
                                onBuyNow = { viewModel.buyCarFromListing(listing.id) }
                            )
                        }

                        if (soldHistory.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Архив твоих продаж (${soldHistory.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MarketInk,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                )
                            }
                            items(soldHistory.take(5), key = { it.id }) { rec ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE5E8EE)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${rec.carName}, ${rec.year}", style = MaterialTheme.typography.titleSmall, color = MarketInk)
                                            Text("Состояние ${rec.restorationPercent}% • ${formatRubles(rec.soldFor)}", style = MaterialTheme.typography.bodySmall, color = MarketSubInk)
                                        }
                                        Text(
                                            text = if (rec.profit >= 0) "+${formatRubles(rec.profit)}" else formatRubles(rec.profit),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (rec.profit >= 0) CashGreenDark else DefectCoral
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

    // Full Illustrated Car Inspection Card Dialog!
    if (inspectedListing != null) {
        CarDetailInspectionDialog(
            listing = inspectedListing,
            canAfford = career.rubles >= inspectedListing.currentOfferPrice,
            hasCarInGarage = career.activeCar != null,
            onHaggle = {
                val id = inspectedListing.id
                inspectedListingId = null
                viewModel.openBuyHaggle(id)
            },
            onBuy = {
                val id = inspectedListing.id
                inspectedListingId = null
                viewModel.buyCarFromListing(id)
            },
            onDismiss = { inspectedListingId = null }
        )
    }

    // Authentic Avito-style Messenger Haggle Chat Dialog!
    if (activeHaggle != null) {
        TachkitoMessengerHaggleDialog(
            listing = activeHaggle,
            rubles = career.rubles,
            hasCarInGarage = career.activeCar != null,
            onTactic = { tactic -> viewModel.haggleWithSeller(activeHaggle.id, tactic) },
            onBuy = { viewModel.buyCarFromListing(activeHaggle.id) },
            onDismiss = { viewModel.closeBuyHaggle() }
        )
    }
}

/**
 * Playful 4-color overlapping dots emblem inspired by classifieds apps, customized for «Тачкито»!
 */
@Composable
private fun TachkitoFourDotLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(TachkitoPurple, radius = w * 0.24f, center = Offset(w * 0.28f, h * 0.30f))
        drawCircle(TachkitoGreen, radius = w * 0.28f, center = Offset(w * 0.72f, h * 0.32f))
        drawCircle(TachkitoCyan, radius = w * 0.30f, center = Offset(w * 0.30f, h * 0.72f))
        drawCircle(TachkitoRed, radius = w * 0.22f, center = Offset(w * 0.72f, h * 0.74f))
    }
}

@Composable
private fun TachkitoListingCard(
    listing: MarketListing,
    isFavorite: Boolean,
    canAfford: Boolean,
    hasCarInGarage: Boolean,
    onInspectCard: () -> Unit,
    onToggleFav: () -> Unit,
    onHaggle: () -> Unit,
    onBuyNow: () -> Unit
) {
    val sellerRating = remember(listing.id) {
        4.4f + (listing.id.hashCode().let { kotlin.math.abs(it) % 6 } * 0.1f)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, Color(0xFFE2E6EF)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onInspectCard)
    ) {
        Column {
            // Custom Stylized Cartoon Car Silhouette Photo with Seller Yard Backdrop!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                StylizedCarPhotoCanvas(
                    listing = listing,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left Tier + Rust Badges
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = GarageNight.copy(alpha = 0.88f)) {
                        Text(
                            text = "ТИР ${listing.tier}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                            color = LampAmber,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = TachkitoRed) {
                        Text(
                            text = "Ржа ${listing.rustPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (listing.floorHoles) {
                        Surface(shape = RoundedCornerShape(8.dp), color = CopperOrange) {
                            Text(
                                text = "Дыры в дне!",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Bottom-left Russian License Plate & Body Style pill
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.2.dp, MarketInk)
                    ) {
                        Text(
                            text = listing.licensePlate,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black),
                            color = MarketInk,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(7.dp), color = GarageNight.copy(alpha = 0.78f)) {
                        Text(
                            text = listing.bodyStyle.shapeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bottom-right "Карточка →" hint pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                ) {
                    Text(
                        text = "Карточка ›",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = MarketBlueDark,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }

                // Top-right 48dp Favorite Heart
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "В избранное",
                        tint = if (isFavorite) TachkitoRed else MarketInk,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Classifieds Price, Title, Specs, Profit Hint & Description
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRubles(listing.currentOfferPrice),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MarketInk
                        )
                        if (listing.currentOfferPrice < listing.askingPrice) {
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = formatRubles(listing.askingPrice),
                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = MarketSubInk
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = TachkitoGreen.copy(alpha = 0.14f)) {
                        Text(
                            text = "После ремонта ~${formatRubles(listing.estimatedRestoredValue)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = CashGreenDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "${listing.carName}, ${listing.year} • ${listing.mileageKm / 1000} тыс. км",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TachkitoCyan
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${listing.engineSpec} • ${listing.horsepower} л.с. • ${listing.driveType}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MarketSubInk
                )

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "«${listing.description}»",
                    style = MaterialTheme.typography.bodySmall,
                    color = MarketInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MarketSubInk, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("${listing.sellerCity} • ${listing.sellerName}", style = MaterialTheme.typography.bodySmall, color = MarketSubInk)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${"%.1f".format(sellerRating)}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MarketInk)
                        Icon(Icons.Filled.Star, null, tint = LampAmber, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JuicyCartoonButton(
                        text = "Написать / Торг",
                        icon = Icons.Filled.ChatBubble,
                        containerColor = TachkitoCyan,
                        lipColor = MarketBlueDark,
                        contentColor = Color.White,
                        onClick = onHaggle,
                        testTag = "btn_haggle_${listing.specId}",
                        modifier = Modifier.weight(1f)
                    )
                    JuicyCartoonButton(
                        text = if (hasCarInGarage) "Бокс занят" else if (canAfford) "Забрать!" else "Мало ₽",
                        icon = Icons.Filled.Handshake,
                        containerColor = if (canAfford && !hasCarInGarage) TachkitoGreen else Color(0xFFB5BDC9),
                        lipColor = if (canAfford && !hasCarInGarage) CashGreenDark else MarketSubInk,
                        contentColor = if (canAfford && !hasCarInGarage) GarageNight else Color.White,
                        enabled = canAfford && !hasCarInGarage,
                        onClick = onBuyNow,
                        testTag = "btn_buy_${listing.specId}",
                        modifier = Modifier.weight(0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TachkitoMessengerHaggleDialog(
    listing: MarketListing,
    rubles: Int,
    hasCarInGarage: Boolean,
    onTactic: (String) -> Unit,
    onBuy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = TachkitoBg,
            border = BorderStroke(2.dp, TachkitoCyan)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Messenger Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(TachkitoPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listing.sellerName.take(1),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(listing.sellerName, style = MaterialTheme.typography.titleMedium, color = MarketInk)
                            Text("${listing.carName} • ${formatRubles(listing.currentOfferPrice)}", style = MaterialTheme.typography.labelSmall, color = TachkitoCyan)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = MarketInk)
                    }
                }

                // Seller Patience Meter
                Column {
                    Text(
                        text = "Настрой продавца: ${listing.patience}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (listing.patience < 30) TachkitoRed else MarketSubInk
                    )
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { listing.patience / 100f },
                        color = if (listing.patience < 30) TachkitoRed else TachkitoGreen,
                        trackColor = Color(0xFFDCE1EA),
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp))
                    )
                }

                // Seller Incoming Chat Bubble
                Surface(
                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE0E5EE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = listing.sellerLastReply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MarketInk,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                // Quick Reply Bargaining Chips
                JuicyCartoonButton(
                    text = "«Тут ржавчина и дно дырявое! Скинь -8%»",
                    containerColor = CopperOrange,
                    lipColor = CopperOrangeDark,
                    contentColor = Color.White,
                    enabled = listing.patience > 0,
                    onClick = { onTactic("POINT_RUST") },
                    modifier = Modifier.fillMaxWidth()
                )
                JuicyCartoonButton(
                    text = "«Брат, наличкой прямо щас заберу! -7%»",
                    containerColor = TachkitoCyan,
                    lipColor = MarketBlueDark,
                    contentColor = Color.White,
                    enabled = listing.patience > 0,
                    onClick = { onTactic("CASH_NOW") },
                    modifier = Modifier.fillMaxWidth()
                )
                JuicyCartoonButton(
                    text = "«Дорого! Пойду другой вариант смотреть»",
                    containerColor = LampAmber,
                    lipColor = LampAmberDark,
                    enabled = listing.patience > 0,
                    onClick = { onTactic("WALK_BLUFF") },
                    modifier = Modifier.fillMaxWidth()
                )

                val canBuy = rubles >= listing.currentOfferPrice && !hasCarInGarage
                JuicyCartoonButton(
                    text = "Оформить сделку (${formatRubles(listing.currentOfferPrice)})",
                    icon = Icons.Filled.Handshake,
                    containerColor = TachkitoGreen,
                    lipColor = CashGreenDark,
                    enabled = canBuy,
                    onClick = onBuy,
                    testTag = "btn_haggle_confirm_buy",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SellCarHaggleSection(
    career: CareerState,
    ui: GarageUiState,
    viewModel: GameViewModel,
    onBackToFeed: () -> Unit
) {
    val car = career.activeCar ?: return
    val spec = GameCatalog.specById(car.specId)
    val buyer = ui.buyerOffers.getOrNull(ui.selectedBuyerIndex) ?: return
    val profit = buyer.currentOffer - car.purchasePrice - car.partsSpent

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackToFeed) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "К ленте", tint = MarketInk)
                }
                Text("Моё объявление на Тачкито", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MarketInk)
            }
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = GarageNight, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("${spec.name}, ${car.year}", style = MaterialTheme.typography.titleMedium, color = InkCream)
                    Text(
                        text = "Покупка: ${formatRubles(car.purchasePrice)} • Запчасти: ${formatRubles(car.partsSpent)} • Сост.: ${car.restorationPercent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = LampAmber
                    )
                    if (career.toastLuckBonusActive) {
                        Text(
                            text = "Бафф после тоста с Дедом (+10% к цене) АКТИВЕН!",
                            style = MaterialTheme.typography.labelSmall,
                            color = CashGreen
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                ui.buyerOffers.forEachIndexed { idx, b ->
                    val sel = idx == ui.selectedBuyerIndex
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.selectBuyer(idx) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) TachkitoCyan else Color.White,
                        border = BorderStroke(1.5.dp, if (sel) MarketBlueDark else Color(0xFFDCE1EA))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(b.buyerName.substringBefore(" "), style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else MarketInk)
                            Text(formatRubles(b.currentOffer), style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else TachkitoCyan)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, TachkitoCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(buyer.buyerName, style = MaterialTheme.typography.titleMedium, color = MarketInk)
                            Text(buyer.buyerBadge, style = MaterialTheme.typography.bodySmall, color = MarketSubInk)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatRubles(buyer.currentOffer), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = CashGreenDark)
                            Text(
                                text = "Прибыль: ${if (profit >= 0) "+" else ""}${formatRubles(profit)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (profit >= 0) CashGreenDark else TachkitoRed
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { buyer.patience / 100f },
                        color = if (buyer.patience < 30) TachkitoRed else TachkitoCyan,
                        trackColor = Color(0xFFE6E9F0),
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                    )

                    Text("«${buyer.message}»", style = MaterialTheme.typography.bodyMedium, color = MarketInk)

                    JuicyCartoonButton(
                        text = "Показать перебранный мотор и поршни (+7%)",
                        containerColor = TachkitoCyan,
                        lipColor = MarketBlueDark,
                        contentColor = Color.White,
                        enabled = buyer.patience > 0,
                        onClick = { viewModel.haggleWithBuyer("SHOW_ENGINE") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    JuicyCartoonButton(
                        text = "Показать переваренное днище (+8%)",
                        containerColor = CopperOrange,
                        lipColor = CopperOrangeDark,
                        contentColor = Color.White,
                        enabled = buyer.patience > 0,
                        onClick = { viewModel.haggleWithBuyer("SHOW_FLOOR") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    JuicyCartoonButton(
                        text = "Накинуть за раритет и глянец (+12% риск)",
                        containerColor = LampAmber,
                        lipColor = LampAmberDark,
                        enabled = buyer.patience > 0,
                        onClick = { viewModel.haggleWithBuyer("PUSH_MAX") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    JuicyCartoonButton(
                        text = "ПРОДАТЬ ЗА ${formatRubles(buyer.currentOffer)}!",
                        icon = Icons.Filled.Handshake,
                        containerColor = TachkitoGreen,
                        lipColor = CashGreenDark,
                        onClick = { viewModel.confirmSaleToSelectedBuyer() },
                        testTag = "btn_confirm_sale_buyer",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
