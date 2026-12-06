package com.example.mobile_trabalho1.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_trabalho1.R
import com.example.mobile_trabalho1.model.CurrencyBalance

class ResourceAdapter(
    private val resources: List<CurrencyBalance>,
    private val context: Context,
    private val click: (CurrencyBalance) -> Unit
) : RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder>() {

    inner class ResourceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCurrencyName: TextView = itemView.findViewById(R.id.tvCurrencyName)
        val tvCurrencyValue: TextView = itemView.findViewById(R.id.tvCurrencyValue)

        fun bind(resource: CurrencyBalance) {
            tvCurrencyName.text = "${resource.name} (${resource.code})"
            tvCurrencyValue.text = formatAmount(resource)
            itemView.setOnClickListener { click(resource) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResourceViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_resource, parent, false)
        return ResourceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResourceViewHolder, position: Int) {
        holder.bind(resources[position])
    }

    override fun getItemCount(): Int {
        return resources.size
    }

    private fun formatAmount(resource: CurrencyBalance): String {
        return if (resource.code == "BTC" || resource.code == "ETH") {
            "%.6f %s".format(resource.amount, resource.symbol)
        } else {
            "%s %.2f".format(resource.symbol, resource.amount)
        }
    }
}
