package com.technova.mobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.technova.mobile.data.local.entity.CalculationHistoryEntity
import com.technova.mobile.databinding.ItemCalculationHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculationHistoryAdapter(
    private val onRestoreClick: (CalculationHistoryEntity) -> Unit,
    private val onDeleteClick: (CalculationHistoryEntity) -> Unit
) : RecyclerView.Adapter<CalculationHistoryAdapter.HistoryViewHolder>() {

    private val items = mutableListOf<CalculationHistoryEntity>()
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

    fun submitList(newItems: List<CalculationHistoryEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemCalculationHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class HistoryViewHolder(
        private val binding: ItemCalculationHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CalculationHistoryEntity) {
            binding.tvHistoryTitle.text = item.title
            binding.tvHistoryDate.text = dateFormatter.format(Date(item.createdAt))
            binding.tvHistoryPlnBadge.text = "PLN ${item.recommendedPlnPower}"
            binding.tvHistoryAppliances.text = item.appliancesSummary
            binding.tvHistoryPower.text = "${formatNumber(item.totalPowerWatt)} W (${formatDecimal(item.totalPowerKw)} kW)"
            binding.tvHistoryEnergy.text = "${formatDecimal(item.dailyEnergyKwh)} kWh/hari"

            binding.btnRestoreHistory.setOnClickListener {
                onRestoreClick(item)
            }
            binding.btnDeleteHistory.setOnClickListener {
                onDeleteClick(item)
            }
        }

        private fun formatNumber(value: Double): String {
            return if (value % 1.0 == 0.0) {
                value.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
            }
        }

        private fun formatDecimal(value: Double): String {
            return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }
}
