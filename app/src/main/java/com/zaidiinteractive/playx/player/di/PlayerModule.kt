package com.zaidiinteractive.playx.player.di

import com.zaidiinteractive.playx.video.DefaultVideoSessionContract
import com.zaidiinteractive.playx.video.VideoSessionContract
import com.zaidiinteractive.playx.audio.AudioSessionContract
import com.zaidiinteractive.playx.audio.DefaultAudioSessionContract
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlayerModule {

    @Binds
    @Singleton
    abstract fun bindVideoSessionContract(
        impl: DefaultVideoSessionContract
    ): VideoSessionContract

    @Binds
    @Singleton
    abstract fun bindAudioSessionContract(
        impl: DefaultAudioSessionContract
    ): AudioSessionContract
}
