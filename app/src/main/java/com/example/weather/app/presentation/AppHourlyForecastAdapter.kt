package com.example.weather.app.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weather.R
import com.example.weather.app.data.HourlyForecast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppHourlyForecastAdapter : RecyclerView.Adapter<AppHourlyForecastAdapter.Holder>() {
    private var items = emptyList<HourlyForecast>()

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val time: TextView = view.findViewById(R.id.tvHourlyTime)
        val icon: TextView = view.findViewById(R.id.tvHourlyIcon)
        val description: TextView = view.findViewById(R.id.tvHourlyDescription)
        val details: TextView = view.findViewById(R.id.tvHourlyDetails)
        val temperature: TextView = view.findViewById(R.id.tvHourlyTemp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.app_item_hourly_forecast, parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val (temp, unit) = AppPreferences.formatTemperature(context, item.temperature)
        val (wind, windUnit) = AppPreferences.formatWind(context, item.windSpeed)
        holder.time.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.timeMillis))
        holder.icon.text = weatherIcon(item.icon)
        holder.description.text = item.description.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        holder.details.text = context.getString(R.string.app_hourly_details, item.humidity, wind, windUnit)
        holder.temperature.text = "$temp$unit"
    }

    override fun getItemCount() = items.size
    fun submit(list: List<HourlyForecast>) { items = list; notifyDataSetChanged() }

    private fun weatherIcon(code: String) = when {
        code.startsWith("01") -> "☀️"; code.startsWith("02") -> "🌤️"
        code.startsWith("03") || code.startsWith("04") -> "☁️"
        code.startsWith("09") || code.startsWith("10") -> "🌧️"
        code.startsWith("11") -> "⛈️"; code.startsWith("13") -> "❄️"
        code.startsWith("50") -> "🌫️"; else -> "🌡️"
    }
}
