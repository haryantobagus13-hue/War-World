package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.GameCatalog
import com.example.model.HeroClass
import com.example.model.UserProfile
import com.example.model.safeEnum
import com.example.ui.WarWorldViewModel
import com.example.ui.components.GoldActionButton
import com.example.ui.components.RarityBadge
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.components.WarWorldAssetImage
import com.example.ui.components.rarityColor
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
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
fun HeroesScreen(
    profile: UserProfile,
    viewModel: WarWorldViewModel,
) {
    val gachaResults by viewModel.gachaResult.collectAsStateWithLifecycle()

    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var titleInput by remember(profile.royalTitle) { mutableStateOf(profile.royalTitle) }
    var selectedClass by remember(profile.heroClass) {
        mutableStateOf(safeEnum(HeroClass.values(), profile.heroClass, HeroClass.PALADIN))
    }
    var armorColor by remember(profile.armorColor) { mutableStateOf(profile.armorColor) }
    var weaponGlow by remember(profile.weaponGlow) { mutableStateOf(profile.weaponGlow) }
    var capeStyle by remember(profile.capeStyle) { mutableStateOf(profile.capeStyle) }
    var crownStyle by remember(profile.crownStyle) { mutableStateOf(profile.crownStyle) }

    val auraBorder = when (weaponGlow) {
        "SOLAR_GOLD" -> RoyalGold
        "CRIMSON_FLAME" -> ImperialCrimson
        "EMERALD_RUNE" -> EmeraldRelic
        else -> ArcaneSapphire
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Detailed Hero Customization
        item {
            RoyalCard(highlighted = true) {
                SectionHeader(
                    title = "Kustomisasi Pahlawan",
                    subtitle = "Ubah kelas, warna zirah, aura senjata, jubah & mahkota.",
                    icon = Icons.Default.Palette,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.5.dp, auraBorder, RoundedCornerShape(18.dp))
                            .background(Brush.radialGradient(listOf(auraBorder.copy(alpha = 0.35f), ObsidianBg))),
                    ) {
                        WarWorldAssetImage(
                            drawableRes = R.drawable.img_hero_knight_1798214986261,
                            contentDescription = "Potret Pahlawan",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 36) nameInput = it },
                            label = { Text("Nama Pahlawan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { if (it.length <= 36) titleInput = it },
                            label = { Text("Gelar Kerajaan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Kelas Tempur", style = MaterialTheme.typography.labelLarge, color = RoyalGoldSoft)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HeroClass.values()) { hc ->
                        FilterChip(
                            selected = selectedClass == hc,
                            onClick = { selectedClass = hc },
                            label = { Text(hc.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold.copy(alpha = 0.25f),
                                selectedLabelColor = RoyalGoldSoft,
                            ),
                        )
                    }
                }
                Text(selectedClass.bonusDesc, style = MaterialTheme.typography.bodySmall, color = ArcaneSapphire)
                Spacer(Modifier.height(6.dp))
                Text("Warna Zirah", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.armorColors) { (key, label) ->
                        FilterChip(selected = armorColor == key, onClick = { armorColor = key }, label = { Text(label) })
                    }
                }
                Text("Aura Senjata", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.weaponGlows) { (key, label) ->
                        FilterChip(selected = weaponGlow == key, onClick = { weaponGlow = key }, label = { Text(label) })
                    }
                }
                Text("Jubah & Mahkota", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.capeStyles) { (key, label) ->
                        FilterChip(selected = capeStyle == key, onClick = { capeStyle = key }, label = { Text(label) })
                    }
                    items(GameCatalog.crownStyles) { (key, label) ->
                        FilterChip(selected = crownStyle == key, onClick = { crownStyle = key }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                GoldActionButton(
                    text = "Simpan Penampilan",
                    icon = Icons.Default.Shield,
                    onClick = {
                        viewModel.saveCustomization(nameInput, selectedClass, armorColor, weaponGlow, capeStyle, crownStyle, titleInput)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_customization_button"),
                )
            }
        }

        // 2. Gacha Summon Portal
        item {
            RoyalCard {
                SectionHeader(
                    title = "Portal Gacha Pahlawan",
                    subtitle = "Pity SSR/Mythic: ${profile.pityCounter}/10 • Dimiliki: ${profile.unlockedHeroes.size}/${GameCatalog.gachaHeroes.size}",
                    icon = Icons.Default.AutoAwesome,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (profile.pityCounter.toFloat() / 10f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MythicAmethyst,
                    trackColor = ObsidianBorder,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { viewModel.pullGacha(1) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, ArcaneSapphire),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("gacha_1x_button"),
                    ) {
                        Text("Summon 1x (100💎)", color = ArcaneSapphire, fontWeight = FontWeight.Bold)
                    }
                    GoldActionButton(
                        text = "10x (900💎)",
                        icon = Icons.Default.Diamond,
                        onClick = { viewModel.pullGacha(10) },
                        modifier = Modifier.weight(1f).testTag("gacha_10x_button"),
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.gachaHeroes.filter { it.id in profile.unlockedHeroes }) { h ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, rarityColor(h.rarity).copy(alpha = 0.7f)),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                RarityBadge(h.rarity)
                                Spacer(Modifier.height(4.dp))
                                Text(h.name, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text(h.role, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 3. Evolving Pet Companion
        item {
            val stageColor = when (profile.petStage) {
                3L -> RoyalGold
                2L -> MythicAmethyst
                else -> ArcaneSapphire
            }
            val stageLabel = when (profile.petStage) {
                3L -> "Tahap 3 • Celestial Sovereign"
                2L -> "Tahap 2 • Penjaga Langit"
                else -> "Tahap 1 • Bayi Griffon"
            }
            RoyalCard(highlighted = profile.petStage >= 2L) {
                SectionHeader(
                    title = "Evolusi Pet Companion",
                    subtitle = "Esensi Pet tersedia: ${profile.petEssence}",
                    icon = Icons.Default.Pets,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WarWorldAssetImage(
                        drawableRes = R.drawable.img_companion_pet_1798214986460,
                        contentDescription = profile.petName,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.5.dp, stageColor, RoundedCornerShape(18.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.petName, style = MaterialTheme.typography.titleLarge, color = RoyalGoldSoft)
                        StatusChip(stageLabel, stageColor)
                        Spacer(Modifier.height(6.dp))
                        Text("Level ${profile.petLevel} • EXP ${profile.petExp}/100", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (profile.petExp.toFloat() / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = stageColor,
                            trackColor = ObsidianBorder,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                GoldActionButton(
                    text = "Latih & Evolusi (2 Esensi)",
                    icon = Icons.Default.Pets,
                    onClick = { viewModel.trainOrEvolvePet() },
                    modifier = Modifier.fillMaxWidth().testTag("evolve_pet_button"),
                )
            }
        }

        // 4. Legendary Weapon Crafting
        item {
            RoyalCard {
                SectionHeader(
                    title = "Pandai Besi • Crafting Legendaris",
                    subtitle = "Meteor:${profile.materialMeteor} • Arcane:${profile.materialArcane} • Hati Naga:${profile.materialDragonHeart} • Es:${profile.materialFrostCore}",
                    icon = Icons.Default.Construction,
                )
                Spacer(Modifier.height(8.dp))
                GameCatalog.weaponRecipes.forEach { w ->
                    val owned = w.id in profile.craftedWeapons
                    val equipped = profile.equippedWeapon == w.name
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, if (equipped) RoyalGold else ObsidianBorder),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RarityBadge(w.rarity)
                                    Text(w.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                }
                                Text("+${w.powerBonus} Power", style = MaterialTheme.typography.labelMedium, color = RoyalGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(w.effect, style = MaterialTheme.typography.bodySmall, color = ArcaneSapphire)
                            if (!owned) {
                                Text(
                                    "Bahan: ${w.goldCost}g • ${w.meteorCost} Meteor • ${w.arcaneCost} Arcane • ${w.dragonCost} Naga • ${w.frostCost} Es",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            GoldActionButton(
                                text = when {
                                    equipped -> "Sedang Dipasang"
                                    owned -> "Pasang Senjata"
                                    else -> "Tempa Senjata"
                                },
                                enabled = !equipped,
                                onClick = { viewModel.craftWeapon(w) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (gachaResults.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { viewModel.clearGachaResult() },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Hasil Gacha Summon!", style = MaterialTheme.typography.titleLarge, color = RoyalGoldSoft) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gachaResults.take(10).forEach { hero ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                RarityBadge(hero.rarity)
                                Text(hero.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text("+${hero.powerBonus} PWR", style = MaterialTheme.typography.labelSmall, color = RoyalGold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearGachaResult() }) {
                    Text("Keren!", color = RoyalGold, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
