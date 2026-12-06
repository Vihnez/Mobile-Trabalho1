package com.example.mobile_trabalho1

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_trabalho1.adapter.ResourceAdapter
import com.example.mobile_trabalho1.data.dao.WalletDAO

class ListResourcesActivity : AppCompatActivity() {

    private lateinit var walletDAO: WalletDAO
    private lateinit var rvResources: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_resources)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        walletDAO = WalletDAO(this)
        rvResources = findViewById(R.id.rvResources)

        val balances = walletDAO.getAllBalances()

        rvResources.adapter = ResourceAdapter(balances, this) { resource ->
            Toast.makeText(
                this,
                "${resource.name}: ${resource.formattedAmount()}",
                Toast.LENGTH_SHORT
            ).show()
        }
        rvResources.layoutManager = LinearLayoutManager(this)
        rvResources.setHasFixedSize(true)
        rvResources.addItemDecoration(
            DividerItemDecoration(this, LinearLayoutManager.VERTICAL)
        )

        val btnBack = findViewById<Button>(R.id.btnBackList)
        btnBack.setOnClickListener {
            finish()
        }
    }
}
