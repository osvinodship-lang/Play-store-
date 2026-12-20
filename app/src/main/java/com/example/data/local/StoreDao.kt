package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {

    @Query("SELECT * FROM app_records")
    fun observeAllRecords(): Flow<List<AppRecordEntity>>

    @Query("SELECT COUNT(*) FROM app_records")
    suspend fun countRecords(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: AppRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecordsIfMissing(records: List<AppRecordEntity>)

    @Query("SELECT * FROM user_reviews ORDER BY isUserReview DESC, createdAtMillis DESC")
    fun observeAllReviews(): Flow<List<UserReviewEntity>>

    @Query("SELECT COUNT(*) FROM user_reviews")
    suspend fun countReviews(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: UserReviewEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReviews(reviews: List<UserReviewEntity>)

    @Query("UPDATE user_reviews SET helpfulCount = :count, markedHelpful = :marked WHERE id = :reviewId")
    suspend fun updateReviewHelpful(reviewId: Long, count: Int, marked: Boolean)

    @Query("SELECT * FROM search_history ORDER BY timestampMillis DESC LIMIT 8")
    fun observeRecentSearches(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearch(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearch(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearches()
}
