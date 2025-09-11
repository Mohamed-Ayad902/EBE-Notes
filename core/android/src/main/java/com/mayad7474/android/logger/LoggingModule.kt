package com.mayad7474.android.logger

import com.mayad7474.core.logger.AppLogger
import com.mayad7474.core.logger.ILogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LoggingModule {

    @Provides
    @Singleton
    fun provideLogger(): ILogger {
        val androidLogger = AndroidLogger()
        AppLogger.install(androidLogger)
        return androidLogger
    }
}
