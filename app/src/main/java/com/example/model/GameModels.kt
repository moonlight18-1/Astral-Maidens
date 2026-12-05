package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

enum class ElementType(val label: String) {
    FIRE("Hỏa"),
    FROST("Băng"),
    WIND("Phong"),
    RADIANT("Quang"),
    VOID("Ám");

    fun multiplierAgainst(target: ElementType): Double = when {
        this == FIRE && target == WIND -> 1.35
        this == WIND && target == FROST -> 1.35
        this == FROST && target == FIRE -> 1.35
        this == RADIANT && target == VOID -> 1.35
        this == VOID && target == RADIANT -> 1.35
        this == WIND && target == FIRE -> 0.80
        this == FROST && target == WIND -> 0.80
        this == FIRE && target == FROST -> 0.80
        else -> 1.0
    }
}

enum class Rarity(
    val code: String,
    val title: String,
    val statMultiplier: Double,
    val duplicateShards: Long
) {
    R("R", "Hiếm", 1.0, 10L),
    SR("SR", "Sử Thi", 1.22, 20L),
    SSR("SSR", "Huyền Thoại", 1.48, 35L),
    UR("UR", "Tối Thượng", 1.75, 50L);

    companion object {
        fun fromCode(raw: String): Rarity =
            entries.firstOrNull { it.code == raw } ?: R
    }
}

enum class SkillEffectType {
    SINGLE_DAMAGE,
    AOE_DAMAGE,
    HEAL_TEAM,
    SHIELD_TEAM,
    BUFF_ATK
}

data class SkillSpec(
    val name: String,
    val description: String,
    val energyCost: Int,
    val powerScale: Double,
    val effectType: SkillEffectType
)

data class HeroineDefinition(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val rarity: Rarity,
    val role: String,
    val lore: String,
    @DrawableRes val portraitResId: Int? = null,
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpd: Int,
    val basicSkill: SkillSpec,
    val activeSkill: SkillSpec,
    val ultimateSkill: SkillSpec,
    val bondSecret: String,
    val seasonalLimited: Boolean = false
)

data class ComputedHeroineStats(
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val powerScore: Int
)

fun computeHeroineStats(
    def: HeroineDefinition,
    card: OwnedHeroineCard
): ComputedHeroineStats {
    val levelScale = 1.0 + (card.level - 1) * 0.08
    val starScale = 1.0 + (card.stars - 1) * 0.16
    val gearScale = 1.0 + (card.weaponTier - 1) * 0.07 + (card.relicTier - 1) * 0.05
    val bondScale = 1.0 + (card.bondLevel - 1) * 0.04
    val totalScale = def.rarity.statMultiplier * levelScale * starScale * gearScale * bondScale

    val hp = (def.baseHp * totalScale).roundToInt()
    val atk = (def.baseAtk * totalScale).roundToInt()
    val defense = (def.baseDef * totalScale).roundToInt()
    val spd = def.baseSpd + ((card.stars - 1).toInt() * 3) + ((card.relicTier - 1).toInt() * 2)
    val skillBonus = (card.skill1Level + card.skill2Level + card.ultimateLevel).toInt() * 65
    val power = (hp * 0.35 + atk * 2.8 + defense * 1.9 + spd * 4.0 + skillBonus).roundToInt()
    return ComputedHeroineStats(hp, atk, defense, spd, power)
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Chỉ Huy",
    val gold: Long = 0L,
    val gems: Long = 0L,
    val eventTokens: Long = 0L,
    val expPotions: Long = 0L,
    val arcaneTomes: Long = 0L,
    val pityStandard: Long = 0L,
    val pitySeasonal: Long = 0L,
    val highestCampaignStage: Long = 0L,
    val highestEventStage: Long = 0L,
    val squadCardIds: List<String> = emptyList(),
    val claimedMilestones: List<String> = emptyList(),
    val selectedEventId: String = "midnight_crescent_gala",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OwnedHeroineCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val heroineId: String = "",
    val rarity: String = "R",
    val level: Long = 1L,
    val stars: Long = 1L,
    val shards: Long = 0L,
    val skill1Level: Long = 1L,
    val skill2Level: Long = 1L,
    val ultimateLevel: Long = 1L,
    val bondLevel: Long = 1L,
    val weaponTier: Long = 1L,
    val relicTier: Long = 1L,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BattleLogRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "CAMPAIGN",
    val title: String = "",
    val victory: Boolean = true,
    val goldDelta: Long = 0L,
    val gemsDelta: Long = 0L,
    val eventTokensDelta: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class BattleMode(val code: String) {
    CAMPAIGN("CAMPAIGN"),
    SEASONAL_EVENT("SEASONAL_EVENT")
}

data class EnemyDefinition(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val maxHp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val isBoss: Boolean = false
)

data class StageDefinition(
    val index: Int,
    val id: String,
    val mode: BattleMode,
    val title: String,
    val subtitle: String,
    val recommendedPower: Int,
    val goldReward: Long,
    val gemReward: Long,
    val expPotionReward: Long,
    val tomeReward: Long,
    val eventTokenReward: Long,
    val enemies: List<EnemyDefinition>
)

data class SeasonalMilestone(
    val id: String,
    val requiredStage: Int,
    val title: String,
    val gemsReward: Long,
    val goldReward: Long,
    val expPotionsReward: Long
)

data class EventShopItem(
    val id: String,
    val title: String,
    val description: String,
    val tokenCost: Long,
    val rewardType: EventShopRewardType
)

enum class EventShopRewardType {
    SELENE_SHARDS,
    GEMS_PACK,
    GOLD_PACK,
    POTION_PACK,
    TOME_PACK
}

data class SeasonalEventDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val seasonTag: String,
    val daysRemaining: Int,
    val featuredHeroineId: String,
    val loreSummary: String
)

enum class BannerType {
    SEASONAL_LIMITED,
    STANDARD
}

sealed interface UpgradeAction {
    data object LevelUp : UpgradeAction
    data object StarAwaken : UpgradeAction
    data class UpgradeSkill(val slot: Int) : UpgradeAction
    data object ForgeWeapon : UpgradeAction
    data object EnhanceRelic : UpgradeAction
    data object GiftBond : UpgradeAction
}
