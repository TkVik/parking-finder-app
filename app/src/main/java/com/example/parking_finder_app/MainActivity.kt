package com.example.parking_finder_app

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.fragment.app.Fragment

import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import androidx.appcompat.app.AppCompatDelegate


import com.example.parking_finder_app.repository.ParkingRepository
import android.widget.Toast

class MainActivity : AppCompatActivity(),
    SettingsFragment.SettingsListener,
    SpotDetailsFragment.SpotDetailsListener,
    MapFragment.MapListener {
    private var ad: InterstitialAd? = null
    private val adUnitId = "ca-app-pub-3940256099942544/1033173712"

    private var currentSpotId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Repository
        ParkingRepository.initialize(this)

        val darkEnabled = ParkingRepository.isDarkModeEnabled()
        AppCompatDelegate.setDefaultNightMode(
            if (darkEnabled) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        setContentView(R.layout.activity_main)

        
        // Fetch spots initially to populate cache/check connection
        ParkingRepository.getParkingSpots(
            onSuccess = { spots ->
                // In a real app, we would pass this to the MapFragment
                // For now, just logging or showing a toast
                // Toast.makeText(this, "Loaded ${spots.size} spots", Toast.LENGTH_SHORT).show()
                
                // Seed data if empty (optional, just for demo)
                if (spots.isEmpty()) {
                    ParkingRepository.seedData()
                }
            },
            onFailure = { e ->
                Toast.makeText(this, "Error loading spots: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        )

        val btnMap: Button = findViewById(R.id.btnMap)
        val btnDetails: Button = findViewById(R.id.btnDetails)
        val btnSettings: Button = findViewById(R.id.btnSettings)

        MobileAds.initialize(this)

        var builder = AdRequest.Builder()
        val request = builder.build()

        InterstitialAd.load(
            this,
            adUnitId,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    ad = interstitialAd
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                }
            }
        )


        // Default view
        if (savedInstanceState == null) {
            replaceFragment(MapFragment())
        }

        btnMap.setOnClickListener {
            showAdThen {
                replaceFragment(MapFragment())
            }
        }

        btnDetails.setOnClickListener {
            showAdThen {
                replaceFragment(SpotDetailsFragment())
            }

        }

        btnSettings.setOnClickListener {
            replaceFragment(SettingsFragment())
        }
    }



    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }



    private fun showAdThen(action: () -> Unit) {
        val loadedAd = ad

        if (loadedAd != null) {
            loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    ad = null
                    action()
                    reloadAd()
                }

                override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                    ad = null
                    action()
                    reloadAd()
                }
            }

            loadedAd.show(this)
        } else {
            action()
            reloadAd()
        }
    }

    private fun reloadAd() {
        val builder = AdRequest.Builder()
        val request = builder.build()

        InterstitialAd.load(
            this,
            adUnitId,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    ad = interstitialAd
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                }
            }
        )
    }

    override fun onSearchRequested(area: String) {
        showAdThen {
            // After ad finishes, you can add search/map logic here later
            // E.g., tell MapFragment to filter
        }
    }

    override fun onSpotSelected(spotId: String) {
        currentSpotId = spotId
        // For now, do nothing OR switch fragments
        // potentially open SpotDetailsFragment
    }

    override fun onMaxPriceChanged(newMaxPrice: Int) {
        ParkingRepository.setMaxPrice(newMaxPrice)

        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is SpotDetailsFragment) {
            currentFragment.refreshPriceColors()
        }
    }

    override fun onDarkModeToggled(enabled: Boolean) {
        ParkingRepository.setDarkMode(enabled)

        AppCompatDelegate.setDefaultNightMode(
            if (enabled) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }


    override fun onPreferredAreaChanged(area: String) {
        ParkingRepository.setPreferredArea(area)
    }

    override fun onSpotRated(rating: Int) {
        // TODO: Push rating to Firebase model later
    }

    override fun onFavoriteToggled() {
        val spotId = currentSpotId
        if (spotId != null) {
            ParkingRepository.toggleFavorite(spotId)
            val isFav = ParkingRepository.isFavorite(spotId)
            val msg = if (isFav) "Added to favorites" else "Removed from favorites"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
