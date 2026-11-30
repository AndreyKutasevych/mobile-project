package com.example.price_comparer.views.editlocation

import android.app.Activity
import android.content.Intent
import timber.log.Timber

class EditLocationPresenter(private val view: EditLocationView) {

    companion object {
        const val DEFAULT_LAT = 52.245954
        const val DEFAULT_LNG = -7.139539
        const val ZOOM = 18.0
    }

    private var selectedLat: Double? = null
    private var selectedLng: Double? = null

    init {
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