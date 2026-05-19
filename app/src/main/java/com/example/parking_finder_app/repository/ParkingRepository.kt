package com.example.parking_finder_app.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.parking_finder_app.model.ParkingSpot

object ParkingRepository {

    private const val PREFS_NAME = "parking_app_prefs"
    private const val KEY_FAVORITES = "favorite_spot_ids"
    private const val KEY_MAX_PRICE = "max_hourly_price"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_PREFERRED_AREA = "preferred_area"

    private lateinit var preferences: SharedPreferences

    fun initialize(context: Context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getMaxPrice(): Int {
        if (!::preferences.isInitialized) return 50
        return preferences.getInt(KEY_MAX_PRICE, 50)
    }

    fun setMaxPrice(price: Int) {
        if (!::preferences.isInitialized) return
        preferences.edit().putInt(KEY_MAX_PRICE, price).apply()
    }

    fun isDarkMode(): Boolean {
        if (!::preferences.isInitialized) return false
        return preferences.getBoolean(KEY_DARK_MODE, false)
    }

    fun isDarkModeEnabled(): Boolean {
        return isDarkMode()
    }

    fun setDarkMode(enabled: Boolean) {
        if (!::preferences.isInitialized) return
        preferences.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun getPreferredArea(): String {
        if (!::preferences.isInitialized) return ""
        return preferences.getString(KEY_PREFERRED_AREA, "") ?: ""
    }

    fun setPreferredArea(area: String) {
        if (!::preferences.isInitialized) return
        preferences.edit().putString(KEY_PREFERRED_AREA, area).apply()
    }

    fun getParkingSpots(
        onSuccess: (List<ParkingSpot>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        FirebaseManager.fetchParkingSpots(onSuccess, onFailure)
    }

    fun addParkingSpot(spot: ParkingSpot, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        FirebaseManager.addParkingSpot(spot, onSuccess, onFailure)
    }

    fun getFavorites(): Set<String> {
        if (!::preferences.isInitialized) return emptySet()
        return preferences.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    fun isFavorite(spotId: String): Boolean {
        return getFavorites().contains(spotId)
    }

    fun toggleFavorite(spotId: String) {
        if (!::preferences.isInitialized) return
        
        val currentFavorites = getFavorites().toMutableSet()
        if (currentFavorites.contains(spotId)) {
            currentFavorites.remove(spotId)
        } else {
            currentFavorites.add(spotId)
        }
        
        preferences.edit().putStringSet(KEY_FAVORITES, currentFavorites).apply()
    }

    fun seedData() {
        FirebaseManager.seedData()
    }
}

