package com.example.mobile_trabalho1.data.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.mobile_trabalho1.data.db.DBHelper
import com.example.mobile_trabalho1.model.CurrencyBalance

class WalletDAO(context: Context) {

    private val dbHelper = DBHelper(context)

    fun getAllBalances(): List<CurrencyBalance> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DBHelper.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            null
        )
        val balanceList = mutableListOf<CurrencyBalance>()
        while (cursor.moveToNext()) {
            val code = cursor.getString(cursor.getColumnIndexOrThrow("code"))
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val symbol = cursor.getString(cursor.getColumnIndexOrThrow("symbol"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            balanceList.add(CurrencyBalance(code, name, symbol, amount))
        }
        cursor.close()
        db.close()
        return balanceList
    }

    fun getBalanceByCode(code: String): CurrencyBalance? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DBHelper.TABLE_NAME,
            null,
            "code=?",
            arrayOf(code),
            null,
            null,
            null
        )
        var currencyBalance: CurrencyBalance? = null
        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val symbol = cursor.getString(cursor.getColumnIndexOrThrow("symbol"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            currencyBalance = CurrencyBalance(code, name, symbol, amount)
        }
        cursor.close()
        db.close()
        return currencyBalance
    }

    fun updateBalance(code: String, newAmount: Double): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("amount", newAmount)
        }
        val rowsAffected = db.update(
            DBHelper.TABLE_NAME,
            values,
            "code=?",
            arrayOf(code)
        )
        db.close()
        return rowsAffected
    }

    fun addAmount(code: String, delta: Double): Int {
        val current = getBalanceByCode(code)?.amount ?: 0.0
        return updateBalance(code, current + delta)
    }
}
