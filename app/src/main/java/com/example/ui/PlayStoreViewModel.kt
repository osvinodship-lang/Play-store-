package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstallStatus
import com.example.data.ReviewItem
import com.example.data.SortOption
import com.example.data.StoreCatalog
import com.example.data.StoreItemUi
import com.example.data.StoreRepository
import com.example.data.StoreType
import com.example.data.local.AppRecordEntity
import com.example.data.local.StoreDatabase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DownloadProgress(
    val progress: Float,
    val isUpdate: Boolean,
)

data class PlayStoreUiState(
    val isLoading: Boolean = true,
    val items: List<StoreItemUi> = emptyList(),
    val searchQuery: String = "",
    val recentSearches: List<String> = emptyList(),
    val installedSort: SortOption = SortOption.NAME,
    val launchingApp: StoreItemUi? = null,
    val selectedCategoryFilter: String? = null,
) {
    val games: List<StoreItemUi> get() = items.filter { it.item.type == StoreType.GAME }
    val apps: List<StoreItemUi> get() = items.filter { it.item.type == StoreType.APP }
    val installedApps: List<StoreItemUi>
        get() {
            val base = items.filter {
                it.status is InstallStatus.Installed ||
                    it.status is InstallStatus.UpdateAvailable ||
                    (it.status is InstallStatus.Downloading && it.status.isUpdate)
            }
            return when (installedSort) {
                SortOption.NAME -> base.sortedBy { it.item.title }
                SortOption.SIZE -> base.sortedByDescending { it.item.sizeMb }
                SortOption.RATING -> base.sortedByDescending { it.effectiveRating }
            }
        }
    val updatesAvailable: List<StoreItemUi>
        get() = items.filter {
            it.status is InstallStatus.UpdateAvailable ||
                (it.status is InstallStatus.Downloading && it.status.isUpdate)
        }
    val wishlistedApps: List<StoreItemUi>
        get() = items.filter { it.isWishlisted }
    val totalInstalledMb: Int
        get() = installedApps.sumOf { it.item.sizeMb }

    fun itemById(id: String): StoreItemUi? = items.firstOrNull { it.item.id == id }
}

class PlayStoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoreRepository = StoreRepository(
        StoreDatabase.getInstance(application).storeDao(),
    )

    private val downloadsFlow = MutableStateFlow<Map<String, DownloadProgress>>(emptyMap())
    private val searchQueryFlow = MutableStateFlow("")
    private val sortOptionFlow = MutableStateFlow(SortOption.NAME)
    private val launchingAppIdFlow = MutableStateFlow<String?>(null)
    private val selectedCategoryFlow = MutableStateFlow<String?>(null)
    private val seededFlow = MutableStateFlow(false)

    private val downloadJobs = mutableMapOf<String, Job>()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            seededFlow.value = true
        }
    }

    private data class StoreCoreData(
        val records: Map<String, AppRecordEntity>,
        val reviews: Map<String, List<ReviewItem>>,
        val downloads: Map<String, DownloadProgress>,
        val recentSearches: List<String>,
        val seeded: Boolean,
    )

    private val coreDataFlow = combine(
        repository.recordsFlow,
        repository.reviewsFlow,
        downloadsFlow,
        repository.recentSearchesFlow,
        seededFlow,
    ) { records, reviews, downloads, recent, seeded ->
        StoreCoreData(records, reviews, downloads, recent, seeded)
    }

    val uiState: StateFlow<PlayStoreUiState> = combine(
        coreDataFlow,
        searchQueryFlow,
        sortOptionFlow,
        launchingAppIdFlow,
        selectedCategoryFlow,
    ) { core, query, sort, launchingId, categoryFilter ->
        val uiItems = StoreCatalog.items.map { item ->
            val rec = core.records[item.id]
            val itemReviews = core.reviews[item.id].orEmpty()
            val download = core.downloads[item.id]
            val isInstalled = rec?.isInstalled == true
            val installedVer = rec?.installedVersionCode ?: 0
            val status = when {
                download != null -> InstallStatus.Downloading(download.progress, download.isUpdate)
                isInstalled && installedVer < item.latestVersionCode -> InstallStatus.UpdateAvailable
                isInstalled -> InstallStatus.Installed
                else -> InstallStatus.NotInstalled
            }
            val userReviews = itemReviews.filter { it.isUserReview }
            val effectiveRating = if (userReviews.isEmpty()) {
                item.rating
            } else {
                val userAvg = userReviews.map { it.rating.toFloat() }.average().toFloat()
                ((item.rating * 12f) + (userAvg * userReviews.size)) / (12f + userReviews.size)
            }
            StoreItemUi(
                item = item,
                status = status,
                isWishlisted = rec?.isWishlisted == true,
                installedVersionCode = installedVer,
                reviews = itemReviews,
                effectiveRating = effectiveRating,
                lastUpdatedMillis = rec?.lastUpdatedMillis ?: 0L,
            )
        }
        PlayStoreUiState(
            isLoading = !core.seeded,
            items = uiItems,
            searchQuery = query,
            recentSearches = core.recentSearches,
            installedSort = sort,
            launchingApp = launchingId?.let { id -> uiItems.firstOrNull { it.item.id == id } },
            selectedCategoryFilter = categoryFilter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayStoreUiState(),
    )

    fun onInstallOrUpdate(appId: String) {
        val current = uiState.value.itemById(appId) ?: return
        when (current.status) {
            is InstallStatus.Installed -> {
                launchingAppIdFlow.value = appId
            }
            is InstallStatus.Downloading -> {
                cancelDownload(appId)
            }
            is InstallStatus.NotInstalled, is InstallStatus.UpdateAvailable -> {
                val isUpdate = current.status is InstallStatus.UpdateAvailable
                startSimulatedDownload(current, isUpdate)
            }
        }
    }

    private fun startSimulatedDownload(target: StoreItemUi, isUpdate: Boolean) {
        val appId = target.item.id
        if (downloadJobs.containsKey(appId)) return

        downloadsFlow.update { it + (appId to DownloadProgress(0.05f, isUpdate)) }
        val stepDelay = if (target.item.sizeMb > 250) 110L else 85L

        val job = viewModelScope.launch {
            var progress = 0.05f
            while (progress < 1f) {
                delay(stepDelay)
                progress = (progress + 0.09f).coerceAtMost(1f)
                downloadsFlow.update { it + (appId to DownloadProgress(progress, isUpdate)) }
            }
            repository.markInstalled(
                appId = appId,
                versionCode = target.item.latestVersionCode,
                currentlyWishlisted = target.isWishlisted,
            )
            downloadsFlow.update { it - appId }
            downloadJobs.remove(appId)
            _messages.tryEmit(
                if (isUpdate) "${target.item.title} updated" else "${target.item.title} installed",
            )
        }
        downloadJobs[appId] = job
    }

    fun cancelDownload(appId: String) {
        downloadJobs.remove(appId)?.cancel()
        downloadsFlow.update { it - appId }
    }

    fun updateAll() {
        val pending = uiState.value.items.filter { it.status is InstallStatus.UpdateAvailable }
        pending.forEach { startSimulatedDownload(it, isUpdate = true) }
    }

    fun uninstall(appId: String) {
        val current = uiState.value.itemById(appId) ?: return
        cancelDownload(appId)
        viewModelScope.launch {
            repository.markUninstalled(appId, current.isWishlisted)
            _messages.tryEmit("${current.item.title} uninstalled")
        }
    }

    fun toggleWishlist(appId: String) {
        val current = uiState.value.itemById(appId) ?: return
        val newWishlisted = !current.isWishlisted
        val isInstalled = current.status is InstallStatus.Installed ||
            current.status is InstallStatus.UpdateAvailable ||
            (current.status is InstallStatus.Downloading && current.status.isUpdate)
        viewModelScope.launch {
            repository.toggleWishlist(
                appId = appId,
                currentInstalled = isInstalled,
                installedVersion = current.installedVersionCode,
                newWishlisted = newWishlisted,
            )
            _messages.tryEmit(
                if (newWishlisted) "Added to wishlist" else "Removed from wishlist",
            )
        }
    }

    fun submitReview(appId: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            repository.addReview(appId, rating, comment)
            _messages.tryEmit("Review posted")
        }
    }

    fun toggleReviewHelpful(review: ReviewItem) {
        viewModelScope.launch {
            repository.toggleHelpful(review)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
        if (query.isBlank()) {
            selectedCategoryFlow.value = null
        }
    }

    fun commitSearch(query: String) {
        val cleaned = query.trim()
        searchQueryFlow.value = cleaned
        if (cleaned.length >= 2) {
            viewModelScope.launch { repository.recordSearch(cleaned) }
        }
    }

    fun selectCategoryFilter(category: String?) {
        selectedCategoryFlow.value = category
        if (category != null) {
            searchQueryFlow.value = category
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { repository.removeSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun updateInstalledSort(sort: SortOption) {
        sortOptionFlow.value = sort
    }

    fun dismissLaunchDialog() {
        launchingAppIdFlow.value = null
    }

    fun openAppPreview(appId: String) {
        launchingAppIdFlow.value = appId
    }
}
