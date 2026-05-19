package com.example.parking_finder_app.repository

import com.example.parking_finder_app.model.ParkingSpot
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

object FirebaseManager {

    private val db: FirebaseDatabase by lazy {
        Firebase.database
    }

    private const val NODE_PARKING_SPOTS = "parking_spots"

    fun fetchParkingSpots(
        onSuccess: (List<ParkingSpot>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val spotsRef = db.getReference(NODE_PARKING_SPOTS)
        spotsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val spots = mutableListOf<ParkingSpot>()
                for (childSnapshot in snapshot.children) {
                    val spot = childSnapshot.getValue(ParkingSpot::class.java)
                    if (spot != null) {
                        spot.id = childSnapshot.key ?: "" // Use the key as the ID
                        spots.add(spot)
                    }
                }
                onSuccess(spots)
            }

            override fun onCancelled(error: DatabaseError) {
                onFailure(error.toException())
            }
        })
    }

    fun addParkingSpot(
        spot: ParkingSpot,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val spotsRef = db.getReference(NODE_PARKING_SPOTS)
        val newSpotRef = if (spot.id.isEmpty()) {
            spotsRef.push()
        } else {
            spotsRef.child(spot.id)
        }

        spot.id = newSpotRef.key ?: ""
        
        newSpotRef.setValue(spot)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }
    
    // Method to seed initial data if needed
    fun seedData() {
         val sampleSpots = listOf(
             ParkingSpot(name = "Downtown Parking", address = "123 Main St", latitude = 37.7749, longitude = -122.4194, pricePerHour = 5.0, rating = 4.5f),
             ParkingSpot(name = "Mall Garage", address = "456 Market St", latitude = 37.7849, longitude = -122.4094, pricePerHour = 3.0, rating = 3.8f)
         )
         
         sampleSpots.forEach { spot ->
             addParkingSpot(spot, {}, {})
         }
    }
}
