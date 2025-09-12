package com.mayad7474.data.di

import android.content.Context
import com.mayad7474.data.utils.ImageStorageManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object InfraModule {

    @Provides
    @Singleton
    fun provideImageStorageManager(@ApplicationContext appContext: Context): ImageStorageManager =
        ImageStorageManager(appContext, "${appContext.packageName}.fileprovider")


    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
