package com.mochizou.spxtracker

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitProvider {

    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder().addInterceptor(logger).build()

    private val retrofit =
        Retrofit.Builder().baseUrl("https://spx.vn/").client(client).addConverterFactory(
                GsonConverterFactory.create()
            ).build()

    val api: SpxApi = retrofit.create(SpxApi::class.java)
}