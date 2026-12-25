package com.example.data

import com.example.model.ItemCategory
import com.example.model.ItemRarity
import com.example.model.UserProfile

data class GachaHero(
    val id: String,
    val name: String,
    val title: String,
    val role: String,
    val rarity: ItemRarity,
    val powerBonus: Long,
)

data class WeaponRecipe(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val powerBonus: Long,
    val meteorCost: Long,
    val arcaneCost: Long,
    val dragonCost: Long,
    val frostCost: Long,
    val goldCost: Long,
    val effect: String,
)

data class HousingRoom(
    val id: String,
    val name: String,
    val desc: String,
    val goldCost: Long,
    val powerBonus: Long,
    val passiveBonus: String,
)

data class QuestDef(
    val id: String,
    val title: String,
    val desc: String,
    val goldReward: Long,
    val gemReward: Long,
    val essenceReward: Long,
    val progress: (UserProfile) -> Boolean,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val gemReward: Long,
    val titleReward: String,
    val unlocked: (UserProfile) -> Boolean,
)

data class ShopPack(
    val id: String,
    val name: String,
    val desc: String,
    val priceLabel: String,
    val gems: Long,
    val gold: Long,
    val essence: Long,
    val meteor: Long,
    val badge: String,
)

data class TerritorySeed(
    val id: String,
    val name: String,
    val bonusText: String,
    val defaultGuild: String,
    val defaultPower: Long,
)

data class MarketPreset(
    val name: String,
    val category: ItemCategory,
    val rarity: ItemRarity,
    val suggestedPrice: Long,
)

object GameCatalog {
    val gachaHeroes = listOf(
        GachaHero("paladin_aldric", "Sir Aldric", "Singa Fajar", "PALADIN", ItemRarity.SSR, 320),
        GachaHero("archmage_lyra", "Lady Lyra", "Ratu Bintang", "ARCHMAGE", ItemRarity.SSR, 350),
        GachaHero("mythic_valerius", "Raja Valerius", "Penguasa Takhta", "PALADIN", ItemRarity.MYTHIC, 620),
        GachaHero("mythic_seraphina", "Seraphina", "Dewi Kristal", "ARCHMAGE", ItemRarity.MYTHIC, 650),
        GachaHero("ranger_kael", "Kaelen", "Pemburu Badai", "RANGER", ItemRarity.SR, 180),
        GachaHero("assassin_nyx", "Nyx", "Bayangan Malam", "ASSASSIN", ItemRarity.SR, 210),
        GachaHero("knight_bran", "Bran", "Pengawal Benteng", "PALADIN", ItemRarity.R, 95),
        GachaHero("archer_elena", "Elena", "Pemanah Lembah", "RANGER", ItemRarity.R, 100),
        GachaHero("mage_orin", "Orin", "Murid Rune", "ARCHMAGE", ItemRarity.R, 110),
    )

    val weaponRecipes = listOf(
        WeaponRecipe(
            id = "pedang_singa_baja",
            name = "Pedang Singa Baja",
            rarity = ItemRarity.R,
            powerBonus = 150,
            meteorCost = 0, arcaneCost = 0, dragonCost = 0, frostCost = 0, goldCost = 0,
            effect = "+10% DMG Pedang",
        ),
        WeaponRecipe(
            id = "tombak_petir_arcane",
            name = "Tombak Petir Arcane",
            rarity = ItemRarity.SR,
            powerBonus = 360,
            meteorCost = 2, arcaneCost = 2, dragonCost = 0, frostCost = 0, goldCost = 1200,
            effect = "+18% DMG Skill",
        ),
        WeaponRecipe(
            id = "pedang_es_abadi",
            name = "Pedang Es Abadi",
            rarity = ItemRarity.SSR,
            powerBonus = 680,
            meteorCost = 3, arcaneCost = 2, dragonCost = 0, frostCost = 2, goldCost = 2800,
            effect = "+20% Crit & Perisai",
        ),
        WeaponRecipe(
            id = "excalibur_naga_api",
            name = "Excalibur Naga Api",
            rarity = ItemRarity.MYTHIC,
            powerBonus = 1250,
            meteorCost = 5, arcaneCost = 4, dragonCost = 2, frostCost = 2, goldCost = 6500,
            effect = "+35% DMG Raid & PvP",
        ),
    )

    val housingRooms = listOf(
        HousingRoom("singgasana", "Balai Singgasana", "Pusat kekuasaan kerajaan.", 0, 120, "+5% Emas"),
        HousingRoom("menara_sihir", "Menara Sihir", "Meningkatkan energi rune & combo.", 1200, 240, "+12% Skill DMG"),
        HousingRoom("taman_kristal", "Taman Kristal", "Menumbuhkan esensi pet harian.", 1800, 280, "+15% Pet EXP"),
        HousingRoom("pandai_besi", "Aula Pandai Besi", "Diskon bahan & kekuatan tempa.", 2500, 350, "+15% ATK Senjata"),
        HousingRoom("balai_pernikahan", "Balai Pernikahan", "Memperkuat buff pasangan kerajaan.", 3200, 420, "+10% Buff Nikah"),
    )

