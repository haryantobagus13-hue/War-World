package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementDef
import com.example.data.GachaHero
import com.example.data.GameCatalog
import com.example.data.HousingRoom
import com.example.data.QuestDef
import com.example.data.ShopPack
import com.example.data.WarWorldRepository
import com.example.data.WeaponRecipe
import com.example.model.BattleMode
import com.example.model.Guild
import com.example.model.GuildMessage
import com.example.model.HeroClass
import com.example.model.ItemCategory
import com.example.model.ItemRarity
import com.example.model.LeaderboardEntry
import com.example.model.MarketListing
import com.example.model.Territory
import com.example.model.TimeOfDay
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WeatherType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class WarWorldViewModel(
    private val repository: WarWorldRepository,
    val currentUserId: String,
    initialDisplayName: String,
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _gachaResult = MutableStateFlow<List<GachaHero>>(emptyList())
    val gachaResult: StateFlow<List<GachaHero>> = _gachaResult.asStateFlow()

    private val _selectedBattleMode = MutableStateFlow(BattleMode.CAMPAIGN)
    val selectedBattleMode: StateFlow<BattleMode> = _selectedBattleMode.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { _toastMessage.value = "Gagal menyiapkan profil cloud: ${it.localizedMessage}" }
        }
    }

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w("WarWorldVM", "Error observing $tag", root)
                emit(UiState.Error(root.message ?: "Gagal memuat $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("profil")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId).toUiState("leaderboard")

    val guildsState: StateFlow<UiState<List<Guild>>> =
        repository.observeGuilds(currentUserId).toUiState("guild")

    val territoriesState: StateFlow<UiState<List<Territory>>> =
        repository.observeTerritories(currentUserId).toUiState("wilayah perang")

    val marketState: StateFlow<UiState<List<MarketListing>>> =
        repository.observeMarketListings(currentUserId).toUiState("pasar lelang")

    val guildMessagesState: StateFlow<UiState<List<GuildMessage>>> =
        profileState.flatMapLatest { state ->
            val guildId = (state as? UiState.Success)?.data?.guildId.orEmpty()
            if (guildId.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeGuildMessages(currentUserId, guildId)
            }
        }.toUiState("pesan guild")

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearGachaResult() {
        _gachaResult.value = emptyList()
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectBattleMode(mode: BattleMode) {
        _selectedBattleMode.value = mode
    }

    private fun currentProfile(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    // --- Weather & Day-Night Cycle ---
    fun setWeather(weather: WeatherType) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("weather" to weather.name))
                .onSuccess { _toastMessage.value = "Cuaca berubah: ${weather.label} (${weather.buffLabel})" }
                .onFailure { _toastMessage.value = it.localizedMessage }
            if (p.weather != weather.name) return@launch
        }
    }

    fun setTimeOfDay(tod: TimeOfDay) {
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("timeOfDay" to tod.name))
                .onSuccess { _toastMessage.value = "Waktu kerajaan: ${tod.label} (${tod.buffLabel})" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Offline Auto-Adventure Claim ---
    fun claimAutoAdventure() {
        val p = currentProfile() ?: return
        val now = System.currentTimeMillis()
        val elapsedSec = ((now - p.lastAdventureClaimMillis) / 1000L).coerceIn(30L, 43_200L)
        val goldGain = elapsedSec * (12L + p.puzzleStage * 3L)
        val xpGain = elapsedSec * 4L
        val meteorGain = if (elapsedSec >= 120L) 1L else 0L
        val arcaneGain = if (elapsedSec >= 180L) 1L else 0L
        val essenceGain = 1L + (elapsedSec / 300L)
        val newXp = p.xp + xpGain
        val levelUp = newXp >= p.level * 1000L
        val newLevel = if (levelUp) p.level + 1L else p.level
        val newPower = p.power + if (levelUp) 80L else 0L
        val updated = p.copy(
            gold = p.gold + goldGain,
            xp = if (levelUp) newXp - p.level * 1000L else newXp,
            level = newLevel,
            power = newPower,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gold" to updated.gold,
                    "xp" to updated.xp,
                    "level" to updated.level,
                    "power" to updated.power,
                    "materialMeteor" to (p.materialMeteor + meteorGain),
                    "materialArcane" to (p.materialArcane + arcaneGain),
                    "petEssence" to (p.petEssence + essenceGain),
                    "lastAdventureClaimMillis" to now,
                ),
                leaderboardSync = if (levelUp) updated else null,
            ).onSuccess {
                _toastMessage.value = "Auto-Adventure: +$goldGain Emas, +$essenceGain Esensi Pet!"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Battle Victory Rewards ---
    fun recordBattleVictory(
        mode: BattleMode,
        totalDamage: Long,
        opponentName: String? = null,
    ) {
        val p = currentProfile() ?: return
        val goldMult = (if (p.weather == WeatherType.SUNNY.name) 1.15 else 1.0) *
            (if (p.married) 1.10 else 1.0)
        val baseGold = when (mode) {
            BattleMode.CAMPAIGN -> 550L + p.puzzleStage * 120L
            BattleMode.RAID_BOSS -> 1100L + (totalDamage / 5L)
            BattleMode.PVP_ARENA -> 750L
            BattleMode.DAILY_DUNGEON -> 850L + p.dungeonFloor * 140L
        }
        val goldGain = (baseGold * goldMult).toLong()
        val gemGain = when (mode) {
            BattleMode.CAMPAIGN -> 35L
            BattleMode.RAID_BOSS -> 65L
            BattleMode.PVP_ARENA -> 45L
            BattleMode.DAILY_DUNGEON -> 50L
        }
        val nextStage = if (mode == BattleMode.CAMPAIGN) p.puzzleStage + 1L else p.puzzleStage
        val nextFloor = if (mode == BattleMode.DAILY_DUNGEON) p.dungeonFloor + 1L else p.dungeonFloor
        val nextTrophies = if (mode == BattleMode.PVP_ARENA) p.trophies + 35L else p.trophies
        val nextRaidDmg = if (mode == BattleMode.RAID_BOSS) p.raidDamage + totalDamage else p.raidDamage
        val powerGain = if (mode == BattleMode.CAMPAIGN || mode == BattleMode.DAILY_DUNGEON) 45L else 20L
        val dragonGain = if (mode == BattleMode.RAID_BOSS) 1L else 0L
        val frostGain = if (mode == BattleMode.DAILY_DUNGEON) 1L else 0L
        val meteorGain = if (mode == BattleMode.CAMPAIGN || mode == BattleMode.PVP_ARENA) 1L else 0L
        val updated = p.copy(
            gold = p.gold + goldGain,
            gems = p.gems + gemGain,
            power = p.power + powerGain,
            trophies = nextTrophies,
            puzzleStage = nextStage,
            dungeonFloor = nextFloor,
            raidDamage = nextRaidDmg,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gold" to updated.gold,
                    "gems" to updated.gems,
                    "power" to updated.power,
                    "trophies" to updated.trophies,
                    "puzzleStage" to updated.puzzleStage,
                    "dungeonFloor" to updated.dungeonFloor,
                    "raidDamage" to updated.raidDamage,
                    "materialDragonHeart" to (p.materialDragonHeart + dragonGain),
                    "materialFrostCore" to (p.materialFrostCore + frostGain),
                    "materialMeteor" to (p.materialMeteor + meteorGain),
                    "materialArcane" to (p.materialArcane + 1L),
                    "petEssence" to (p.petEssence + 1L),
                ),
                leaderboardSync = updated,
            ).onSuccess {
                val extra = opponentName?.let { " vs $it" }.orEmpty()
                _toastMessage.value = "Menang ${mode.label}$extra! +$goldGain Emas, +$gemGain Permata!"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Customization ---
    fun saveCustomization(
        displayName: String,
        heroClass: HeroClass,
        armorColor: String,
        weaponGlow: String,
        capeStyle: String,
        crownStyle: String,
        royalTitle: String,
    ) {
        val p = currentProfile() ?: return
        val cleanName = displayName.trim().take(36).ifBlank { p.displayName }
        val cleanTitle = royalTitle.trim().take(36).ifBlank { p.royalTitle }
        val updated = p.copy(
            displayName = cleanName,
            heroClass = heroClass.name,
            royalTitle = cleanTitle,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "displayName" to cleanName,
                    "heroClass" to heroClass.name,
                    "armorColor" to armorColor,
                    "weaponGlow" to weaponGlow,
                    "capeStyle" to capeStyle,
                    "crownStyle" to crownStyle,
                    "royalTitle" to cleanTitle,
                ),
                leaderboardSync = updated,
            ).onSuccess { _toastMessage.value = "Penampilan pahlawan berhasil disimpan!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Gacha Summon ---
    fun pullGacha(times: Int) {
        val p = currentProfile() ?: return
        val cost = if (times == 10) 900L else 100L
        if (p.gems < cost) {
            _toastMessage.value = "Permata tidak cukup! Butuh $cost Permata."
            return
        }
        var pity = p.pityCounter
        val pulled = mutableListOf<GachaHero>()
        repeat(times) {
            pity++
            val roll = Random.nextInt(100)
            val hero = when {
                pity >= 10 || roll < 3 -> {
                    pity = 0
                    GameCatalog.gachaHeroes.filter { it.rarity == ItemRarity.MYTHIC || it.rarity == ItemRarity.SSR }.random()
                }
                roll < 20 -> GameCatalog.gachaHeroes.filter { it.rarity == ItemRarity.SR }.random()
                else -> GameCatalog.gachaHeroes.filter { it.rarity == ItemRarity.R }.random()
            }
            pulled.add(hero)
        }
        val newUnlocked = (p.unlockedHeroes + pulled.map { it.id }).distinct().take(40)
        val bonusPower = pulled.sumOf { if (it.id !in p.unlockedHeroes) it.powerBonus else 35L }
        val updated = p.copy(
            gems = p.gems - cost,
            power = p.power + bonusPower,
            pityCounter = pity,
            unlockedHeroes = newUnlocked,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gems" to updated.gems,
                    "power" to updated.power,
                    "pityCounter" to updated.pityCounter,
                    "unlockedHeroes" to newUnlocked,
                ),
                leaderboardSync = updated,
            ).onSuccess {
                _gachaResult.value = pulled
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Pet Evolution ---
    fun trainOrEvolvePet() {
        val p = currentProfile() ?: return
        if (p.petEssence < 2L) {
            _toastMessage.value = "Butuh minimal 2 Esensi Pet untuk melatih!"
            return
        }
        val nextExp = p.petExp + 50L
        val levelUp = nextExp >= 100L
        val nextLevel = if (levelUp) p.petLevel + 1L else p.petLevel
        val evolvedStage = when {
            nextLevel >= 6L -> 3L
            nextLevel >= 3L -> 2L
            else -> p.petStage
        }
        val evolved = evolvedStage > p.petStage
        val powerGain = 60L + if (evolved) 280L else 0L
        val updated = p.copy(
            petEssence = p.petEssence - 2L,
            petExp = if (levelUp) nextExp - 100L else nextExp,
            petLevel = nextLevel,
            petStage = evolvedStage,
            power = p.power + powerGain,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "petEssence" to updated.petEssence,
                    "petExp" to updated.petExp,
                    "petLevel" to updated.petLevel,
                    "petStage" to updated.petStage,
                    "power" to updated.power,
                ),
                leaderboardSync = updated,
            ).onSuccess {
                _toastMessage.value = if (evolved) {
                    "EVOLUSI! ${p.petName} naik ke Tahap $evolvedStage!"
                } else {
                    "${p.petName} dilatih! Lv.$nextLevel (+$powerGain Power)"
                }
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Legendary Crafting ---
    fun craftWeapon(recipe: WeaponRecipe) {
        val p = currentProfile() ?: return
        if (recipe.id in p.craftedWeapons) {
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("equippedWeapon" to recipe.name),
                ).onSuccess { _toastMessage.value = "${recipe.name} dipasang!" }
            }
            return
        }
        if (p.gold < recipe.goldCost ||
            p.materialMeteor < recipe.meteorCost ||
            p.materialArcane < recipe.arcaneCost ||
            p.materialDragonHeart < recipe.dragonCost ||
            p.materialFrostCore < recipe.frostCost
        ) {
            _toastMessage.value = "Material atau Emas belum cukup untuk menempa ${recipe.name}!"
            return
        }
        val nextWeapons = (p.craftedWeapons + recipe.id).distinct().take(40)
        val updated = p.copy(
            gold = p.gold - recipe.goldCost,
            power = p.power + recipe.powerBonus,
            equippedWeapon = recipe.name,
            craftedWeapons = nextWeapons,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gold" to updated.gold,
                    "power" to updated.power,
                    "equippedWeapon" to recipe.name,
                    "craftedWeapons" to nextWeapons,
                    "materialMeteor" to (p.materialMeteor - recipe.meteorCost),
                    "materialArcane" to (p.materialArcane - recipe.arcaneCost),
                    "materialDragonHeart" to (p.materialDragonHeart - recipe.dragonCost),
                    "materialFrostCore" to (p.materialFrostCore - recipe.frostCost),
                ),
                leaderboardSync = updated,
            ).onSuccess {
                _toastMessage.value = "Berhasil menempa & memasang ${recipe.name} (+${recipe.powerBonus} Power)!"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Player Housing ---
    fun upgradeHousingRoom(room: HousingRoom) {
        val p = currentProfile() ?: return
        if (room.id in p.housingRooms) {
            _toastMessage.value = "${room.name} sudah dibangun."
            return
        }
        if (p.gold < room.goldCost) {
            _toastMessage.value = "Emas kurang! Butuh ${room.goldCost} Emas."
            return
        }
        val nextRooms = (p.housingRooms + room.id).distinct().take(20)
        val updated = p.copy(
            gold = p.gold - room.goldCost,
            power = p.power + room.powerBonus,
            housingLevel = nextRooms.size.toLong(),
            housingRooms = nextRooms,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gold" to updated.gold,
                    "power" to updated.power,
                    "housingLevel" to updated.housingLevel,
                    "housingRooms" to nextRooms,
                ),
                leaderboardSync = updated,
            ).onSuccess {
                _toastMessage.value = "${room.name} selesai dibangun! (${room.passiveBonus})"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Quests, Achievements & Microtransaction Simulation ---
    fun claimQuest(quest: QuestDef) {
        val p = currentProfile() ?: return
        if (quest.id in p.claimedQuests || !quest.progress(p)) return
        val next = (p.claimedQuests + quest.id).distinct().take(40)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gold" to (p.gold + quest.goldReward),
                    "gems" to (p.gems + quest.gemReward),
                    "petEssence" to (p.petEssence + quest.essenceReward),
                    "claimedQuests" to next,
                ),
            ).onSuccess { _toastMessage.value = "Hadiah Quest diklaim: +${quest.goldReward} Emas, +${quest.gemReward} Permata!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimAchievement(ach: AchievementDef) {
        val p = currentProfile() ?: return
        if (ach.id in p.claimedAchievements || !ach.unlocked(p)) return
        val next = (p.claimedAchievements + ach.id).distinct().take(40)
        val updated = p.copy(
            gems = p.gems + ach.gemReward,
            royalTitle = ach.titleReward,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gems" to updated.gems,
                    "royalTitle" to updated.royalTitle,
                    "claimedAchievements" to next,
                ),
                leaderboardSync = updated,
            ).onSuccess { _toastMessage.value = "Achievement! Gelar '${ach.titleReward}' dibuka (+${ach.gemReward} Permata)!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun purchaseShopPack(pack: ShopPack) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "gems" to (p.gems + pack.gems),
                    "gold" to (p.gold + pack.gold),
                    "petEssence" to (p.petEssence + pack.essence),
                    "materialMeteor" to (p.materialMeteor + pack.meteor),
                ),
            ).onSuccess {
                _toastMessage.value = "Simulasi pembelian '${pack.name}' sukses! +${pack.gems} Permata."
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun claimDailyLogin() {
        val p = currentProfile() ?: return
        val nextDay = (p.dailyLoginDay % 7L) + 1L
        val bonusGems = 50L + nextDay * 15L
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "dailyLoginDay" to nextDay,
                    "gems" to (p.gems + bonusGems),
                    "gold" to (p.gold + 1000L),
                    "energy" to (p.energy + 15L),
                ),
            ).onSuccess {
                _toastMessage.value = "Event Harian Hari ke-$nextDay diklaim! +$bonusGems Permata & +1.000 Emas!"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Marriage System ---
    fun marryPartner(partnerName: String) {
        val p = currentProfile() ?: return
        val clean = partnerName.trim().take(36)
        if (clean.length < 2) {
            _toastMessage.value = "Masukkan nama pasangan minimal 2 karakter."
            return
        }
        val cost = 200L
        if (p.gems < cost) {
            _toastMessage.value = "Cincin Kerajaan membutuhkan 200 Permata."
            return
        }
        val updated = p.copy(
            married = true,
            spouseName = clean,
            weddingRingTier = 1L,
            gems = p.gems - cost,
            power = p.power + 260L,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "married" to true,
                    "spouseName" to clean,
                    "weddingRingTier" to 1L,
                    "gems" to updated.gems,
                    "power" to updated.power,
                ),
                leaderboardSync = updated,
            ).onSuccess {
                _toastMessage.value = "Selamat! Kamu resmi menikah dengan $clean (+15% ATK & +10% Emas)!"
            }.onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun upgradeWeddingRing() {
        val p = currentProfile() ?: return
        if (!p.married || p.weddingRingTier >= 5L) return
        val cost = 150L * p.weddingRingTier
        if (p.gems < cost) {
            _toastMessage.value = "Butuh $cost Permata untuk upgrade cincin."
            return
        }
        val updated = p.copy(
            weddingRingTier = p.weddingRingTier + 1L,
            gems = p.gems - cost,
            power = p.power + 180L,
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "weddingRingTier" to updated.weddingRingTier,
                    "gems" to updated.gems,
                    "power" to updated.power,
                ),
                leaderboardSync = updated,
            ).onSuccess { _toastMessage.value = "Cincin Pernikahan naik ke Tier ${updated.weddingRingTier}!" }
        }
    }

    // --- Guild, Chat & Guild War ---
    fun createGuild(name: String, tag: String, desc: String) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.createGuild(currentUserId, name, tag, desc, p)
                .onSuccess { _toastMessage.value = "Guild '$name' berhasil didirikan!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun joinGuild(guild: Guild) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.joinGuild(currentUserId, guild, p)
                .onSuccess { _toastMessage.value = "Berhasil bergabung ke Guild ${guild.name}!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun sendGuildChat(guild: Guild, text: String) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.sendGuildMessage(currentUserId, guild, p.displayName, p.royalTitle, text)
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun deployToGuildWar(guild: Guild, territory: Territory) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            val contribution = maxOf(250L, p.power / 2L)
            repository.contributeGuildWar(currentUserId, guild, territory, contribution)
                .onSuccess {
                    _toastMessage.value = "Pasukan dikerahkan ke ${territory.name}! +$contribution Poin Perang!"
                }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    // --- Real-Time Auction House ---
    fun createListing(itemName: String, category: ItemCategory, rarity: ItemRarity, qty: Long, priceGold: Long) {
        val p = currentProfile() ?: return
        viewModelScope.launch {
            repository.createMarketListing(currentUserId, p.displayName, itemName, category, rarity, qty, priceGold)
                .onSuccess { _toastMessage.value = "$itemName berhasil dilelang di Pasar Dunia!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun bidOnListing(listing: MarketListing, amount: Long) {
        val p = currentProfile() ?: return
        if (p.gold < amount) {
            _toastMessage.value = "Emas tidak cukup untuk menawar $amount."
            return
        }
        viewModelScope.launch {
            repository.placeBid(currentUserId, p.displayName, listing, amount)
                .onSuccess { _toastMessage.value = "Tawaran $amount Emas dikirim untuk ${listing.itemName}!" }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun buyNowListing(listing: MarketListing) {
        val p = currentProfile() ?: return
        val price = maxOf(listing.priceGold, listing.highestBid)
        if (p.gold < price) {
            _toastMessage.value = "Emas tidak cukup! Butuh $price Emas."
            return
        }
        viewModelScope.launch {
            repository.buyNowListing(currentUserId, p.displayName, listing)
                .onSuccess {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "gold" to (p.gold - price),
                            "materialMeteor" to (p.materialMeteor + 1L),
                            "materialArcane" to (p.materialArcane + 1L),
                        ),
                    )
                    _toastMessage.value = "Berhasil membeli ${listing.itemName} seharga $price Emas!"
                }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun cancelListing(listing: MarketListing) {
        viewModelScope.launch {
            repository.cancelListing(currentUserId, listing)
                .onSuccess { _toastMessage.value = "Lelang ${listing.itemName} dibatalkan." }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }
}
