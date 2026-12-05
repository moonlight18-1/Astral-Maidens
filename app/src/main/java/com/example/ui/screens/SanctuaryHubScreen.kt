package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OwnedHeroineCard
import com.example.model.StageDefinition
import com.example.model.StaticGameCatalog
import com.example.model.UserProfile
import com.example.model.computeHeroineStats
import com.example.ui.components.CurrencyPill
import com.example.ui.components.HeroineCardTile
import com.example.ui.components.HeroinePortraitArt
import com.example.ui.components.RarityBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.AmethystGlow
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
fun SanctuaryHubScreen(
    profile: UserProfile,
    cards: List<OwnedHeroineCard>,
    onStartStage: (StageDefinition) -> Unit,
    onOpenBarracks: () -> Unit,
    onOpenSummon: () -> Unit,
    onOpenSeasonalEvent: () -> Unit,
    onInspectHeroine: (String) -> Unit
) {
    val cardsById = cards.associateBy { it.heroineId }
    val squadCards = profile.squadCardIds.mapNotNull { cardsById[it] }
        .ifEmpty { cards.take(4) }
    val squadPower = squadCards.sumOf { card ->
        val def = StaticGameCatalog.heroineById(card.heroineId)
        computeHeroineStats(def, card).powerScore
    }
    val mascotCard = cards.firstOrNull { it.favorite } ?: squadCards.firstOrNull()
    val mascotDef = StaticGameCatalog.heroineById(mascotCard?.heroineId ?: "radiant_aurelia")
    val seasonalEvent = StaticGameCatalog.activeSeasonalEvent

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mascot Hero Showcase
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onInspectHeroine(mascotDef.id) },
                shape = MaterialTheme.shapes.large,
                color = VelvetPlum,
                border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.65f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HeroinePortraitArt(
                        heroine = mascotDef,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.94f),
                                        ObsidianVoid.copy(alpha = 0.72f),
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
                            RarityBadge(rarity = mascotDef.rarity)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoyalAbyss.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, AmethystGlow.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "ĐẠI DIỆN SẢNH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryMist,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                            Text(
                                text = "${mascotDef.name} • ${mascotDef.title}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "“${mascotDef.bondSecret}”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryMist.copy(alpha = 0.92f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenSummon,
                                modifier = Modifier.testTag("hub_summon_cta"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianVoid
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Triệu Hồi (${profile.gems} Ngọc)", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Active Seasonal Event Callout Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onOpenSeasonalEvent)
                    .testTag("hub_seasonal_banner"),
                shape = MaterialTheme.shapes.medium,
                color = AmethystPanel,
                border = BorderStroke(1.dp, RoseStardust.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.NightsStay, null, tint = RoseStardust, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${seasonalEvent.seasonTag} • Còn ${seasonalEvent.daysRemaining} ngày",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoseStardust
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = seasonalEvent.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryMist
                        )
                        Text(
                            text = "Phó bản rơi Huy Hiệu Trăng & Banner UR Selene",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderAsh
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenSeasonalEvent,
                        border = BorderStroke(1.dp, RoseStardust)
                    ) {
                        Text("Tham Gia", color = RoseStardust)
                    }
                }
            }
        }

        // 4-Heroine Active Squad Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Đội Hình 4 Tướng (${squadCards.size}/4)",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryMist
                    )
                    Text(
                        text = "Tổng Lực Chiến: ${formatCompactNumber(squadPower.toLong())}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                }
                OutlinedButton(
                    onClick = onOpenBarracks,
                    border = BorderStroke(1.dp, DeepIndigoBorder)
                ) {
                    Text("Đổi Đội Hình", color = IvoryMist)
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(squadCards, key = { it.heroineId }) { card ->
                    val def = StaticGameCatalog.heroineById(card.heroineId)
                    HeroineCardTile(
                        heroine = def,
                        ownedCard = card,
                        inSquad = true,
                        onClick = { onInspectHeroine(def.id) },
                        modifier = Modifier.width(136.dp),
                        cardHeight = 188.dp
                    )
                }
            }
        }

        // Campaign Stages Section
        item {
            Text(
                text = "Chiến Dịch Cốt Truyện • Kiếm Vàng & Ngọc",
                style = MaterialTheme.typography.titleLarge,
                color = IvoryMist
            )
            Text(
                text = "Đánh bại kẻ địch để nhận Vàng nâng cấp và Ngọc Tinh Tú quay Gacha.",
                style = MaterialTheme.typography.bodyMedium,
                color = LavenderAsh
            )
        }

        items(StaticGameCatalog.campaignStages, key = { it.id }) { stage ->
            val unlocked = stage.index <= profile.highestCampaignStage + 1
            val cleared = stage.index <= profile.highestCampaignStage
            StageRowCard(
                stage = stage,
                unlocked = unlocked,
                cleared = cleared,
                squadPower = squadPower,
                onBattleClick = { onStartStage(stage) }
            )
        }
    }
}

@Composable
fun StageRowCard(
    stage: StageDefinition,
    unlocked: Boolean,
    cleared: Boolean,
    squadPower: Int,
    onBattleClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (unlocked) VelvetPlum else RoyalAbyss.copy(alpha = 0.65f),
        border = BorderStroke(
            width = 1.dp,
            color = if (cleared) EmeraldVictory.copy(alpha = 0.55f) else if (unlocked) ChampagneGold.copy(alpha = 0.45f) else DeepIndigoBorder
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stage.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) IvoryMist else LavenderAsh
                        )
                        if (cleared) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Đã vượt ải",
                                tint = EmeraldVictory,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = stage.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LavenderAsh
                    )
                }

                Button(
                    onClick = onBattleClick,
                    enabled = unlocked,
                    modifier = Modifier.testTag("stage_fight_${stage.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = DeepIndigoBorder,
                        disabledContentColor = LavenderAsh
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (unlocked) "Xuất Kích" else "Khóa", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencyPill(Icons.Filled.MonetizationOn, "+${stage.goldReward}", ChampagneGold)
                CurrencyPill(Icons.Filled.Diamond, "+${stage.gemReward}", AmethystGlow)
                if (stage.eventTokenReward > 0) {
                    CurrencyPill(Icons.Filled.NightsStay, "+${stage.eventTokenReward}", RoseStardust)
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.FlashOn,
                        contentDescription = null,
                        tint = if (squadPower >= stage.recommendedPower) EmeraldVictory else RoseStardust,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Đề xuất ${formatCompactNumber(stage.recommendedPower.toLong())}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (squadPower >= stage.recommendedPower) EmeraldVictory else RoseStardust
                    )
                }
            }
        }
    }
}
