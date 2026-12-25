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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.model.BattleMode
import com.example.model.TimeOfDay
import com.example.model.UserProfile
import com.example.model.WeatherType
import com.example.model.safeEnum
import com.example.ui.WarWorldViewModel
import com.example.ui.components.DynamicAtmosphereOverlay
import com.example.ui.components.GoldActionButton
import com.example.ui.components.ResourcePill
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.components.WarWorldAssetImage
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.MythicAmethyst
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun KingdomScreen(
    profile: UserProfile,
    viewModel: WarWorldViewModel,
    onSignOut: () -> Unit,
) {
    val weather = safeEnum(WeatherType.values(), profile.weather, WeatherType.SUNNY)
    val timeOfDay = safeEnum(TimeOfDay.values(), profile.timeOfDay, TimeOfDay.DUSK)
    var showShopDialog by remember { mutableStateOf(false) }

    val elapsedMin = ((System.currentTimeMillis() - profile.lastAdventureClaimMillis) / 60_000L).coerceIn(1L, 720L)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Citadel Banner with Live Weather & Day-Night Cycle
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianSurfaceElevated)
            ) {
                WarWorldAssetImage(
                    drawableRes = R.drawable.img_kingdom_hero_1798214985640,
                    contentDescription = "Kastil Kerajaan",
                    modifier = Modifier.fillMaxSize(),
                )
                DynamicAtmosphereOverlay(weather = weather, timeOfDay = timeOfDay)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.92f),
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip("${weather.label} • ${timeOfDay.label}", RoyalGold)
                        if (profile.married) {
                            StatusChip("❤ ${profile.spouseName}", ImperialCrimson)
                        }
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = "Keluar akun",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoyalGoldSoft,
                    )
                    Text(
                        text = "Lv.${profile.level} • ${profile.royalTitle} • ${profile.equippedWeapon}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResourcePill(Icons.Default.MonetizationOn, RoyalGold, formatNumber(profile.gold))
                        ResourcePill(Icons.Default.Diamond, ArcaneSapphire, formatNumber(profile.gems))
                        ResourcePill(Icons.Default.Shield, ImperialCrimson, formatNumber(profile.power))
                    }
                }
            }
        }

        // Quick Battle Modes Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GoldActionButton(
                    text = "Puzzle Lv.${profile.puzzleStage}",
                    icon = Icons.Default.SportsEsports,
                    onClick = {
                        viewModel.selectBattleMode(BattleMode.CAMPAIGN)
                        viewModel.selectTab(1)
                    },
                    modifier = Modifier.weight(1f).testTag("quick_puzzle_button"),
                )
                OutlinedButton(
                    onClick = { showShopDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, RoyalGold),
                    modifier = Modifier.height(48.dp).testTag("open_shop_button"),
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Toko", color = RoyalGoldSoft, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Dynamic Weather & Day-Night Controls
        item {
            RoyalCard {
                SectionHeader(
                    title = "Cuaca & Siklus Waktu",
                    subtitle = "${weather.buffLabel} • ${timeOfDay.buffLabel}",
                    icon = Icons.Default.WbSunny,
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WeatherType.values()) { w ->
                        FilterChip(
                            selected = w == weather,
                            onClick = { viewModel.setWeather(w) },
                            label = { Text(w.label, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Default.Cloud, null, modifier = Modifier.size(14.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold.copy(alpha = 0.25f),
                                selectedLabelColor = RoyalGoldSoft,
                            ),
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TimeOfDay.values()) { t ->
                        FilterChip(
                            selected = t == timeOfDay,
                            onClick = { viewModel.setTimeOfDay(t) },
                            label = { Text(t.label, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Default.Schedule, null, modifier = Modifier.size(14.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArcaneSapphire.copy(alpha = 0.25f),
                                selectedLabelColor = ArcaneSapphire,
                            ),
                        )
                    }
                }
            }
        }

        // Offline Auto-Adventure & Daily Event
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoyalCard(modifier = Modifier.weight(1f), highlighted = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Auto-Adventure", style = MaterialTheme.typography.titleSmall, color = RoyalGoldSoft)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Terkumpul $elapsedMin menit", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    GoldActionButton(
                        text = "Klaim",
                        onClick = { viewModel.claimAutoAdventure() },
                        modifier = Modifier.fillMaxWidth().testTag("claim_adventure_button"),
                    )
                }
                RoyalCard(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = ArcaneSapphire, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Event Harian", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Login Hari ke-${profile.dailyLoginDay}/7", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    GoldActionButton(
                        text = "Ambil Bonus",
                        onClick = { viewModel.claimDailyLogin() },
                        modifier = Modifier.fillMaxWidth().testTag("claim_daily_event_button"),
                    )
                }
            }
        }

        // Weekly Raid Boss & Daily Dungeon Shortcut
        item {
            RoyalCard(highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WarWorldAssetImage(
                        drawableRes = R.drawable.img_raid_boss_1798214985843,
                        contentDescription = "Bos Raid Ignis Drake",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bos Raid Mingguan", style = MaterialTheme.typography.titleMedium, color = ImperialCrimson)
                        Text("Ignis Drake • Total DMG: ${formatNumber(profile.raidDamage)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Dungeon Harian Lantai ${profile.dungeonFloor}", style = MaterialTheme.typography.labelSmall, color = ArcaneSapphire)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    GoldActionButton(
                        text = "Serbu Raid",
                        onClick = {
                            viewModel.selectBattleMode(BattleMode.RAID_BOSS)
                            viewModel.selectTab(1)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            viewModel.selectBattleMode(BattleMode.DAILY_DUNGEON)
                            viewModel.selectTab(1)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcaneSapphire),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Dungeon Lv.${profile.dungeonFloor}", color = ArcaneSapphire, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Player Housing Section
        item {
            RoyalCard {
                SectionHeader(
                    title = "Kastil & Housing (${profile.housingRooms.size}/${GameCatalog.housingRooms.size})",
                    subtitle = "Bangun ruangan kerajaan untuk buff pasif permanen.",
                    icon = Icons.Default.Home,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { profile.housingRooms.size.toFloat() / GameCatalog.housingRooms.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = RoyalGold,
                    trackColor = ObsidianBorder,
                )
                Spacer(Modifier.height(10.dp))
                GameCatalog.housingRooms.forEach { room ->
                    val built = room.id in profile.housingRooms
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBg.copy(alpha = 0.55f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (built) Icons.Default.Castle else Icons.Default.Home,
                            contentDescription = null,
                            tint = if (built) EmeraldRelic else TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${room.passiveBonus} • +${room.powerBonus} Power", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        if (built) {
                            StatusChip("Aktif", EmeraldRelic)
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoyalGold,
                                modifier = Modifier
                                    .clickable { viewModel.upgradeHousingRoom(room) }
                                    .padding(0.dp),
                            ) {
                                Text(
                                    text = "${room.goldCost}g",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ObsidianBg,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Quests
        item {
            RoyalCard {
                SectionHeader(
                    title = "Quest Harian",
                    subtitle = "Selesaikan misi untuk Emas, Permata & Esensi Pet.",
                    icon = Icons.Default.TaskAlt,
                )
                Spacer(Modifier.height(6.dp))
                GameCatalog.dailyQuests.forEach { q ->
                    val claimed = q.id in profile.claimedQuests
                    val ready = q.progress(profile) && !claimed
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (claimed) Icons.Default.CheckCircle else Icons.Default.Bolt,
                            contentDescription = null,
                            tint = when {
                                claimed -> EmeraldRelic
                                ready -> RoyalGold
                                else -> TextSecondary
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(q.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${q.desc} (${q.goldReward}g • ${q.gemReward}💎)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        when {
                            claimed -> StatusChip("Selesai", EmeraldRelic)
                            ready -> TextButton(onClick = { viewModel.claimQuest(q) }) {
                                Text("KLAIM", color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                            else -> StatusChip("Proses", TextSecondary)
                        }
                    }
                }
            }
        }

        // Achievements
        item {
            RoyalCard {
                SectionHeader(
                    title = "Achievement & Gelar",
                    subtitle = "Buka gelar eksklusif untuk dipamerkan di Leaderboard.",
                    icon = Icons.Default.EmojiEvents,
                )
                Spacer(Modifier.height(6.dp))
                GameCatalog.achievements.forEach { a ->
                    val claimed = a.id in profile.claimedAchievements
                    val unlocked = a.unlocked(profile)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (unlocked) Icons.Default.Star else Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (unlocked) MythicAmethyst else TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Gelar: ${a.titleReward} • +${a.gemReward}💎", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        when {
                            claimed -> StatusChip("Terbuka", EmeraldRelic)
                            unlocked -> TextButton(onClick = { viewModel.claimAchievement(a) }) {
                                Text("AMBIL", color = RoyalGold, fontWeight = FontWeight.Bold)
                            }
                            else -> StatusChip("Terkunci", TextSecondary)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showShopDialog) {
        AlertDialog(
            onDismissRequest = { showShopDialog = false },
            containerColor = ObsidianSurfaceElevated,
            title = {
                Text("Toko Kerajaan (Simulasi)", style = MaterialTheme.typography.titleLarge, color = RoyalGoldSoft)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Paket mikrotransaksi disimulasikan tanpa tagihan uang asli untuk uji coba fitur lengkap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    GameCatalog.shopPacks.forEach { pack ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianBg.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.purchaseShopPack(pack)
                                    showShopDialog = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(pack.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusChip(pack.badge, RoyalGold)
                                    }
                                    Text(
                                        "+${pack.gems}💎 • +${pack.gold}g • +${pack.essence} Esensi Pet",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArcaneSapphire,
                                    )
                                }
                                Text(pack.priceLabel.substringBefore(" "), style = MaterialTheme.typography.labelLarge, color = RoyalGold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShopDialog = false }) {
                    Text("Tutup", color = RoyalGold)
                }
            },
        )
    }
}
