package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ElementType
import com.example.model.HeroineDefinition
import com.example.model.OwnedHeroineCard
import com.example.model.Rarity
import com.example.model.UserProfile
import com.example.model.computeHeroineStats
import com.example.ui.theme.AmethystGlow
import com.example.ui.theme.AmethystPanel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIndigoBorder
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementFrost
import com.example.ui.theme.ElementRadiant
import com.example.ui.theme.ElementVoid
import com.example.ui.theme.ElementWind
import com.example.ui.theme.IvoryMist
import com.example.ui.theme.LavenderAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RarityRColor
import com.example.ui.theme.RaritySRColor
import com.example.ui.theme.RaritySSRColor
import com.example.ui.theme.RarityURColor
import com.example.ui.theme.RoyalAbyss
import com.example.ui.theme.VelvetPlum
import kotlin.math.cos
import kotlin.math.sin

fun ElementType.accentColor(): Color = when (this) {
    ElementType.FIRE -> ElementFire
    ElementType.FROST -> ElementFrost
    ElementType.WIND -> ElementWind
    ElementType.RADIANT -> ElementRadiant
    ElementType.VOID -> ElementVoid
}

fun ElementType.iconVector(): ImageVector = when (this) {
    ElementType.FIRE -> Icons.Filled.LocalFireDepartment
    ElementType.FROST -> Icons.Filled.AcUnit
    ElementType.WIND -> Icons.Filled.Air
    ElementType.RADIANT -> Icons.Filled.WbSunny
    ElementType.VOID -> Icons.Filled.NightsStay
}

fun Rarity.accentColor(): Color = when (this) {
    Rarity.R -> RarityRColor
    Rarity.SR -> RaritySRColor
    Rarity.SSR -> RaritySSRColor
    Rarity.UR -> RarityURColor
}

@Composable
fun StarlightBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianVoid, RoyalAbyss, ObsidianVoid)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowCenter = Offset(size.width * 0.5f, size.height * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AmethystGlow.copy(alpha = 0.18f), Color.Transparent),
                    center = glowCenter,
                    radius = size.width * 0.75f
                ),
                center = glowCenter,
                radius = size.width * 0.75f
            )
            // Subtle deterministic starlight particles
            val stars = listOf(
                0.12f to 0.08f, 0.85f to 0.11f, 0.28f to 0.19f, 0.72f to 0.27f,
                0.08f to 0.42f, 0.91f to 0.48f, 0.44f to 0.63f, 0.18f to 0.78f,
                0.81f to 0.84f, 0.55f to 0.92f
            )
            stars.forEachIndexed { idx, (rx, ry) ->
                val radius = if (idx % 3 == 0) 2.2.dp.toPx() else 1.4.dp.toPx()
                val color = if (idx % 2 == 0) ChampagneGold.copy(alpha = 0.45f) else IvoryMist.copy(alpha = 0.3f)
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(size.width * rx, size.height * ry)
                )
            }
        }
        content()
    }
}

