package com.base.repository.stories

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Local cache for the Story reel. Single-table, disposable cache (the source of truth is always
 * usage stats), so a schema bump just rebuilds it via destructive migration in the Hilt module.
 */
@Database(entities = [UsageStoryEntity::class], version = 1, exportSchema = false)
abstract class StoriesDatabase : RoomDatabase() {
    abstract fun storyDao(): UsageStoryDao
}
