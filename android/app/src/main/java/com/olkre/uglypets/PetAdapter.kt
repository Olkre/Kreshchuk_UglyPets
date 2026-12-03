package com.olkre.uglypets

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PetAdapter(private val items: List<String>) :
    RecyclerView.Adapter<PetAdapter.ViewHolder>() {

    // identify the pet row ui elements
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.orderText)
        val text: TextView = view.findViewById(R.id.petNameText)
    }

    // put the ui object in
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.pet_row, parent, false)
        return ViewHolder(view)
    }

    // put the data in the rows
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.number.text = (position + 1).toString()
        holder.text.text = items[position]
    }

    override fun getItemCount() = items.size
}