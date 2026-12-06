package com.example.mobile_trabalho1.api

import com.example.mobile_trabalho1.model.QuotesResponse
import retrofit2.http.GET

interface AwesomeApi {

    @GET("json/last/USD-BRL,EUR-BRL,BTC-BRL,ETH-BRL")
    suspend fun getQuotes(): QuotesResponse
}
