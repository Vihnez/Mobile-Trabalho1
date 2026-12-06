package com.example.mobile_trabalho1

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mobile_trabalho1.api.AwesomeApi
import com.example.mobile_trabalho1.data.dao.WalletDAO
import com.example.mobile_trabalho1.model.CurrencyBalance
import com.example.mobile_trabalho1.model.QuotesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ConvertActivity : AppCompatActivity() {

    private lateinit var walletDAO: WalletDAO
    private lateinit var awesomeApi: AwesomeApi
    private lateinit var balances: List<CurrencyBalance>

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var etConvertAmount: EditText
    private lateinit var btnDoConvert: Button
    private lateinit var progressBarConvert: ProgressBar
    private lateinit var tvConvertResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_convert)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        walletDAO = WalletDAO(this)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://economia.awesomeapi.com.br/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        awesomeApi = retrofit.create(AwesomeApi::class.java)

        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        etConvertAmount = findViewById(R.id.etConvertAmount)
        btnDoConvert = findViewById(R.id.btnDoConvert)
        progressBarConvert = findViewById(R.id.progressBarConvert)
        tvConvertResult = findViewById(R.id.tvConvertResult)

        setupSpinners()

        btnDoConvert.setOnClickListener {
            convertCurrency()
        }

        val btnBack = findViewById<Button>(R.id.btnBackConvert)
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupSpinners() {
        balances = walletDAO.getAllBalances()
        val currencyNames = balances.map { "${it.name} (${it.code})" }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencyNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        if (balances.size > 1) {
            spinnerTo.setSelection(1)
        }
    }

    private fun convertCurrency() {
        val text = etConvertAmount.text.toString().trim().replace(",", ".")
        val amount = text.toDoubleOrNull()

        if (amount == null || amount <= 0.0) {
            Toast.makeText(
                this,
                "Informe um valor válido maior que zero.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val fromCurrency = balances[spinnerFrom.selectedItemPosition]
        val toCurrency = balances[spinnerTo.selectedItemPosition]

        if (fromCurrency.code == toCurrency.code) {
            Toast.makeText(
                this,
                "Escolha moedas diferentes para conversão.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val currentFromBalance = walletDAO.getBalanceByCode(fromCurrency.code)?.amount ?: 0.0
        if (amount > currentFromBalance) {
            val formattedBalance = formatCurrency(fromCurrency.code, fromCurrency.symbol, currentFromBalance)
            tvConvertResult.text = "Saldo insuficiente em ${fromCurrency.name} (disponível: $formattedBalance)."
            Toast.makeText(
                this,
                "Saldo insuficiente na moeda de origem!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                showLoading()

                val quotes = withContext(Dispatchers.IO) {
                    awesomeApi.getQuotes()
                }

                val convertedAmount = calculateConversion(amount, fromCurrency.code, toCurrency.code, quotes)

                walletDAO.addAmount(fromCurrency.code, -amount)
                walletDAO.addAmount(toCurrency.code, convertedAmount)

                val formattedResult = formatCurrency(toCurrency.code, toCurrency.symbol, convertedAmount)
                tvConvertResult.text = "Valor convertido: $formattedResult"

                Toast.makeText(
                    this@ConvertActivity,
                    "Conversão realizada com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Log.e("ConvertActivity", "Erro ao consultar cotação na Awesome API", e)
                tvConvertResult.text = "Erro ao consultar cotação. Verifique sua conexão com a internet."
                Toast.makeText(
                    this@ConvertActivity,
                    "Erro ao realizar conversão.",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                hideLoading()
            }
        }
    }

    private fun calculateConversion(
        amount: Double,
        fromCode: String,
        toCode: String,
        quotes: QuotesResponse
    ): Double {
        val fromRateToBrl = getRateToBrl(fromCode, quotes)
        val toRateToBrl = getRateToBrl(toCode, quotes)

        val amountInBrl = amount * fromRateToBrl
        return amountInBrl / toRateToBrl
    }

    private fun getRateToBrl(code: String, quotes: QuotesResponse): Double {
        return when (code) {
            "USD" -> quotes.usdBrl.bid.toDouble()
            "EUR" -> quotes.eurBrl.bid.toDouble()
            "BTC" -> quotes.btcBrl.bid.toDouble()
            "ETH" -> quotes.ethBrl.bid.toDouble()
            else -> 1.0
        }
    }

    private fun formatCurrency(code: String, symbol: String, value: Double): String {
        return if (code == "BTC" || code == "ETH") {
            "%.6f %s".format(value, symbol)
        } else {
            "%s %.2f".format(symbol, value)
        }
    }

    private fun showLoading() {
        progressBarConvert.visibility = View.VISIBLE
        tvConvertResult.visibility = View.GONE
        btnDoConvert.isEnabled = false
    }

    private fun hideLoading() {
        progressBarConvert.visibility = View.GONE
        tvConvertResult.visibility = View.VISIBLE
        btnDoConvert.isEnabled = true
    }
}
