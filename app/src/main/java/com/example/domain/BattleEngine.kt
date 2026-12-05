package com.example.domain

import com.example.model.ElementType
import com.example.model.EnemyDefinition
import com.example.model.HeroineDefinition
import com.example.model.OwnedHeroineCard
import com.example.model.SkillEffectType
import com.example.model.SkillSpec
import com.example.model.StageDefinition
import com.example.model.computeHeroineStats
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class CombatUnit(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val isAlly: Boolean,
    val maxHp: Int,
    val currentHp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val shield: Int = 0,
    val atkBuffTurns: Int = 0,
    val portraitResId: Int? = null,
    val isBoss: Boolean = false,
    val basicSkill: SkillSpec? = null,
    val activeSkill: SkillSpec? = null,
    val ultimateSkill: SkillSpec? = null,
    val skillMultiplierBonus: Double = 1.0
) {
    val isAlive: Boolean get() = currentHp > 0
}

data class BattleFeedbackPopup(
    val unitId: String,
    val text: String,
    val isHeal: Boolean = false,
    val isCrit: Boolean = false
)

data class BattleState(
    val stage: StageDefinition,
    val allies: List<CombatUnit>,
    val enemies: List<CombatUnit>,
    val turnQueue: List<String>,
    val activeUnitId: String,
    val selectedTargetId: String,
    val teamEnergy: Int = 2,
    val maxEnergy: Int = 6,
    val turnCount: Int = 1,
    val combatLog: List<String> = emptyList(),
    val popups: List<BattleFeedbackPopup> = emptyList(),
    val isFinished: Boolean = false,
    val isVictory: Boolean = false,
    val isAutoBattle: Boolean = false,
    val speedMultiplier: Int = 1
) {
    val activeUnit: CombatUnit?
        get() = (allies + enemies).firstOrNull { it.id == activeUnitId }

    val isPlayerTurn: Boolean
        get() = !isFinished && allies.any { it.id == activeUnitId && it.isAlive }
}

object BattleEngine {

    fun createInitialBattle(
        stage: StageDefinition,
        squad: List<Pair<HeroineDefinition, OwnedHeroineCard>>
    ): BattleState {
        val allies = squad.map { (def, card) ->
            val stats = computeHeroineStats(def, card)
            val skillBonus = 1.0 + (card.skill1Level + card.skill2Level + card.ultimateLevel - 3) * 0.05
            CombatUnit(
                id = "ally_${def.id}",
                name = def.name,
                title = def.title,
                element = def.element,
                isAlly = true,
                maxHp = stats.maxHp,
                currentHp = stats.maxHp,
                atk = stats.atk,
                def = stats.def,
                spd = stats.spd,
                portraitResId = def.portraitResId,
                basicSkill = def.basicSkill,
                activeSkill = def.activeSkill,
                ultimateSkill = def.ultimateSkill,
                skillMultiplierBonus = skillBonus
            )
        }

        val enemies = stage.enemies.mapIndexed { idx, enemy ->
            enemy.toCombatUnit(idx)
        }

        val queue = buildTurnQueue(allies, enemies)
        val firstId = queue.firstOrNull() ?: allies.first().id
        val firstEnemyId = enemies.firstOrNull()?.id ?: ""

        return BattleState(
            stage = stage,
            allies = allies,
            enemies = enemies,
            turnQueue = queue,
            activeUnitId = firstId,
            selectedTargetId = firstEnemyId,
            teamEnergy = 2,
            combatLog = listOf("Trận chiến tại ${stage.title} bắt đầu!")
        )
    }

    private fun EnemyDefinition.toCombatUnit(index: Int): CombatUnit = CombatUnit(
        id = "enemy_${id}_$index",
        name = name,
        title = title,
        element = element,
        isAlly = false,
        maxHp = maxHp,
        currentHp = maxHp,
        atk = atk,
        def = def,
        spd = spd,
        isBoss = isBoss
    )

    private fun buildTurnQueue(allies: List<CombatUnit>, enemies: List<CombatUnit>): List<String> =
        (allies + enemies)
            .filter { it.isAlive }
            .sortedByDescending { it.spd }
            .map { it.id }

