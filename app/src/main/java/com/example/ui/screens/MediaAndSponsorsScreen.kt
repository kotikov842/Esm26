package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.SocialPostEntity
import com.example.data.model.GameCatalog
import com.example.data.model.SponsorBlueprint
import com.example.domain.GearBonusCalculator
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.StreamOption

@Composable
fun MediaAndSponsorsScreen(
    career: CareerEntity,
    socialPosts: List<SocialPostEntity>,
    onRunStream: (StreamOption) -> Unit,
    onSignSponsor: (SponsorBlueprint) -> Unit
) {
    val bonuses = GearBonusCalculator.calculate(career)
    val activeSponsor = GameCatalog.sponsors.find { it.id == career.activeSponsorId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Media Overview
        item {
            TacticalCard(accentColor = MajorGold) {
                SectionHeader(title = "Медиа-профиль", trailing = "Слоты: ${career.actionPointsLeft}/3")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HudMetricTile("ФАНАТЫ", formatCompact(career.fanbase), MajorGold, Modifier.weight(1f))
                    HudMetricTile("РЕПУТАЦИЯ", "${career.reputation}/100", TacticalCyan, Modifier.weight(1f))
                    HudMetricTile("ПК-БОНУС", "+$${bonuses.streamIncomeBonus}", FlowEmerald, Modifier.weight(1f))
                }
                if (activeSponsor != null && career.sponsorWeeksLeft > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Активный спонсор: ${activeSponsor.brandName} (+$${activeSponsor.weeklyPayout}/нед, ещё ${career.sponsorWeeksLeft} нед.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = FlowEmerald
                    )
                }
            }
        }

        // Streams
        item {
            SectionHeader(title = "Запустить стрим", trailing = "Доход + Фанаты")
        }

        items(StreamOption.entries, key = { it.name }) { opt ->
            TacticalCard(
                accentColor = TacticalCyan,
                onClick = { onRunStream(opt) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stream_${opt.name.lowercase()}")
            ) {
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
                            Icon(Icons.Filled.LiveTv, contentDescription = null, tint = TerrorRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = opt.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = opt.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    PillTag(text = "-${opt.energyCost} ЭН", color = TacticalCyan)
                }
            }
        }

        // Personal Sponsors
        item {
            SectionHeader(title = "Личные спонсоры")
        }

        items(GameCatalog.sponsors, key = { it.id }) { sponsor ->
            val isCurrent = career.activeSponsorId == sponsor.id && career.sponsorWeeksLeft > 0
            val eligible = career.fanbase >= sponsor.minFans && career.averageRating >= sponsor.minRating
            TacticalCard(
                accentColor = if (isCurrent) FlowEmerald else if (eligible) MajorGold else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${sponsor.brandName} • ${sponsor.category}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = sponsor.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Требования: ${formatCompact(sponsor.minFans)} фан. • Rating ${"%.2f".format(sponsor.minRating)}+",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (eligible) FlowEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (isCurrent) {
                        PillTag(text = "АКТИВЕН", color = FlowEmerald)
                    } else {
                        Button(
                            onClick = { onSignSponsor(sponsor) },
                            enabled = eligible,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MajorGold,
                                contentColor = ObsidianBg
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sign_sponsor_${sponsor.id}")
                        ) {
                            Text(
                                text = "+$${sponsor.weeklyPayout}",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Social Feed
        item {
            SectionHeader(title = "Лента киберспорта", trailing = "${socialPosts.size} постов")
        }

        items(socialPosts, key = { it.id }) { post ->
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PillTag(text = post.badge, color = MajorGold)
                    }
                    Text(
                        text = post.weekLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Лайки",
                        tint = TerrorRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${post.likes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
