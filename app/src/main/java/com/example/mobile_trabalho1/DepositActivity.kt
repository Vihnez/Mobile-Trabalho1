package com.example.mobile_trabalho1

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mobile_trabalho1.data.dao.WalletDAO

class DepositActivity : AppCompatActivity() {

    private lateinit var walletDAO: WalletDAO
    private lateinit var etDepositAmount: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deposit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        walletDAO = WalletDAO(this)
        etDepositAmount = findViewById(R.id.etDepositAmount)

        val btnConfirmDeposit = findViewById<Button>(R.id.btnConfirmDeposit)
        val btnBack = findViewById<Button>(R.id.btnBackDeposit)

        btnConfirmDeposit.setOnClickListener {
            confirmDeposit()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun confirmDeposit() {
        val text = etDepositAmount.text.toString().trim().replace(",", ".")
        val amount = text.toDoubleOrNull()

        if (amount == null || amount <= 0.0) {
            Toast.makeText(
                this,
                "Informe um valor válido maior que zero.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        walletDAO.addAmount("BRL", amount)

        Toast.makeText(
            this,
            "Depósito de R$ %.2f realizado com sucesso!".format(amount),
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
