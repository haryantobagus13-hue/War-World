package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.ItemRarity
import com.example.model.LeaderboardEntry
import com.example.model.MarketListing
import com.example.model.UserProfile
import com.example.model.safeEnum
import com.example.ui.WarWorldViewModel
import com.example.ui.components.GoldActionButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MarketLeaderboardScreen(
    profile: UserProfile,
    leaderboard: List<LeaderboardEntry>,
    listings: List<MarketListing>,
    viewModel: WarWorldViewModel,
) {
    var showSellDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Player-Driven Market Economy Chart
        item {
            RoyalCard(highlighted = true) {
                SectionHeader(
                    title = "Indeks Pasar Kerajaan",
                    subtitle = "${listings.count { it.status == "ACTIVE" }} lelang aktif • Ekonomi dinamis pemain.",
                    icon = Icons.Default.ShowChart,
                )
                Spacer(Modifier.height(8.dp))
                MarketTrendCanvas(
                    listings = listings,
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                )
                Spacer(Modifier.height(10.dp))
                GoldActionButton(
                    text = "Jual Item ke Pasar Lelang",
                    icon = Icons.Default.AddBusiness,
                    onClick = { showSellDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("create_listing_button"),
                )
            }
        }

        // 2. Real-Time Auction House Listings
        item {
            RoyalCard {
                SectionHeader(
                    title = "Pasar Lelang Real-Time",
                    subtitle = "Tawar langsung atau Beli Instan antar pemain.",
                    icon = Icons.Default.Storefront,
                )
                Spacer(Modifier.height(8.dp))
                if (listings.isEmpty()) {
                    Text(
                        "Belum ada lelang aktif. Jadilah pedagang pertama di War World!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                } else {
                    listings.forEach { lot ->
                        val isMine = lot.sellerId == profile.userId
                        val rarity = safeEnum(ItemRarity.values(), lot.rarity, ItemRarity.SR)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, if (lot.status == "SOLD") EmeraldRelic.copy(alpha = 0.5f) else ObsidianBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RarityBadge(rarity)
                                        Text("${lot.itemName} x${lot.quantity}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    }
                                    StatusChip(
                                        if (lot.status == "SOLD") "TERJUAL" else "AKTIF",
                                        if (lot.status == "SOLD") EmeraldRelic else ArcaneSapphire,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Penjual: ${lot.sellerName} • Harga Instan: ${formatNumber(lot.priceGold)}g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                                Text(
                                    "Tawaran Tertinggi: ${formatNumber(lot.highestBid)}g ${if (lot.highestBidderName.isNotBlank()) "(${lot.highestBidderName})" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalGold,
                                )
                                if (lot.status == "ACTIVE") {
                                    Spacer(Modifier.height(8.dp))
                                    if (isMine) {
                                        OutlinedButton(
                                            onClick = { viewModel.cancelListing(lot) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, ImperialCrimson),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text("Batalkan Lelang", color = ImperialCrimson)
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { viewModel.bidOnListing(lot, lot.highestBid + 250L) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, ArcaneSapphire),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Icon(Icons.Default.Gavel, null, tint = ArcaneSapphire, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Tawar +250", color = ArcaneSapphire)
                                            }
                                            GoldActionButton(
                                                text = "Beli ${formatNumber(lot.priceGold)}g",
                                                onClick = { viewModel.buyNowListing(lot) },
                                                modifier = Modifier.weight(1f),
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

        // 3. Global Leaderboard
        item {
            RoyalCard(highlighted = true) {
                SectionHeader(
                    title = "Leaderboard Global",
                    subtitle = "Peringkat kekuatan tempur & trofi PvP real-time.",
                    icon = Icons.Default.EmojiEvents,
                )
                Spacer(Modifier.height(8.dp))
                if (leaderboard.isEmpty()) {
                    Text("Menunggu peringkat pemain global...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else {
                    leaderboard.forEachIndexed { idx, entry ->
                        val isMe = entry.userId == profile.userId
                        val rankColor = when (idx) {
                            0 -> RoyalGold
                            1 -> ArcaneSapphire
                            2 -> ImperialCrimson
                            else -> TextSecondary
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMe) RoyalGold.copy(alpha = 0.14f) else ObsidianBg,
                            border = BorderStroke(1.dp, if (isMe) RoyalGold else ObsidianBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = rankColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(34.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.displayName + if (isMe) " (Kamu)" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isMe) RoyalGoldSoft else TextPrimary,
                                    )
                                    Text(
                                        text = "${entry.royalTitle} • ${entry.guildName.ifBlank { "Tanpa Guild" }} • Stage ${entry.puzzleStage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatNumber(entry.power), style = MaterialTheme.typography.titleSmall, color = RoyalGold)
                                    Text("${entry.trophies} 🏆", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showSellDialog) {
        var selectedPreset by remember { mutableStateOf(GameCatalog.marketPresets.first()) }
        var priceText by remember { mutableStateOf(selectedPreset.suggestedPrice.toString()) }
        AlertDialog(
            onDismissRequest = { showSellDialog = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Daftarkan Lelang Baru", style = MaterialTheme.typography.titleLarge, color = RoyalGoldSoft) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pilih Item", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameCatalog.marketPresets) { preset ->
                            FilterChip(
                                selected = selectedPreset == preset,
                                onClick = {
                                    selectedPreset = preset
                                    priceText = preset.suggestedPrice.toString()
                                },
                                label = { Text(preset.name.take(14)) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { if (it.all { ch -> ch.isDigit() } && it.length <= 7) priceText = it },
                        label = { Text("Harga Beli Instan (Emas)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val price = priceText.toLongOrNull() ?: selectedPreset.suggestedPrice
                    viewModel.createListing(
                        itemName = selectedPreset.name,
                        category = selectedPreset.category,
                        rarity = selectedPreset.rarity,
                        qty = 1L,
                        priceGold = price.coerceAtLeast(10L),
                    )
                    showSellDialog = false
                }) { Text("Lelang Sekarang", color = RoyalGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSellDialog = false }) { Text("Batal", color = TextSecondary) }
            },
        )
    }
}

@Composable
private fun MarketTrendCanvas(
    listings: List<MarketListing>,
    modifier: Modifier = Modifier,
) {
    val points = remember(listings) {
        val base = listings.take(8).map { maxOf(it.priceGold, it.highestBid).toFloat() }.reversed()
        if (base.size >= 3) base else listOf(800f, 1150f, 950f, 1600f, 1450f, 2200f, 1980f)
    }
    val maxVal = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val minVal = (points.minOrNull() ?: 0f)
    val span = (maxVal - minVal).coerceAtLeast(1f)

    Canvas(modifier = modifier.background(ObsidianBg, RoundedCornerShape(12.dp)).padding(12.dp)) {
        val w = size.width
        val h = size.height
        val stepX = if (points.size > 1) w / (points.size - 1) else w
        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = h - ((v - minVal) / span) * (h * 0.82f) - h * 0.08f
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            drawCircle(color = RoyalGold, radius = 5f, center = Offset(x, y))
        }
        fillPath.lineTo(w, h)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(RoyalGold.copy(alpha = 0.28f), RoyalGold.copy(alpha = 0f))),
        )
        drawPath(
            path = linePath,
            color = RoyalGold,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round),
        )
    }
}
