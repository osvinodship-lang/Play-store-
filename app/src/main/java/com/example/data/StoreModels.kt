package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class StoreType {
    GAME,
    APP,
}

enum class SortOption(val label: String) {
    NAME("Name"),
    SIZE("Size"),
    RATING("Rating"),
}

data class ScreenshotSpec(
    val title: String,
    val subtitle: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val icon: ImageVector,
    @DrawableRes val bannerRes: Int? = null,
)

data class StoreItem(
    val id: String,
    val title: String,
    val developer: String,
    val type: StoreType,
    val category: String,
    val shortTagline: String,
    val description: String,
    val whatsNew: String,
    val versionName: String,
    val latestVersionCode: Int,
    val sizeMb: Int,
    val rating: Float,
    val reviewCountLabel: String,
    val downloadsLabel: String,
    val ageRating: String,
    val hasInAppPurchases: Boolean,
    val containsAds: Boolean,
    val editorsChoice: Boolean,
    val kidsFriendly: Boolean,
    val iconStartColor: Color,
    val iconEndColor: Color,
    val iconVector: ImageVector,
    val accentTag: String? = null,
    @DrawableRes val heroBannerRes: Int? = null,
    val heroSubtitle: String? = null,
    val chartRank: Int,
    val starBreakdown: List<Float>, // 5-star down to 1-star ratios summing ~1f
    val tags: List<String>,
    val screenshots: List<ScreenshotSpec>,
    val updatedDateLabel: String,
)

data class ReviewItem(
    val id: Long,
    val appId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String,
    val helpfulCount: Int,
    val markedHelpful: Boolean,
    val isUserReview: Boolean,
)

sealed interface InstallStatus {
    data object NotInstalled : InstallStatus
    data class Downloading(val progress: Float, val isUpdate: Boolean = false) : InstallStatus
    data object Installed : InstallStatus
    data object UpdateAvailable : InstallStatus
}

data class StoreItemUi(
    val item: StoreItem,
    val status: InstallStatus,
    val isWishlisted: Boolean,
    val installedVersionCode: Int,
    val reviews: List<ReviewItem>,
    val effectiveRating: Float,
    val lastUpdatedMillis: Long,
)

data class CategoryTile(
    val name: String,
    val type: StoreType,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
)