    val dailyQuests = listOf(
        QuestDef("q_stage2", "Taklukkan Puzzle Lv. 2", "Selesaikan minimal Stage 2 di Arena Puzzle.", 800, 60, 2) { it.puzzleStage >= 2L },
        QuestDef("q_power1500", "Kekuatan Kesatria", "Capai total Kekuatan Tempur 1.500+.", 1200, 80, 2) { it.power >= 1500L },
        QuestDef("q_raid1", "Tantang Bos Raid", "Berikan damage ke Ignis Drake minggu ini.", 1500, 120, 3) { it.raidDamage >= 500L },
        QuestDef("q_pet2", "Rawat Companion Pet", "Naikkan level Pet Companion ke Lv. 2.", 900, 70, 3) { it.petLevel >= 2L },
        QuestDef("q_guild", "Bersatu di Guild", "Bergabung atau buat Guild pertamamu.", 1000, 100, 2) { it.guildId.isNotBlank() },
    )

    val achievements = listOf(
        AchievementDef("a_hero3", "Kolektor Pahlawan", "Miliki 3 pahlawan dari Gacha Summon.", 200, "Pemimpin Legiun") { it.unlockedHeroes.size >= 3 },
        AchievementDef("a_evolve", "Penjinak Celestial", "Evolusi Pet Companion ke Tahap 2+.", 250, "Tuan Naga Langit") { it.petStage >= 2L },
        AchievementDef("a_wed", "Ikatan Abadi", "Laksanakan pernikahan kerajaan in-game.", 300, "Raja Romantis") { it.married },
        AchievementDef("a_house3", "Arsitek Kastil", "Bangun minimal 3 ruangan kastil.", 220, "Tuan Istana") { it.housingRooms.size >= 3 },
        AchievementDef("a_floor3", "Penjelajah Dungeon", "Tembus Lantai 3 Dungeon Harian.", 280, "Penakluk Bayangan") { it.dungeonFloor >= 3L },
    )

    val shopPacks = listOf(
        ShopPack("starter", "Paket Pendiri Kerajaan", "Bonus hemat untuk memulai penaklukan.", "Rp 15.000 (Simulasi)", 600, 4000, 5, 3, "POPULER"),
        ShopPack("gems_s", "Kantong Permata", "Tambahan cepat untuk Gacha Summon.", "Rp 29.000 (Simulasi)", 450, 1500, 2, 1, "HEMAT"),
        ShopPack("monthly", "Kartu Kerajaan 30 Hari", "Hadiah premium harian & buff energi.", "Rp 49.000 (Simulasi)", 1200, 8000, 8, 4, "VIP"),
        ShopPack("mythic_chest", "Peti Kaisar Mythic", "Langsung siap tempa senjata legendaris.", "Rp 99.000 (Simulasi)", 2600, 18000, 15, 8, "TERBAIK"),
    )

    val territories = listOf(
        TerritorySeed("north_citadel", "Benteng Utara", "+15% Pertahanan Guild", "Legiun Emas", 12500),
        TerritorySeed("golden_valley", "Lembah Emas", "+20% Pendapatan Emas", "Garuda Barat", 9800),
        TerritorySeed("arcane_spire", "Menara Sihir", "+18% DMG Skill", "Bintang Timur", 11200),
        TerritorySeed("ember_port", "Dermaga Api", "+15% Drop Material", "Klan Vulkanik", 8400),
        TerritorySeed("world_throne", "Takhta Dunia", "+25% Semua Stat", "Legiun Emas", 18900),
    )

    val marketPresets = listOf(
        MarketPreset("Besi Meteor", ItemCategory.MATERIAL, ItemRarity.SR, 800),
        MarketPreset("Kristal Arcane", ItemCategory.MATERIAL, ItemRarity.SR, 1100),
        MarketPreset("Hati Naga Merah", ItemCategory.MATERIAL, ItemRarity.SSR, 3200),
        MarketPreset("Inti Es Abadi", ItemCategory.MATERIAL, ItemRarity.SSR, 2800),
        MarketPreset("Esensi Pet Celestial", ItemCategory.PET_ESSENCE, ItemRarity.SR, 950),
        MarketPreset("Relik Mahkota Kuno", ItemCategory.RELIC, ItemRarity.MYTHIC, 5400),
    )

    val armorColors = listOf("ROYAL_GOLD" to "Emas Kerajaan", "CRIMSON_STEEL" to "Baja Crimson", "SAPPHIRE_AEGIS" to "Safir Arcane", "OBSIDIAN_KING" to "Obsidian Raja")
    val weaponGlows = listOf("ARCANE_BLUE" to "Biru Arcane", "SOLAR_GOLD" to "Cahaya Surya", "CRIMSON_FLAME" to "Api Crimson", "EMERALD_RUNE" to "Rune Zamrud")
    val capeStyles = listOf("CRIMSON_BANNER" to "Jubah Merah", "ROYAL_AZURE" to "Jubah Biru", "IMPERIAL_GOLD" to "Jubah Emas", "SHADOW_SILK" to "Jubah Malam")
    val crownStyles = listOf("LION_CROWN" to "Mahkota Singa", "VALKYRIE_HELM" to "Helm Valkyrie", "STAR_DIADEM" to "Diadem Bintang", "NO_CROWN" to "Tanpa Mahkota")
}
