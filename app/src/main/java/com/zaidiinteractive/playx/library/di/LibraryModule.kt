package com.zaidiinteractive.playx.library.di

import com.zaidiinteractive.playx.library.DefaultLibraryRepository
import com.zaidiinteractive.playx.library.LibraryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LibraryModule {

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(
        impl: DefaultLibraryRepository
    ): LibraryRepository
}
