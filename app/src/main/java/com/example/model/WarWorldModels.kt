package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HeroClass(val label: String, val bonusDesc: String) {
    PALADIN("Paladin", "+15% HP & Perisai"),
    ARCHMAGE("Archmage", "+20% Sihir & Petir"),
    RANGER("Ranger", "+15% Crit & Kecepatan"),
    ASSASSIN("Assassin", "+25% Burst Combo"),
}

enum class WeatherType(val label: String, val buffLabel: String) {
    SUNNY("Cerah", "+15% Emas"),
    STORM("Hujan Badai", "+20% DMG Petir"),
    SNOW("Salju Kristal", "+15% Perisai"),
    MIST("Kabut Senja", "+20% Crit Combo"),
}

enum class TimeOfDay(val label: String, val buffLabel: String) {
    DAWN("Fajar", "+10% Energi"),
    DAY("Siang", "+15% Emas Quest"),
    DUSK("Senja", "+15% DMG Boss"),
    NIGHT("Malam", "+20% Drop Langka"),
}

enum class ItemCategory(val label: String) {
    WEAPON("Senjata"),
    MATERIAL("Material"),
    PET_ESSENCE("Esensi Pet"),
    RELIC("Relik"),
}

enum class ItemRarity(val label: String) {
    R("Rare"),
    SR("Super Rare"),
    SSR("SSR"),
    MYTHIC("Mythic"),
}

enum class BattleMode(val label: String) {
    CAMPAIGN("Level Puzzle"),
    RAID_BOSS("Bos Raid Mingguan"),
    PVP_ARENA("PvP Arena"),
    DAILY_DUNGEON("Dungeon Harian"),
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Ksatria Kerajaan",
    val heroClass: String = HeroClass.PALADIN.name,
    val armorColor: String = "ROYAL_GOLD",
    val weaponGlow: String = "ARCANE_BLUE",
    val capeStyle: String = "CRIMSON_BANNER",
    val royalTitle: String = "Kesatria Fajar",
    val crownStyle: String = "LION_CROWN",
    val level: Long = 1L,
    val xp: Long = 0L,
    val gold: Long = 2500L,
    val gems: Long = 450L,
    val energy: Long = 30L,
    val power: Long = 1200L,
    val trophies: Long = 1000L,
    val puzzleStage: Long = 1L,
    val dungeonFloor: Long = 1L,
    val raidDamage: Long = 0L,
    val petName: String = "Aurelion",
    val petStage: Long = 1L,
    val petLevel: Long = 1L,
    val petExp: Long = 0L,
    val guildId: String = "",
    val guildName: String = "",
    val married: Boolean = false,
    val spouseName: String = "",
    val weddingRingTier: Long = 0L,
    val weather: String = WeatherType.SUNNY.name,
    val timeOfDay: String = TimeOfDay.DUSK.name,
    val housingLevel: Long = 1L,
    val equippedWeapon: String = "Pedang Singa Baja",
    val pityCounter: Long = 0L,
    val lastAdventureClaimMillis: Long = 0L,
    val dailyLoginDay: Long = 1L,
    val materialMeteor: Long = 3L,
    val materialArcane: Long = 2L,
    val materialDragonHeart: Long = 0L,
    val materialFrostCore: Long = 1L,
    val petEssence: Long = 4L,
    val unlockedHeroes: List<String> = listOf("paladin_aldric"),
    val craftedWeapons: List<String> = listOf("pedang_singa_baja"),
    val housingRooms: List<String> = listOf("singgasana"),
    val claimedQuests: List<String> = emptyList(),
    val claimedAchievements: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val heroClass: String = HeroClass.PALADIN.name,
    val guildName: String = "",
    val royalTitle: String = "",
    val power: Long = 0L,
    val trophies: Long = 0L,
    val puzzleStage: Long = 1L,
    val raidDamage: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Guild(
    @DocumentId val id: String = "",
    val name: String = "",
    val tag: String = "",
    val description: String = "",
    val leaderId: String = "",
    val memberCount: Long = 1L,
    val level: Long = 1L,
    val warPoints: Long = 0L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GuildMessage(
    @DocumentId val id: String = "",
    val guildId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderTitle: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Territory(
    @DocumentId val id: String = "",
    val name: String = "",
    val bonusText: String = "",
    val controllingGuildId: String = "",
    val controllingGuildName: String = "",
    val warPower: Long = 0L,
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MarketListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val itemName: String = "",
    val itemCategory: String = ItemCategory.MATERIAL.name,
    val rarity: String = ItemRarity.SR.name,
    val quantity: Long = 1L,
    val priceGold: Long = 500L,
    val highestBid: Long = 0L,
    val highestBidderId: String = "",
    val highestBidderName: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

fun <T : Enum<T>> safeEnum(values: Array<T>, raw: String, fallback: T): T =
    values.firstOrNull { it.name == raw } ?: fallback
