package com.example.domain

import com.example.model.BannerType
import com.example.model.HeroineDefinition
import com.example.model.Rarity
import com.example.model.StaticGameCatalog
import kotlin.random.Random

data class GachaPullItem(
    val heroine: HeroineDefinition,
    val isNew: Boolean,
    val shardsGranted: Long
)

data class GachaSessionOutcome(
    val bannerType: BannerType,
    val pulls: List<GachaPullItem>,
    val updatedPity: Int,
    val gemsSpent: Long
)

object GachaEngine {
    const val COST_SINGLE = 160L
    const val COST_TEN = 1500L
    const val PITY_CAP = 50

    fun pullCost(count: Int): Long = if (count >= 10) COST_TEN else COST_SINGLE * count

    fun simulatePulls(
        bannerType: BannerType,
        count: Int,
        startingPity: Int,
        ownedHeroineIds: Set<String>
    ): GachaSessionOutcome {
        val results = mutableListOf<GachaPullItem>()
        val simulatedOwned = ownedHeroineIds.toMutableSet()
        var currentPity = startingPity.coerceIn(0, PITY_CAP - 1)
        var gotSrOrBetterInTen = false

        for (index in 0 until count) {
            currentPity += 1
            val isHardPity = currentPity >= PITY_CAP
            val forceSrGuarantee = count >= 10 && index == count - 1 && !gotSrOrBetterInTen

            val rolledRarity = when {
                isHardPity -> Rarity.UR
                forceSrGuarantee -> {
                    val roll = Random.nextDouble()
                    when {
                        roll < 0.08 -> Rarity.UR
                        roll < 0.30 -> Rarity.SSR
                        else -> Rarity.SR
                    }
                }
                else -> {
                    val roll = Random.nextDouble()
                    when {
                        roll < 0.035 -> Rarity.UR
                        roll < 0.14 -> Rarity.SSR
                        roll < 0.46 -> Rarity.SR
                        else -> Rarity.R
                    }
                }
            }

            if (rolledRarity == Rarity.UR || rolledRarity == Rarity.SSR) {
                currentPity = 0
                gotSrOrBetterInTen = true
            } else if (rolledRarity == Rarity.SR) {
                gotSrOrBetterInTen = true
            }

            val heroine = pickHeroineForRarity(rolledRarity, bannerType)
            val isNew = simulatedOwned.add(heroine.id)
            val shards = if (isNew) 0L else heroine.rarity.duplicateShards

            results.add(
                GachaPullItem(
                    heroine = heroine,
                    isNew = isNew,
                    shardsGranted = shards
                )
            )
        }

        return GachaSessionOutcome(
            bannerType = bannerType,
            pulls = results,
            updatedPity = currentPity,
            gemsSpent = pullCost(count)
        )
    }

    private fun pickHeroineForRarity(rarity: Rarity, bannerType: BannerType): HeroineDefinition {
        val pool = StaticGameCatalog.heroines.filter { it.rarity == rarity }
        if (rarity == Rarity.UR && bannerType == BannerType.SEASONAL_LIMITED) {
            val featured = pool.firstOrNull { it.seasonalLimited }
            if (featured != null && Random.nextDouble() < 0.65) {
                return featured
            }
        }
        val nonLimitedPool = if (bannerType == BannerType.STANDARD) {
            pool.filter { !it.seasonalLimited }.ifEmpty { pool }
        } else {
            pool
        }
        return nonLimitedPool.random()
    }
}
