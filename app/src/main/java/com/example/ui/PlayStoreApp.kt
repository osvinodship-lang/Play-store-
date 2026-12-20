package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.OpenAppPreviewDialog
import com.example.ui.components.PlayStoreBrandHeader
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.ManageScreen
import com.example.ui.screens.SearchScreen

const val ROUTE_GAMES = "games"
const val ROUTE_APPS = "apps"
const val ROUTE_SEARCH = "search"
const val ROUTE_MANAGE = "manage"
const val ROUTE_APP_DETAIL = "app_detail/{appId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(ROUTE_GAMES, R.string.nav_games, Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    TopLevelDestination(ROUTE_APPS, R.string.nav_apps, Icons.Rounded.Apps, Icons.Outlined.Apps, "nav_apps"),
    TopLevelDestination(ROUTE_SEARCH, R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
    TopLevelDestination(ROUTE_MANAGE, R.string.nav_manage, Icons.Rounded.LibraryBooks, Icons.Outlined.LibraryBooks, "nav_manage"),
)

@Composable
fun PlayStoreApp(
    viewModel: PlayStoreViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_GAMES
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val isTopLevel = currentRoute in topLevelDestinations.map { it.route }
    val updatesCount = state.updatesAvailable.size

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToDetail(appId: String) {
        navController.navigate("app_detail/$appId")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        val useNavRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopLevel) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    topLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                NavIconWithBadge(
                                    dest = dest,
                                    selected = selected,
                                    updatesCount = updatesCount,
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surface,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useNavRail && isTopLevel) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        NavIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            updatesCount = updatesCount,
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_GAMES,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        composable(ROUTE_GAMES) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                PlayStoreBrandHeader(
                                    title = stringResource(R.string.app_name),
                                    updatesCount = updatesCount,
                                    onSearchClick = { navigateTopLevel(ROUTE_SEARCH) },
                                    onManageClick = { navigateTopLevel(ROUTE_MANAGE) },
                                )
                                GamesScreen(
                                    games = state.games,
                                    onAppClick = ::navigateToDetail,
                                    onActionClick = viewModel::onInstallOrUpdate,
                                    onCategoryClick = { category ->
                                        viewModel.selectCategoryFilter(category)
                                        navigateTopLevel(ROUTE_SEARCH)
                                    },
                                )
                            }
                        }
                        composable(ROUTE_APPS) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                PlayStoreBrandHeader(
                                    title = stringResource(R.string.app_name),
                                    updatesCount = updatesCount,
                                    onSearchClick = { navigateTopLevel(ROUTE_SEARCH) },
                                    onManageClick = { navigateTopLevel(ROUTE_MANAGE) },
                                )
                                AppsScreen(
                                    apps = state.apps,
                                    onAppClick = ::navigateToDetail,
                                    onActionClick = viewModel::onInstallOrUpdate,
                                    onCategoryClick = { category ->
                                        viewModel.selectCategoryFilter(category)
                                        navigateTopLevel(ROUTE_SEARCH)
                                    },
                                )
                            }
                        }
                        composable(ROUTE_SEARCH) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                PlayStoreBrandHeader(
                                    title = stringResource(R.string.nav_search),
                                    updatesCount = updatesCount,
                                    onSearchClick = {},
                                    onManageClick = { navigateTopLevel(ROUTE_MANAGE) },
                                )
                                SearchScreen(
                                    query = state.searchQuery,
                                    allItems = state.items,
                                    recentSearches = state.recentSearches,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onCommitSearch = viewModel::commitSearch,
                                    onRemoveRecent = viewModel::removeRecentSearch,
                                    onClearRecent = viewModel::clearRecentSearches,
                                    onAppClick = ::navigateToDetail,
                                    onActionClick = viewModel::onInstallOrUpdate,
                                )
                            }
                        }
                        composable(ROUTE_MANAGE) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                PlayStoreBrandHeader(
                                    title = stringResource(R.string.manage_title),
                                    updatesCount = updatesCount,
                                    onSearchClick = { navigateTopLevel(ROUTE_SEARCH) },
                                    onManageClick = {},
                                )
                                ManageScreen(
                                    updates = state.updatesAvailable,
                                    installed = state.installedApps,
                                    wishlist = state.wishlistedApps,
                                    totalInstalledMb = state.totalInstalledMb,
                                    sortOption = state.installedSort,
                                    onSortChange = viewModel::updateInstalledSort,
                                    onUpdateAll = viewModel::updateAll,
                                    onAppClick = ::navigateToDetail,
                                    onActionClick = viewModel::onInstallOrUpdate,
                                    onUninstall = viewModel::uninstall,
                                )
                            }
                        }
                        composable(
                            route = ROUTE_APP_DETAIL,
                            arguments = listOf(navArgument("appId") { type = NavType.StringType }),
                        ) { entry ->
                            val appId = entry.arguments?.getString("appId") ?: return@composable
                            val itemUi = state.itemById(appId) ?: return@composable
                            val similar = state.items
                                .filter { it.item.type == itemUi.item.type && it.item.id != appId }
                                .sortedByDescending { it.item.category == itemUi.item.category }
                                .take(6)

                            AppDetailScreen(
                                itemUi = itemUi,
                                similarApps = similar,
                                onBack = { navController.popBackStack() },
                                onActionClick = { viewModel.onInstallOrUpdate(appId) },
                                onUninstall = { viewModel.uninstall(appId) },
                                onToggleWishlist = { viewModel.toggleWishlist(appId) },
                                onSubmitReview = { rating, comment ->
                                    viewModel.submitReview(appId, rating, comment)
                                },
                                onToggleHelpful = viewModel::toggleReviewHelpful,
                                onSimilarAppClick = ::navigateToDetail,
                            )
                        }
                    }
                }
            }
        }
    }

    state.launchingApp?.let { launching ->
        OpenAppPreviewDialog(
            itemUi = launching,
            onDismiss = viewModel::dismissLaunchDialog,
        )
    }
}

@Composable
private fun NavIconWithBadge(
    dest: TopLevelDestination,
    selected: Boolean,
    updatesCount: Int,
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.route == ROUTE_MANAGE && updatesCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(updatesCount.toString()) }
            },
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(dest.labelRes),
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(dest.labelRes),
        )
    }
}
