package com.example.mappccc.data.network.common

import com.example.mappccc.data.local.prefs.DataPreferences
import com.example.mappccc.data.network.annotation.NoAuth
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import javax.inject.Inject

class NetworkInterceptor @Inject constructor(
    private val connectionHelper: ConnectionHelper,
    private val dataPreferences: DataPreferences,
) : Interceptor {

    @Throws(NoConnectivityException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!connectionHelper.isNetworkAvailable()) {
            throw NoConnectivityException()
        }
        val originalRequest = chain.request()
        val modifiedRequest = buildNewRequestWithHeaders(originalRequest)
        return chain.proceed(modifiedRequest)
    }

    private fun buildNewRequestWithHeaders(request: Request): Request {
        return request.newBuilder().apply {
            val invocation = request.tag(Invocation::class.java)
            val hasNoAuth = invocation?.method()?.isAnnotationPresent(NoAuth::class.java) == true
            if (!hasNoAuth) {
                addAuthorizationHeader(this)
            }
        }.build()
    }

    private fun addAuthorizationHeader(builder: Request.Builder): Request.Builder {
        val token = dataPreferences.accessToken
        return if (!token.isNullOrEmpty()) {
            builder.addHeader("Authorization", "Bearer $token")
        } else {
            builder
        }
    }

}