@Composable
fun HeroinePortraitArt(
    heroine: HeroineDefinition,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = BiasAlignment(0f, -0.55f)
) {
    val resId = heroine.portraitResId
    if (resId != null) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "${heroine.name} - ${heroine.title}",
            modifier = modifier,
            contentScale = contentScale,
            alignment = alignment
        )
    } else {
        val elemColor = heroine.element.accentColor()
        val rarityColor = heroine.rarity.accentColor()
        Box(
            modifier = modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            AmethystPanel,
                            elemColor.copy(alpha = 0.28f),
                            ObsidianVoid
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.46f
                val r = minOf(size.width, size.height) * 0.30f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(elemColor.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 1.8f
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.8f
                )
                // Ornate arcane tarot ring
                drawCircle(
                    color = rarityColor.copy(alpha = 0.65f),
                    radius = r * 1.12f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = elemColor.copy(alpha = 0.55f),
                    radius = r * 0.84f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // 8-point astral star crest
                val starPath = Path()
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * Math.PI / 180.0
                    val dist = if (i % 2 == 0) r * 0.72f else r * 0.34f
                    val px = cx + (cos(angle) * dist).toFloat()
                    val py = cy + (sin(angle) * dist).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()
                drawPath(
                    path = starPath,
                    color = rarityColor.copy(alpha = 0.32f)
                )
                drawPath(
                    path = starPath,
                    color = ChampagneGold.copy(alpha = 0.8f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = RoyalAbyss.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, rarityColor)
                ) {
                    Icon(
                        imageVector = heroine.element.iconVector(),
                        contentDescription = null,
                        tint = elemColor,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(28.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = heroine.name.first().toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryMist
                )
            }
        }
    }
}

@Composable
fun CurrencyTopBar(
    profile: UserProfile,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RoyalAbyss.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, DeepIndigoBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Ải ${profile.highestCampaignStage} • Mùa ${profile.highestEventStage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LavenderAsh
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencyPill(
                    icon = Icons.Filled.MonetizationOn,
                    value = formatCompactNumber(profile.gold),
                    tint = ChampagneGold
                )
                CurrencyPill(
                    icon = Icons.Filled.Diamond,
                    value = formatCompactNumber(profile.gems),
                    tint = AmethystGlow
                )
                CurrencyPill(
                    icon = Icons.Filled.NightsStay,
                    value = formatCompactNumber(profile.eventTokens),
                    tint = ElementVoid
                )
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Đăng xuất",
                        tint = LavenderAsh,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CurrencyPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = VelvetPlum,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = IvoryMist
            )
        }
    }
}

@Composable
fun RarityBadge(rarity: Rarity, modifier: Modifier = Modifier) {
    val color = rarity.accentColor()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = ObsidianVoid.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = rarity.code,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun HeroineCardTile(
    heroine: HeroineDefinition,
    ownedCard: OwnedHeroineCard?,
    inSquad: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardHeight: Dp = 215.dp
) {
    val rarityColor = heroine.rarity.accentColor()
    val isOwned = ownedCard != null
    val stats = ownedCard?.let { computeHeroineStats(heroine, it) }

    Surface(
        modifier = modifier
            .height(cardHeight)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("heroine_card_${heroine.id}"),
        shape = MaterialTheme.shapes.medium,
        color = VelvetPlum,
        border = BorderStroke(
            width = if (inSquad) 2.dp else 1.dp,
            color = if (inSquad) ChampagneGold else if (isOwned) rarityColor.copy(alpha = 0.75f) else DeepIndigoBorder
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HeroinePortraitArt(
                heroine = heroine,
                modifier = Modifier.fillMaxSize()
            )
            if (!isOwned) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid.copy(alpha = 0.62f))
                )
            }
            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RarityBadge(rarity = heroine.rarity)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ownedCard?.favorite == true) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Yêu thích",
                            tint = RarityURColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = ObsidianVoid.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, heroine.element.accentColor().copy(alpha = 0.7f))
                    ) {
                        Icon(
                            imageVector = heroine.element.iconVector(),
                            contentDescription = heroine.element.label,
                            tint = heroine.element.accentColor(),
                            modifier = Modifier
                                .padding(4.dp)
                                .size(13.dp)
                        )
                    }
                }
            }

            // Bottom gradient info overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ObsidianVoid.copy(alpha = 0.90f),
                                ObsidianVoid
                            )
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column {
                    if (inSquad) {
                        Text(
                            text = "TRONG ĐỘI HÌNH",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                    }
                    Text(
                        text = heroine.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (ownedCard != null && stats != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Lv.${ownedCard.level}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${ownedCard.stars}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryMist
                                )
                            }
                            Text(
                                text = "LC ${formatCompactNumber(stats.powerScore.toLong())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LavenderAsh
                            )
                        }
                    } else {
                        Text(
                            text = "Chưa sở hữu",
                            style = MaterialTheme.typography.labelSmall,
                            color = LavenderAsh
                        )
                    }
                }
            }
        }
    }
}

fun formatCompactNumber(value: Long): String = when {
    value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000 -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}
