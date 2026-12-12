package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatProgressRow
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TerrorRed
import com.example.viewmodel.LockerRoomAction

@Composable
fun TeamAndTransfersScreen(
    career: CareerEntity,
    teammates: List<TeammateEntity>,
    offers: List<TransferOfferEntity>,
    rosterDb: RosterDatabaseSnapshot,
    onInteractTeammate: (TeammateEntity, LockerRoomAction) -> Unit,
    onRenewContract: () -> Unit,
    onTerminateContract: () -> Unit,
    onRequestScoutShowcase: () -> Unit,
    onNegotiateOffer: (TransferOfferEntity) -> Unit,
    onAcceptOffer: (TransferOfferEntity) -> Unit,
    onDeclineOffer: (TransferOfferEntity) -> Unit
) {
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }

    // 2-Column Landscape Split: Left = Current Contract & Roster, Right = Scouting & Transfer Offers
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (50%): Active Contract & Real Teammates
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard(accentColor = EsportsTeal) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OrgCrestBadge(
                                tag = career.teamTag,
                                primaryHex = myTeamMeta?.primaryColorHex ?: "#14B8A6",
                                secondaryHex = myTeamMeta?.secondaryColorHex ?: "#0F172A",
                                size = 42.dp
                            )
                            Column {
                                Text(career.teamName, style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TierBadge(tierLevel = career.teamTierLevel)
                                    PillTag(
                                        text = status.title,
                                        color = when (status) {
                                            TeamStatus.STARTER -> FlowEmerald
                                            TeamStatus.TRIAL -> MajorGold
                                            TeamStatus.BENCHED -> TerrorRed
                                            TeamStatus.FREE_AGENT -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HudMetricTile("ЗАРПЛАТА", "$${career.weeklySalary}/н", FlowEmerald, Modifier.weight(1f))
                        HudMetricTile("БОНУС", "+$${career.winBonus}", MajorGold, Modifier.weight(0.9f))
                        HudMetricTile("СРОК", "${career.contractWeeksLeft} нед.", EsportsTeal, Modifier.weight(0.9f))
                        HudMetricTile("ХИМИЯ", "${career.teamChemistry}%", FlowEmerald, Modifier.weight(0.9f))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Условие продления: Rating ${"%.2f".format(career.renewalTargetRating)}+ • Доверие тренера: ${career.coachTrust}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (status != TeamStatus.FREE_AGENT) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRenewContract,
                                colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("renew_contract_button")
                            ) {
                                Text("Продлить (+15%)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onTerminateContract,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("terminate_contract_button")
                            ) {
                                Text("Расторгнуть", color = TerrorRed, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Состав команды (Раздевалка)", trailing = "Слоты ${career.actionPointsLeft}/3")
            }

            items(teammates, key = { it.id }) { mate ->
                val trait = PersonalityTrait.entries.find { it.name == mate.personalityName }
                val roleLabel = if (mate.isCoach) "ТРЕНЕР" else {
                    PlayerRole.entries.find { it.name == mate.roleName }?.shortTag ?: mate.roleName
                }
                TacticalCard(accentColor = if (mate.isCoach) MajorGold else null) {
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
                                Text(mate.nickname, style = MaterialTheme.typography.titleSmall)
                                PillTag(roleLabel, if (mate.isCoach) MajorGold else EsportsTeal)
                                Text(mate.country, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (mate.fullName.isNotBlank()) {
                                Text(
                                    "${mate.fullName} • ${trait?.title ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            "OVR ${mate.rating}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = MajorGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatProgressRow("Доверие", mate.trust, barColor = FlowEmerald, suffix = "%", modifier = Modifier.weight(1f))
                        StatProgressRow("Синергия", mate.synergy, barColor = EsportsTeal, suffix = "%", modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                    if (mate.interactedThisWeek) {
                        Text("Взаимодействие на этой неделе выполнено", style = MaterialTheme.typography.labelSmall, color = FlowEmerald)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LockerRoomAction.entries.forEach { act ->
                                OutlinedButton(
                                    onClick = { onInteractTeammate(mate, act) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("mate_${mate.id}_${act.name.lowercase()}")
                                ) {
                                    Text(act.title, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // RIGHT PANE (50%): Scouting, Trials & Transfer Offers
        LazyColumn(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            item {
                TacticalCard(accentColor = MajorGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Рынок трансферов и просмотров", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Отправь нарезку хайлайтов скаутам (1 слот) для получения оффера от реальных клубов CS2",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestScoutShowcase,
                            colors = ButtonDefaults.buttonColors(containerColor = MajorGold, contentColor = ObsidianBg),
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
                                .padding(vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
                            Text("Активных предложений пока нет", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Выступай с Rating 1.05+ на турнирах или отправь хайлайты скаутам, чтобы получить приглашение на просмотр или контракт от BetBoom, VP, Aurora, MOUZ, G2, NAVI, Spirit или Vitality.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(offers, key = { it.id }) { offer ->
                    val clubMeta = rosterDb.teams.find { it.teamId == offer.teamId }
                    TacticalCard(accentColor = if (offer.isTrialOffer) MajorGold else EsportsTeal) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OrgCrestBadge(
                                    tag = offer.teamTag,
                                    primaryHex = clubMeta?.primaryColorHex ?: "#14B8A6",
                                    secondaryHex = clubMeta?.secondaryColorHex ?: "#0F172A",
                                    size = 40.dp
                                )
                                Column {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(offer.teamName, style = MaterialTheme.typography.titleMedium)
                                        PillTag(
                                            text = if (offer.isTrialOffer) "ПРОСМОТР (3 МАТЧА)" else "КОНТРАКТ",
                                            color = if (offer.isTrialOffer) MajorGold else FlowEmerald
                                        )
                                    }
                                    Text(
                                        "Срок ${offer.contractWeeks} нед. • Истекает через ${offer.expiresInWeeks} нед.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TierBadge(tierLevel = offer.teamTierLevel)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HudMetricTile("ЗАРПЛАТА", "$${offer.weeklySalary}/н", FlowEmerald, Modifier.weight(1f))
                            HudMetricTile("ПОДЪЁМНЫЕ", "$${offer.signingBonus}", MajorGold, Modifier.weight(1f))
                            HudMetricTile("ЗА ПОБЕДУ", "+$${offer.winBonus}", EsportsTeal, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onAcceptOffer(offer) },
                                colors = ButtonDefaults.buttonColors(containerColor = FlowEmerald, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("accept_offer_${offer.id}")
                            ) {
                                Text(if (offer.isTrialOffer) "На просмотр" else "Подписать", fontWeight = FontWeight.Bold)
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