    fun executePlayerSkill(state: BattleState, skillSlot: Int): BattleState {
        if (state.isFinished || !state.isPlayerTurn) return state
        val actor = state.allies.firstOrNull { it.id == state.activeUnitId && it.isAlive } ?: return state

        val skill = when (skillSlot) {
            0 -> actor.basicSkill
            1 -> actor.activeSkill
            else -> actor.ultimateSkill
        } ?: return state

        if (state.teamEnergy < skill.energyCost) return state

        var newEnergy = if (skill.energyCost == 0) {
            (state.teamEnergy + 1).coerceAtMost(state.maxEnergy)
        } else {
            (state.teamEnergy - skill.energyCost).coerceAtLeast(0)
        }

        var updatedAllies = state.allies
        var updatedEnemies = state.enemies
        val popups = mutableListOf<BattleFeedbackPopup>()
        val logs = mutableListOf<String>()

        val buffMultiplier = if (actor.atkBuffTurns > 0) 1.3 else 1.0
        val effectiveAtk = actor.atk * buffMultiplier * actor.skillMultiplierBonus

        when (skill.effectType) {
            SkillEffectType.SINGLE_DAMAGE -> {
                val target = updatedEnemies.firstOrNull { it.id == state.selectedTargetId && it.isAlive }
                    ?: updatedEnemies.firstOrNull { it.isAlive }
                if (target != null) {
                    val (dmg, isCrit) = calculateDamage(effectiveAtk, skill.powerScale, actor.element, target.element, target.def)
                    updatedEnemies = updatedEnemies.map {
                        if (it.id == target.id) applyDamageToUnit(it, dmg) else it
                    }
                    popups.add(BattleFeedbackPopup(target.id, "-$dmg", isHeal = false, isCrit = isCrit))
                    logs.add("${actor.name} tung ${skill.name} gây $dmg sát thương lên ${target.name}!")
                }
            }
            SkillEffectType.AOE_DAMAGE -> {
                var totalHits = 0
                updatedEnemies = updatedEnemies.map { enemy ->
                    if (!enemy.isAlive) enemy
                    else {
                        val (dmg, isCrit) = calculateDamage(effectiveAtk, skill.powerScale, actor.element, enemy.element, enemy.def)
                        totalHits++
                        popups.add(BattleFeedbackPopup(enemy.id, "-$dmg", isHeal = false, isCrit = isCrit))
                        applyDamageToUnit(enemy, dmg)
                    }
                }
                logs.add("${actor.name} thi triển ${skill.name} đánh trúng $totalHits mục tiêu!")
            }
            SkillEffectType.HEAL_TEAM -> {
                val healAmt = (effectiveAtk * skill.powerScale).roundToInt()
                updatedAllies = updatedAllies.map { ally ->
                    if (!ally.isAlive) ally
                    else {
                        val healedHp = (ally.currentHp + healAmt).coerceAtMost(ally.maxHp)
                        popups.add(BattleFeedbackPopup(ally.id, "+$healAmt", isHeal = true))
                        ally.copy(currentHp = healedHp)
                    }
                }
                logs.add("${actor.name} kích hoạt ${skill.name} hồi $healAmt HP toàn đội!")
            }
            SkillEffectType.SHIELD_TEAM -> {
                val shieldAmt = (effectiveAtk * skill.powerScale).roundToInt()
                val lightHeal = (shieldAmt * 0.25).roundToInt()
                updatedAllies = updatedAllies.map { ally ->
                    if (!ally.isAlive) ally
                    else {
                        popups.add(BattleFeedbackPopup(ally.id, "+$shieldAmt Khiên", isHeal = true))
                        ally.copy(
                            shield = ally.shield + shieldAmt,
                            currentHp = (ally.currentHp + lightHeal).coerceAtMost(ally.maxHp)
                        )
                    }
                }
                logs.add("${actor.name} tạo Khiên $shieldAmt cho toàn đội!")
            }
            SkillEffectType.BUFF_ATK -> {
                updatedAllies = updatedAllies.map { ally ->
                    if (!ally.isAlive) ally
                    else {
                        popups.add(BattleFeedbackPopup(ally.id, "+30% ATK", isHeal = true))
                        ally.copy(atkBuffTurns = 2)
                    }
                }
                newEnergy = (newEnergy + 1).coerceAtMost(state.maxEnergy)
                logs.add("${actor.name} cổ vũ toàn đội tăng 30% ATK!")
            }
        }

        // Decrement buff on actor after acting
        updatedAllies = updatedAllies.map {
            if (it.id == actor.id && it.atkBuffTurns > 0) it.copy(atkBuffTurns = it.atkBuffTurns - 1) else it
        }

        return advanceTurn(
            state.copy(
                allies = updatedAllies,
                enemies = updatedEnemies,
                teamEnergy = newEnergy,
                combatLog = (logs + state.combatLog).take(6),
                popups = popups
            )
        )
    }

