package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.TeammateEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.PersonalityTrait
import com.example.data.model.PlayerRole
import com.example.ui.components.HudMetricTile
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.LockerRoomAction

@Composable
fun TeamAndTransfersScreen(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    offers: List<TransferOfferEntity>,
    onInteractTeammate: (TeammateEntity, LockerRoomAction) -> Unit,
    onRequestScoutShowcase: () -> Unit,
    onNegotiateOffer: (TransferOfferEntity) -> Unit,
    onAcceptOffer: (TransferOfferEntity) -> Unit,
    onDeclineOffer: (TransferOfferEntity) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Состав и Раздевалка") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = TacticalCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("subtab_roster")
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Офферы (${offers.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MajorGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("subtab_transfers")
                )
            }
        }

        if (subTab == 0) {
            // Current Team Summary
            item {
                TacticalCard(accentColor = TacticalCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "[${career.teamTag}] ${career.teamName}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Зарплата $${career.weeklySalary}/нед • Осталось ${career.contractWeeksLeft} нед.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TierBadge(tierLevel = career.teamTierLevel)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudMetricTile("ХИМИЯ", "${career.teamChemistry}%", FlowEmerald, Modifier.weight(1f))
                        HudMetricTile("ТРЕНЕР", "${career.coachTrust}%", TacticalCyan, Modifier.weight(1f))
                        HudMetricTile("СЛОТЫ", "${career.actionPointsLeft}/3", MajorGold, Modifier.weight(1f))
                    }
                }
            }

            item {
                SectionHeader(title = "Тиммейты и штаб", trailing = "Влияют на размены")
            }

            items(teammates, key = { it.id }) { mate ->
                val trait = PersonalityTrait.entries.find { it.name == mate.personalityName }
                val roleLabel = if (mate.isCoach) "ГЛАВНЫЙ ТРЕНЕР" else {
                    PlayerRole.entries.find { it.name == mate.roleName }?.shortTag ?: mate.roleName
                }
                TacticalCard(
                    accentColor = if (mate.isCoach) MajorGold else null
                ) {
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
                                Text(
                                    text = mate.nickname,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                PillTag(text = roleLabel, color = if (mate.isCoach) MajorGold else TacticalCyan)
                            }
                            if (trait != null) {
                                Text(
                                    text = "${trait.title} — ${trait.hint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "OVR ${mate.rating}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MajorGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatProgressRow("Доверие", mate.trust, barColor = FlowEmerald, suffix = "%", modifier = Modifier.weight(1f))
                        StatProgressRow("Синергия", mate.synergy, barColor = TacticalCyan, suffix = "%", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    if (mate.interactedThisWeek) {
                        Text(
                            text = "Вы уже пообщались на этой неделе",
                            style = MaterialTheme.typography.labelSmall,
                            color = FlowEmerald
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LockerRoomAction.entries.forEach { act ->
                                OutlinedButton(
                                    onClick = { onInteractTeammate(mate, act) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("mate_${mate.id}_${act.name.lowercase()}")
                                ) {
                                    Text(
                                        text = when (act) {
                                            LockerRoomAction.DUO_QUEUE -> "Дуо"
                                            LockerRoomAction.TALK_CONFLICT -> "Беседа"
                                            LockerRoomAction.REVIEW_TOGETHER -> "Демка"
                                        },
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Transfer Market & Scouting
            item {
                TacticalCard(accentColor = MajorGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Рассылка хайлайтов скаутам",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Потрать 1 слот недели, чтобы напомнить о себе клубам из более высоких тиров",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestScoutShowcase,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MajorGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("scout_showcase_button")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Скаутам", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (offers.isEmpty()) {
                item {
                    TacticalCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Handshake,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Пока нет активных трансферных офферов",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Показывай высокий Rating 2.1 в матчах или отправь нарезку скаутам, чтобы получить приглашение в Тир-2, Тир-1 и Мейджор-клубы.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(offers, key = { it.id }) { offer ->
                    TacticalCard(accentColor = MajorGold) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "[${offer.teamTag}] ${offer.teamName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Истекает через ${offer.expiresInWeeks} нед. • Контракт ${offer.contractWeeks} нед.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TierBadge(tierLevel = offer.teamTierLevel)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HudMetricTile("ЗАРПЛАТА", "$${offer.weeklySalary}/н", FlowEmerald, Modifier.weight(1f))
                            HudMetricTile("БОНУС", "$${offer.signingBonus}", MajorGold, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAcceptOffer(offer) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FlowEmerald,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("accept_offer_${offer.id}")
                            ) {
                                Text("Подписать", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onNegotiateOffer(offer) },
                                enabled = !offer.negotiatedOnce,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("negotiate_offer_${offer.id}")
                            ) {
                                Text(if (offer.negotiatedOnce) "Финал" else "+20% ЗП")
                            }
                            OutlinedButton(
                                onClick = { onDeclineOffer(offer) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("decline_offer_${offer.id}")
                            ) {
                                Text("Нет", color = TerrorRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
