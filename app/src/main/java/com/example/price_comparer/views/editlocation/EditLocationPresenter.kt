package com.example.price_comparer.views.editlocation

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import timber.log.Timber

class EditLocationPresenter(private val view: EditLocationView) {

    companion object {
        const val DEFAULT_LAT = 52.245954
        const val DEFAULT_LNG = -7.139539
        const val ZOOM = 18.0
    }

    private var selectedLat: Double? = null
    private var selectedLng: Double? = null
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    init {
        registerPermissionCallback()
        val hasStart = view.intent.hasExtra("latitude") && view.intent.hasExtra("longitude")
        if (hasStart) {
            val lat = view.intent.getDoubleExtra("latitude", DEFAULT_LAT)
            val lng = view.intent.getDoubleExtra("longitude", DEFAULT_LNG)
            view.centerMap(lat, lng, ZOOM)
            doSelectPoint(lat, lng)
        } else {
            view.centerMap(DEFAULT_LAT, DEFAULT_LNG, ZOOM)
        }
    }

    fun doMyLocation() {
        if (hasLocationPermission()) {
            view.startMyLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    fun doLocationFound(latitude: Double, longitude: Double) {
        Timber.i("Current location: $latitude, $longitude")
        view.centerMap(latitude, longitude, ZOOM)
        doSelectPoint(latitude, longitude)
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(view, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(view, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun registerPermissionCallback() {
        permissionLauncher =
            view.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
                if (grants.values.any { it }) {
                    view.startMyLocation()
                } else {
                    view.showMessage("Location permission denied – tap the map to choose instead")
                }
            }
    }

    fun doSelectPoint(latitude: Double, longitude: Double) {
        selectedLat = latitude
        selectedLng = longitude
        view.showMarker(latitude, longitude)
    }

    fun doConfirm() {
        val lat = selectedLat
        val lng = selectedLng
        if (lat == null || lng == null) {
            view.showMessage("Tap the map to choose a location")
            return
        }
        Timber.i("Location chosen: $lat, $lng")
        val result = Intent()
            .putExtra("latitude", lat)
            .putExtra("longitude", lng)
        view.setResult(Activity.RESULT_OK, result)
        view.finish()
    }
}