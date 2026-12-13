package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.SocialPostEntity
import com.example.data.model.AdCampaignBlueprint
import com.example.data.model.EquipmentCategory
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog
import com.example.data.model.SponsorBlueprint
import com.example.domain.GearBonusCalculator
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.BroadcastSubTabBar
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.components.formatCompact
import com.example.ui.theme.BroadcastBorder
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCtBlue
import com.example.ui.theme.BroadcastGold
import com.example.ui.theme.BroadcastGreen
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.GraphiteBg
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.StreamOption

/**
 * SECTION 7 — MEDIA, PERSONAL BRAND, STREAMS, ADS, SPONSORS & PRO GEAR
 */
@Composable
fun MediaAndSponsorsScreen(
    career: CareerEntity,
    socialPosts: List<SocialPostEntity>,
    onBuyEquipment: (EquipmentItem) -> Unit,
    onRunStream: (StreamOption) -> Unit,
    onRunAdCampaign: (AdCampaignBlueprint) -> Unit,
    onGiveMediaInterview: () -> Unit,
    onSignSponsor: (SponsorBlueprint) -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCategory by rememberSaveable { mutableStateOf<EquipmentCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "МЕДИА И ЛИЧНЫЙ БРЕНД",
                fontFamily = DisplayFontFamily,
                fontSize = 22.sp,
                color = TextPrimary
            )
            BroadcastSubTabBar(
                tabs = listOf("Профиль и Стримы", "Реклама и Спонсоры", "Девайсы и Сетап"),
                selectedIndex = selectedSubTab,
                onSelect = { selectedSubTab = it },
                modifier = Modifier.weight(1f).padding(start = 20.dp)
            )
        }

        when (selectedSubTab) {
            0 -> BrandAndStreamsTab(
                career = career,
                socialPosts = socialPosts,
                onRunStream = onRunStream,
                onGiveMediaInterview = onGiveMediaInterview
            )
            1 -> AdsAndSponsorsTab(
                career = career,
                onRunAdCampaign = onRunAdCampaign,
                onSignSponsor = onSignSponsor
            )
            else -> EquipmentShopTab(
                career = career,
                selectedCategory = selectedCategory,
                onSelectCategory = { selectedCategory = it },
                onBuyEquipment = onBuyEquipment
            )
        }
    }
}

