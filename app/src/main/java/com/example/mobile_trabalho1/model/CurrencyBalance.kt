package com.example.mobile_trabalho1.model

data class CurrencyBalance(
    val code: String,
    val name: String,
    val symbol: String,
    val amount: Double
) {
    fun formattedAmount(value: Double = amount): String {
        return if (code == "BTC" || code == "ETH") {
            "%.6f %s".format(value, symbol)
        } else {
            "%s %.2f".format(symbol, value)
        }
    }
}