    fun executeEnemyTurn(state: BattleState): BattleState {
        if (state.isFinished || state.isPlayerTurn) return state
        val enemy = state.enemies.firstOrNull { it.id == state.activeUnitId && it.isAlive }
            ?: return advanceTurn(state)

        val livingAllies = state.allies.filter { it.isAlive }
        if (livingAllies.isEmpty()) return advanceTurn(state)

        val isAoeBoss = enemy.isBoss && state.turnCount % 3 == 0
        val popups = mutableListOf<BattleFeedbackPopup>()
        val logs = mutableListOf<String>()

        val updatedAllies = if (isAoeBoss) {
            logs.add("${enemy.name} tung đòn Diện Rộng!")
            state.allies.map { ally ->
                if (!ally.isAlive) ally
                else {
                    val (dmg, isCrit) = calculateDamage(enemy.atk.toDouble(), 0.85, enemy.element, ally.element, ally.def)
                    popups.add(BattleFeedbackPopup(ally.id, "-$dmg", isHeal = false, isCrit = isCrit))
                    applyDamageToUnit(ally, dmg)
                }
            }
        } else {
            val target = livingAllies.random()
            val scale = if (enemy.isBoss) 1.25 else 1.0
            val (dmg, isCrit) = calculateDamage(enemy.atk.toDouble(), scale, enemy.element, target.element, target.def)
            popups.add(BattleFeedbackPopup(target.id, "-$dmg", isHeal = false, isCrit = isCrit))
            logs.add("${enemy.name} tấn công ${target.name} gây $dmg sát thương!")
            state.allies.map { ally ->
                if (ally.id == target.id) applyDamageToUnit(ally, dmg) else ally
            }
        }

        return advanceTurn(
            state.copy(
                allies = updatedAllies,
                combatLog = (logs + state.combatLog).take(6),
                popups = popups
            )
        )
    }

    fun chooseAutoPlayerSkillSlot(state: BattleState): Int {
        val actor = state.activeUnit ?: return 0
        val alliesLowHp = state.allies.any { it.isAlive && it.currentHp < it.maxHp * 0.62 }
        if (actor.activeSkill?.effectType == SkillEffectType.HEAL_TEAM && alliesLowHp && state.teamEnergy >= 2) {
            return 1
        }
        if (state.teamEnergy >= (actor.ultimateSkill?.energyCost ?: 4)) return 2
        if (state.teamEnergy >= (actor.activeSkill?.energyCost ?: 2)) return 1
        return 0
    }

    private fun advanceTurn(state: BattleState): BattleState {
        val anyEnemyAlive = state.enemies.any { it.isAlive }
        val anyAllyAlive = state.allies.any { it.isAlive }

        if (!anyEnemyAlive) {
            return state.copy(
                isFinished = true,
                isVictory = true,
                combatLog = (listOf("Chiến thắng! Toàn bộ kẻ địch đã bị đánh bại.") + state.combatLog).take(6)
            )
        }
        if (!anyAllyAlive) {
            return state.copy(
                isFinished = true,
                isVictory = false,
                combatLog = (listOf("Thất bại... Hãy nâng cấp nữ tướng và thử lại!") + state.combatLog).take(6)
            )
        }

        val aliveIds = (state.allies + state.enemies).filter { it.isAlive }.map { it.id }.toSet()
        val remaining = state.turnQueue.drop(1).filter { it in aliveIds }
        val nextQueue = if (remaining.isNotEmpty()) remaining else buildTurnQueue(state.allies, state.enemies)
        val nextTurnCount = if (remaining.isEmpty()) state.turnCount + 1 else state.turnCount
        val nextTargetId = if (state.enemies.any { it.id == state.selectedTargetId && it.isAlive }) {
            state.selectedTargetId
        } else {
            state.enemies.first { it.isAlive }.id
        }

        return state.copy(
            turnQueue = nextQueue,
            activeUnitId = nextQueue.first(),
            selectedTargetId = nextTargetId,
            turnCount = nextTurnCount
        )
    }

    private fun calculateDamage(
        atk: Double,
        skillScale: Double,
        attackerElement: ElementType,
        defenderElement: ElementType,
        defenderDef: Int
    ): Pair<Int, Boolean> {
        val elemMult = attackerElement.multiplierAgainst(defenderElement)
        val isCrit = Random.nextDouble() < 0.18
        val critMult = if (isCrit) 1.45 else 1.0
        val defMitigation = 100.0 / (100.0 + defenderDef * 0.55)
        val variance = Random.nextDouble(0.94, 1.06)
        val raw = atk * skillScale * elemMult * critMult * defMitigation * variance
        return max(25, raw.roundToInt()) to isCrit
    }

    private fun applyDamageToUnit(unit: CombatUnit, damage: Int): CombatUnit {
        val absorbed = minOf(unit.shield, damage)
        val leftover = damage - absorbed
        return unit.copy(
            shield = unit.shield - absorbed,
            currentHp = (unit.currentHp - leftover).coerceAtLeast(0)
        )
    }
}
