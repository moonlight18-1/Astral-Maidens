package com.example

import com.example.domain.BattleEngine
import com.example.domain.GachaEngine
import com.example.model.BannerType
import com.example.model.ElementType
import com.example.model.OwnedHeroineCard
import com.example.model.Rarity
import com.example.model.StaticGameCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEnginesUnitTest {

    @Test
    fun gachaTenPullGuaranteesSrOrBetterAndPityTriggersUr() {
        val tenPull = GachaEngine.simulatePulls(
            bannerType = BannerType.SEASONAL_LIMITED,
            count = 10,
            startingPity = 0,
            ownedHeroineIds = setOf("radiant_aurelia")
        )
        assertEquals(10, tenPull.pulls.size)
        assertEquals(GachaEngine.COST_TEN, tenPull.gemsSpent)
        assertTrue(tenPull.pulls.any { it.heroine.rarity.ordinal >= Rarity.SR.ordinal })

        val pityPull = GachaEngine.simulatePulls(
            bannerType = BannerType.SEASONAL_LIMITED,
            count = 1,
            startingPity = GachaEngine.PITY_CAP - 1,
            ownedHeroineIds = emptySet()
        )
        assertEquals(Rarity.UR, pityPull.pulls.single().heroine.rarity)
        assertEquals(0, pityPull.updatedPity)
    }

    @Test
    fun battleEngineExecutesTurnsAndElementalMultiplier() {
        assertTrue(ElementType.FIRE.multiplierAgainst(ElementType.WIND) > 1.0)
        assertTrue(ElementType.WIND.multiplierAgainst(ElementType.FIRE) < 1.0)

        val stage = StaticGameCatalog.campaignStages.first()
        val squad = listOf(
            StaticGameCatalog.heroineById("valkyrie_seraphina") to OwnedHeroineCard(
                heroineId = "valkyrie_seraphina",
                rarity = "UR",
                level = 10,
                stars = 2
            ),
            StaticGameCatalog.heroineById("radiant_aurelia") to OwnedHeroineCard(
                heroineId = "radiant_aurelia",
                rarity = "SSR",
                level = 10,
                stars = 2
            )
        )
        var state = BattleEngine.createInitialBattle(stage, squad)
        var guard = 0
        while (!state.isFinished && guard < 40) {
            state = if (state.isPlayerTurn) {
                val slot = BattleEngine.chooseAutoPlayerSkillSlot(state)
                BattleEngine.executePlayerSkill(state, slot)
            } else {
                BattleEngine.executeEnemyTurn(state)
            }
            guard++
        }
        assertTrue(state.isFinished)
        assertTrue(state.isVictory)
    }
}
