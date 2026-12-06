package com.example.mobile_trabalho1.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "wallet.db"
        const val DATABASE_VERSION = 1
        const val TABLE_NAME = "balances"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                code TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                symbol TEXT NOT NULL,
                amount REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)

        insertInitialCurrency(db, "BRL", "Real", "R$", 0.0)
        insertInitialCurrency(db, "USD", "Dólar", "$", 0.0)
        insertInitialCurrency(db, "EUR", "Euro", "€", 0.0)
        insertInitialCurrency(db, "BTC", "Bitcoin", "BTC", 0.0)
        insertInitialCurrency(db, "ETH", "Ethereum", "ETH", 0.0)
    }

    private fun insertInitialCurrency(
        db: SQLiteDatabase,
        code: String,
        name: String,
        symbol: String,
        amount: Double
    ) {
        val values = ContentValues().apply {
            put("code", code)
            put("name", name)
            put("symbol", symbol)
            put("amount", amount)
        }
        db.insert(TABLE_NAME, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
