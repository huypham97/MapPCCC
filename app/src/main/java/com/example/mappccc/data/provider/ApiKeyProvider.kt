package com.example.mappccc.data.provider

import com.example.mappccc.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

interface ApiKeyProvider {
    fun getGoogleMapsApiKey(): String
}

@Singleton
class ApiKeyProviderImpl @Inject constructor() : ApiKeyProvider {
    override fun getGoogleMapsApiKey(): String {
        return BuildConfig.API_KEY
    }
}