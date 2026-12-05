package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.GroupRemove
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UpgradeCosts
import com.example.model.HeroineDefinition
import com.example.model.OwnedHeroineCard
import com.example.model.SkillSpec
import com.example.model.UpgradeAction
import com.example.model.UserProfile
import com.example.model.computeHeroineStats
import com.example.ui.components.HeroinePortraitArt
import com.example.ui.components.RarityBadge
import com.example.ui.components.accentColor
import com.example.ui.components.iconVector
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AmethystPanel
import com.example.ui.theme.ChampagneGold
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
fun HeroineDetailPane(
    heroine: HeroineDefinition,
    ownedCard: OwnedHeroineCard?,
    profile: UserProfile,
    inSquad: Boolean,
    isBusy: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleSquad: (String) -> Unit,
    onToggleFavorite: (OwnedHeroineCard) -> Unit,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit,
    onGoToSummon: () -> Unit
) {
    if (showBackButton) {
        BackHandler { onBack() }
    }

    var selectedTab by remember(heroine.id) { mutableIntStateOf(0) }
    val stats = ownedCard?.let { computeHeroineStats(heroine, it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = VelvetPlum,
                border = BorderStroke(1.5.dp, heroine.rarity.accentColor())
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HeroinePortraitArt(
                        heroine = heroine,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.4f),
                                        Color.Transparent,
                                        ObsidianVoid.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (showBackButton) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier.testTag("heroine_detail_back")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = IvoryMist)
                                }
                            }
                            RarityBadge(rarity = heroine.rarity)
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianVoid.copy(alpha = 0.8f),
                                border = BorderStroke(1.dp, heroine.element.accentColor())
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(heroine.element.iconVector(), null, tint = heroine.element.accentColor(), modifier = Modifier.size(14.dp))
                                    Text(heroine.element.label, style = MaterialTheme.typography.labelSmall, color = IvoryMist)
                                }
                            }
                        }

                        if (ownedCard != null) {
                            IconButton(
                                onClick = { onToggleFavorite(ownedCard) },
                                modifier = Modifier.testTag("heroine_favorite_btn")
                            ) {
                                Icon(
                                    imageVector = if (ownedCard.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Yêu thích",
                                    tint = if (ownedCard.favorite) RoseStardust else IvoryMist
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${heroine.name} • ${heroine.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "${heroine.role} • ${heroine.lore}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryMist.copy(alpha = 0.9f),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        if (ownedCard == null || stats == null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = RoyalAbyss,
                    border = BorderStroke(1.dp, DeepIndigoBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Bạn chưa sở hữu ${heroine.name}",
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryMist
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hãy tới Đài Triệu Hồi dùng Ngọc Tinh Tú để chiêu mộ cô nàng vào đội hình 4 tướng.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderAsh
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onGoToSummon,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianVoid)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Đến Đài Triệu Hồi")
                        }
                    }
                }
            }
        } else {
            // Stats Summary + Squad Toggle
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = RoyalAbyss,
                    border = BorderStroke(1.dp, DeepIndigoBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Lực Chiến: ${stats.powerScore}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = "Cấp ${ownedCard.level}/100 • ${ownedCard.stars}★ • Mảnh: ${ownedCard.shards}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LavenderAsh
                                )
                            }
                            OutlinedButton(
                                onClick = { onToggleSquad(heroine.id) },
                                border = BorderStroke(1.dp, if (inSquad) RoseStardust else ChampagneGold),
                                modifier = Modifier.testTag("toggle_squad_button")
                            ) {
                                Icon(
                                    imageVector = if (inSquad) Icons.Filled.GroupRemove else Icons.Filled.GroupAdd,
                                    contentDescription = null,
                                    tint = if (inSquad) RoseStardust else ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (inSquad) "Rời Đội" else "Vào Đội Hình",
                                    color = if (inSquad) RoseStardust else ChampagneGold
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBox("HP", "${stats.maxHp}", EmeraldVictory, Modifier.weight(1f))
                            StatBox("ATK", "${stats.atk}", RoseStardust, Modifier.weight(1f))
                            StatBox("DEF", "${stats.def}", ElementFrost, Modifier.weight(1f))
                            StatBox("SPD", "${stats.spd}", ChampagneGold, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Deep 4-Tab Progression Menu
            item {
                val tabs = listOf("Cấp & Sao", "Kỹ Năng", "Thánh Vật", "Duyên Phận")
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = VelvetPlum,
                    contentColor = ChampagneGold
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selectedTab == idx) ChampagneGold else LavenderAsh
                                )
                            }
                        )
                    }
                }
            }

            item {
                when (selectedTab) {
                    0 -> LevelAndStarTab(profile, ownedCard, isBusy, onUpgrade)
                    1 -> SkillsTab(profile, heroine, ownedCard, isBusy, onUpgrade)
                    2 -> GearTab(profile, ownedCard, isBusy, onUpgrade)
                    else -> BondTab(profile, heroine, ownedCard, isBusy, onUpgrade)
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = VelvetPlum,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = LavenderAsh)
            Text(value, style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

@Composable
private fun LevelAndStarTab(
    profile: UserProfile,
    card: OwnedHeroineCard,
    isBusy: Boolean,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit
) {
    val goldLvl = UpgradeCosts.levelUpGold(card.level)
    val potLvl = UpgradeCosts.levelUpPotions(card.level)
    val canLvl = card.level < 100 && profile.gold >= goldLvl && profile.expPotions >= potLvl

    val shardCost = UpgradeCosts.starAwakenShards(card.stars)
    val starGold = UpgradeCosts.starAwakenGold(card.stars)
    val canStar = card.stars < 6 && card.shards >= shardCost && profile.gold >= starGold

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        UpgradeActionCard(
            title = "Nâng Cấp Độ (Lv.${card.level} → ${card.level + 1})",
            description = "Bạn đang có: ${profile.expPotions} Bình EXP • ${profile.gold} Vàng",
            costLabel = if (card.level >= 100) "Đã tối đa" else "$potLvl Bình EXP + $goldLvl Vàng",
            buttonLabel = "Tăng Cấp",
            enabled = !isBusy && canLvl,
            testTag = "upgrade_level_btn",
            onClick = { onUpgrade(card, UpgradeAction.LevelUp) }
        )
        UpgradeActionCard(
            title = "Thức Tỉnh Sao (${card.stars}★ → ${(card.stars + 1).coerceAtMost(6)}★)",
            description = "Mảnh Tướng hiện có: ${card.shards} (kiếm thêm khi quay Gacha trùng hoặc Shop Mùa)",
            costLabel = if (card.stars >= 6) "Đã đạt 6★ tối đa" else "$shardCost Mảnh + $starGold Vàng",
            buttonLabel = "Thức Tỉnh",
            enabled = !isBusy && canStar,
            testTag = "upgrade_star_btn",
            onClick = { onUpgrade(card, UpgradeAction.StarAwaken) }
        )
    }
}

@Composable
private fun SkillsTab(
    profile: UserProfile,
    heroine: HeroineDefinition,
    card: OwnedHeroineCard,
    isBusy: Boolean,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Sách Kỹ Năng hiện có: ${profile.arcaneTomes} • Vàng: ${profile.gold}",
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold
        )
        SkillUpgradeRow("Đánh Thường", heroine.basicSkill, card.skill1Level, profile, isBusy) {
            onUpgrade(card, UpgradeAction.UpgradeSkill(1))
        }
        SkillUpgradeRow("Kỹ Năng Chủ Động", heroine.activeSkill, card.skill2Level, profile, isBusy) {
            onUpgrade(card, UpgradeAction.UpgradeSkill(2))
        }
        SkillUpgradeRow("Tuyệt Kỹ (Ultimate)", heroine.ultimateSkill, card.ultimateLevel, profile, isBusy) {
            onUpgrade(card, UpgradeAction.UpgradeSkill(3))
        }
    }
}

