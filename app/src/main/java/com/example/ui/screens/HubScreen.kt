package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.LeagueTeamEntity
import com.example.data.local.MatchHistoryEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.TeammateEntity
import com.example.data.model.DailyRoutineStep
import com.example.data.model.GameCatalog
import com.example.data.model.PlayerRole
import com.example.data.model.PreferredPosition
import com.example.data.model.TeamStatus
import com.example.data.model.TournamentEventType
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.BroadcastGoldButton
import com.example.ui.components.FormBarsIndicator
import com.example.ui.components.OrgCrestBadge
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.GraphiteHigh
import com.example.ui.theme.GraphiteSurface
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * PROCIRCUIT 26 — PERSONAL PRO PLAYER CAREER CENTER
 * Center: Dramatic Hero Player Portrait Showcase (Nickname, Team, Role, Broadcast Rating, Progress)
 * Right: Next Event / Match CTA, Latest Club News, Player Condition, Active Tasks
 * Bottom: Live Event Feed, Last 5 Match History, Interactive 7-Day Career Calendar
 */
@Composable
fun HubScreen(
    career: CareerEntity,
    opponent: LeagueTeamEntity?,
    teammates: List<TeammateEntity>,
    matchHistory: List<MatchHistoryEntity>,
    rosterDb: RosterDatabaseSnapshot,
    recentNews: List<SocialPostEntity>,
    offersCount: Int,
    onOpenPreMatchPrep: () -> Unit,
    onGoToTraining: () -> Unit,
    onGoToTeam: () -> Unit,
    onGoToTransfers: () -> Unit,
    onAdvanceDay: () -> Unit,
    onQuickRest: () -> Unit,
    onNextWeek: () -> Unit,
    onQuickBackup: () -> Unit
) {
    val role = PlayerRole.entries.find { it.name == career.roleName } ?: PlayerRole.RIFLER
    val position = PreferredPosition.entries.find { it.name == career.preferredPositionName } ?: PreferredPosition.MID_ROTATOR
    val status = TeamStatus.entries.find { it.name == career.teamStatusName } ?: TeamStatus.STARTER
    val eventType = TournamentEventType.entries.find { it.name == career.currentEventType } ?: TournamentEventType.REGIONAL
    val activeMap = GameCatalog.mapById(career.activeMatchMapId)
    val myTeamMeta = rosterDb.teams.find { it.teamId == career.teamId }
    val oppTeamMeta = rosterDb.teams.find { it.teamId == opponent?.teamId }
    val conditionLabel = when {
        career.form >= 80 && career.energy >= 60 -> "Отличная форма"
        career.energy < 30 -> "Высокая усталость"
        career.tilt >= 55 -> "Психологический спад"
        career.form >= 62 -> "Стабильный тонус"
        else -> "Нужна тренировка"
    }
    val conditionBonusText = when {
        career.form >= 80 && career.energy >= 60 -> "+12% к навыкам в матчах"
        career.energy < 30 -> "-8% к реакции • нужен отдых"
        career.tilt >= 55 -> "-6% к стабильности • тильт ${career.tilt}%"
        else -> "Мотивация ${career.motivation}% • Восстановление ${career.recoveryRate}%"
    }
    val conditionColor = when {
        career.form >= 80 && career.energy >= 60 -> BroadcastGreen
        career.energy < 30 || career.tilt >= 55 -> BroadcastCrimson
        else -> BroadcastGold
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // =====================================================================
        // TOP BROADCAST GRID: CENTER HERO PLAYER SHOWCASE (60%) + RIGHT PANEL (40%)
        // =====================================================================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // CENTER HERO COLUMN (60%)
                Column(
                    modifier = Modifier.weight(0.60f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // DRAMATIC HERO PLAYER BLOCK (Esports Broadcast style)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, BroadcastBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(254.dp)
                        ) {
                            // Subtle arena atmosphere background
                            Image(
                                painter = painterResource(id = R.drawable.img_arena_hero_1797083562870),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.24f)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                GraphiteBg.copy(alpha = 0.82f),
                                                GraphiteCard.copy(alpha = 0.88f),
                                                GraphiteSurface.copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                            )

                            // Watermark club crest behind player
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                                    .alpha(0.16f)
                            ) {
                                OrgCrestBadge(
                                    tag = career.teamTag,
                                    primaryHex = myTeamMeta?.primaryColorHex ?: "#F5B700",
                                    secondaryHex = myTeamMeta?.secondaryColorHex ?: "#181D27",
                                    size = 136.dp
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Large Framed Player Portrait
                                Box(
                                    modifier = Modifier
                                        .width(168.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GraphiteElevated)
                                        .border(1.5.dp, BroadcastGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_player_avatar_1797083563358),
                                        contentDescription = stringResource(R.string.cd_player_avatar),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, GraphiteBg.copy(alpha = 0.92f))
                                                )
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = career.teamTag,
                                                fontFamily = DisplayFontFamily,
                                                fontSize = 15.sp,
                                                color = BroadcastGold
                                            )
                                            TierBadge(tierLevel = career.teamTierLevel)
                                        }
                                    }
                                }

                                // Hero Identity, Broadcast Rating & Career Progress
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PillTag(
                                                text = status.title,
                                                color = when (status) {
                                                    TeamStatus.STARTER -> BroadcastGreen
                                                    TeamStatus.TRIAL -> BroadcastGold
                                                    TeamStatus.BENCHED -> BroadcastCrimson
                                                    TeamStatus.FREE_AGENT -> TextSecondary
                                                }
                                            )
                                            PillTag(text = "УР. ${career.playerLevel}", color = BroadcastCtBlue)
                                        }
                                        Text(
                                            text = career.nickname,
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 30.sp,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${career.country} • ${career.teamName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${role.title} • ${position.title}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BroadcastGold,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }

                                    // Broadcast Rating Box + HLTV 2.1 + OVR
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = GraphiteBg.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.55f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                                Text(
                                                    text = "РЕЙТИНГ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                                Text(
                                                    text = "%.1f".format(career.broadcastRating10),
                                                    fontFamily = DisplayFontFamily,
                                                    fontSize = 28.sp,
                                                    color = BroadcastGold
                                                )
                                            }
                                        }
                                        Surface(
                                            color = GraphiteBg.copy(alpha = 0.72f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, BroadcastBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                                Text("HLTV 2.1 / OVR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                Text(
                                                    text = "${"%.2f".format(career.averageRating)} / ${career.overallSkill}",
                                                    fontFamily = MonoFontFamily,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }

                                    // Career Progress Bar
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Прогресс карьеры до элиты CS2", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Text(
                                                "${career.careerProgressPct}%",
                                                fontFamily = MonoFontFamily,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BroadcastGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(GraphiteHigh)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(career.careerProgressPct / 100f)
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(BroadcastGold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // LATEST NEWS + PLAYER CONDITION ROW (Matches Reference Image 2 directly below Hero!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Latest Headline Card with Arena Thumbnail
                        val headline = recentNews.firstOrNull()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GraphiteCard,
                            border = BorderStroke(1.dp, BroadcastBorder),
                            modifier = Modifier.weight(1.25f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Последние новости", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_menu_stage_1797098873765),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(96.dp)
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = headline?.content ?: "Команда ${career.teamName} начала подготовку к турниру ${career.currentTournamentName}.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${headline?.authorName ?: "HLTV News"} • ${headline?.weekLabel ?: career.formattedDate}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        // Player Condition Block
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GraphiteCard,
                            border = BorderStroke(1.dp, conditionColor.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(0.95f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Состояние игрока", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    FormBarsIndicator(formPercent = career.form, barColor = conditionColor)
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(conditionColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = conditionColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = conditionLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = conditionColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = conditionBonusText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // =============================================================
                // RIGHT COLUMN (40%): NEXT EVENT / MATCH + DAILY ROUTINE TASKS
                // =============================================================
                Column(
                    modifier = Modifier.weight(0.40f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // NEXT EVENT / MATCH BROADCAST CARD (Matches Reference Image 2 Top-Right!)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.2.dp, BroadcastGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ближайшее событие", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                PillTag(
                                    text = eventType.badge,
                                    color = if (eventType.isLan) BroadcastGold else BroadcastCtBlue
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = career.currentTournamentName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${career.currentTournamentStage} • ${activeMap.name} • ${career.formattedDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                            // Club vs Club Faceoff
                            Surface(
                                color = GraphiteElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BroadcastBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        OrgCrestBadge(
                                            tag = career.teamTag,
                                            primaryHex = myTeamMeta?.primaryColorHex ?: "#F5B700",
                                            secondaryHex = myTeamMeta?.secondaryColorHex ?: "#181D27",
                                            size = 46.dp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(career.teamTag, style = MaterialTheme.typography.labelMedium, color = BroadcastGold, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "VS",
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 22.sp,
                                        color = TextSecondary
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        OrgCrestBadge(
                                            tag = opponent?.tag ?: "TBD",
                                            primaryHex = oppTeamMeta?.primaryColorHex ?: "#EF4444",
                                            secondaryHex = oppTeamMeta?.secondaryColorHex ?: "#181D27",
                                            size = 46.dp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(opponent?.tag ?: "TBD", style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Primary CTA: Go to Tactical Prep & Map Veto (or Free Agent CTA)
                            if (status == TeamStatus.FREE_AGENT) {
                                BroadcastGoldButton(
                                    text = "Открыть офферы (${offersCount})",
                                    onClick = onGoToTransfers,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hub_open_offers_button")
                                )
                            } else if (!career.weekMatchPlayed) {
                                BroadcastGoldButton(
                                    text = "Перейти к матчу",
                                    onClick = onOpenPreMatchPrep,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hub_play_match_button")
                                )
                            } else {
                                BroadcastGoldButton(
                                    text = "Следующая неделя",
                                    onClick = onNextWeek,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hub_next_week_button")
                                )
                            }
                        }
                    }

                    // CURRENT GOALS & DAILY DECISIONS PANEL
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, BroadcastBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Задачи и распорядок дня", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                PillTag("${career.dayOfWeekFull} • AP ${career.actionPointsLeft}/3", BroadcastGold)
                            }
                            Text(
                                text = "Цель: ${career.shortTermGoal}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickHubActionChip(
                                    label = "Тренировка",
                                    icon = Icons.Filled.FitnessCenter,
                                    accent = BroadcastGold,
                                    onClick = onGoToTraining,
                                    modifier = Modifier.weight(1f)
                                )
                                QuickHubActionChip(
                                    label = "База",
                                    icon = Icons.Filled.Groups,
                                    accent = BroadcastCtBlue,
                                    onClick = onGoToTeam,
                                    modifier = Modifier.weight(1f)
                                )
                                QuickHubActionChip(
                                    label = "Отдых",
                                    icon = Icons.Filled.Hotel,
                                    accent = BroadcastGreen,
                                    onClick = onQuickRest,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onAdvanceDay,
                                    border = BorderStroke(1.dp, BroadcastBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("hub_advance_day_button")
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = BroadcastGold)
                                    Spacer(Modifier.width(6.dp))
                                    Text("След. день", color = TextPrimary, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onNextWeek,
                                    border = BorderStroke(1.dp, BroadcastBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = BroadcastGreen)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Неделя ->", color = TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // BOTTOM STRIP: 7-DAY CALENDAR + LAST MATCHES + LIVE EVENT FEED
        // =====================================================================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 7-Day Interactive Weekly Schedule Calendar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, BroadcastBorder),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(18.dp))
                                Text("Календарь недели ${career.week} (Сезон ${career.season})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text(
                                text = "Усталость ${career.fatigue}% • Мотивация ${career.motivation}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        val dayNames = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
                        val dayActivities = listOf("Новости", "Соло", "Прак", "Тактика", "Разбор", "МАТЧ", "Отдых")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dayNames.forEachIndexed { idx, dName ->
                                val dayNum = idx + 1
                                val isToday = dayNum == career.dayOfWeek
                                val isMatchDay = dayNum == 6
                                Surface(
                                    color = when {
                                        isToday -> BroadcastGold.copy(alpha = 0.2f)
                                        isMatchDay -> BroadcastCrimson.copy(alpha = 0.14f)
                                        else -> GraphiteElevated
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        width = if (isToday) 1.5.dp else 1.dp,
                                        color = if (isToday) BroadcastGold else BroadcastBorder
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = dName,
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) BroadcastGold else TextSecondary
                                        )
                                        Text(
                                            text = dayActivities[idx],
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMatchDay) BroadcastGold else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent Matches Strip + Event Log
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GraphiteCard,
                    border = BorderStroke(1.dp, BroadcastBorder),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("История последних матчей", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            OutlinedButton(
                                onClick = onQuickBackup,
                                border = BorderStroke(1.dp, BroadcastBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(14.dp), tint = BroadcastGold)
                                Spacer(Modifier.width(4.dp))
                                Text("Бэкап", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            }
                        }
                        if (matchHistory.isEmpty()) {
                            Text(
                                text = "Официальных матчей пока нет — открой «Перейти к матчу» для тактической подготовки и Map Veto.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(matchHistory.take(5)) { m ->
                                    val c = if (m.isWin) BroadcastGreen else BroadcastCrimson
                                    Surface(
                                        color = GraphiteElevated,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, c.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (m.isWin) "W" else "L",
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    color = c
                                                )
                                                Text(
                                                    text = "vs ${m.opponentTag}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "${m.playerScore}:${m.opponentScore} • ${"%.2f".format(m.rating)}",
                                                fontFamily = MonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHubActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = GraphiteElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .height(44.dp)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
