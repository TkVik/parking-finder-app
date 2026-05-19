package com.example.parking_finder_app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.parking_finder_app.R
import com.example.parking_finder_app.model.ParkingSpot
import com.example.parking_finder_app.repository.ParkingRepository
import androidx.core.content.ContextCompat

class ParkingSpotAdapter(
    private val spots: MutableList<ParkingSpot>,
    private val onSpotClick: (ParkingSpot) -> Unit
) : RecyclerView.Adapter<ParkingSpotAdapter.ParkingSpotViewHolder>() {

    inner class ParkingSpotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvItemSpotName)
        val tvAddress: TextView = itemView.findViewById(R.id.tvItemSpotAddress)
        val tvPrice: TextView = itemView.findViewById(R.id.tvItemSpotPrice)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBarItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParkingSpotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_parking_spot, parent, false)
        return ParkingSpotViewHolder(view)
    }

    override fun onBindViewHolder(holder: ParkingSpotViewHolder, position: Int) {
        val spot = spots[position]
        holder.tvName.text = spot.name
        holder.tvAddress.text = spot.address
        holder.tvPrice.text = "$${String.format("%.2f", spot.pricePerHour)} / hr"
        holder.ratingBar.rating = spot.rating

        val price = spot.pricePerHour
        val maxPrice = ParkingRepository.getMaxPrice().toDouble()

        val colorRes: Int

        if (price <= maxPrice) {
            colorRes = R.color.price_green
        } else {
            colorRes = R.color.price_red
        }

        holder.tvPrice.setTextColor(
            ContextCompat.getColor(holder.itemView.context, colorRes)
        )

        holder.itemView.setOnClickListener {
            onSpotClick(spot)
        }
    }

    override fun getItemCount(): Int = spots.size

    fun updateSpots(newSpots: List<ParkingSpot>) {
        spots.clear()
        spots.addAll(newSpots)
        notifyDataSetChanged()
    }

    fun addSpot(spot: ParkingSpot) {
        spots.add(spot)
        notifyItemInserted(spots.size - 1)
    }
}

