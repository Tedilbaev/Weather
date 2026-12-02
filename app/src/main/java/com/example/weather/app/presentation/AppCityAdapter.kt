package com.example.weather.app.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weather.R
import com.example.weather.app.data.AppCity
import com.example.weather.app.data.CityWeather

class AppCityAdapter(private val click: (AppCity) -> Unit, private val longClick: (AppCity) -> Unit) : RecyclerView.Adapter<AppCityAdapter.Holder>() {
    private var cities = emptyList<AppCity>()
    private var weather = emptyMap<Long, CityWeather>()
    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvAppCityName)
        val summary: TextView = view.findViewById(R.id.tvAppCitySummary)
        val note: TextView = view.findViewById(R.id.tvAppCityNote)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(LayoutInflater.from(parent.context).inflate(R.layout.app_item_city, parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val city = cities[position]
        holder.name.text = city.name
        holder.summary.text = weather[city.id]?.let {
            val (tempValue, tempUnit) = AppPreferences.formatTemperature(holder.itemView.context, it.temperature)
            val icon = when {
                it.icon.startsWith("01") -> "☀️"
                it.icon.startsWith("02") -> "🌤️"
                it.icon.startsWith("03") || it.icon.startsWith("04") -> "☁️"
                it.icon.startsWith("09") || it.icon.startsWith("10") -> "🌧️"
                it.icon.startsWith("11") -> "⛈️"
                it.icon.startsWith("13") -> "❄️"
                it.icon.startsWith("50") -> "🌫️"
                else -> "🌡️"
            }
            holder.itemView.context.getString(R.string.app_weather_summary, "$icon $tempValue$tempUnit", it.description)
        } ?: holder.itemView.context.getString(R.string.app_weather_not_loaded)
        holder.note.text = city.note
        holder.note.visibility = if (city.note.isBlank()) View.GONE else View.VISIBLE
        holder.itemView.setOnClickListener { click(city) }
        holder.itemView.setOnLongClickListener { longClick(city); true }
    }
    override fun getItemCount() = cities.size
    fun submit(cities: List<AppCity>, weather: Map<Long, CityWeather>) { this.cities = cities; this.weather = weather; notifyDataSetChanged() }
}