@Composable
private fun BrandAndStreamsTab(
    career: CareerEntity,
    socialPosts: List<SocialPostEntity>,
    onRunStream: (StreamOption) -> Unit,
    onGiveMediaInterview: () -> Unit
) {
    val fanMood = when {
        career.popularity >= 75 -> "Звезда сцены • Огромный хайп"
        career.popularity >= 45 -> "Растущая популярность"
        else -> "Локальная фан-база"
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT (50%): Personal Public Profile + Streams + Press Interview
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard(accentColor = BroadcastGold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProAvatarBadge(avatarIndex = career.avatarIndex, size = 62.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(career.nickname, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Icon(Icons.Filled.Verified, contentDescription = "Подтверждён", tint = BroadcastCtBlue, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "@${career.nickname.lowercase()}_cs • ${career.teamName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(fanMood, style = MaterialTheme.typography.labelSmall, color = BroadcastGreen)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HudMetricTile("ПОДПИСЧИКИ", formatCompact(career.fanbase), BroadcastGold, Modifier.weight(1f))
                        HudMetricTile("ПОПУЛЯРНОСТЬ", "${career.popularity}/100", BroadcastCtBlue, Modifier.weight(1f))
                        HudMetricTile("РЕПУТАЦИЯ", "${career.reputation}/100", BroadcastGreen, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    StatProgressRow("Индекс медиа-влияния", career.popularity, barColor = BroadcastGold, suffix = "%")
                    Spacer(Modifier.height(10.dp))
                    BroadcastGoldButton(
                        text = "Дать интервью СМИ (-1 AP)",
                        onClick = onGiveMediaInterview,
                        enabled = career.actionPointsLeft > 0,
                        showArrow = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("media_interview_button")
                    )
                }
            }

            item {
                SectionHeader("Запустить стрим", trailing = "Доступно AP: ${career.actionPointsLeft}")
            }

            items(StreamOption.entries) { option ->
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(option.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(option.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Энергия -${option.energyCost} • Доход ~$${option.baseIncome}+ • Фанаты +${option.baseFans}+",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastGold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onRunStream(option) },
                            enabled = career.actionPointsLeft > 0 && career.energy >= option.energyCost,
                            colors = ButtonDefaults.buttonColors(containerColor = BroadcastGold, contentColor = GraphiteBg),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("stream_${option.name.lowercase()}")
                        ) {
                            Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("В эфир", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // RIGHT (50%): Fan Reactions, Media Feed & News
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                SectionHeader("Лента новостей и реакция фанатов", trailing = "${socialPosts.size} записей")
            }
            if (socialPosts.isEmpty()) {
                item {
                    TacticalCard {
                        Text("Лента пока пуста", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Проведи стрим, сыграй матч или дай интервью, чтобы привлечь внимание комьюнити.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            } else {
                items(socialPosts, key = { it.id }) { post ->
                    TacticalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                PillTag(
                                    text = post.badge,
                                    color = when (post.badge) {
                                        "MVP", "ТРОФЕЙ" -> BroadcastGold
                                        "КОНФЛИКТ" -> BroadcastCrimson
                                        "СПОНСОР", "РЕКЛАМА" -> BroadcastGreen
                                        else -> BroadcastCtBlue
                                    }
                                )
                            }
                            Text(post.weekLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(post.content, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text("♥ ${post.likes} реакций фанатов", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = BroadcastGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdsAndSponsorsTab(
    career: CareerEntity,
    onRunAdCampaign: (AdCampaignBlueprint) -> Unit,
    onSignSponsor: (SponsorBlueprint) -> Unit
) {
    val activeSponsor = GameCatalog.sponsors.find { it.id == career.activeSponsorId }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Ad Campaigns
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                SectionHeader("Рекламные предложения", trailing = "Разовые контракты")
            }
            items(GameCatalog.adCampaigns, key = { it.id }) { ad ->
                val eligible = career.fanbase >= ad.minFans && career.actionPointsLeft > 0 && career.energy >= ad.energyCost
                TacticalCard(accentColor = if (eligible) BroadcastGold else null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ad.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(ad.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "+$${ad.payout} • +${ad.fanGain} фан. • +${ad.popularityGain} поп. • -${ad.energyCost} эн.",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastGreen
                            )
                            Text(
                                text = "Требуется: ${formatCompact(ad.minFans)} подписчиков",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (career.fanbase >= ad.minFans) TextMuted else BroadcastCrimson
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onRunAdCampaign(ad) },
                            enabled = eligible,
                            colors = ButtonDefaults.buttonColors(containerColor = BroadcastGold, contentColor = GraphiteBg),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("ad_${ad.id}")
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Взять", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Right: Long-Term Sponsors
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                SectionHeader(
                    title = "Спонсорские контракты",
                    trailing = activeSponsor?.let { "${it.brandName} (${career.sponsorWeeksLeft} нед.)" } ?: "Нет спонсора"
                )
            }
            items(GameCatalog.sponsors, key = { it.id }) { sp ->
                val isCurrent = career.activeSponsorId == sp.id
                val eligible = career.fanbase >= sp.minFans && career.averageRating >= sp.minRating
                TacticalCard(accentColor = if (isCurrent) BroadcastGreen else null) {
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
                                Text(sp.brandName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                PillTag(sp.category, BroadcastCtBlue)
                            }
                            Text(sp.tagline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "+$${sp.weeklyPayout}/нед • ${sp.durationWeeks} нед. • От ${formatCompact(sp.minFans)} фан. и Rating ${"%.2f".format(sp.minRating)}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastGold
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onSignSponsor(sp) },
                            enabled = eligible && !isCurrent,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCurrent) BroadcastGreen else BroadcastGold,
                                contentColor = GraphiteBg
                            ),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Text(if (isCurrent) "Активен" else "Подписать", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentShopTab(
    career: CareerEntity,
    selectedCategory: EquipmentCategory?,
    onSelectCategory: (EquipmentCategory?) -> Unit,
    onBuyEquipment: (EquipmentItem) -> Unit
) {
    val bonuses = GearBonusCalculator.calculate(career)
    val ownedSet = career.ownedEquipmentSet()
    val visibleItems = if (selectedCategory == null) {
        GameCatalog.equipmentCatalog
    } else {
        GameCatalog.equipmentCatalog.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, BroadcastBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gear_banner_1797098871867),
                        contentDescription = "Игровой сетап",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.32f)
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(listOf(GraphiteBg.copy(alpha = 0.92f), GraphiteCard.copy(alpha = 0.65f)))
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ПРО-ПЕРИФЕРИЯ И ЛИЧНЫЙ СЕТАП", fontFamily = DisplayFontFamily, fontSize = 18.sp, color = BroadcastGold)
                            Text("Баланс: $${career.money} • Бонусы напрямую усиливают симуляцию 3D-матчей", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HudMetricTile("AIM", "+${bonuses.aimBonus}", BroadcastGold)
                            HudMetricTile("REFLEX", "+${bonuses.reflexBonus}", BroadcastGreen)
                            HudMetricTile("XP", "+${bonuses.xpBonusPct}%", BroadcastCtBlue)
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Все") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastGold,
                            selectedLabelColor = GraphiteBg
                        )
                    )
                }
                items(EquipmentCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastGold,
                            selectedLabelColor = GraphiteBg
                        )
                    )
                }
            }
        }

        items(visibleItems, key = { it.id }) { item ->
            val owned = item.id in ownedSet
            val canAfford = career.money >= item.price
            TacticalCard(accentColor = if (owned) BroadcastGreen else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            PillTag(item.tierLabel, BroadcastGold)
                        }
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { onBuyEquipment(item) },
                        enabled = !owned && canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (owned) BroadcastGreen else BroadcastGold,
                            contentColor = GraphiteBg
                        ),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(if (owned) "Куплено" else "$${item.price}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
