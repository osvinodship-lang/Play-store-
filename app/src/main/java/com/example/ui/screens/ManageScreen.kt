package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InstallStatus
import com.example.data.SortOption
import com.example.data.StoreItemUi
import com.example.ui.components.ChartAppRow
import java.util.Locale

@Composable
fun ManageScreen(
    updates: List<StoreItemUi>,
    installed: List<StoreItemUi>,
    wishlist: List<StoreItemUi>,
    totalInstalledMb: Int,
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    onUpdateAll: () -> Unit,
    onAppClick: (String) -> Unit,
    onActionClick: (String) -> Unit,
    onUninstall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val pendingUpdateCount = updates.count { it.status is InstallStatus.UpdateAvailable }

    val totalCapacityMb = 2048f // Display relative to a 2 GB app showcase quota
    val targetFraction = (totalInstalledMb / totalCapacityMb).coerceIn(0.02f, 1f)
    val animatedStorage by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(400),
        label = "storage_bar",
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Storage overview card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(9.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "App storage used",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val usedGb = totalInstalledMb / 1024f
                        val label = if (totalInstalledMb >= 1024) {
                            String.format(Locale.US, "%.2f GB across %d apps", usedGb, installed.size)
                        } else {
                            "$totalInstalledMb MB across ${installed.size} apps"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedStorage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                )
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)) },
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    val count = if (updates.isNotEmpty()) " (${updates.size})" else ""
                    Text("${stringResource(R.string.manage_tab_updates)}$count")
                },
                modifier = Modifier.testTag("manage_tab_updates"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${stringResource(R.string.manage_tab_installed)} (${installed.size})") },
                modifier = Modifier.testTag("manage_tab_installed"),
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("${stringResource(R.string.manage_tab_wishlist)} (${wishlist.size})") },
                modifier = Modifier.testTag("manage_tab_wishlist"),
            )
        }

        when (selectedTab) {
            0 -> {
                if (updates.isEmpty()) {
                    EmptyManageState(
                        icon = Icons.Rounded.CheckCircleOutline,
                        title = stringResource(R.string.manage_all_up_to_date),
                        hint = stringResource(R.string.manage_all_up_to_date_hint),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "${updates.size} ${if (updates.size == 1) "update" else "updates"} ready",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                if (pendingUpdateCount > 1) {
                                    Button(
                                        onClick = onUpdateAll,
                                        shape = CircleShape,
                                        modifier = Modifier.testTag("update_all_button"),
                                    ) {
                                        Text(stringResource(R.string.action_update_all))
                                    }
                                }
                            }
                        }
                        items(updates, key = { "upd_${it.item.id}" }) { itemUi ->
                            ChartAppRow(
                                itemUi = itemUi,
                                onRowClick = { onAppClick(itemUi.item.id) },
                                onActionClick = { onActionClick(itemUi.item.id) },
                                showSubtitleTag = true,
                            )
                        }
                    }
                }
            }
            1 -> {
                if (installed.isEmpty()) {
                    EmptyManageState(
                        icon = Icons.Rounded.Inventory2,
                        title = stringResource(R.string.manage_installed_empty),
                        hint = stringResource(R.string.manage_installed_empty_hint),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SortOption.entries.forEach { option ->
                                    FilterChip(
                                        selected = sortOption == option,
                                        onClick = { onSortChange(option) },
                                        label = { Text(option.label) },
                                        modifier = Modifier.testTag("sort_chip_${option.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                        items(installed, key = { "inst_${it.item.id}" }) { itemUi ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ChartAppRow(
                                    itemUi = itemUi,
                                    onRowClick = { onAppClick(itemUi.item.id) },
                                    onActionClick = { onActionClick(itemUi.item.id) },
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onUninstall(itemUi.item.id) },
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .testTag("uninstall_row_${itemUi.item.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_uninstall),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (wishlist.isEmpty()) {
                    EmptyManageState(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = stringResource(R.string.manage_wishlist_empty),
                        hint = stringResource(R.string.manage_wishlist_empty_hint),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                    ) {
                        items(wishlist, key = { "wish_${it.item.id}" }) { itemUi ->
                            ChartAppRow(
                                itemUi = itemUi,
                                onRowClick = { onAppClick(itemUi.item.id) },
                                onActionClick = { onActionClick(itemUi.item.id) },
                                showSubtitleTag = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyManageState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    hint: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.size(72.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxSize(),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
