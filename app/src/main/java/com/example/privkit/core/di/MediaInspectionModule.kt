package com.example.privkit.core.di

import android.content.Context
import com.example.privkit.feature_media_cleanup.platform.ExifImageMetaDataInspector
import com.example.privkit.feature_media_cleanup.platform.ImageMetaDataInspector
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class MetaDataInspectorModule {
    @Provides
    @Singleton
    fun provideImageMetaDataInspector(
        @ApplicationContext context: Context
    ): ImageMetaDataInspector = ExifImageMetaDataInspector(context)
}