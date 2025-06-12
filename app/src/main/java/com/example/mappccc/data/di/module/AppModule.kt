package com.example.mappccc.data.di.module

import android.content.Context
import android.content.SharedPreferences
import com.example.mappccc.data.provider.ApiKeyProvider
import com.example.mappccc.data.provider.ApiKeyProviderImpl
import com.example.mappccc.utils.Constant
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(Constant.SHARED_PREFS_FILENAME, Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideApiKeyProvider(): ApiKeyProvider = ApiKeyProviderImpl()
}