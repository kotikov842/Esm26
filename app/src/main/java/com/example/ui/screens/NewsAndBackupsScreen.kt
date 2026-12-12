package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerBackupEntity
import com.example.data.local.CareerEntity
import com.example.data.local.SocialPostEntity
import com.example.ui.components.PillTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.formatCompact
import com.example.ui.theme.EsportsTeal
import com.example.ui.theme.FlowEmerald
import com.example.ui.theme.MajorGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TerrorRed

@Composable
fun NewsAndBackupsScreen(
    career: CareerEntity,
    posts: List<SocialPostEntity>,
    backups: List<CareerBackupEntity>,
    autoSaveEnabled: Boolean,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CareerBackupEntity) -> Unit,
    onDeleteBackup: (Long) -> Unit
) {
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    var backupLabel by rememberSaveable { mutableStateOf("") }

    val filteredPosts = when (filterIndex) {
        1 -> posts.filter { it.badge in setOf("МАТЧ", "MVP", "ТРОФЕЙ", "ИНТЕРВЬЮ") }
        2 -> posts.filter { it.badge in setOf("ТРАНСФЕР", "ПРОСМОТР", "ИНТЕРЕС", "КОНТРАКТ", "АГЕНТ") }
        3 -> posts.filter { it.badge in setOf("СПОНСОР", "СТРИМ", "СОСТАВ", "ДЕБЮТ") }
        else -> posts
    }

    // 2-Pane Landscape Layout: Left = Event-Driven CS2 News Feed, Right = Save & Backup Manager
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (56%): Event-driven News & Social Feed
        Column(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionHeader(
                title = "НОВОСТИ КИБЕРСПОРТА И МЕДИА",
                trailing = "Фанаты: ${formatCompact(career.fanbase)}"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf("Все", "Матчи", "Трансферы", "Клуб")
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterIndex == idx,
                        onClick = { filterIndex = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EsportsTeal.copy(alpha = 0.22f),
                            selectedLabelColor = EsportsTeal
                        ),
                        modifier = Modifier.testTag("news_filter_$idx")
                    )
                }
            }

            if (filteredPosts.isEmpty()) {
                TacticalCard(containerColor = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "В этой категории пока нет событий. Проведи матч, стрим или трансфер!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
                        val badgeColor = when (post.badge) {
                            "ТРОФЕЙ", "MVP" -> MajorGold
                            "ТРАНСФЕР", "КОНТРАКТ", "ПРОСМОТР" -> EsportsTeal
                            "СПОНСОР", "СТРИМ" -> FlowEmerald
                            "ИНТЕРЕС", "АГЕНТ" -> TacticalCyan
                            else -> MaterialTheme.colorScheme.primary
                        }
                        TacticalCard(
                            accentColor = badgeColor.copy(alpha = 0.5f),
                            containerColor = ObsidianSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PillTag(post.badge, badgeColor)
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = post.authorHandle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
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
                                Icon(Icons.Filled.Favorite, contentDescription = "Лайки", tint = TerrorRed, modifier = Modifier.size(14.dp))
                                Text(
                                    text = formatCompact(post.likes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // RIGHT PANE (44%): Manual Save, Auto-Save Status & Backup Snapshots
        Column(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TacticalCard(
                accentColor = EsportsTeal,
                containerColor = ObsidianSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = "Сохранения", tint = EsportsTeal)
                        Text(
                            text = "СОХРАНЕНИЯ И БЭКАПЫ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    PillTag(
                        text = if (autoSaveEnabled) "АВТОСОХРАНЕНИЕ ВКЛ" else "АВТО ВЫКЛ",
                        color = if (autoSaveEnabled) FlowEmerald else MajorGold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Текущий прогресс автоматически сохраняется в локальную БД Room. Создай снимок перед важными решениями.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = backupLabel,
                        onValueChange = { backupLabel = it.take(28) },
                        placeholder = { Text("Название копии...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_label_input")
                    )
                    Button(
                        onClick = {
                            val title = backupLabel.trim().ifBlank { "Снимок ${career.formattedDate}" }
                            onCreateBackup(title)
                            backupLabel = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EsportsTeal, contentColor = ObsidianBg),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("create_backup_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = "Сохранить копию", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Сохранить", fontWeight = FontWeight.Bold)
                    }
                }
            }

            SectionHeader(
                title = "РЕЗЕРВНЫЕ КОПИИ (${backups.size})",
                trailing = "Офлайн Room DB"
            )

            if (backups.isEmpty()) {
                TacticalCard(containerColor = ObsidianCard, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Резервных копий пока нет. Нажми «Сохранить» или выиграй турнир для авто-бэкапа.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(backups, key = { it.id }) { backup ->
                        TacticalCard(
                            containerColor = ObsidianCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = backup.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${backup.nickname} • ${backup.teamName} • ${backup.dateLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(
                                        onClick = { onRestoreBackup(backup) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("restore_backup_${backup.id}")
                                    ) {
                                        Icon(Icons.Filled.Restore, contentDescription = "Восстановить", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Откат", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(
                                        onClick = { onDeleteBackup(backup.id) },
                                        modifier = Modifier.testTag("delete_backup_${backup.id}")
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Удалить копию", tint = TerrorRed)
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
