package com.patrickmugenya.datacentermonitor

import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("metrics")
    fun getMetrics(): Call<ServerMetrics>

    @GET("history")
    fun getHistory(): Call<List<ServerMetrics>> // Notice the List<> wrapper
}