package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.roster.RosterDatabaseSnapshot
import com.example.ui.components.PillTag
import com.example.ui.components.ProAvatarBadge
import com.example.ui.components.TacticalCard
import com.example.ui.components.TierBadge
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg

@Composable
fun MainMenuScreen(
    latestCareer: CareerEntity?,
    totalSaves: Int,
    rosterDb: RosterDatabaseSnapshot,
    onContinueCareer: () -> Unit,
    onNewCareer: () -> Unit,
    onLoadCareer: () -> Unit,
    onOpenDatabase: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Grand CS2 Championship Stage Backdrop with Trophy
        Image(
            painter = painterResource(id = R.drawable.img_menu_stage_1797098873765),
            contentDescription = stringResource(R.string.cd_arena_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Directional cinematic gradient scrim (stronger on left for crisp navigation readability)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.94f),
                            ObsidianBg.copy(alpha = 0.78f),
                            ObsidianBg.copy(alpha = 0.30f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Navigation Column (44% width)
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(420)) + slideInHorizontally(tween(420)) { -it / 4 },
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Game Logo Header
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillTag(text = "CS2 PRO CAREER", color = MajorGold)
                            PillTag(text = "3D ENGINE • LANDSCAPE", color = FlowEmerald)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "PROCIRCUIT 26",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Профессиональный симулятор карьеры CS2-игрока",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // 6 Core Main Menu Action Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuActionButton(
                            title = "ПРОДОЛЖИТЬ КАРЬЕРУ",
                            subtitle = latestCareer?.let { "${it.nickname} • ${it.teamName} (${it.formattedDate})" } ?: "Создать первую карьеру",
                            icon = Icons.Filled.PlayArrow,
                            accent = MajorGold,
                            highlighted = true,
                            onClick = onContinueCareer,
                            modifier = Modifier.testTag("menu_continue_career")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MenuActionButton(
                                title = "NEW CAREER",
                                subtitle = "Новый про-игрок",
                                icon = Icons.Filled.AddCircle,
                                accent = FlowEmerald,
                                highlighted = false,
                                onClick = onNewCareer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_new_career")
                            )
                            MenuActionButton(
                                title = "LOAD CAREER",
                                subtitle = "Слоты: $totalSaves",
                                icon = Icons.Filled.FolderOpen,
                                accent = MajorGold,
                                highlighted = false,
                                onClick = onLoadCareer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_load_career")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MenuActionButton(
                                title = "DATABASE",
                                subtitle = "${rosterDb.teams.size} команд CS2",
                                icon = Icons.Filled.Storage,
                                accent = EsportsTeal,
                                highlighted = false,
                                onClick = onOpenDatabase,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_database")
                            )
                            MenuActionButton(
                                title = "SETTINGS",
                                subtitle = "Матч и сейвы",
                                icon = Icons.Filled.Settings,
                                accent = MaterialTheme.colorScheme.onSurfaceVariant,
                                highlighted = false,
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("menu_settings")
                            )
                            MenuActionButton(
                                title = "CREDITS",
                                subtitle = "О проекте",
                                icon = Icons.Filled.Info,
                                accent = MaterialTheme.colorScheme.onSurfaceVariant,
                                highlighted = false,
                                onClick = onOpenCredits,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("menu_credits")
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(18.dp))

            // Right Atmospheric Showcase Panel (54% width)
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(550)),
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    // Database freshness badge
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EsportsTeal.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CS2 ROSTER DB v${rosterDb.schemaVersion}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = EsportsTeal,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Актуальность: ${rosterDb.databaseUpdatedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Active career quick preview card on bottom-right
                    if (latestCareer != null) {
                        TacticalCard(
                            accentColor = EsportsTeal,
                            containerColor = ObsidianBg.copy(alpha = 0.84f),
                            onClick = onContinueCareer,
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProAvatarBadge(avatarIndex = latestCareer.avatarIndex, size = 50.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = latestCareer.nickname,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TierBadge(tierLevel = latestCareer.teamTierLevel)
                                    }
                                    Text(
                                        text = "[${latestCareer.teamTag}] ${latestCareer.teamName} • Ур. ${latestCareer.playerLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Rating ${"%.2f".format(latestCareer.averageRating)} • Баланс $${latestCareer.money} • Кубки: ${latestCareer.trophiesCount}",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FlowEmerald
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.78f),
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "ПУТЬ К МЕЙДЖОРУ НАЧИНАЕТСЯ ЗДЕСЬ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MajorGold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Реальные составы Spirit, NAVI, Vitality, Falcons, MOUZ, G2, FURIA, FaZe, Aurora, The MongolZ, BetBoom и Virtus.pro.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (highlighted) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (highlighted) accent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
