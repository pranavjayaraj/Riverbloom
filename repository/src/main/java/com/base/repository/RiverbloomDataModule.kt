package com.base.repository

import com.base.model.domain.NotificationAccessController
import com.base.model.domain.NotificationSignalSource
import com.base.model.domain.ReflectionEngine
import com.base.model.domain.SettingsRepository
import com.base.model.domain.StoriesRepository
import com.base.model.domain.UsageAccessController
import com.base.model.domain.UsageRepository
import com.base.repository.access.NotificationAccessControllerImpl
import com.base.repository.access.UsageAccessControllerImpl
import com.base.repository.notifications.NotificationSignalSourceImpl
import com.base.repository.reflection.GenerativeReflectionEngine
import com.base.repository.settings.SettingsRepositoryImpl
import com.base.repository.stories.StoriesRepositoryImpl
import com.base.repository.usage.UsageRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds Riverbloom's data-layer implementations to their domain interfaces. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RiverbloomDataModule {

    @Binds
    @Singleton
    abstract fun bindUsageRepository(impl: UsageRepositoryImpl): UsageRepository

    @Binds
    @Singleton
    abstract fun bindReflectionEngine(impl: GenerativeReflectionEngine): ReflectionEngine

    @Binds
    @Singleton
    abstract fun bindStoriesRepository(impl: StoriesRepositoryImpl): StoriesRepository

    @Binds
    @Singleton
    abstract fun bindNotificationSignalSource(impl: NotificationSignalSourceImpl): NotificationSignalSource

    @Binds
    @Singleton
    abstract fun bindUsageAccessController(impl: UsageAccessControllerImpl): UsageAccessController

    @Binds
    @Singleton
    abstract fun bindNotificationAccessController(impl: NotificationAccessControllerImpl): NotificationAccessController

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
