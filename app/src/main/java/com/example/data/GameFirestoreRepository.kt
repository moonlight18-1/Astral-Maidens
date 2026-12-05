package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.GachaEngine
import com.example.domain.GachaSessionOutcome
import com.example.model.BannerType
import com.example.model.BattleLogRecord
import com.example.model.EventShopItem
import com.example.model.EventShopRewardType
import com.example.model.HeroineDefinition
import com.example.model.OwnedHeroineCard
import com.example.model.SeasonalMilestone
import com.example.model.StageDefinition
import com.example.model.StaticGameCatalog
import com.example.model.UpgradeAction
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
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

object UpgradeCosts {
    fun levelUpGold(currentLevel: Long): Long = 120L + currentLevel * 45L
    fun levelUpPotions(currentLevel: Long): Long = 1L + (currentLevel / 10L)

    fun starAwakenShards(currentStars: Long): Long = when (currentStars.toInt()) {
        1 -> 10L
        2 -> 20L
        3 -> 35L
        4 -> 50L
        5 -> 75L
        else -> 999L
    }

    fun starAwakenGold(currentStars: Long): Long = currentStars * 800L

    fun skillUpgradeTomes(currentSkillLevel: Long): Long = 1L + (currentSkillLevel / 3L)
    fun skillUpgradeGold(currentSkillLevel: Long): Long = 250L + currentSkillLevel * 180L

    fun gearForgeGold(currentTier: Long): Long = 350L + currentTier * 220L
    fun bondGiftGold(currentBond: Long): Long = 300L + currentBond * 150L
}

class GameFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAuthenticatedUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Cần đăng nhập Google trước khi truy cập dữ liệu.")
        check(uid == expectedUserId) { "Tài khoản đăng nhập đã thay đổi." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireAuthenticatedUid(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeCards(userId: String): Flow<List<OwnedHeroineCard>> = flow {
        val uid = requireAuthenticatedUid(userId)
        val path = "users/$uid/cards"
        emitAll(
            db.collection("users").document(uid).collection("cards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OwnedHeroineCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeBattleLogs(userId: String): Flow<List<BattleLogRecord>> = flow {
        val uid = requireAuthenticatedUid(userId)
        val path = "users/$uid/battleLogs"
        emitAll(
            db.collection("users").document(uid).collection("battleLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BattleLogRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureStarterProfile(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val userRef = db.collection("users").document(uid)
            val existing = userRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }

            val cleanName = displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() } ?: "Chỉ Huy Ánh Trăng"
            val starterIds = listOf("radiant_aurelia", "frost_linnea", "wind_lyra")
            val batch = db.batch()

            val profilePayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gold" to 5000L,
                "gems" to 1600L,
                "eventTokens" to 120L,
                "expPotions" to 30L,
                "arcaneTomes" to 12L,
                "pityStandard" to 0L,
                "pitySeasonal" to 0L,
                "highestCampaignStage" to 0L,
                "highestEventStage" to 0L,
                "squadCardIds" to starterIds,
                "claimedMilestones" to emptyList<String>(),
                "selectedEventId" to StaticGameCatalog.activeSeasonalEvent.id,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(userRef, profilePayload)

            starterIds.forEachIndexed { idx, heroineId ->
                val def = StaticGameCatalog.heroineById(heroineId)
                val cardRef = userRef.collection("cards").document(heroineId)
                batch.set(cardRef, buildNewCardPayload(uid, def, initialShards = 0L, favorite = idx == 0))
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSquad(userId: String, squadCardIds: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            require(squadCardIds.isNotEmpty() && squadCardIds.size <= 4) {
                "Đội hình phải có từ 1 đến 4 nữ tướng."
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "squadCardIds" to squadCardIds.distinct().take(4),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(userId: String, cardId: String, favorite: Boolean): Result<Unit> {
        val path = "users/$userId/cards/$cardId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            require(cardId.isNotBlank())
            db.collection("users").document(uid).collection("cards").document(cardId)
                .update(
                    mapOf(
                        "favorite" to favorite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun performGachaPull(
        userId: String,
        bannerType: BannerType,
        pullCount: Int,
        profile: UserProfile,
        existingCards: Map<String, OwnedHeroineCard>
    ): Result<GachaSessionOutcome> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val cost = GachaEngine.pullCost(pullCount)
            if (profile.gems < cost) {
                return Result.failure(IllegalStateException("Không đủ Ngọc Tinh Tú (cần $cost)."))
            }

            val startPity = if (bannerType == BannerType.SEASONAL_LIMITED) {
                profile.pitySeasonal.toInt()
            } else {
                profile.pityStandard.toInt()
            }

            val outcome = GachaEngine.simulatePulls(
                bannerType = bannerType,
                count = pullCount,
                startingPity = startPity,
                ownedHeroineIds = existingCards.keys
            )

            val userRef = db.collection("users").document(uid)
            val batch = db.batch()

            // Aggregate pulls per heroineId so each card doc is touched at most once in the batch
            val grouped = outcome.pulls.groupBy { it.heroine.id }
            val updatedSquad = profile.squadCardIds.toMutableList()

            grouped.forEach { (heroineId, items) ->
                val def = items.first().heroine
                val cardRef = userRef.collection("cards").document(heroineId)
                val existingCard = existingCards[heroineId]
                val totalNewShards = items.sumOf { it.shardsGranted }

                if (existingCard != null) {
                    val newShards = (existingCard.shards + totalNewShards).coerceAtMost(9999L)
                    batch.update(
                        cardRef,
                        mapOf(
                            "shards" to newShards,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    // First pull unlocks card, subsequent pulls in same 10x grant shards
                    batch.set(
                        cardRef,
                        buildNewCardPayload(uid, def, initialShards = totalNewShards.coerceAtMost(9999L), favorite = false)
                    )
                    if (updatedSquad.size < 4 && heroineId !in updatedSquad) {
                        updatedSquad.add(heroineId)
                    }
                }
            }

            val profileUpdate = mutableMapOf<String, Any>(
                "gems" to (profile.gems - cost).coerceAtLeast(0L),
                "squadCardIds" to updatedSquad.take(4),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (bannerType == BannerType.SEASONAL_LIMITED) {
                profileUpdate["pitySeasonal"] = outcome.updatedPity.toLong()
            } else {
                profileUpdate["pityStandard"] = outcome.updatedPity.toLong()
            }
            batch.update(userRef, profileUpdate)

            val logRef = userRef.collection("battleLogs").document()
            val bannerLabel = if (bannerType == BannerType.SEASONAL_LIMITED) "Triệu Hồi Mùa x$pullCount" else "Triệu Hồi Thường x$pullCount"
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "mode" to "GACHA",
                    "title" to bannerLabel,
                    "victory" to true,
                    "goldDelta" to 0L,
                    "gemsDelta" to -cost,
                    "eventTokensDelta" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upgradeCard(
        userId: String,
        profile: UserProfile,
        card: OwnedHeroineCard,
        action: UpgradeAction
    ): Result<Unit> {
        val path = "users/$userId/cards/${card.heroineId}"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val userRef = db.collection("users").document(uid)
            val cardRef = userRef.collection("cards").document(card.heroineId)

            var nextGold = profile.gold
            var nextPotions = profile.expPotions
            var nextTomes = profile.arcaneTomes

            val cardUpdates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )

            when (action) {
                UpgradeAction.LevelUp -> {
                    if (card.level >= 100L) return Result.failure(IllegalStateException("Đã đạt cấp tối đa 100."))
                    val goldCost = UpgradeCosts.levelUpGold(card.level)
                    val potionCost = UpgradeCosts.levelUpPotions(card.level)
                    if (profile.gold < goldCost || profile.expPotions < potionCost) {
                        return Result.failure(IllegalStateException("Cần $goldCost Vàng và $potionCost Bình EXP."))
                    }
                    nextGold -= goldCost
                    nextPotions -= potionCost
                    cardUpdates["level"] = card.level + 1L
                }
                UpgradeAction.StarAwaken -> {
                    if (card.stars >= 6L) return Result.failure(IllegalStateException("Đã thức tỉnh tối đa 6★."))
                    val shardCost = UpgradeCosts.starAwakenShards(card.stars)
                    val goldCost = UpgradeCosts.starAwakenGold(card.stars)
                    if (card.shards < shardCost || profile.gold < goldCost) {
                        return Result.failure(IllegalStateException("Cần $shardCost Mảnh Tướng và $goldCost Vàng."))
                    }
                    nextGold -= goldCost
                    cardUpdates["stars"] = card.stars + 1L
                    cardUpdates["shards"] = card.shards - shardCost
                }
                is UpgradeAction.UpgradeSkill -> {
                    val currentLvl = when (action.slot) {
                        1 -> card.skill1Level
                        2 -> card.skill2Level
                        else -> card.ultimateLevel
                    }
                    if (currentLvl >= 10L) return Result.failure(IllegalStateException("Kỹ năng đã đạt cấp tối đa 10."))
                    val goldCost = UpgradeCosts.skillUpgradeGold(currentLvl)
                    val tomeCost = UpgradeCosts.skillUpgradeTomes(currentLvl)
                    if (profile.gold < goldCost || profile.arcaneTomes < tomeCost) {
                        return Result.failure(IllegalStateException("Cần $goldCost Vàng và $tomeCost Sách Kỹ Năng."))
                    }
                    nextGold -= goldCost
                    nextTomes -= tomeCost
                    when (action.slot) {
                        1 -> cardUpdates["skill1Level"] = currentLvl + 1L
                        2 -> cardUpdates["skill2Level"] = currentLvl + 1L
                        else -> cardUpdates["ultimateLevel"] = currentLvl + 1L
                    }
                }
                UpgradeAction.ForgeWeapon -> {
                    if (card.weaponTier >= 10L) return Result.failure(IllegalStateException("Vũ khí đã đạt bậc tối đa 10."))
                    val goldCost = UpgradeCosts.gearForgeGold(card.weaponTier)
                    if (profile.gold < goldCost) {
                        return Result.failure(IllegalStateException("Cần $goldCost Vàng để rèn vũ khí."))
                    }
                    nextGold -= goldCost
                    cardUpdates["weaponTier"] = card.weaponTier + 1L
                }
                UpgradeAction.EnhanceRelic -> {
                    if (card.relicTier >= 10L) return Result.failure(IllegalStateException("Thánh vật đã đạt bậc tối đa 10."))
                    val goldCost = UpgradeCosts.gearForgeGold(card.relicTier)
                    if (profile.gold < goldCost) {
                        return Result.failure(IllegalStateException("Cần $goldCost Vàng để cường hóa Thánh vật."))
                    }
                    nextGold -= goldCost
                    cardUpdates["relicTier"] = card.relicTier + 1L
                }
                UpgradeAction.GiftBond -> {
                    if (card.bondLevel >= 10L) return Result.failure(IllegalStateException("Duyên phận đã đạt cấp tối đa 10."))
                    val goldCost = UpgradeCosts.bondGiftGold(card.bondLevel)
                    if (profile.gold < goldCost) {
                        return Result.failure(IllegalStateException("Cần $goldCost Vàng để tặng quà thân mật."))
                    }
                    nextGold -= goldCost
                    cardUpdates["bondLevel"] = card.bondLevel + 1L
                }
            }

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "gold" to nextGold,
                    "expPotions" to nextPotions,
                    "arcaneTomes" to nextTomes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(cardRef, cardUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordBattleVictory(
        userId: String,
        profile: UserProfile,
        stage: StageDefinition
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val userRef = db.collection("users").document(uid)
            val batch = db.batch()

            val nextCampaign = if (stage.mode.code == "CAMPAIGN") {
                maxOf(profile.highestCampaignStage, stage.index.toLong()).coerceAtMost(100L)
            } else {
                profile.highestCampaignStage
            }
            val nextEvent = if (stage.mode.code == "SEASONAL_EVENT") {
                maxOf(profile.highestEventStage, stage.index.toLong()).coerceAtMost(100L)
            } else {
                profile.highestEventStage
            }

            batch.update(
                userRef,
                mapOf(
                    "gold" to (profile.gold + stage.goldReward).coerceAtMost(999_999_999L),
                    "gems" to (profile.gems + stage.gemReward).coerceAtMost(999_999_999L),
                    "eventTokens" to (profile.eventTokens + stage.eventTokenReward).coerceAtMost(999_999_999L),
                    "expPotions" to (profile.expPotions + stage.expPotionReward).coerceAtMost(999_999L),
                    "arcaneTomes" to (profile.arcaneTomes + stage.tomeReward).coerceAtMost(999_999L),
                    "highestCampaignStage" to nextCampaign,
                    "highestEventStage" to nextEvent,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val logRef = userRef.collection("battleLogs").document()
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "mode" to stage.mode.code,
                    "title" to stage.title,
                    "victory" to true,
                    "goldDelta" to stage.goldReward,
                    "gemsDelta" to stage.gemReward,
                    "eventTokensDelta" to stage.eventTokenReward,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimSeasonalMilestone(
        userId: String,
        profile: UserProfile,
        milestone: SeasonalMilestone
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            if (milestone.id in profile.claimedMilestones) {
                return Result.failure(IllegalStateException("Mốc thưởng này đã được nhận."))
            }
            if (profile.highestEventStage < milestone.requiredStage) {
                return Result.failure(IllegalStateException("Cần vượt Ải Mùa ${milestone.requiredStage} trước."))
            }
            val updatedClaimed = (profile.claimedMilestones + milestone.id).take(20)
            db.collection("users").document(uid).update(
                mapOf(
                    "gems" to (profile.gems + milestone.gemsReward).coerceAtMost(999_999_999L),
                    "gold" to (profile.gold + milestone.goldReward).coerceAtMost(999_999_999L),
                    "expPotions" to (profile.expPotions + milestone.expPotionsReward).coerceAtMost(999_999L),
                    "claimedMilestones" to updatedClaimed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseEventShopItem(
        userId: String,
        profile: UserProfile,
        item: EventShopItem,
        existingCards: Map<String, OwnedHeroineCard>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            if (profile.eventTokens < item.tokenCost) {
                return Result.failure(IllegalStateException("Không đủ Huy Hiệu Trăng (cần ${item.tokenCost})."))
            }

            val userRef = db.collection("users").document(uid)
            val batch = db.batch()
            val profileUpdates = mutableMapOf<String, Any>(
                "eventTokens" to (profile.eventTokens - item.tokenCost).coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            when (item.rewardType) {
                EventShopRewardType.SELENE_SHARDS -> {
                    val seleneDef = StaticGameCatalog.heroineById("moon_selene")
                    val existingSelene = existingCards[seleneDef.id]
                    val cardRef = userRef.collection("cards").document(seleneDef.id)
                    if (existingSelene != null) {
                        batch.update(
                            cardRef,
                            mapOf(
                                "shards" to (existingSelene.shards + 15L).coerceAtMost(9999L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(cardRef, buildNewCardPayload(uid, seleneDef, initialShards = 15L, favorite = true))
                    }
                }
                EventShopRewardType.GEMS_PACK -> {
                    profileUpdates["gems"] = (profile.gems + 480L).coerceAtMost(999_999_999L)
                }
                EventShopRewardType.GOLD_PACK -> {
                    profileUpdates["gold"] = (profile.gold + 5000L).coerceAtMost(999_999_999L)
                }
                EventShopRewardType.POTION_PACK -> {
                    profileUpdates["expPotions"] = (profile.expPotions + 20L).coerceAtMost(999_999L)
                }
                EventShopRewardType.TOME_PACK -> {
                    profileUpdates["arcaneTomes"] = (profile.arcaneTomes + 8L).coerceAtMost(999_999L)
                }
            }

            batch.update(userRef, profileUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun buildNewCardPayload(
        uid: String,
        def: HeroineDefinition,
        initialShards: Long,
        favorite: Boolean
    ): Map<String, Any> = mapOf(
        "userId" to uid,
        "heroineId" to def.id,
        "rarity" to def.rarity.code,
        "level" to 1L,
        "stars" to 1L,
        "shards" to initialShards,
        "skill1Level" to 1L,
        "skill2Level" to 1L,
        "ultimateLevel" to 1L,
        "bondLevel" to 1L,
        "weaponTier" to 1L,
        "relicTier" to 1L,
        "favorite" to favorite,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
