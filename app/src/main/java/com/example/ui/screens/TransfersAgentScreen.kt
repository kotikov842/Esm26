package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CareerEntity
import com.example.data.local.TransferOfferEntity
import com.example.data.model.AgentBlueprint
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerRole
import com.example.data.model.TeamStatus
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.HudMetricTile
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaffPortraitAvatar
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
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

/**
 * SECTION 4 — PERSONAL AGENT, TRANSFERS & PRO CONTRACT MANAGEMENT
 * 3-Column Broadcast Layout matching Reference Image 2 Bottom-Left:
 * Left: Personal Agent (Daniel Turner / upgrades, advice, scout search)
 * Center: Club Offers with Negotiations, Agent Analysis, Accept/Decline
 * Right: My Contract Conditions (Salary, Term, Bonuses, Obligations, Renewal & Buyout clauses)
 */
@Composable
fun TransfersAgentScreen(
    career: CareerEntity,
    offers: List<TransferOfferEntity>,
    rosterDb: RosterDatabaseSnapshot,
    onRequestScoutShowcase: () -> Unit,
    onUpgradeAgent: (AgentBlueprint) -> Unit,
    onNegotiateOffer: (TransferOfferEntity) -> Unit,
    onAcceptOffer: (TransferOfferEntity) -> Unit,
    onDeclineOffer: (TransferOfferEntity) -> Unit,
    onRenewContract: () -> Unit,
    onTerminateContract: () -> Unit
) {
    val currentAgent = GameCatalog.agentRoster.find { it.tier == career.agentTier }
        ?: GameCatalog.agentRoster.first()
    val nextAgent = GameCatalog.agentRoster.find { it.tier == career.agentTier + 1 }
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER
    val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER

    val marketAdvice = when {
        status == TeamStatus.FREE_AGENT -> "Ты на рынке свободных агентов — выбери клуб с гарантированным слотом в основе."
        career.averageRating >= 1.15f && career.reputation >= 55 -> "Твой рейтинг ${"%.2f".format(career.averageRating)} привлекает клубы выше уровнем. Самое время торговаться за бонусы!"
        career.contractWeeksLeft <= 3 -> "Контракт истекает через ${career.contractWeeksLeft} нед. Пора продлить с повышением или рассмотреть трансфер."
        else -> "Поддерживай стабильный Rating 1.05+ и форму, чтобы открыть доступ к Тир-1 и Мейджор-клубам."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ТРАНСФЕРЫ И АГЕНТ",
                fontFamily = DisplayFontFamily,
                fontSize = 22.sp,
                color = TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillTag("РЕПУТАЦИЯ ${career.reputation}/100", BroadcastGold)
                PillTag("RATING ${"%.2f".format(career.averageRating)}", BroadcastGreen)
                PillTag("ОФФЕРОВ: ${offers.size}", BroadcastCtBlue)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // =================================================================
            // LEFT COLUMN (28%): PERSONAL AGENT CARD & UPGRADE
            // =================================================================
            LazyColumn(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                item {
                    TacticalCard(accentColor = BroadcastGold) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StaffPortraitAvatar(
                                initials = currentAgent.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString(""),
                                accentColor = BroadcastGold,
                                size = 76.dp
                            )
                            Text("Ваш агент", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = currentAgent.name,
                                fontFamily = DisplayFontFamily,
                                fontSize = 19.sp,
                                color = TextPrimary
                            )
                            PillTag("${currentAgent.agency} • Тир ${currentAgent.tier}", BroadcastGold)
                            Surface(
                                color = GraphiteElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BroadcastBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentAgent.quote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Text(
                                text = "Бонус агента: ${currentAgent.perk}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastGreen
                            )
                            Text(
                                text = "Рекомендация: $marketAdvice",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            BroadcastGoldButton(
                                text = "Найти офферы (-1 AP)",
                                onClick = onRequestScoutShowcase,
                                enabled = career.actionPointsLeft > 0,
                                showArrow = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("agent_scout_button")
                            )
                        }
                    }
                }

                if (nextAgent != null) {
                    item {
                        TacticalCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Upgrade, contentDescription = null, tint = BroadcastCtBlue, modifier = Modifier.size(18.dp))
                                Text("Нанять топ-агента", style = MaterialTheme.typography.titleSmall, color = BroadcastCtBlue)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${nextAgent.name} (${nextAgent.agency})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(nextAgent.perk, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            val canHire = career.reputation >= nextAgent.minReputation && career.money >= nextAgent.upgradeFee
                            OutlinedButton(
                                onClick = { onUpgradeAgent(nextAgent) },
                                enabled = canHire,
                                border = BorderStroke(1.dp, if (canHire) BroadcastGold else BroadcastBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Нанять за $${nextAgent.upgradeFee} (Реп. ${nextAgent.minReputation}+)",
                                    color = if (canHire) BroadcastGold else TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // =================================================================
            // CENTER COLUMN (40%): INCOMING CLUB OFFERS & NEGOTIATION
            // =================================================================
            LazyColumn(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                item {
                    SectionHeader(
                        title = "Предложения организаций",
                        trailing = "Бонус переговоров +${currentAgent.negotiationBonusPct}%"
                    )
                }
                if (offers.isEmpty()) {
                    item {
                        TacticalCard {
                            Text("Активных предложений пока нет", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Попроси агента ${currentAgent.name} запустить поиск клубов или проведи яркий матч с Rating 1.10+.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(offers, key = { it.id }) { offer ->
                        val teamMeta = rosterDb.teams.find { it.teamId == offer.teamId }
                        val agentVerdict = when {
                            offer.teamTierLevel > career.teamTierLevel -> "Агент: шаг на уровень выше!"
                            offer.weeklySalary > career.weeklySalary * 1.15 -> "Агент: выгодное повышение оклада"
                            offer.isTrialOffer -> "Агент: испытательный срок (3 матча)"
                            else -> "Агент: достойный вариант для смены обстановки"
                        }
                        TacticalCard(
                            accentColor = if (offer.teamTierLevel > career.teamTierLevel) BroadcastGold else null,
                            modifier = Modifier.testTag("offer_card_${offer.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OrgCrestBadge(
                                        tag = offer.teamTag,
                                        primaryHex = teamMeta?.primaryColorHex ?: "#F5B700",
                                        secondaryHex = teamMeta?.secondaryColorHex ?: "#181D27",
                                        size = 42.dp
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(offer.teamName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            TierBadge(tierLevel = offer.teamTierLevel)
                                        }
                                        Text(
                                            text = "$${offer.weeklySalary}/нед ($${offer.weeklySalary * 4}/мес) • ${offer.contractWeeks} нед.",
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BroadcastGold
                                        )
                                    }
                                }
                                PillTag(
                                    text = if (offer.isTrialOffer) "ПРОСМОТР" else "ОСНОВА",
                                    color = if (offer.isTrialOffer) BroadcastCtBlue else BroadcastGreen
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Подписной бонус: $${offer.signingBonus} • За победу: +$${offer.winBonus} • Истекает через ${offer.expiresInWeeks} нед.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = agentVerdict,
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastGreen
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onNegotiateOffer(offer) },
                                    enabled = !offer.negotiatedOnce,
                                    colors = ButtonDefaults.buttonColors(containerColor = BroadcastGold, contentColor = GraphiteBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                ) {
                                    Text(if (offer.negotiatedOnce) "Финал" else "Переговоры", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onAcceptOffer(offer) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BroadcastGreen, contentColor = GraphiteBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Подписать", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onDeclineOffer(offer) },
                                    border = BorderStroke(1.dp, BroadcastCrimson.copy(alpha = 0.6f)),
                                    modifier = Modifier.height(42.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Отклонить", tint = BroadcastCrimson, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // RIGHT COLUMN (32%): MY CURRENT CONTRACT TERMS & CLAUSES
            // =================================================================
            LazyColumn(
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                item {
                    TacticalCard(accentColor = BroadcastCtBlue) {
                        SectionHeader("Мои условия", trailing = status.title)
                        Spacer(Modifier.height(10.dp))
                        ContractLine("Клуб", career.teamName, TextPrimary)
                        ContractLine("Зарплата", "$${career.weeklySalary}/нед ($${career.weeklySalary * 4}/мес)", BroadcastGold)
                        ContractLine("Срок действия", if (status == TeamStatus.FREE_AGENT) "Без контракта" else "${career.contractWeeksLeft} нед.", TextPrimary)
                        ContractLine("Бонус за победу", "+$${career.winBonus}", BroadcastGreen)
                        ContractLine("Игровая роль", role.title, BroadcastCtBlue)
                        ContractLine("Условие продления", "Rating ${"%.2f".format(career.renewalTargetRating)}+ или Доверие 72%+", TextSecondary)
                        ContractLine("Досрочный выкуп", "$${career.contractBuyoutClause}", BroadcastCrimson)

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = GraphiteElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BroadcastBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Обязательства игрока", style = MaterialTheme.typography.labelSmall, color = BroadcastGold)
                                Text(career.contractObligation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }

                        if (status != TeamStatus.FREE_AGENT) {
                            Spacer(Modifier.height(12.dp))
                            BroadcastGoldButton(
                                text = "Продлить (+15% оклад)",
                                onClick = onRenewContract,
                                showArrow = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("contract_renew_button")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onTerminateContract,
                                border = BorderStroke(1.dp, BroadcastCrimson.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("contract_terminate_button")
                            ) {
                                Text("Расторгнуть контракт (Своб. агент)", color = BroadcastCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContractLine(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
