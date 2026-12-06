package com.example.mobile_trabalho1.model

import com.google.gson.annotations.SerializedName

data class CurrencyQuote(
    val code: String,
    val codein: String,
    val name: String,
    val bid: String
)

data class QuotesResponse(
    @SerializedName("USDBRL")
    val usdBrl: CurrencyQuote,
    @SerializedName("EURBRL")
    val eurBrl: CurrencyQuote,
    @SerializedName("BTCBRL")
    val btcBrl: CurrencyQuote,
    @SerializedName("ETHBRL")
    val ethBrl: CurrencyQuote
)
