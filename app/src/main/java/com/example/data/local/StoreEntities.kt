package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_records")
data class AppRecordEntity(
    @PrimaryKey val appId: String,
    val isInstalled: Boolean,
    val installedVersionCode: Int,
    val isWishlisted: Boolean,
    val lastUpdatedMillis: Long,
)

@Entity(tableName = "user_reviews")
data class UserReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String,
    val helpfulCount: Int,
    val markedHelpful: Boolean,
    val isUserReview: Boolean,
    val createdAtMillis: Long,
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestampMillis: Long,
)
