package com.example.mappccc.data.network.common

import com.example.mappccc.utils.NetworkConstants
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject

class NetworkInterceptor @Inject constructor(
    private val connectionHelper: ConnectionHelper,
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
            // To add User-Agent header:
            // addHeader("User-Agent", Constant.USER_AGENT_STRING)
            addRefererHeader(this)
        }.build()
    }

    private fun addUserAgentHeader(builder: Request.Builder): Request.Builder {
        return builder.addHeader(
            "User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:84.0) Gecko/20100101 Firefox/84.0"
        )
    }

    private fun addRefererHeader(builder: Request.Builder): Request.Builder {
        return builder.addHeader(
            "Referer",
            NetworkConstants.BASE_URL
        )
    }

}