@Composable
private fun SkillUpgradeRow(
    tag: String,
    skill: SkillSpec,
    level: Long,
    profile: UserProfile,
    isBusy: Boolean,
    onUpgradeClick: () -> Unit
) {
    val tomes = UpgradeCosts.skillUpgradeTomes(level)
    val gold = UpgradeCosts.skillUpgradeGold(level)
    val canUpgrade = level < 10 && profile.arcaneTomes >= tomes && profile.gold >= gold
    UpgradeActionCard(
        title = "$tag: ${skill.name} (Lv.$level/10)",
        description = skill.description,
        costLabel = if (level >= 10) "Đã tối đa" else "$tomes Sách + $gold Vàng",
        buttonLabel = "Nâng Kỹ Năng",
        enabled = !isBusy && canUpgrade,
        testTag = "upgrade_skill_${skill.name}",
        onClick = onUpgradeClick
    )
}

@Composable
private fun GearTab(
    profile: UserProfile,
    card: OwnedHeroineCard,
    isBusy: Boolean,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit
) {
    val wGold = UpgradeCosts.gearForgeGold(card.weaponTier)
    val rGold = UpgradeCosts.gearForgeGold(card.relicTier)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        UpgradeActionCard(
            title = "Vũ Khí Trấn Phái (Bậc ${card.weaponTier}/10)",
            description = "Tăng mạnh ATK và sát thương kỹ năng cho nữ tướng.",
            costLabel = if (card.weaponTier >= 10) "Đã tối đa" else "$wGold Vàng",
            buttonLabel = "Rèn Vũ Khí",
            enabled = !isBusy && card.weaponTier < 10 && profile.gold >= wGold,
            testTag = "upgrade_weapon_btn",
            onClick = { onUpgrade(card, UpgradeAction.ForgeWeapon) }
        )
        UpgradeActionCard(
            title = "Thánh Vật Tinh Tú (Bậc ${card.relicTier}/10)",
            description = "Tăng HP, DEF và +2 Tốc độ hành động mỗi bậc.",
            costLabel = if (card.relicTier >= 10) "Đã tối đa" else "$rGold Vàng",
            buttonLabel = "Cường Hóa",
            enabled = !isBusy && card.relicTier < 10 && profile.gold >= rGold,
            testTag = "upgrade_relic_btn",
            onClick = { onUpgrade(card, UpgradeAction.EnhanceRelic) }
        )
    }
}

