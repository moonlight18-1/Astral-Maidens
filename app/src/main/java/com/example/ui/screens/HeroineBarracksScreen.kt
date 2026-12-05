package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.OwnedHeroineCard
import com.example.model.Rarity
import com.example.model.StaticGameCatalog
import com.example.model.UpgradeAction
import com.example.model.UserProfile
import com.example.ui.components.HeroineCardTile
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIndigoBorder
import com.example.ui.theme.IvoryMist
import com.example.ui.theme.LavenderAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VelvetPlum

@Composable
fun HeroineBarracksScreen(
    profile: UserProfile,
    cards: List<OwnedHeroineCard>,
    selectedHeroineId: String?,
    isBusy: Boolean,
    onSelectHeroine: (String?) -> Unit,
    onToggleSquad: (String) -> Unit,
    onToggleFavorite: (OwnedHeroineCard) -> Unit,
    onUpgrade: (OwnedHeroineCard, UpgradeAction) -> Unit,
    onGoToSummon: () -> Unit
) {
    var rarityFilter by remember { mutableStateOf<Rarity?>(null) }
    val cardsById = cards.associateBy { it.heroineId }

    val filteredHeroines = remember(rarityFilter, cardsById) {
        StaticGameCatalog.heroines
            .filter { rarityFilter == null || it.rarity == rarityFilter }
            .sortedWith(
                compareByDescending<com.example.model.HeroineDefinition> { it.id in cardsById }
                    .thenByDescending { it.id in profile.squadCardIds }
                    .thenByDescending { it.rarity.ordinal }
            )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        if (isWideScreen) {
            val activeId = selectedHeroineId ?: filteredHeroines.firstOrNull()?.id ?: "radiant_aurelia"
            val activeDef = StaticGameCatalog.heroineById(activeId)
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                ) {
                    BarracksFilterHeader(
                        ownedCount = cards.size,
                        totalCount = StaticGameCatalog.heroines.size,
                        selectedFilter = rarityFilter,
                        onSelectFilter = { rarityFilter = it }
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 140.dp),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredHeroines, key = { it.id }) { heroine ->
                            HeroineCardTile(
                                heroine = heroine,
                                ownedCard = cardsById[heroine.id],
                                inSquad = heroine.id in profile.squadCardIds,
                                onClick = { onSelectHeroine(heroine.id) }
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight(),
                    color = ObsidianVoid.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, DeepIndigoBorder)
                ) {
                    HeroineDetailPane(
                        heroine = activeDef,
                        ownedCard = cardsById[activeDef.id],
                        profile = profile,
                        inSquad = activeDef.id in profile.squadCardIds,
                        isBusy = isBusy,
                        showBackButton = false,
                        onBack = {},
                        onToggleSquad = onToggleSquad,
                        onToggleFavorite = onToggleFavorite,
                        onUpgrade = onUpgrade,
                        onGoToSummon = onGoToSummon
                    )
                }
            }
        } else {
            if (selectedHeroineId != null) {
                val activeDef = StaticGameCatalog.heroineById(selectedHeroineId)
                HeroineDetailPane(
                    heroine = activeDef,
                    ownedCard = cardsById[activeDef.id],
                    profile = profile,
                    inSquad = activeDef.id in profile.squadCardIds,
                    isBusy = isBusy,
                    showBackButton = true,
                    onBack = { onSelectHeroine(null) },
                    onToggleSquad = onToggleSquad,
                    onToggleFavorite = onToggleFavorite,
                    onUpgrade = onUpgrade,
                    onGoToSummon = onGoToSummon
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    BarracksFilterHeader(
                        ownedCount = cards.size,
                        totalCount = StaticGameCatalog.heroines.size,
                        selectedFilter = rarityFilter,
                        onSelectFilter = { rarityFilter = it }
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredHeroines, key = { it.id }) { heroine ->
                            HeroineCardTile(
                                heroine = heroine,
                                ownedCard = cardsById[heroine.id],
                                inSquad = heroine.id in profile.squadCardIds,
                                onClick = { onSelectHeroine(heroine.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarracksFilterHeader(
    ownedCount: Int,
    totalCount: Int,
    selectedFilter: Rarity?,
    onSelectFilter: (Rarity?) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(
            text = "Kho Nữ Tướng ($ownedCount/$totalCount đã mở)",
            style = MaterialTheme.typography.titleLarge,
            color = IvoryMist
        )
        Text(
            text = "Chạm vào thẻ để nâng cấp cấp độ, thức tỉnh sao, kỹ năng & đội hình.",
            style = MaterialTheme.typography.bodyMedium,
            color = LavenderAsh
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("Tất cả") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold,
                        selectedLabelColor = ObsidianVoid,
                        containerColor = VelvetPlum,
                        labelColor = IvoryMist
                    )
                )
            }
            items(Rarity.entries.reversed()) { rarity ->
                FilterChip(
                    selected = selectedFilter == rarity,
                    onClick = { onSelectFilter(if (selectedFilter == rarity) null else rarity) },
                    label = { Text("${rarity.code} • ${rarity.title}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold,
                        selectedLabelColor = ObsidianVoid,
                        containerColor = VelvetPlum,
                        labelColor = IvoryMist
                    )
                )
            }
        }
    }
}
