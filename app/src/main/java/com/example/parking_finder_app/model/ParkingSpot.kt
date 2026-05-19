package com.example.parking_finder_app.model

import com.google.firebase.database.PropertyName

data class ParkingSpot(
    var id: String = "",
    var name: String = "",
    var address: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    @get:PropertyName("price_per_hour") @set:PropertyName("price_per_hour")
    var pricePerHour: Double = 0.0,
    var rating: Float = 0.0f
)

