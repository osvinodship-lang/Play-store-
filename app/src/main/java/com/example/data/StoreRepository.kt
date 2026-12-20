package com.example.data

import com.example.data.local.AppRecordEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.local.StoreDao
import com.example.data.local.UserReviewEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StoreRepository(private val dao: StoreDao) {

    val recordsFlow: Flow<Map<String, AppRecordEntity>> =
        dao.observeAllRecords().map { list -> list.associateBy { it.appId } }

    val reviewsFlow: Flow<Map<String, List<ReviewItem>>> =
        dao.observeAllReviews().map { entities ->
            entities.map { entity ->
                ReviewItem(
                    id = entity.id,
                    appId = entity.appId,
                    authorName = entity.authorName,
                    rating = entity.rating,
                    comment = entity.comment,
                    dateLabel = entity.dateLabel,
                    helpfulCount = entity.helpfulCount,
                    markedHelpful = entity.markedHelpful,
                    isUserReview = entity.isUserReview,
                )
            }.groupBy { it.appId }
        }

    val recentSearchesFlow: Flow<List<String>> =
        dao.observeRecentSearches().map { entries -> entries.map { it.query } }

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (dao.countRecords() == 0) {
            val seedRecords = listOf(
                // Pre-installed apps with updates waiting so Manage screen feels alive immediately
                AppRecordEntity("app_daylight_notes", isInstalled = true, installedVersionCode = 538, isWishlisted = true, lastUpdatedMillis = now - 86_400_000L * 4),
                AppRecordEntity("game_rooftop_bloom", isInstalled = true, installedVersionCode = 185, isWishlisted = false, lastUpdatedMillis = now - 86_400_000L * 7),
                AppRecordEntity("app_weather_skyline", isInstalled = true, installedVersionCode = 320, isWishlisted = false, lastUpdatedMillis = now - 86_400_000L * 9),
                // Up-to-date installed apps
                AppRecordEntity("app_soundwave_casts", isInstalled = true, installedVersionCode = 408, isWishlisted = false, lastUpdatedMillis = now - 86_400_000L * 2),
                AppRecordEntity("app_focus_pomodoro", isInstalled = true, installedVersionCode = 304, isWishlisted = false, lastUpdatedMillis = now - 86_400_000L * 1),
                // Wishlisted items for discovery later
                AppRecordEntity("game_skyward_drift", isInstalled = false, installedVersionCode = 0, isWishlisted = true, lastUpdatedMillis = now - 86_400_000L * 3),
                AppRecordEntity("app_lumen_cam", isInstalled = false, installedVersionCode = 0, isWishlisted = true, lastUpdatedMillis = now - 86_400_000L * 5),
            )
            dao.insertRecordsIfMissing(seedRecords)
        }

        if (dao.countReviews() == 0) {
            val seedReviews = listOf(
                UserReviewEntity(appId = "game_skyward_drift", authorName = "Maya Patel", rating = 5, comment = "The new Emerald Spire islands look incredible at sunset. Controls feel super responsive and offline play works seamlessly on flights.", dateLabel = "Dec 15", helpfulCount = 142, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 24),
                UserReviewEntity(appId = "game_skyward_drift", authorName = "Jordan Brooks", rating = 5, comment = "Rare mobile adventure game that actually respects your time. No intrusive popups, gorgeous art direction, and fun airship upgrades.", dateLabel = "Dec 12", helpfulCount = 87, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 72),
                UserReviewEntity(appId = "game_rooftop_bloom", authorName = "Hana Sato", rating = 5, comment = "My favorite evening wind-down game. The lantern festival puzzles strike a lovely balance between cozy and clever.", dateLabel = "Dec 13", helpfulCount = 64, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 40),
                UserReviewEntity(appId = "game_rooftop_bloom", authorName = "Liam O'Connor", rating = 4, comment = "Charming soundtrack and crisp diorama visuals. Would love a sandbox terrace decorator next!", dateLabel = "Dec 10", helpfulCount = 29, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 110),
                UserReviewEntity(appId = "app_daylight_notes", authorName = "Elena Torres", rating = 5, comment = "Cleanest outline notes app on Android. Instant search and crisp typography keep me organized without clutter.", dateLabel = "Dec 16", helpfulCount = 215, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 12),
                UserReviewEntity(appId = "app_daylight_notes", authorName = "Devon Kim", rating = 5, comment = "Split view on my tablet completely changed how I plan my week. Fast, lightweight, and reliable.", dateLabel = "Dec 11", helpfulCount = 73, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 80),
                UserReviewEntity(appId = "app_stride_calm", authorName = "Priya Nair", rating = 5, comment = "Short morning flows are easy to actually stick with. I love the gentle streak rings instead of noisy alerts.", dateLabel = "Dec 14", helpfulCount = 58, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 30),
                UserReviewEntity(appId = "app_lumen_cam", authorName = "Noah Lind", rating = 5, comment = "Coastal 400 preset produces warm natural colors without over-sharpening. Shutter feels snappy.", dateLabel = "Dec 9", helpfulCount = 91, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 130),
                UserReviewEntity(appId = "app_soundwave_casts", authorName = "Samira Ali", rating = 4, comment = "Silence trimming alone saved me hours this month. Topic shelves make finding new shows effortless.", dateLabel = "Dec 6", helpfulCount = 41, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 200),
                UserReviewEntity(appId = "app_pennywise_budget", authorName = "Chris Meyer", rating = 5, comment = "Visual envelopes make monthly budgeting stress-free. Took 2 minutes to set up.", dateLabel = "Dec 10", helpfulCount = 54, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 100),
                UserReviewEntity(appId = "app_weather_skyline", authorName = "Grace Lin", rating = 5, comment = "The hourly rain timeline is spot-on and the clean widgets match my home screen nicely.", dateLabel = "Dec 8", helpfulCount = 67, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 160),
                UserReviewEntity(appId = "app_focus_pomodoro", authorName = "Tariq Hasan", rating = 5, comment = "Rain and forest layers make deep study sessions feel effortless. Best minimal timer I have tried.", dateLabel = "Dec 15", helpfulCount = 38, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 20),
                UserReviewEntity(appId = "game_orbit_runner", authorName = "Chloe Bennett", rating = 4, comment = "Super addictive one-thumb gravity racing. Weekly leagues keep me coming back every morning.", dateLabel = "Dec 7", helpfulCount = 49, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 190),
                UserReviewEntity(appId = "game_moss_tactics", authorName = "Lucas Grant", rating = 5, comment = "Deep hex tactics without overwhelming menus. Map builder adds endless replayability.", dateLabel = "Dec 4", helpfulCount = 72, markedHelpful = false, isUserReview = false, createdAtMillis = now - 1000L * 60 * 60 * 260),
            )
            dao.insertReviews(seedReviews)
        }
    }

    suspend fun markInstalled(appId: String, versionCode: Int, currentlyWishlisted: Boolean) {
        dao.upsertRecord(
            AppRecordEntity(
                appId = appId,
                isInstalled = true,
                installedVersionCode = versionCode,
                isWishlisted = currentlyWishlisted,
                lastUpdatedMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun markUninstalled(appId: String, currentlyWishlisted: Boolean) {
        dao.upsertRecord(
            AppRecordEntity(
                appId = appId,
                isInstalled = false,
                installedVersionCode = 0,
                isWishlisted = currentlyWishlisted,
                lastUpdatedMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleWishlist(appId: String, currentInstalled: Boolean, installedVersion: Int, newWishlisted: Boolean) {
        dao.upsertRecord(
            AppRecordEntity(
                appId = appId,
                isInstalled = currentInstalled,
                installedVersionCode = installedVersion,
                isWishlisted = newWishlisted,
                lastUpdatedMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun addReview(appId: String, rating: Int, comment: String) {
        val dateLabel = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())
        dao.insertReview(
            UserReviewEntity(
                appId = appId,
                authorName = "You",
                rating = rating.coerceIn(1, 5),
                comment = comment.trim(),
                dateLabel = dateLabel,
                helpfulCount = 0,
                markedHelpful = false,
                isUserReview = true,
                createdAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleHelpful(review: ReviewItem) {
        val newMarked = !review.markedHelpful
        val newCount = (review.helpfulCount + if (newMarked) 1 else -1).coerceAtLeast(0)
        dao.updateReviewHelpful(review.id, newCount, newMarked)
    }

    suspend fun recordSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            dao.upsertSearch(SearchHistoryEntity(trimmed, System.currentTimeMillis()))
        }
    }

    suspend fun removeSearch(query: String) {
        dao.deleteSearch(query)
    }

    suspend fun clearSearchHistory() {
        dao.clearSearches()
    }
}
