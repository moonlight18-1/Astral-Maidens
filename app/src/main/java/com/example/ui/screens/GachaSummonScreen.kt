package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.GachaEngine
import com.example.domain.GachaPullItem
import com.example.domain.GachaSessionOutcome
import com.example.model.BannerType
import com.example.model.StaticGameCatalog
import com.example.model.UserProfile
import com.example.ui.components.HeroinePortraitArt
import com.example.ui.components.RarityBadge
import com.example.ui.components.accentColor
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
fun GachaSummonScreen(
    profile: UserProfile,
    isBusy: Boolean,
    lastOutcome: GachaSessionOutcome?,
    onSummon: (BannerType, Int) -> Unit,
    onDismissOutcome: () -> Unit
) {
    var selectedBanner by remember { mutableStateOf(BannerType.SEASONAL_LIMITED) }
    val featuredHeroine = if (selectedBanner == BannerType.SEASONAL_LIMITED) {
        StaticGameCatalog.heroineById("moon_selene")
    } else {
        StaticGameCatalog.heroineById("valkyrie_seraphina")
    }
    val currentPity = if (selectedBanner == BannerType.SEASONAL_LIMITED) {
        profile.pitySeasonal.toInt()
    } else {
        profile.pityStandard.toInt()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Banner Selector Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BannerTabChip(
                        title = "Banner Mùa Giới Hạn",
                        subtitle = "UR Selene • Rate Up",
                        selected = selectedBanner == BannerType.SEASONAL_LIMITED,
                        accent = RoseStardust,
                        onClick = { selectedBanner = BannerType.SEASONAL_LIMITED },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("banner_tab_seasonal")
                    )
                    BannerTabChip(
                        title = "Banner Vĩnh Cửu",
                        subtitle = "UR Seraphina",
                        selected = selectedBanner == BannerType.STANDARD,
                        accent = ChampagneGold,
                        onClick = { selectedBanner = BannerType.STANDARD },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("banner_tab_standard")
                    )
                }
            }

            // Heroic Summon Showcase Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = VelvetPlum,
                    border = BorderStroke(
                        2.dp,
                        if (selectedBanner == BannerType.SEASONAL_LIMITED) RoseStardust else ChampagneGold
                    )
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
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ObsidianVoid.copy(alpha = 0.25f),
                                            Color.Transparent,
                                            ObsidianVoid.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RarityBadge(rarity = featuredHeroine.rarity)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianVoid.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Diamond, null, tint = AmethystGlow, modifier = Modifier.size(14.dp))
                                    Text("${profile.gems} Ngọc", style = MaterialTheme.typography.labelMedium, color = IvoryMist)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            if (featuredHeroine.seasonalLimited) {
                                Text(
                                    text = "ĐỘC QUYỀN MÙA • ĐÊM HỘI TRĂNG HUYỀN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoseStardust,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${featuredHeroine.name} — ${featuredHeroine.title}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampagneGold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = featuredHeroine.lore,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryMist.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Pity Counter & Rates Card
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
                            Text(
                                text = "Bảo Hiểm Chắc Chắn UR",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryMist
                            )
                            Text(
                                text = "$currentPity / ${GachaEngine.PITY_CAP}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (currentPity.toFloat() / GachaEngine.PITY_CAP).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = RoseStardust,
                            trackColor = VelvetPlum
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tỷ lệ rơi: UR 3.5% • SSR 10.5% • SR 32% • R 54% • Thẻ trùng tự động chuyển thành Mảnh Tướng Thức Tỉnh.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LavenderAsh
                        )
                    }
                }
            }

            // Summon 1x & 10x Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSummon(selectedBanner, 1) },
                        enabled = !isBusy && profile.gems >= GachaEngine.COST_SINGLE,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("summon_1x_button"),
                        border = BorderStroke(1.5.dp, AmethystGlow)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Triệu Hồi x1", style = MaterialTheme.typography.titleMedium, color = IvoryMist)
                            Text("${GachaEngine.COST_SINGLE} Ngọc", style = MaterialTheme.typography.labelSmall, color = AmethystGlow)
                        }
                    }

                    Button(
                        onClick = { onSummon(selectedBanner, 10) },
                        enabled = !isBusy && profile.gems >= GachaEngine.COST_TEN,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(54.dp)
                            .testTag("summon_10x_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = DeepIndigoBorder,
                            disabledContentColor = LavenderAsh
                        )
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("Triệu Hồi x10", style = MaterialTheme.typography.titleMedium)
                                Text("${GachaEngine.COST_TEN} Ngọc • Chắc chắn SR+", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        if (lastOutcome != null) {
            SummonRevealOverlay(
                outcome = lastOutcome,
                onDismiss = onDismissOutcome
            )
        }
    }
}

@Composable
private fun BannerTabChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) AmethystPanel else RoyalAbyss,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else DeepIndigoBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) accent else IvoryMist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = LavenderAsh,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SummonRevealOverlay(
    outcome: GachaSessionOutcome,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.94f))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "KẾT QUẢ TRIỆU HỒI",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pity hiện tại: ${outcome.updatedPity}/${GachaEngine.PITY_CAP}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LavenderAsh
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(outcome.pulls) { pull ->
                    SummonPullCard(pull)
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("summon_close_overlay"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianVoid
                )
            ) {
                Text("Xác Nhận & Lưu Bộ Sưu Tập", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SummonPullCard(pull: GachaPullItem) {
    val rarityColor = pull.heroine.rarity.accentColor()
    Surface(
        modifier = Modifier.height(195.dp),
        shape = MaterialTheme.shapes.medium,
        color = VelvetPlum,
        border = BorderStroke(2.dp, rarityColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeroinePortraitArt(
                heroine = pull.heroine,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RarityBadge(rarity = pull.heroine.rarity)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (pull.isNew) EmeraldVictory else AmethystGlow
                ) {
                    Text(
                        text = if (pull.isNew) "MỚI!" else "+${pull.shardsGranted} Mảnh",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianVoid,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = pull.heroine.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Text(
                    text = pull.heroine.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
