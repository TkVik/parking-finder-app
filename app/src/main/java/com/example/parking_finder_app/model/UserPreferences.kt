package com.example.parking_finder_app.model

data class UserPreferences(
    var maxHourlyPrice: Int = 50,
    var isDarkMode: Boolean = false,
    var preferredAreas: List<String> = emptyList(),
    var favoriteSpotIds: List<String> = emptyList()
)

