package com.example.locateme_youssef_el_hilali

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : AppCompatActivity() {

    private lateinit var locateMeBtn : Button;
    private lateinit var latitudeTv : TextView;
    private lateinit var longitudeTv : TextView

    private lateinit var googleMap : GoogleMap;

    private var isMapReady = false;

    private val LOCATION_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        locateMeBtn = findViewById(R.id.btnLocateMe);
        latitudeTv = findViewById(R.id.tvLatitude);
        longitudeTv = findViewById(R.id.tvLongitude);

        initMap()

        checkLocationPermission()

        locateMeBtn.setOnClickListener {
            if (!hasLocationPermission()) {
                checkLocationPermission()
            } else {
                moveToUserLocationAndUpdateUI()
            }
        }

    }


    private fun initMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        mapFragment.getMapAsync { map ->
            googleMap = map
            isMapReady = true

            if (hasLocationPermission()) {
                enableMyLocation()
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun checkLocationPermission() {
        if (!hasLocationPermission()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_CODE
            )
        }
    }

    private fun enableMyLocation() {
        if (!::googleMap.isInitialized) return

        googleMap.isMyLocationEnabled = true

    }

//    private fun moveToUserLocation() {
//        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
//
//        fusedLocationClient.getCurrentLocation(
//            Priority.PRIORITY_HIGH_ACCURACY,
//            null
//        ).addOnSuccessListener { location ->
//            if (location != null) {
//                val userLatLng = LatLng(location.latitude, location.longitude)
//                googleMap.addMarker(
//                    MarkerOptions().position(userLatLng).title("You are here")
//                )
//                googleMap.animateCamera(
//                    CameraUpdateFactory.newLatLngZoom(userLatLng, 15f)
//                )
//            } else {
//                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    // ================= PERMISSION =================

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            if (isMapReady) enableMyLocation()
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }


    private fun moveToUserLocationAndUpdateUI() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location != null) {

                val lat = location.latitude
                val lng = location.longitude

                // ✅ Update TextViews
                latitudeTv.text = "Latitude: $lat"
                longitudeTv.text = "Longitude: $lng"

                // ✅ Map update
                val userLatLng = LatLng(lat, lng)

                googleMap.clear()
                googleMap.addMarker(
                    MarkerOptions().position(userLatLng).title("You are here")
                )

                googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(userLatLng, 15f)
                )

            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }
    }

}