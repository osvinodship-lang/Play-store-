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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoreCatalog
import com.example.data.StoreItemUi
import com.example.ui.components.CategoryGridCard
import com.example.ui.components.ChartAppRow
import com.example.ui.components.CompactAppShelfCard
import com.example.ui.components.HeroSpotlightCard
import com.example.ui.components.SectionHeader

@Composable
fun AppsScreen(
    apps: List<StoreItemUi>,
    onAppClick: (String) -> Unit,
    onActionClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.tab_for_you),
        stringResource(R.string.tab_top_charts),
        stringResource(R.string.tab_editors_choice),
        stringResource(R.string.tab_categories),
    )

    val featured = apps.filter { it.item.heroBannerRes != null }
    val rankedApps = apps.sortedBy { it.item.chartRank }
    val editorsChoice = apps.filter { it.item.editorsChoice }
    val focusApps = apps.filter {
        it.item.category == "Productivity" || it.item.category == "Health & Fitness" || it.item.category == "Books & Reading"
    }

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)) },
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    },
                    modifier = Modifier.testTag("apps_tab_$index"),
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    if (featured.isNotEmpty()) {
                        item {
                            SectionHeader(title = stringResource(R.string.section_focus_wellness))
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                items(featured, key = { it.item.id }) { itemUi ->
                                    HeroSpotlightCard(
                                        itemUi = itemUi,
                                        onCardClick = { onAppClick(itemUi.item.id) },
                                        onActionClick = { onActionClick(itemUi.item.id) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = stringResource(R.string.section_popular_apps),
                            onSeeAll = { selectedTab = 1 },
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(apps, key = { "pop_${it.item.id}" }) { itemUi ->
                                CompactAppShelfCard(
                                    itemUi = itemUi,
                                    onClick = { onAppClick(itemUi.item.id) },
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = stringResource(R.string.section_top_free_apps),
                            onSeeAll = { selectedTab = 1 },
                        )
                    }

                    itemsIndexed(rankedApps.take(5), key = { _, it -> "ap_top_${it.item.id}" }) { idx, itemUi ->
                        ChartAppRow(
                            itemUi = itemUi,
                            rank = idx + 1,
                            onRowClick = { onAppClick(itemUi.item.id) },
                            onActionClick = { onActionClick(itemUi.item.id) },
                        )
                    }

                    if (focusApps.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Essential daily companions")
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(focusApps, key = { "foc_${it.item.id}" }) { itemUi ->
                                    CompactAppShelfCard(
                                        itemUi = itemUi,
                                        onClick = { onAppClick(itemUi.item.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.section_top_free_apps),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                    itemsIndexed(rankedApps, key = { _, it -> "ap_chart_${it.item.id}" }) { idx, itemUi ->
                        ChartAppRow(
                            itemUi = itemUi,
                            rank = idx + 1,
                            onRowClick = { onAppClick(itemUi.item.id) },
                            onActionClick = { onActionClick(itemUi.item.id) },
                        )
                    }
                }
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item {
                        Text(
                            text = "Crafted for speed, clarity, and delightful design",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                        )
                    }
                    items(editorsChoice, key = { "ap_ed_${it.item.id}" }) { itemUi ->
                        ChartAppRow(
                            itemUi = itemUi,
                            onRowClick = { onAppClick(itemUi.item.id) },
                            onActionClick = { onActionClick(itemUi.item.id) },
                            showSubtitleTag = true,
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val pairs = StoreCatalog.appCategories.chunked(2)
                    items(pairs.size) { rowIndex ->
                        val rowItems = pairs[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CategoryGridCard(
                                category = rowItems[0],
                                onClick = { onCategoryClick(rowItems[0].name) },
                                modifier = Modifier.weight(1f),
                            )
                            if (rowItems.size > 1) {
                                CategoryGridCard(
                                    category = rowItems[1],
                                    onClick = { onCategoryClick(rowItems[1].name) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
