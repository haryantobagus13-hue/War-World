package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.BattleMode
import com.example.model.LeaderboardEntry
import com.example.model.TimeOfDay
import com.example.model.UserProfile
import com.example.model.WeatherType
import com.example.model.safeEnum
import com.example.ui.WarWorldViewModel
import com.example.ui.components.DynamicAtmosphereOverlay
import com.example.ui.components.GoldActionButton
import com.example.ui.components.RoyalCard
import com.example.ui.components.StatusChip
import com.example.ui.components.WarWorldAssetImage
import com.example.ui.theme.ArcaneSapphire
import com.example.ui.theme.EmeraldRelic
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.GemAmethystLight
import com.example.ui.theme.GemEmerald
import com.example.ui.theme.GemEmeraldLight
import com.example.ui.theme.GemRuby
import com.example.ui.theme.GemRubyLight
import com.example.ui.theme.GemSapphire
import com.example.ui.theme.GemSapphireLight
import com.example.ui.theme.GemTopaz
import com.example.ui.theme.GemTopazLight
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private const val BOARD_SIZE = 6

@Composable
fun PuzzleBattleScreen(
    profile: UserProfile,
    leaderboard: List<LeaderboardEntry>,
    viewModel: WarWorldViewModel,
) {
    val mode by viewModel.selectedBattleMode.collectAsStateWithLifecycle()
    val weather = safeEnum(WeatherType.values(), profile.weather, WeatherType.SUNNY)
    val timeOfDay = safeEnum(TimeOfDay.values(), profile.timeOfDay, TimeOfDay.DUSK)

    val enemyTargetHp = remember(mode, profile.puzzleStage, profile.dungeonFloor) {
        when (mode) {
            BattleMode.CAMPAIGN -> 900L + profile.puzzleStage * 380L
            BattleMode.RAID_BOSS -> 3200L + profile.level * 220L
            BattleMode.PVP_ARENA -> 1400L + profile.trophies / 2L
            BattleMode.DAILY_DUNGEON -> 1200L + profile.dungeonFloor * 480L
        }
    }

    val opponentName = remember(mode, leaderboard, profile.userId, profile.puzzleStage, profile.dungeonFloor) {
        when (mode) {
            BattleMode.CAMPAIGN -> "Benteng Timur Lv.${profile.puzzleStage}"
            BattleMode.RAID_BOSS -> "Ignis Drake (Raid Mingguan)"
            BattleMode.PVP_ARENA -> leaderboard.firstOrNull { it.userId != profile.userId }?.displayName ?: "Panglima Bayangan"
            BattleMode.DAILY_DUNGEON -> "Penjaga Lantai ${profile.dungeonFloor}"
        }
    }

    var board by remember(mode, profile.puzzleStage, profile.dungeonFloor) { mutableStateOf(generateInitialBoard()) }
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var enemyHp by remember(mode, profile.puzzleStage, profile.dungeonFloor) { mutableLongStateOf(enemyTargetHp) }
    var totalDamage by remember(mode, profile.puzzleStage, profile.dungeonFloor) { mutableLongStateOf(0L) }
    var movesLeft by remember(mode, profile.puzzleStage, profile.dungeonFloor) { mutableIntStateOf(if (mode == BattleMode.RAID_BOSS) 16 else 18) }
    var comboCount by remember { mutableIntStateOf(0) }
    var skillCharge by remember { mutableIntStateOf(40) }
    var petCharge by remember { mutableIntStateOf(50) }
    var lastHitText by remember { mutableStateOf<String?>(null) }
    var victoryClaimed by remember(mode, profile.puzzleStage, profile.dungeonFloor) { mutableStateOf(false) }

    val weatherMult = when (weather) {
        WeatherType.STORM -> 1.20
        WeatherType.MIST -> 1.15
        else -> 1.0
    }
    val todMult = if (timeOfDay == TimeOfDay.DUSK) 1.15 else 1.0
    val marryMult = if (profile.married) 1.15 else 1.0
    val baseAtk = ((profile.power / 8L).coerceAtLeast(80L) * weatherMult * todMult * marryMult).toLong()

    LaunchedEffect(lastHitText) {
        if (lastHitText != null) {
            delay(1300)
            lastHitText = null
        }
    }

    fun applyDamage(dmg: Long, label: String) {
        val actual = dmg.coerceAtLeast(40L)
        enemyHp = (enemyHp - actual).coerceAtLeast(0L)
        totalDamage += actual
        lastHitText = "$label -$actual DMG"
        if (enemyHp == 0L && !victoryClaimed) {
            victoryClaimed = true
            viewModel.recordBattleVictory(mode, totalDamage, opponentName.takeIf { mode == BattleMode.PVP_ARENA })
        }
    }

    fun resolveBoardMatches() {
        var current = board.map { it.toIntArray() }
        var totalCleared = 0
        var cascade = 0
        while (true) {
            val matches = findMatches(current)
            if (matches.isEmpty()) break
            cascade++
            totalCleared += matches.size
            for ((r, c) in matches) current[r][c] = -1
            for (c in 0 until BOARD_SIZE) {
                var write = BOARD_SIZE - 1
                for (r in BOARD_SIZE - 1 downTo 0) {
                    if (current[r][c] != -1) {
                        current[write][c] = current[r][c]
                        if (write != r) current[r][c] = -1
                        write--
                    }
                }
                while (write >= 0) {
                    current[write][c] = Random.nextInt(5)
                    write--
                }
            }
            if (cascade >= 5) break
        }
        if (totalCleared > 0) {
            board = current.map { it.toList() }
            comboCount = cascade
            skillCharge = (skillCharge + totalCleared * 7).coerceAtMost(100)
            petCharge = (petCharge + totalCleared * 6).coerceAtMost(100)
            val mult = 1.0 + (cascade - 1) * 0.35
            val dmg = (baseAtk * (totalCleared / 3.0) * mult).toLong()
            applyDamage(dmg, if (cascade > 1) "COMBO x$cascade!" else "Cocok $totalCleared!")
        }
    }

    fun onTileTapped(r: Int, c: Int) {
        if (enemyHp <= 0L || movesLeft <= 0) return
        val prev = selectedCell
        if (prev == null) {
            selectedCell = r to c
        } else if (prev == r to c) {
            selectedCell = null
        } else if (abs(prev.first - r) + abs(prev.second - c) == 1) {
            val swapped = board.map { it.toMutableList() }
            val tmp = swapped[prev.first][prev.second]
            swapped[prev.first][prev.second] = swapped[r][c]
            swapped[r][c] = tmp
            val matches = findMatches(swapped.map { it.toIntArray() })
            if (matches.isNotEmpty()) {
                board = swapped.map { it.toList() }
                movesLeft--
                selectedCell = null
                resolveBoardMatches()
            } else {
                selectedCell = null
                lastHitText = "Harus membentuk 3+ permata!"
            }
        } else {
            selectedCell = r to c
        }
    }

    val bossHpFraction by animateFloatAsState(
        targetValue = (enemyHp.toFloat() / enemyTargetHp.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "enemy_hp",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mode Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BattleMode.values()) { m ->
                    FilterChip(
                        selected = m == mode,
                        onClick = { viewModel.selectBattleMode(m) },
                        label = { Text(m.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold.copy(alpha = 0.25f),
                            selectedLabelColor = RoyalGoldSoft,
                        ),
                    )
                }
            }
        }

        // Real-Time Battle Stage Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, if (mode == BattleMode.RAID_BOSS) ImperialCrimson else RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            ) {
                WarWorldAssetImage(
                    drawableRes = if (mode == BattleMode.RAID_BOSS) R.drawable.img_raid_boss_1798214985843 else R.drawable.img_kingdom_hero_1798214985640,
                    contentDescription = opponentName,
                    modifier = Modifier.fillMaxSize(),
                )
                DynamicAtmosphereOverlay(weather = weather, timeOfDay = timeOfDay)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(ObsidianBg.copy(alpha = 0.3f), ObsidianBg.copy(alpha = 0.90f)))
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusChip(mode.label, if (mode == BattleMode.RAID_BOSS) ImperialCrimson else RoyalGold)
                        StatusChip("Langkah: $movesLeft", ArcaneSapphire)
                    }

                    Column {
                        AnimatedVisibility(visible = lastHitText != null) {
                            Text(
                                text = lastHitText.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalGoldSoft,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(opponentName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("$enemyHp / $enemyTargetHp", style = MaterialTheme.typography.labelLarge, color = ImperialCrimson)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { bossHpFraction },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            color = ImperialCrimson,
                            trackColor = ObsidianBg.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ATK: $baseAtk • Buff: ${weather.label}${if (profile.married) " + Nikah 15%" else ""} • Pet Lv.${profile.petLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // 3D-Shaded Royal Match-3 Board
        item {
            RoyalCard(highlighted = comboCount > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (comboCount > 1) "Royal Combo x$comboCount!" else "Cocokkan 3+ Permata",
                        style = MaterialTheme.typography.titleSmall,
                        color = RoyalGoldSoft,
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.clickable {
                            board = generateInitialBoard()
                            enemyHp = enemyTargetHp
                            totalDamage = 0L
                            movesLeft = if (mode == BattleMode.RAID_BOSS) 16 else 18
                            victoryClaimed = false
                            comboCount = 0
                            selectedCell = null
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Acak ulang", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (r in 0 until BOARD_SIZE) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            for (c in 0 until BOARD_SIZE) {
                                val gem = board[r][c]
                                val isSelected = selectedCell == r to c
                                Gem3DTile(
                                    gemType = gem,
                                    selected = isSelected,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .testTag("gem_${r}_${c}")
                                        .clickable { onTileTapped(r, c) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smooth Real-Time Skill Combo Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkillButton(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "Sabetan",
                    charge = skillCharge,
                    color = ImperialCrimson,
                    onClick = {
                        if (skillCharge >= 30 && enemyHp > 0L) {
                            skillCharge -= 30
                            applyDamage((baseAtk * 2.1).toLong(), "Sabetan Singa!")
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("skill_slash_button"),
                )
                SkillButton(
                    icon = Icons.Default.Whatshot,
                    label = "Meteor",
                    charge = skillCharge,
                    color = RoyalGold,
                    onClick = {
                        if (skillCharge >= 60 && enemyHp > 0L) {
                            skillCharge -= 60
                            applyDamage((baseAtk * 3.8).toLong(), "Hujan Meteor!")
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("skill_meteor_button"),
                )
                SkillButton(
                    icon = Icons.Default.Pets,
                    label = profile.petName.take(8),
                    charge = petCharge,
                    color = ArcaneSapphire,
                    onClick = {
                        if (petCharge >= 50 && enemyHp > 0L) {
                            petCharge -= 50
                            val petMult = 1.6 + profile.petStage * 0.8
                            applyDamage((baseAtk * petMult).toLong(), "Napas ${profile.petName}!")
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("skill_pet_button"),
                )
            }
        }

        if (enemyHp <= 0L || movesLeft <= 0) {
            item {
                RoyalCard(highlighted = true) {
                    Text(
                        text = if (enemyHp <= 0L) "MENANG! Hadiah Cloud Diklaim" else "Langkah Habis!",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (enemyHp <= 0L) EmeraldRelic else ImperialCrimson,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Total Damage: $totalDamage",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldActionButton(
                        text = if (enemyHp <= 0L) "Pertarungan Berikutnya" else "Coba Lagi",
                        onClick = {
                            board = generateInitialBoard()
                            enemyHp = enemyTargetHp
                            totalDamage = 0L
                            movesLeft = if (mode == BattleMode.RAID_BOSS) 16 else 18
                            victoryClaimed = false
                            comboCount = 0
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Quick Stats Footer
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("Skill $skillCharge%", RoyalGold, Modifier.weight(1f))
                StatusChip("Pet $petCharge%", ArcaneSapphire, Modifier.weight(1f))
                StatusChip(
                    if (profile.married) "Buff Nikah Aktif" else "Belum Menikah",
                    if (profile.married) ImperialCrimson else TextSecondary,
                    Modifier.weight(1f),
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun Gem3DTile(
    gemType: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "gem_scale",
    )
    val (base, light) = when (gemType) {
        0 -> GemRuby to GemRubyLight
        1 -> GemSapphire to GemSapphireLight
        2 -> GemEmerald to GemEmeraldLight
        3 -> GemTopaz to GemTopazLight
        else -> GemAmethyst to GemAmethystLight
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianSurfaceElevated)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) RoyalGold else ObsidianBorder.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            // 3D beveled shadow body
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(2f, 4f),
                size = Size(w - 4f, h - 4f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            // Distinct shape per gem type for clarity + colorblind friendliness
            when (gemType) {
                0 -> {
                    // Ruby Shield
                    val p = Path().apply {
                        moveTo(cx, 2f)
                        lineTo(w - 2f, h * 0.28f)
                        lineTo(w * 0.82f, h * 0.78f)
                        lineTo(cx, h - 2f)
                        lineTo(w * 0.18f, h * 0.78f)
                        lineTo(2f, h * 0.28f)
                        close()
                    }
                    drawPath(p, Brush.linearGradient(listOf(light, base), Offset.Zero, Offset(w, h)))
                }
                1 -> {
                    // Sapphire Diamond
                    val p = Path().apply {
                        moveTo(cx, 2f)
                        lineTo(w - 2f, cy)
                        lineTo(cx, h - 2f)
                        lineTo(2f, cy)
                        close()
                    }
                    drawPath(p, Brush.radialGradient(listOf(light, base), Offset(cx * 0.8f, cy * 0.7f), w * 0.75f))
                }
                2 -> {
                    // Emerald Hex
                    val p = Path().apply {
                        moveTo(cx, 2f)
                        lineTo(w - 3f, h * 0.26f)
                        lineTo(w - 3f, h * 0.74f)
                        lineTo(cx, h - 2f)
                        lineTo(3f, h * 0.74f)
                        lineTo(3f, h * 0.26f)
                        close()
                    }
                    drawPath(p, Brush.linearGradient(listOf(light, base), Offset(0f, 0f), Offset(w, h)))
                }
                3 -> {
                    // Topaz Royal Crown Orb
                    drawCircle(
                        brush = Brush.radialGradient(listOf(light, base), Offset(cx * 0.75f, cy * 0.65f), w * 0.62f),
                        radius = minOf(w, h) * 0.44f,
                        center = Offset(cx, cy),
                    )
                }
                else -> {
                    // Amethyst Star Crest
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(light, base), Offset.Zero, Offset(w, h)),
                        topLeft = Offset(3f, 3f),
                        size = Size(w - 6f, h - 6f),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                }
            }
            // Glossy 3D top specular highlight
            drawOval(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.26f, h * 0.16f),
                size = Size(w * 0.34f, h * 0.16f),
            )
        }
    }
}

@Composable
private fun SkillButton(
    icon: ImageVector,
    label: String,
    charge: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ready = charge >= 30
    Surface(
        modifier = modifier
            .height(62.dp)
            .clickable(enabled = ready, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (ready) color.copy(alpha = 0.22f) else ObsidianSurfaceElevated,
        border = BorderStroke(1.5.dp, if (ready) color else ObsidianBorder),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = if (ready) color else TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

private fun generateInitialBoard(): List<List<Int>> {
    val grid = Array(BOARD_SIZE) { IntArray(BOARD_SIZE) }
    for (r in 0 until BOARD_SIZE) {
        for (c in 0 until BOARD_SIZE) {
            var color: Int
            do {
                color = Random.nextInt(5)
            } while (
                (c >= 2 && grid[r][c - 1] == color && grid[r][c - 2] == color) ||
                (r >= 2 && grid[r - 1][c] == color && grid[r - 2][c] == color)
            )
            grid[r][c] = color
        }
    }
    return grid.map { it.toList() }
}

private fun findMatches(grid: List<IntArray>): Set<Pair<Int, Int>> {
    val matched = mutableSetOf<Pair<Int, Int>>()
    // Horizontal
    for (r in 0 until BOARD_SIZE) {
        var c = 0
        while (c < BOARD_SIZE) {
            val v = grid[r][c]
            if (v < 0) { c++; continue }
            var end = c + 1
            while (end < BOARD_SIZE && grid[r][end] == v) end++
            if (end - c >= 3) for (k in c until end) matched.add(r to k)
            c = end
        }
    }
    // Vertical
    for (c in 0 until BOARD_SIZE) {
        var r = 0
        while (r < BOARD_SIZE) {
            val v = grid[r][c]
            if (v < 0) { r++; continue }
            var end = r + 1
            while (end < BOARD_SIZE && grid[end][c] == v) end++
            if (end - r >= 3) for (k in r until end) matched.add(k to c)
            r = end
        }
    }
    return matched
}
