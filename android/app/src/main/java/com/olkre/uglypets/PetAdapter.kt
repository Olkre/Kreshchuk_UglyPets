package com.olkre.uglypets

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class PetAdapter(private val items: List<Pet>) :
    RecyclerView.Adapter<PetAdapter.ViewHolder>() {

    // identify the pet row ui elements
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.orderText)
        val name: TextView = view.findViewById(R.id.petNameText)
        val description: TextView = view.findViewById(R.id.petDescription)
        val image: ImageView = view.findViewById(R.id.petRowImage)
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
        val pet = items[position]
        holder.name.text = pet.name

        val description = "Votes: ${pet.voteCount}.\nOwner: ${pet.username}"
        holder.description.text = description

        Picasso.get()
            .load("${ApiConfig.baseApi}${pet.imageUrl}")
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(holder.image)
    }

    override fun getItemCount() = items.size
}
