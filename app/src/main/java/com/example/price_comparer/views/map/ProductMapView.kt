package com.example.price_comparer.views.map

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.price_comparer.R
import com.example.price_comparer.helpers.showProductImage
import com.example.price_comparer.models.Product
import com.google.android.material.card.MaterialCardView
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

class ProductMapView : AppCompatActivity() {

    private lateinit var presenter: ProductMapPresenter
    private lateinit var map: MapView
    private lateinit var card: MaterialCardView
    private val markers = mutableListOf<Marker>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_map)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        card = findViewById(R.id.productCard)

        map.overlays.add(0, MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                presenter.doClearSelection()
                return true
            }
            override fun longPressHelper(p: GeoPoint): Boolean = false
        }))

        presenter = ProductMapPresenter(this)
        card.setOnClickListener { presenter.doOpenProduct() }
        findViewById<Button>(R.id.mapBackButton).setOnClickListener { presenter.doReturn() }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
        presenter.doLoadMarkers()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }


    fun showProductMarkers(products: List<Product>) {
        map.overlays.removeAll(markers)
        markers.clear()
        for (product in products) {
            val marker = Marker(map).apply {
                position = GeoPoint(product.latitude!!, product.longitude!!)
                title = product.title
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    presenter.doSelectProduct(product)
                    true
                }
            }
            markers.add(marker)
            map.overlays.add(marker)
        }
        map.invalidate()
    }

    fun centerMap(latitude: Double, longitude: Double, zoom: Double) {
        map.controller.setZoom(zoom)
        map.controller.setCenter(GeoPoint(latitude, longitude))
    }

    fun showProductCard(product: Product) {
        findViewById<TextView>(R.id.cardTitle).text = product.title
        findViewById<TextView>(R.id.cardDepartment).text = product.department
        findViewById<TextView>(R.id.cardPrice).text = String.format("€%.2f", product.price)
        findViewById<ImageView>(R.id.cardImage)
            .showProductImage(product.imageUri?.let { android.net.Uri.parse(it) })
        card.visibility = View.VISIBLE
    }

    fun hideProductCard() {
        card.visibility = View.GONE
    }

    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}