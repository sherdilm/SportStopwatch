package com.example.sportstopwatch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LapAdapter(
    private var laps: List<String>  // Список кругов (каждый круг - строка)
) : RecyclerView.Adapter<LapAdapter.LapViewHolder>() {

    // ViewHolder - хранит ссылку на TextView для одного элемента списка
    class LapViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLapText: TextView = itemView.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LapViewHolder {
        // Создаём простой TextView для каждого элемента
        val textView = TextView(parent.context)
        textView.textSize = 16f
        textView.setPadding(32, 16, 16, 16)
        return LapViewHolder(textView)
    }

    override fun onBindViewHolder(holder: LapViewHolder, position: Int) {
        holder.tvLapText.text = laps[position]
    }

    override fun getItemCount(): Int = laps.size

    // Метод для обновления данных (когда добавляется новый круг)
    fun updateLaps(newLaps: List<String>) {
        laps = newLaps
        notifyDataSetChanged()  // Перерисовываем весь список
    }
}