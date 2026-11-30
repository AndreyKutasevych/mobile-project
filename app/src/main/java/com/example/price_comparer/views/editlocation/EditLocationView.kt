package com.example.price_comparer.views.editlocation

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.price_comparer.R
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

class EditLocationView : AppCompatActivity() {

    private lateinit var presenter: EditLocationPresenter
    private lateinit var map: MapView
    private var marker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue =
            "PriceComparer/1.0 (SETU student project; github.com/AndreyKutasevych/mobile-project)"
        setContentView(R.layout.activity_edit_location)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        val tapReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                presenter.doSelectPoint(p.latitude, p.longitude)
                return true
            }
            override fun longPressHelper(p: GeoPoint): Boolean {
                presenter.doSelectPoint(p.latitude, p.longitude)
                return true
            }
        }
        map.overlays.add(0, MapEventsOverlay(tapReceiver))

        presenter = EditLocationPresenter(this)

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            presenter.doConfirm()
        }
    }

    fun centerMap(latitude: Double, longitude: Double, zoom: Double) {
        map.controller.setZoom(zoom)
        map.controller.setCenter(GeoPoint(latitude, longitude))
    }

    fun showMarker(latitude: Double, longitude: Double) {
        val point = GeoPoint(latitude, longitude)
        val m = marker ?: Marker(map).also {
            it.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            it.title = "Shop location"
            map.overlays.add(it)
            marker = it
        }
        m.position = point
        map.invalidate()
    }

    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}