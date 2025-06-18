package com.example.mappccc.data.di.module

import android.app.Application
import com.example.mappccc.BuildConfig
import com.example.mappccc.data.di.qualifier.AuthorizedHttpClient
import com.example.mappccc.data.di.qualifier.GoogleApiHttpClient
import com.example.mappccc.data.di.qualifier.GoogleApiRetrofit
import com.example.mappccc.data.di.qualifier.LoginHttpClient
import com.example.mappccc.data.di.qualifier.LoginRetrofit
import com.example.mappccc.data.di.qualifier.MainRetrofit
import com.example.mappccc.data.network.common.GoogleApiInterceptor
import com.example.mappccc.data.network.common.LoginInterceptor
import com.example.mappccc.data.network.common.NetworkInterceptor
import com.example.mappccc.data.network.common.ResultCallAdapterFactory
import com.example.mappccc.data.network.service.HomeService
import com.example.mappccc.data.network.service.LoginService
import com.example.mappccc.utils.NetworkConstants
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_AUTH_URL = NetworkConstants.BASE_URL
    private const val GOOGLE_MAPS_BASE_URL = NetworkConstants.GOOGLE_MAPS_BASE_URL
    private const val CACHE_SIZE_BYTES = 10 * 1024 * 1024L // 10 MB
    private const val TIMEOUT_SECONDS = 60L

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder().create()
    }

    @Provides
    @Singleton
    fun provideCache(application: Application): Cache {
        val cacheSize = CACHE_SIZE_BYTES
        return Cache(application.cacheDir, cacheSize)
    }

    @Provides
    @Singleton
    @LoginHttpClient
    fun provideLoginOkHttpClient(
        cache: Cache,
        loginInterceptor: LoginInterceptor,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .cache(cache)
            .addInterceptor(loginInterceptor)

        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor()
            loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    @Provides
    @Singleton
    @AuthorizedHttpClient
    fun provideAuthorizedOkHttpClient(
        cache: Cache,
        networkInterceptor: NetworkInterceptor,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .cache(cache)
            .addInterceptor(networkInterceptor)

        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor()
            loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    @Provides
    @Singleton
    @GoogleApiHttpClient
    fun provideGoogleHttpClient(
        cache: Cache,
        googleApiInterceptor: GoogleApiInterceptor,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .cache(cache)
            .addInterceptor(googleApiInterceptor)

        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor()
            loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    @Provides
    @Singleton
    @MainRetrofit
    fun provideMainRetrofit(
        @AuthorizedHttpClient httpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .client(httpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .baseUrl(BASE_AUTH_URL)
            .build()
    }

    @Provides
    @Singleton
    @LoginRetrofit
    fun provideLoginRetrofit(
        @LoginHttpClient httpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .client(httpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .baseUrl(BASE_AUTH_URL)
            .build()
    }

    @Provides
    @Singleton
    @GoogleApiRetrofit
    fun provideGoogleApiRetrofit(
        @GoogleApiHttpClient httpClient: OkHttpClient,
        gson: Gson,
    ): Retrofit {
        return Retrofit.Builder()
            .client(httpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .addCallAdapterFactory(ResultCallAdapterFactory())
            .baseUrl(GOOGLE_MAPS_BASE_URL)
            .build()
    }

    @Provides
    @Singleton
    fun provideHomeService(@MainRetrofit retrofit: Retrofit): HomeService =
        retrofit.create(HomeService::class.java)

    @Provides
    @Singleton
    fun provideLoginService(@LoginRetrofit retrofit: Retrofit): LoginService =
        retrofit.create(LoginService::class.java)
}