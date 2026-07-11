package com.base.repository.stories

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Room access for the cached Story queue, ordered oldest → newest by date. */
@Dao
interface UsageStoryDao {
    @Query("SELECT * FROM usage_stories ORDER BY dateString ASC")
    fun getAllStoriesFlow(): Flow<List<UsageStoryEntity>>

    @Query("SELECT * FROM usage_stories ORDER BY dateString ASC")
    suspend fun getAllStories(): List<UsageStoryEntity>

    @Query("SELECT * FROM usage_stories WHERE dateString = :dateString LIMIT 1")
    suspend fun getStoryByDate(dateString: String): UsageStoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(story: UsageStoryEntity)

    @Query("DELETE FROM usage_stories WHERE dateString = :dateString")
    suspend fun deleteByDate(dateString: String)

    @Query("DELETE FROM usage_stories")
    suspend fun clear()
}
