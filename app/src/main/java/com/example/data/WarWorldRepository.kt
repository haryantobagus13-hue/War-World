package com.example.data

import com.example.model.Guild
import com.example.model.GuildMessage
import com.example.model.HeroClass
import com.example.model.ItemCategory
import com.example.model.ItemRarity
import com.example.model.LeaderboardEntry
import com.example.model.MarketListing
import com.example.model.Territory
import com.example.model.TimeOfDay
import com.example.model.UserProfile
import com.example.model.WeatherType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WarWorldRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna wajib masuk dengan Google sebelum mengakses Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: (error as? Exception)
            if (root != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun ensureUserProfile(userId: String, initialDisplayName: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = initialDisplayName.trim().take(36).ifBlank { "Ksatria Kerajaan" }
                val nowMs = System.currentTimeMillis()
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "heroClass" to HeroClass.PALADIN.name,
                    "armorColor" to "ROYAL_GOLD",
                    "weaponGlow" to "ARCANE_BLUE",
                    "capeStyle" to "CRIMSON_BANNER",
                    "royalTitle" to "Kesatria Fajar",
                    "crownStyle" to "LION_CROWN",
                    "level" to 1L,
                    "xp" to 0L,
                    "gold" to 3000L,
                    "gems" to 600L,
                    "energy" to 40L,
                    "power" to 1250L,
                    "trophies" to 1000L,
                    "puzzleStage" to 1L,
                    "dungeonFloor" to 1L,
                    "raidDamage" to 0L,
                    "petName" to "Aurelion",
                    "petStage" to 1L,
                    "petLevel" to 1L,
                    "petExp" to 0L,
                    "guildId" to "",
                    "guildName" to "",
                    "married" to false,
                    "spouseName" to "",
                    "weddingRingTier" to 0L,
                    "weather" to WeatherType.SUNNY.name,
                    "timeOfDay" to TimeOfDay.DUSK.name,
                    "housingLevel" to 1L,
                    "equippedWeapon" to "Pedang Singa Baja",
                    "pityCounter" to 0L,
                    "lastAdventureClaimMillis" to (nowMs - 180_000L),
                    "dailyLoginDay" to 1L,
                    "materialMeteor" to 4L,
                    "materialArcane" to 3L,
                    "materialDragonHeart" to 1L,
                    "materialFrostCore" to 2L,
                    "petEssence" to 6L,
                    "unlockedHeroes" to listOf("paladin_aldric"),
                    "craftedWeapons" to listOf("pedang_singa_baja"),
                    "housingRooms" to listOf("singgasana"),
                    "claimedQuests" to emptyList<String>(),
                    "claimedAchievements" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
                syncLeaderboardEntry(
                    userId = uid,
                    displayName = safeName,
                    heroClass = HeroClass.PALADIN.name,
                    guildName = "",
                    royalTitle = "Kesatria Fajar",
                    power = 1250L,
                    trophies = 1000L,
                    puzzleStage = 1L,
                    raidDamage = 0L,
                )
            }
            seedDefaultTerritoriesIfMissing(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }

    suspend fun updateProfileFields(
        userId: String,
        fields: Map<String, Any>,
        leaderboardSync: UserProfile? = null,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val safe = fields.toMutableMap().apply {
                this["updatedAt"] = FieldValue.serverTimestamp()
            }
            db.collection("users").document(uid).update(safe).await()
            if (leaderboardSync != null) {
                syncLeaderboardEntry(
                    userId = uid,
                    displayName = leaderboardSync.displayName,
                    heroClass = leaderboardSync.heroClass,
                    guildName = leaderboardSync.guildName,
                    royalTitle = leaderboardSync.royalTitle,
                    power = leaderboardSync.power,
                    trophies = leaderboardSync.trophies,
                    puzzleStage = leaderboardSync.puzzleStage,
                    raidDamage = leaderboardSync.raidDamage,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }

    private suspend fun syncLeaderboardEntry(
        userId: String,
        displayName: String,
        heroClass: String,
        guildName: String,
        royalTitle: String,
        power: Long,
        trophies: Long,
        puzzleStage: Long,
        raidDamage: Long,
    ) {
        val payload = mapOf(
            "userId" to userId,
            "displayName" to displayName.take(40).ifBlank { "Ksatria" },
            "heroClass" to heroClass,
            "guildName" to guildName.take(50),
            "royalTitle" to royalTitle.take(40),
            "power" to power.coerceAtLeast(0L),
            "trophies" to trophies.coerceAtLeast(0L),
            "puzzleStage" to puzzleStage.coerceAtLeast(1L),
            "raidDamage" to raidDamage.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("leaderboard").document(userId).set(payload).await()
    }

    // --- Public Leaderboard ---
    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("power", 0L)
                .orderBy("power", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(LeaderboardEntry::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    // --- Guilds & Interactive Chat ---
    fun observeGuilds(userId: String): Flow<List<Guild>> = flow {
        val path = "guilds"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("memberCount", 1L)
                .limit(30)
                .snapshots()
                .map { snap -> snap.toObjects(Guild::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeGuildMessages(userId: String, guildId: String): Flow<List<GuildMessage>> = flow {
        val path = "guilds/$guildId/messages"
        emitAll(
            db.collection("guilds").document(guildId).collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GuildMessage::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createGuild(
        userId: String,
        name: String,
        tag: String,
        description: String,
        profile: UserProfile,
    ): Result<String> = try {
        val uid = requireUserId()
        check(uid == userId)
        val cleanName = name.trim().take(36)
        val cleanTag = tag.trim().uppercase().take(5)
        require(cleanName.length >= 2) { "Nama guild minimal 2 karakter." }
        require(cleanTag.length >= 2) { "Tag guild minimal 2 karakter." }
        val guildRef = db.collection("guilds").document()
        val payload = mapOf(
            "name" to cleanName,
            "tag" to cleanTag,
            "description" to description.trim().take(180),
            "leaderId" to uid,
            "memberCount" to 1L,
            "level" to 1L,
            "warPoints" to 500L,
            "memberUids" to listOf(uid),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        guildRef.set(payload).await()
        updateProfileFields(
            uid,
            mapOf("guildId" to guildRef.id, "guildName" to cleanName),
            profile.copy(guildId = guildRef.id, guildName = cleanName),
        )
        Result.success(guildRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "guilds")
        Result.failure(e)
    }

    suspend fun joinGuild(userId: String, guild: Guild, profile: UserProfile): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        val newMembers = (guild.memberUids + uid).distinct().take(50)
        db.collection("guilds").document(guild.id).update(
            mapOf(
                "memberUids" to newMembers,
                "memberCount" to newMembers.size.toLong(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        updateProfileFields(
            uid,
            mapOf("guildId" to guild.id, "guildName" to guild.name),
            profile.copy(guildId = guild.id, guildName = guild.name),
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "guilds/${guild.id}")
        Result.failure(e)
    }

    suspend fun sendGuildMessage(
        userId: String,
        guild: Guild,
        senderName: String,
        senderTitle: String,
        text: String,
    ): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        val cleanText = text.trim().take(280)
        require(cleanText.isNotEmpty()) { "Pesan tidak boleh kosong." }
        val members = (guild.memberUids + uid).distinct().take(50)
        val msgRef = db.collection("guilds").document(guild.id).collection("messages").document()
        msgRef.set(
            mapOf(
                "guildId" to guild.id,
                "senderId" to uid,
                "senderName" to senderName.take(40).ifBlank { "Ksatria" },
                "senderTitle" to senderTitle.take(40),
                "text" to cleanText,
                "memberUids" to members,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "guilds/${guild.id}/messages")
        Result.failure(e)
    }

    suspend fun contributeGuildWar(
        userId: String,
        guild: Guild,
        territory: Territory,
        addedPower: Long,
    ): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        val newWarPoints = guild.warPoints + addedPower
        val newGuildLevel = (1L + newWarPoints / 5000L).coerceAtMost(50L)
        db.collection("guilds").document(guild.id).update(
            mapOf(
                "warPoints" to newWarPoints,
                "level" to newGuildLevel,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        val takeControl = territory.controllingGuildId == guild.id || addedPower + territory.warPower >= territory.warPower
        val nextPower = if (territory.controllingGuildId == guild.id) {
            territory.warPower + addedPower
        } else {
            territory.warPower + addedPower
        }
        val nextOwnerId = if (takeControl) guild.id else territory.controllingGuildId
        val nextOwnerName = if (takeControl) guild.name else territory.controllingGuildName
        db.collection("territories").document(territory.id).update(
            mapOf(
                "controllingGuildId" to nextOwnerId,
                "controllingGuildName" to nextOwnerName,
                "warPower" to nextPower,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "territories/${territory.id}")
        Result.failure(e)
    }

    // --- Territories ---
    private suspend fun seedDefaultTerritoriesIfMissing(uid: String) {
        val col = db.collection("territories")
        val existing = col.whereGreaterThanOrEqualTo("warPower", 0L).limit(1).get().await()
        if (!existing.isEmpty) return
        for (seed in GameCatalog.territories) {
            col.document(seed.id).set(
                mapOf(
                    "name" to seed.name,
                    "bonusText" to seed.bonusText,
                    "controllingGuildId" to "npc_${seed.id}",
                    "controllingGuildName" to seed.defaultGuild,
                    "warPower" to seed.defaultPower,
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    fun observeTerritories(userId: String): Flow<List<Territory>> = flow {
        val path = "territories"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("warPower", 0L)
                .snapshots()
                .map { snap -> snap.toObjects(Territory::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    // --- Real-Time Auction House / Player-Driven Market ---
    fun observeMarketListings(userId: String): Flow<List<MarketListing>> = flow {
        val path = "market_listings"
        emitAll(
            db.collection(path)
                .whereIn("status", listOf("ACTIVE", "SOLD"))
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketListing::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    suspend fun createMarketListing(
        userId: String,
        sellerName: String,
        itemName: String,
        category: ItemCategory,
        rarity: ItemRarity,
        quantity: Long,
        priceGold: Long,
    ): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        val cleanName = itemName.trim().take(55)
        require(cleanName.length >= 2) { "Nama item minimal 2 karakter." }
        require(priceGold >= 10L) { "Harga minimal 10 Emas." }
        val ref = db.collection("market_listings").document()
        ref.set(
            mapOf(
                "sellerId" to uid,
                "sellerName" to sellerName.take(40).ifBlank { "Ksatria" },
                "itemName" to cleanName,
                "itemCategory" to category.name,
                "rarity" to rarity.name,
                "quantity" to quantity.coerceIn(1L, 999L),
                "priceGold" to priceGold.coerceIn(10L, 99_999_999L),
                "highestBid" to 0L,
                "highestBidderId" to "",
                "highestBidderName" to "",
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "market_listings")
        Result.failure(e)
    }

    suspend fun placeBid(
        userId: String,
        bidderName: String,
        listing: MarketListing,
        bidAmount: Long,
    ): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        require(listing.sellerId != uid) { "Tidak bisa menawar item sendiri." }
        require(bidAmount > listing.highestBid) { "Tawaran harus lebih tinggi dari penawaran saat ini." }
        db.collection("market_listings").document(listing.id).update(
            mapOf(
                "highestBid" to bidAmount,
                "highestBidderId" to uid,
                "highestBidderName" to bidderName.take(40),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "market_listings/${listing.id}")
        Result.failure(e)
    }

    suspend fun buyNowListing(
        userId: String,
        buyerName: String,
        listing: MarketListing,
    ): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        require(listing.sellerId != uid) { "Tidak bisa membeli item sendiri." }
        db.collection("market_listings").document(listing.id).update(
            mapOf(
                "status" to "SOLD",
                "highestBid" to maxOf(listing.priceGold, listing.highestBid),
                "highestBidderId" to uid,
                "highestBidderName" to buyerName.take(40),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "market_listings/${listing.id}")
        Result.failure(e)
    }

    suspend fun cancelListing(userId: String, listing: MarketListing): Result<Unit> = try {
        val uid = requireUserId()
        check(uid == userId)
        require(listing.sellerId == uid)
        db.collection("market_listings").document(listing.id).update(
            mapOf(
                "status" to "CANCELLED",
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "market_listings/${listing.id}")
        Result.failure(e)
    }
}
