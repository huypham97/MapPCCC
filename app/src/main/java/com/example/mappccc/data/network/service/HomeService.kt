package com.example.mappccc.data.network.service

import com.example.mappccc.utils.Constant
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface HomeService {

    @Headers("Content-Type: text/html")
    @GET("hot")
    suspend fun popularMangaRequest(@Query("page") page: String): String
}