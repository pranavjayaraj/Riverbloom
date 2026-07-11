package com.base.repository.data

import com.base.model.domain.GreetingRepository
import com.base.model.domain.SoundController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds the data-layer implementations to their domain interfaces. */
@Module
@InstallIn(SingletonComponent::class)
abstract class GreetingModule {

    @Binds
    @Singleton
    abstract fun bindGreetingRepository(impl: GreetingRepositoryImpl): GreetingRepository

    @Binds
    @Singleton
    abstract fun bindSoundController(impl: AndroidSoundController): SoundController
}