@Composable
private fun BondTab(
    profile: UserProfile,
    heroine: HeroineDefinition,
    card: OwnedHeroineCard,
    isBusy: Boolean,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit
) {
    val gold = UpgradeCosts.bondGiftGold(card.bondLevel)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = AmethystPanel,
            border = BorderStroke(1.dp, RoseStardust.copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Ký Ức Duyên Phận (Cấp ${card.bondLevel}/10)", style = MaterialTheme.typography.titleMedium, color = RoseStardust)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = heroine.bondSecret,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryMist
                )
            }
        }
        UpgradeActionCard(
            title = "Tặng Hoa & Quà Thân Mật",
            description = "Mỗi cấp Duyên Phận tăng thêm +4% toàn bộ chỉ số cơ bản.",
            costLabel = if (card.bondLevel >= 10) "Đã đạt cấp tri kỷ 10" else "$gold Vàng",
            buttonLabel = "Tặng Quà",
            enabled = !isBusy && card.bondLevel < 10 && profile.gold >= gold,
            testTag = "upgrade_bond_btn",
            onClick = { onUpgrade(card, UpgradeAction.GiftBond) }
        )
    }
}

@Composable
private fun UpgradeActionCard(
    title: String,
    description: String,
    costLabel: String,
    buttonLabel: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = VelvetPlum,
        border = BorderStroke(1.dp, DeepIndigoBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryMist)
                Spacer(Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = LavenderAsh)
                Spacer(Modifier.height(4.dp))
                Text(costLabel, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier.testTag(testTag),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = DeepIndigoBorder,
                    disabledContentColor = LavenderAsh
                )
            ) {
                Icon(Icons.Filled.Upgrade, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
