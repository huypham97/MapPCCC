package com.example.mappccc.data.network.common

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject

class LoginInterceptor @Inject constructor(
    private val connectionHelper: ConnectionHelper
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
            addHeader("Content-Type", "application/json")
            addHeader("accept", "*/*")
        }.build()
    }
}