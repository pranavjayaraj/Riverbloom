package com.base.repository.stories

import android.content.Context
import androidx.room.Room
import com.base.repository.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Provides the Story Highlights cache (Room) and the Gemini-backed [NanoBananaClient]. */
@Module
@InstallIn(SingletonComponent::class)
object StoriesModule {

    @Provides
    @Singleton
    fun provideStoriesDatabase(@ApplicationContext context: Context): StoriesDatabase =
        Room.databaseBuilder(context, StoriesDatabase::class.java, "riverbloom_stories.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideStoryDao(database: StoriesDatabase): UsageStoryDao = database.storyDao()

    @Provides
    @Singleton
    fun provideNanoBananaClient(): NanoBananaClient = NanoBananaClient(BuildConfig.GEMINI_API_KEY)
}
