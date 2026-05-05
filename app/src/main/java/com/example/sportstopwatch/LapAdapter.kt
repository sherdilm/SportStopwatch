package com.example.sportstopwatch

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LapAdapter(
    private var laps: List<String>
) : RecyclerView.Adapter<LapAdapter.LapViewHolder>() {

    class LapViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLapText: TextView = itemView as TextView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LapViewHolder {
        val textView = TextView(parent.context).apply {
            textSize = 16f
            setPadding(32, 16, 16, 16)
        }
        return LapViewHolder(textView)
    }

    override fun onBindViewHolder(holder: LapViewHolder, position: Int) {
        holder.tvLapText.text = laps[position]
    }

    override fun getItemCount(): Int = laps.size

    fun updateLaps(newLaps: List<String>) {
        laps = newLaps
        notifyDataSetChanged()
    }
}