package com.example.price_comparer.views.map

import android.content.Intent
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.Product
import com.example.price_comparer.views.editlocation.EditLocationPresenter
import com.example.price_comparer.views.product.ProductView

class ProductMapPresenter(private val view: ProductMapView) {

    private var selected: Product? = null
    private var centredOnce = false

    fun doLoadMarkers() {
        val located = AppData.products.findAll().filter { it.hasLocation() }
        view.showProductMarkers(located)

        if (!centredOnce) {
            centredOnce = true
            val first = located.firstOrNull()
            if (first != null) {
                view.centerMap(first.latitude!!, first.longitude!!, 15.0)
            } else {
                view.centerMap(EditLocationPresenter.DEFAULT_LAT, EditLocationPresenter.DEFAULT_LNG, 15.0)
                view.showMessage("No products have a shop location yet")
            }
        }

        selected?.let { old ->
            val fresh = AppData.products.findOne(old.id)
            if (fresh != null && fresh.hasLocation()) doSelectProduct(fresh) else doClearSelection()
        }
    }

    fun doSelectProduct(product: Product) {
        selected = product
        view.showProductCard(product)
    }

    fun doClearSelection() {
        selected = null
        view.hideProductCard()
    }

    fun doOpenProduct() {
        val product = selected ?: return
        val intent = Intent(view, ProductView::class.java)
        intent.putExtra("id", product.id)
        view.startActivity(intent)
    }
    fun doReturn(){
        view.finish()
    }
}