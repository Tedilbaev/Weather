package com.example.weather.app.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weather.R
import com.example.weather.app.data.DailyForecast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppForecastAdapter(private val onDayClick: (DailyForecast) -> Unit) : RecyclerView.Adapter<AppForecastAdapter.Holder>() {
    private var items = emptyList<DailyForecast>()

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: TextView = view.findViewById(R.id.tvForecastIcon)
        val date: TextView = view.findViewById(R.id.tvForecastDate)
        val description: TextView = view.findViewById(R.id.tvForecastDescription)
        val temperature: TextView = view.findViewById(R.id.tvForecastTemp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.app_item_forecast, parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val format = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        val (min, unit) = AppPreferences.formatTemperature(context, item.minTemp)
        val (max, _) = AppPreferences.formatTemperature(context, item.maxTemp)

        holder.icon.text = weatherIcon(item.icon)
        holder.date.text = format.format(Date(item.dateMillis))
        holder.description.text = item.description.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        holder.temperature.text = context.getString(R.string.app_forecast_temperature, min, max, unit)
        holder.itemView.setOnClickListener { onDayClick(item) }
    }

    override fun getItemCount() = items.size

    fun submit(list: List<DailyForecast>) {
        items = list
        notifyDataSetChanged()
    }

    private fun weatherIcon(code: String): String = when {
        code.startsWith("01") -> "☀️"
        code.startsWith("02") -> "🌤️"
        code.startsWith("03") || code.startsWith("04") -> "☁️"
        code.startsWith("09") || code.startsWith("10") -> "🌧️"
        code.startsWith("11") -> "⛈️"
        code.startsWith("13") -> "❄️"
        code.startsWith("50") -> "🌫️"
        else -> "🌡️"
    }
}
