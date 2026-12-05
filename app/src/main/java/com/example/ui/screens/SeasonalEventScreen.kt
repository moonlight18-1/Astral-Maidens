package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.model.EventShopItem
import com.example.model.OwnedHeroineCard
import com.example.model.SeasonalMilestone
import com.example.model.StageDefinition
import com.example.model.StaticGameCatalog
import com.example.model.UserProfile
import com.example.model.computeHeroineStats
import com.example.ui.components.CurrencyPill
import com.example.ui.components.HeroinePortraitArt
import com.example.ui.components.RarityBadge
import com.example.ui.theme.AmethystPanel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIndigoBorder
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.IvoryMist
import com.example.ui.theme.LavenderAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseStardust
import com.example.ui.theme.RoyalAbyss
import com.example.ui.theme.VelvetPlum

@Composable
fun SeasonalEventScreen(
    profile: UserProfile,
    cards: List<OwnedHeroineCard>,
    isBusy: Boolean,
    onStartEventStage: (StageDefinition) -> Unit,
    onClaimMilestone: (SeasonalMilestone) -> Unit,
    onPurchaseShopItem: (EventShopItem) -> Unit,
    onGoToLimitedSummon: () -> Unit
) {
    val event = StaticGameCatalog.activeSeasonalEvent
    val featuredHeroine = StaticGameCatalog.heroineById(event.featuredHeroineId)
    val cardsById = cards.associateBy { it.heroineId }
    val squadPower = profile.squadCardIds.mapNotNull { cardsById[it] }.sumOf {
        computeHeroineStats(StaticGameCatalog.heroineById(it.heroineId), it).powerScore
    }

    var selectedSubTab by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Seasonal Event Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = AmethystPanel,
                border = BorderStroke(1.5.dp, RoseStardust)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HeroinePortraitArt(
                        heroine = featuredHeroine,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.95f),
                                        ObsidianVoid.copy(alpha = 0.78f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RarityBadge(rarity = featuredHeroine.rarity)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianVoid.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, RoseStardust)
                            ) {
                                Text(
                                    text = "Còn ${event.daysRemaining} ngày",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoseStardust,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(event.title, style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                            Text(event.subtitle, style = MaterialTheme.typography.labelMedium, color = RoseStardust)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = event.loreSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryMist.copy(alpha = 0.9f),
                                maxLines = 2
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CurrencyPill(
                                icon = Icons.Filled.NightsStay,
                                value = "${profile.eventTokens} Huy Hiệu",
                                tint = RoseStardust
                            )
                            Button(
                                onClick = onGoToLimitedSummon,
                                colors = ButtonDefaults.buttonColors(containerColor = RoseStardust, contentColor = ObsidianVoid),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Banner UR Selene", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Seasonal Sub-Tabs
        item {
            val tabs = listOf("Phó Bản Mùa", "Mốc Thưởng", "Cửa Hàng Mùa")
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = VelvetPlum,
                contentColor = RoseStardust
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedSubTab == idx) RoseStardust else LavenderAsh
                            )
                        }
                    )
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                items(StaticGameCatalog.eventStages, key = { it.id }) { stage ->
                    val unlocked = stage.index <= profile.highestEventStage + 1
                    val cleared = stage.index <= profile.highestEventStage
                    StageRowCard(
                        stage = stage,
                        unlocked = unlocked,
                        cleared = cleared,
                        squadPower = squadPower,
                        onBattleClick = { onStartEventStage(stage) }
                    )
                }
            }
            1 -> {
                items(StaticGameCatalog.seasonalMilestones, key = { it.id }) { milestone ->
                    val claimed = milestone.id in profile.claimedMilestones
                    val unlocked = profile.highestEventStage >= milestone.requiredStage
                    MilestoneCard(
                        milestone = milestone,
                        unlocked = unlocked,
                        claimed = claimed,
                        isBusy = isBusy,
                        onClaim = { onClaimMilestone(milestone) }
                    )
                }
            }
            else -> {
                items(StaticGameCatalog.eventShopItems, key = { it.id }) { item ->
                    EventShopCard(
                        item = item,
                        canAfford = profile.eventTokens >= item.tokenCost,
                        isBusy = isBusy,
                        onBuy = { onPurchaseShopItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneCard(
    milestone: SeasonalMilestone,
    unlocked: Boolean,
    claimed: Boolean,
    isBusy: Boolean,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = VelvetPlum,
        border = BorderStroke(1.dp, if (claimed) EmeraldVictory.copy(alpha = 0.5f) else DeepIndigoBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(milestone.title, style = MaterialTheme.typography.titleMedium, color = IvoryMist)
                Text(
                    text = "+${milestone.gemsReward} Ngọc • +${milestone.goldReward} Vàng • +${milestone.expPotionsReward} Bình EXP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold
                )
            }
            if (claimed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.CheckCircle, null, tint = EmeraldVictory, modifier = Modifier.size(18.dp))
                    Text("Đã nhận", style = MaterialTheme.typography.labelLarge, color = EmeraldVictory)
                }
            } else {
                Button(
                    onClick = onClaim,
                    enabled = unlocked && !isBusy,
                    modifier = Modifier.testTag("claim_milestone_${milestone.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = DeepIndigoBorder,
                        disabledContentColor = LavenderAsh
                    )
                ) {
                    Icon(Icons.Filled.CardGiftcard, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (unlocked) "Nhận" else "Chưa Đạt")
                }
            }
        }
    }
}

@Composable
private fun EventShopCard(
    item: EventShopItem,
    canAfford: Boolean,
    isBusy: Boolean,
    onBuy: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = RoyalAbyss,
        border = BorderStroke(1.dp, DeepIndigoBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Text(item.description, style = MaterialTheme.typography.bodyMedium, color = LavenderAsh)
            }
            Button(
                onClick = onBuy,
                enabled = canAfford && !isBusy,
                modifier = Modifier.testTag("shop_buy_${item.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseStardust,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = DeepIndigoBorder,
                    disabledContentColor = LavenderAsh
                )
            ) {
                Icon(Icons.Filled.ShoppingBag, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("${item.tokenCost}")
            }
        }
    }
}
