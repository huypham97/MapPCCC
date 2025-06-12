package com.example.mappccc.data.network.common

import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class GoogleApiInterceptor @Inject constructor(
    private val connectionHelper: ConnectionHelper,
) : Interceptor {

    @Throws(NoConnectivityException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!connectionHelper.isNetworkAvailable()) {
            throw NoConnectivityException()
        }

        val request = chain.request()
        val url = request.url.toString()
        Logger.d(TAG, "Google API Request URL: $url")

        return chain.proceed(chain.request())
    }
}