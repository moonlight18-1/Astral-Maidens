package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.BattleState
import com.example.domain.CombatUnit
import com.example.model.SkillSpec
import com.example.ui.components.CurrencyPill
import com.example.ui.components.StarlightBackdrop
import com.example.ui.components.accentColor
import com.example.ui.components.iconVector
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AmethystPanel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepIndigoBorder
import com.example.ui.theme.ElementFrost
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.IvoryMist
import com.example.ui.theme.LavenderAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseStardust
import com.example.ui.theme.RoyalAbyss
import com.example.ui.theme.VelvetPlum

@Composable
fun BattleArenaScreen(
    battleState: BattleState,
    onSelectTarget: (String) -> Unit,
    onUseSkill: (Int) -> Unit,
    onToggleAuto: () -> Unit,
    onToggleSpeed: () -> Unit,
    onExitBattle: () -> Unit
) {
    BackHandler { onExitBattle() }

    StarlightBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Arena Controls Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onExitBattle,
                            modifier = Modifier.testTag("battle_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Thoát trận",
                                tint = IvoryMist
                            )
                        }
                        Column {
                            Text(
                                text = battleState.stage.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lượt ${battleState.turnCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LavenderAsh
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (battleState.isAutoBattle) ChampagneGold else VelvetPlum,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onToggleAuto)
                                .testTag("battle_auto_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SmartToy,
                                    contentDescription = "Tự động",
                                    tint = if (battleState.isAutoBattle) ObsidianVoid else IvoryMist,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Auto",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (battleState.isAutoBattle) ObsidianVoid else IvoryMist
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (battleState.speedMultiplier == 2) AmethystGlow else VelvetPlum,
                            border = BorderStroke(1.dp, AmethystGlow.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onToggleSpeed)
                                .testTag("battle_speed_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FastForward,
                                    contentDescription = "Tốc độ",
                                    tint = IvoryMist,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "x${battleState.speedMultiplier}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = IvoryMist
                                )
                            }
                        }
                    }
                }

                // Enemy Formation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    battleState.enemies.forEach { enemy ->
                        val popupText = battleState.popups.firstOrNull { it.unitId == enemy.id }
                        EnemyCombatCard(
                            unit = enemy,
                            isSelectedTarget = enemy.id == battleState.selectedTargetId,
                            isActiveTurn = enemy.id == battleState.activeUnitId,
                            popupText = popupText?.text,
                            isCritPopup = popupText?.isCrit == true,
                            onClick = { onSelectTarget(enemy.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Turn Order Timeline + Energy + Live Log Ticker
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = RoyalAbyss.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, DeepIndigoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lượt:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LavenderAsh
                                )
                                val allUnits = (battleState.allies + battleState.enemies).associateBy { it.id }
                                battleState.turnQueue.take(5).forEachIndexed { idx, unitId ->
                                    val u = allUnits[unitId]
                                    if (u != null) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (idx == 0) ChampagneGold else if (u.isAlly) AmethystPanel else CrimsonDanger.copy(alpha = 0.28f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (u.isAlly) ChampagneGold.copy(alpha = 0.7f) else CrimsonDanger.copy(alpha = 0.7f)
                                            )
                                        ) {
                                            Text(
                                                text = u.name.take(2),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (idx == 0) ObsidianVoid else IvoryMist,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Team Spirit Energy Orbs
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Nộ",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                repeat(battleState.maxEnergy) { idx ->
                                    val filled = idx < battleState.teamEnergy
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (filled) ChampagneGold else DeepIndigoBorder)
                                    )
                                }
                            }
                        }

                        Text(
                            text = battleState.combatLog.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryMist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 4-Heroine Ally Squad Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    battleState.allies.forEach { ally ->
                        val popup = battleState.popups.firstOrNull { it.unitId == ally.id }
                        AllyCombatCard(
                            unit = ally,
                            isActiveTurn = ally.id == battleState.activeUnitId,
                            popupText = popup?.text,
                            isHealPopup = popup?.isHeal == true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Tactical Skill Deck (Active Heroine)
                val actor = battleState.activeUnit
                val canAct = battleState.isPlayerTurn && !battleState.isAutoBattle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = RoyalAbyss.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (battleState.isPlayerTurn && actor != null) {
                                    "Lượt của ${actor.name} — Chọn thẻ lệnh"
                                } else {
                                    "Đang thực thi lượt đối phương..."
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold
                            )
                            Text(
                                text = "Năng lượng: ${battleState.teamEnergy}/${battleState.maxEnergy}",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryMist
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val basic = actor?.basicSkill
                            val active = actor?.activeSkill
                            val ult = actor?.ultimateSkill
                            SkillCommandButton(
                                label = "Đánh Thường",
                                skill = basic,
                                enabled = canAct && basic != null,
                                energyAvailable = battleState.teamEnergy,
                                accent = LavenderAsh,
                                testTag = "skill_btn_0",
                                onClick = { onUseSkill(0) },
                                modifier = Modifier.weight(1f)
                            )
                            SkillCommandButton(
                                label = "Kỹ Năng",
                                skill = active,
                                enabled = canAct && active != null && battleState.teamEnergy >= active.energyCost,
                                energyAvailable = battleState.teamEnergy,
                                accent = AmethystGlow,
                                testTag = "skill_btn_1",
                                onClick = { onUseSkill(1) },
                                modifier = Modifier.weight(1f)
                            )
                            SkillCommandButton(
                                label = "Tuyệt Kỹ",
                                skill = ult,
                                enabled = canAct && ult != null && battleState.teamEnergy >= ult.energyCost,
                                energyAvailable = battleState.teamEnergy,
                                accent = ChampagneGold,
                                testTag = "skill_btn_2",
                                onClick = { onUseSkill(2) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Victory / Defeat Result Overlay
            if (battleState.isFinished) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid.copy(alpha = 0.84f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = VelvetPlum,
                        border = BorderStroke(
                            2.dp,
                            if (battleState.isVictory) ChampagneGold else CrimsonDanger
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (battleState.isVictory) ChampagneGold else CrimsonDanger,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (battleState.isVictory) "CHIẾN THẮNG RỰC RỠ" else "TẠM LUI CHIẾN THUẬT",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (battleState.isVictory) ChampagneGold else CrimsonDanger,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (battleState.isVictory) {
                                    "Đội hình của bạn đã chinh phục ${battleState.stage.title}!"
                                } else {
                                    "Hãy nâng cấp cấp độ, kỹ năng hoặc đổi khắc hệ nguyên tố rồi thử lại."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = LavenderAsh,
                                textAlign = TextAlign.Center
                            )

                            if (battleState.isVictory) {
                                Spacer(Modifier.height(16.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CurrencyPill(
                                        Icons.Filled.MonetizationOn,
                                        "+${battleState.stage.goldReward} Vàng",
                                        ChampagneGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CurrencyPill(
                                        Icons.Filled.Diamond,
                                        "+${battleState.stage.gemReward} Ngọc",
                                        AmethystGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CurrencyPill(
                                        Icons.Filled.AutoAwesome,
                                        "+${battleState.stage.expPotionReward} Bình EXP",
                                        EmeraldVictory,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (battleState.stage.eventTokenReward > 0) {
                                        CurrencyPill(
                                            Icons.Filled.NightsStay,
                                            "+${battleState.stage.eventTokenReward} Huy Hiệu",
                                            RoseStardust,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        CurrencyPill(
                                            Icons.Filled.Bolt,
                                            "+${battleState.stage.tomeReward} Sách",
                                            ElementFrost,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = onExitBattle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("battle_finish_continue"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (battleState.isVictory) ChampagneGold else AmethystGlow,
                                    contentColor = if (battleState.isVictory) ObsidianVoid else IvoryMist
                                )
                            ) {
                                Text(
                                    text = if (battleState.isVictory) "Nhận Thưởng & Tiếp Tục" else "Quay Lại Chuẩn Bị",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnemyCombatCard(
    unit: CombatUnit,
    isSelectedTarget: Boolean,
    isActiveTurn: Boolean,
    popupText: String?,
    isCritPopup: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            !unit.isAlive -> DeepIndigoBorder.copy(alpha = 0.4f)
            isSelectedTarget -> ChampagneGold
            isActiveTurn -> CrimsonDanger
            else -> DeepIndigoBorder
        },
        label = "enemyBorder"
    )
    val hpProgress = (unit.currentHp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .height(145.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = unit.isAlive, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (unit.isAlive) VelvetPlum else ObsidianVoid.copy(alpha = 0.6f),
        border = BorderStroke(if (isSelectedTarget) 2.dp else 1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = unit.element.iconVector(),
                        contentDescription = unit.element.label,
                        tint = unit.element.accentColor(),
                        modifier = Modifier.size(16.dp)
                    )
                    if (unit.isBoss) {
                        Text(
                            text = "BOSS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonDanger
                        )
                    } else if (isSelectedTarget && unit.isAlive) {
                        Text(
                            text = "MỤC TIÊU",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = ChampagneGold
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = unit.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp,
                        color = if (unit.isAlive) IvoryMist else LavenderAsh.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = LavenderAsh,
                        maxLines = 1
                    )
                }

                Column {
                    LinearProgressIndicator(
                        progress = { hpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = CrimsonDanger,
                        trackColor = ObsidianVoid
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${unit.currentHp}/${unit.maxHp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryMist
                    )
                }
            }

            if (popupText != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCritPopup) ChampagneGold else CrimsonDanger,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = if (isCritPopup) "CRIT $popupText" else popupText,
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianVoid,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AllyCombatCard(
    unit: CombatUnit,
    isActiveTurn: Boolean,
    popupText: String?,
    isHealPopup: Boolean,
    modifier: Modifier = Modifier
) {
    val hpProgress = (unit.currentHp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.height(152.dp),
        shape = MaterialTheme.shapes.medium,
        color = VelvetPlum,
        border = BorderStroke(
            width = if (isActiveTurn) 2.dp else 1.dp,
            color = if (!unit.isAlive) DeepIndigoBorder else if (isActiveTurn) ChampagneGold else unit.element.accentColor().copy(alpha = 0.6f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (unit.portraitResId != null) {
                Image(
                    painter = painterResource(id = unit.portraitResId),
                    contentDescription = unit.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.25f),
                                ObsidianVoid.copy(alpha = if (unit.isAlive) 0.85f else 0.94f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = unit.element.iconVector(),
                        contentDescription = null,
                        tint = unit.element.accentColor(),
                        modifier = Modifier.size(14.dp)
                    )
                    if (unit.shield > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, null, tint = ElementFrost, modifier = Modifier.size(11.dp))
                            Text("${unit.shield}", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = ElementFrost)
                        }
                    }
                }

                Column {
                    Text(
                        text = unit.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isActiveTurn) ChampagneGold else IvoryMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { hpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EmeraldVictory,
                        trackColor = ObsidianVoid
                    )
                    Text(
                        text = "${unit.currentHp}/${unit.maxHp}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = IvoryMist
                    )
                }
            }

            if (popupText != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isHealPopup) EmeraldVictory else CrimsonDanger,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = popupText,
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianVoid,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillCommandButton(
    label: String,
    skill: SkillSpec?,
    enabled: Boolean,
    energyAvailable: Int,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        color = if (enabled) AmethystPanel else RoyalAbyss.copy(alpha = 0.6f),
        border = BorderStroke(
            1.dp,
            if (enabled) accent else DeepIndigoBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) accent else LavenderAsh.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
                val costText = when {
                    skill == null -> ""
                    skill.energyCost == 0 -> "+1 Nộ"
                    else -> "-${skill.energyCost} Nộ"
                }
                Text(
                    text = costText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (skill != null && energyAvailable >= skill.energyCost) ChampagneGold else CrimsonDanger
                )
            }
            Text(
                text = skill?.name ?: "—",
                style = MaterialTheme.typography.titleMedium,
                fontSize = 13.sp,
                color = if (enabled) IvoryMist else LavenderAsh.copy(alpha = 0.5f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
