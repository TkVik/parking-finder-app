package com.example.parking_finder_app

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.parking_finder_app.adapter.ParkingSpotAdapter
import com.example.parking_finder_app.model.ParkingSpot
import com.example.parking_finder_app.repository.ParkingRepository
import com.example.parking_finder_app.utils.Geocode

class SpotDetailsFragment : Fragment() {

    interface SpotDetailsListener {
        fun onSpotRated(rating: Int)
        fun onFavoriteToggled()
    }

    private var listener: SpotDetailsListener? = null
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ParkingSpotAdapter
    private lateinit var btnAddSpot: Button

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is SpotDetailsListener) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_spot_details, container, false)

        recyclerView = view.findViewById(R.id.recyclerViewParkingSpots)
        btnAddSpot = view.findViewById(R.id.btnAddSpot)

        adapter = ParkingSpotAdapter(mutableListOf()) { spot ->
            showSpotDetails(spot)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadParkingSpots()

        btnAddSpot.setOnClickListener {
            showAddSpotDialog()
        }

        return view
    }

    private fun loadParkingSpots() {
        ParkingRepository.getParkingSpots(
            onSuccess = { spots ->
                adapter.updateSpots(spots)
            },
            onFailure = { exception ->
                Toast.makeText(
                    requireContext(),
                    "Error loading spots: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    private fun showSpotDetails(spot: ParkingSpot) {
        AlertDialog.Builder(requireContext())
            .setTitle(spot.name)
            .setMessage(
                "Address: ${spot.address}\n" +
                "Price: $${String.format("%.2f", spot.pricePerHour)} / hr\n" +
                "Rating: ${spot.rating} / 5.0"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showAddSpotDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_spot, null)

        val etName: EditText = dialogView.findViewById(R.id.etDialogName)
        val etAddress: EditText = dialogView.findViewById(R.id.etDialogAddress)
        val etPrice: EditText = dialogView.findViewById(R.id.etDialogPrice)
        val ratingBar: RatingBar = dialogView.findViewById(R.id.ratingBarDialog)

        var dialog: AlertDialog? = null
        
        dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Parking Spot")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString().trim()
                val address = etAddress.text.toString().trim()
                val priceStr = etPrice.text.toString().trim()
                val rating = ratingBar.rating

                if (name.isEmpty() || address.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                try {
                    val price = priceStr.toDouble()
                    
                    Toast.makeText(
                        requireContext(),
                        "Geocoding address...",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    Thread {
                        val latLng = Geocode.addressToLatLng(requireContext(), address)
                        
                        requireActivity().runOnUiThread {
                            if (latLng != null) {
                                val (latitude, longitude) = latLng
                                
                                val newSpot = ParkingSpot(
                                    name = name,
                                    address = address,
                                    latitude = latitude,
                                    longitude = longitude,
                                    pricePerHour = price,
                                    rating = rating
                                )

                                ParkingRepository.addParkingSpot(
                                    newSpot,
                                    onSuccess = {
                                        Toast.makeText(
                                            requireContext(),
                                            "Spot added successfully!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        loadParkingSpots()
                                    },
                                    onFailure = { exception ->
                                        Toast.makeText(
                                            requireContext(),
                                            "Error adding spot: ${exception.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Could not geocode address. Please check the address and try again.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }.start()
                } catch (e: NumberFormatException) {
                    Toast.makeText(
                        requireContext(),
                        "Invalid price format",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    fun refreshPriceColors() {
        adapter.notifyDataSetChanged()
    }
}
