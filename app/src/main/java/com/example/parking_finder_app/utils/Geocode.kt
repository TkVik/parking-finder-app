package com.example.parking_finder_app.utils

import android.content.Context
import android.location.Geocoder
import java.util.Locale

object Geocode {
    
    fun addressToLatLng(context: Context, address: String): Pair<Double, Double>? {
        if (address.isEmpty()) {
            return null
        }
        
        if (!Geocoder.isPresent()) {
            return null
        }
        
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocationName(address, 1)
            
            if (addresses != null && addresses.isNotEmpty()) {
                val location = addresses[0]
                val latitude = location.latitude
                val longitude = location.longitude
                Pair(latitude, longitude)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}

