package com.example.mobile_trabalho1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mobile_trabalho1.data.dao.WalletDAO

class MainActivity : AppCompatActivity() {

    private lateinit var walletDAO: WalletDAO
    private lateinit var tvBalanceBrl: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        walletDAO = WalletDAO(this)
        tvBalanceBrl = findViewById(R.id.tvBalanceBrl)

        val btnDeposit = findViewById<Button>(R.id.btnDeposit)
        val btnListResources = findViewById<Button>(R.id.btnListResources)
        val btnConvert = findViewById<Button>(R.id.btnConvert)

        btnDeposit.setOnClickListener {
            val intent = Intent(this, DepositActivity::class.java)
            startActivity(intent)
        }

        btnListResources.setOnClickListener {
            val intent = Intent(this, ListResourcesActivity::class.java)
            startActivity(intent)
        }

        btnConvert.setOnClickListener {
            val intent = Intent(this, ConvertActivity::class.java)
            startActivity(intent)
        }

        loadBrlBalance()
    }

    override fun onResume() {
        super.onResume()
        loadBrlBalance()
    }

    private fun loadBrlBalance() {
        val brlBalance = walletDAO.getBalanceByCode("BRL")
        val amount = brlBalance?.amount ?: 0.0
        tvBalanceBrl.text = "R$ %.2f".format(amount)
    }
}
