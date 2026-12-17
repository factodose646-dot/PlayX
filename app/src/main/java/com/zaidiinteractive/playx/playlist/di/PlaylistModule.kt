package com.zaidiinteractive.playx.playlist.di

import android.content.Context
import androidx.room.Room
import com.zaidiinteractive.playx.playlist.DefaultQueueManager
import com.zaidiinteractive.playx.playlist.PlayXDatabase
import com.zaidiinteractive.playx.playlist.PlaylistDao
import com.zaidiinteractive.playx.playlist.PlaylistRepository
import com.zaidiinteractive.playx.playlist.QueueManagerContract
import com.zaidiinteractive.playx.playlist.RoomPlaylistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlaylistDatabaseModule {

    @Provides
    @Singleton
    fun providePlayXDatabase(
        @ApplicationContext context: Context
    ): PlayXDatabase = Room.databaseBuilder(
        context,
        PlayXDatabase::class.java,
        "playx_library.db"
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun providePlaylistDao(database: PlayXDatabase): PlaylistDao =
        database.playlistDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaylistBindingsModule {

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: RoomPlaylistRepository
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindQueueManager(
        impl: DefaultQueueManager
    ): QueueManagerContract
}
