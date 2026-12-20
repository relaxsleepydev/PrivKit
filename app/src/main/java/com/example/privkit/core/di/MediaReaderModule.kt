package com.example.privkit.core.di

import android.content.Context
import com.example.privkit.feature_media_cleanup.platform.ContentResolverMediaReader
import com.example.privkit.feature_media_cleanup.platform.MediaReader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class MediaReaderModule {
    @Provides
    @Singleton
    fun provideMediaReader(@ApplicationContext context: Context): MediaReader = ContentResolverMediaReader(context)

}