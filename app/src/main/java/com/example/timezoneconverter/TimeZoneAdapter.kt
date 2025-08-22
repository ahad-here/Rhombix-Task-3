package com.example.timezoneconverter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TimeZoneAdapter(private val timeZones: MutableList<TimeZone>) :
    RecyclerView.Adapter<TimeZoneAdapter.TimeZoneViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimeZoneViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_timezone, parent, false)
        return TimeZoneViewHolder(view)
    }

    override fun onBindViewHolder(holder: TimeZoneViewHolder, position: Int) {
        val timeZone = timeZones[position]
        holder.bind(timeZone)
    }

    override fun getItemCount(): Int {
        return timeZones.size
    }

    inner class TimeZoneViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewTimeZoneName: TextView = itemView.findViewById(R.id.textViewTimeZoneName)
        private val textViewCurrentTime: TextView = itemView.findViewById(R.id.textViewCurrentTime)
        private val textViewDifference: TextView = itemView.findViewById(R.id.textViewDifference)

        fun bind(timeZone: TimeZone) {
            textViewTimeZoneName.text = timeZone.id.replace("_", " ")

            val simpleDateFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            simpleDateFormat.timeZone = timeZone

            val currentTime = simpleDateFormat.format(Date())
            textViewCurrentTime.text = currentTime

            val localTimeZone = TimeZone.getDefault()
            val difference = (timeZone.rawOffset - localTimeZone.rawOffset) / 3600000
            val sign = if (difference >= 0) "+" else ""
            textViewDifference.text = "GMT $sign$difference hours"
        }
    }
}