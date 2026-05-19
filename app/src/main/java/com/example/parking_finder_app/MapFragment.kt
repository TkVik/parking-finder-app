package com.example.parking_finder_app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.parking_finder_app.model.ParkingSpot
import com.example.parking_finder_app.repository.ParkingRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    interface MapListener {
        fun onSpotSelected(spotId: String)
        fun onSearchRequested(area: String)
    }

    private var listener: MapListener? = null
    private var googleMap: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var allParkingSpots: List<ParkingSpot> = emptyList()

    private val displayedMarkers = HashMap<String, Marker>()

    private lateinit var searchAutoComplete: AutoCompleteTextView
    private lateinit var searchAdapter: ArrayAdapter<String>


    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                getCurrentLocationAndLoadSpots()
            } else {
                Toast.makeText(requireContext(), "Permission denied. Showing default location.", Toast.LENGTH_SHORT).show()
                loadParkingSpots(null)
            }
        }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        if (context is MapListener) {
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
        val view = inflater.inflate(R.layout.fragment_map, container, false)

        searchAutoComplete = view.findViewById(R.id.etSearchArea)


        searchAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, mutableListOf())
        searchAutoComplete.setAdapter(searchAdapter)

        searchAutoComplete.setOnItemClickListener { parent, _, position, _ ->
            val selectedSpotName = parent.getItemAtPosition(position) as String

            val spot = allParkingSpots.find { it.name == selectedSpotName }
            if (spot != null) {
                val spotLocation = LatLng(spot.latitude, spot.longitude)
                googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(spotLocation, 17f))
            }
        }



        val mapFragment = childFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        return view
    }

    override fun onResume() {
        super.onResume()
        if (googleMap != null && allParkingSpots.isEmpty()) {
            requestLocationPermission()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap?.setOnMarkerClickListener { marker ->
            val spotId = marker.tag as? String
            if (spotId != null) {
                listener?.onSpotSelected(spotId)
            }
            false
        }

        googleMap?.setOnCameraIdleListener {
            updateVisibleMarkers()
        }

        requestLocationPermission()
    }

    private fun requestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocationAndLoadSpots()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocationAndLoadSpots() {
        googleMap?.isMyLocationEnabled = true
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                loadParkingSpots(location)
            } else {
                val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
                    com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 10000
                ).build()

                val locationCallback = object : com.google.android.gms.location.LocationCallback() {
                    override fun onLocationResult(p0: com.google.android.gms.location.LocationResult) {
                        p0.lastLocation?.let { freshLocation ->
                            loadParkingSpots(freshLocation)
                            fusedLocationClient.removeLocationUpdates(this)
                        }
                    }
                }
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, android.os.Looper.getMainLooper())
            }
        }
    }

    private fun loadParkingSpots(userLocation: Location?) {
        if (googleMap == null) return

        ParkingRepository.getParkingSpots(
            onSuccess = { spots ->
                allParkingSpots = spots

                searchAdapter.clear()
                searchAdapter.addAll(spots.map { it.name })
                searchAdapter.notifyDataSetChanged()

                moveCameraToInitialPosition(userLocation)
            },
            onFailure = { exception ->
                Toast.makeText(requireContext(), "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun moveCameraToInitialPosition(userLocation: Location?) {
        if (userLocation != null) {
            val userLatLng = LatLng(userLocation.latitude, userLocation.longitude)
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
        } else {
            val defaultLoc = LatLng(38.987227, -76.942640)
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12f))
        }
    }

    private fun updateVisibleMarkers() {
        if (googleMap == null || allParkingSpots.isEmpty()) return

        val visibleBounds = googleMap?.projection?.visibleRegion?.latLngBounds ?: return
        val preferredArea = ParkingRepository.getPreferredArea().lowercase().trim()

        val spotsShouldBeVisible = allParkingSpots.filter { spot ->
            visibleBounds.contains(LatLng(spot.latitude, spot.longitude))
        }.take(200)

        val visibleSpotIds = spotsShouldBeVisible.map { it.id }.toSet()

        val iterator = displayedMarkers.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (!visibleSpotIds.contains(entry.key)) {
                entry.value.remove()
                iterator.remove()
            }
        }

        for (spot in spotsShouldBeVisible) {
            if (!displayedMarkers.containsKey(spot.id)) {
                val position = LatLng(spot.latitude, spot.longitude)
                
                // Check if spot is in preferred area (case-insensitive match)
                val isInPreferredArea = preferredArea.isNotEmpty() && 
                    spot.address.lowercase().contains(preferredArea)
                
                val markerColor = if (isInPreferredArea) {
                    BitmapDescriptorFactory.HUE_GREEN
                } else {
                    BitmapDescriptorFactory.HUE_RED
                }
                
                val marker = googleMap?.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title(spot.name)
                        .snippet("Price: $${spot.pricePerHour}/hr")
                        .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
                )

                if (marker != null) {
                    marker.tag = spot.id
                    displayedMarkers[spot.id] = marker
                }
            }
        }
    }
    
    /**
     * Call this to refresh markers when preferred area changes
     */
    fun refreshMarkers() {
        // Clear all existing markers and re-add them with updated colors
        for (marker in displayedMarkers.values) {
            marker.remove()
        }
        displayedMarkers.clear()
        updateVisibleMarkers()
    }
}
