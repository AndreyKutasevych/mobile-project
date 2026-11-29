package com.example.price_comparer.views.productlist

import android.content.Intent
import android.view.View
import androidx.core.app.ActivityOptionsCompat
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.Product
import com.example.price_comparer.views.product.ProductView
import timber.log.Timber

class ProductListPresenter(private val view: ProductListView) {

    fun loadProducts() {
        view.showProducts(AppData.products.findAll())
    }

    fun doEditProduct(product: Product, sharedImage: View) {
        val intent = Intent(view, ProductView::class.java)
        intent.putExtra("id", product.id)
        val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
            view, sharedImage, sharedImage.transitionName
        )
        view.startActivity(intent, options.toBundle())
    }

    fun doRequestDelete(product: Product) {
        view.showDeleteConfirmation(product)
    }

    fun doDelete(product: Product) {
        Timber.d("Deleting product id=${product.id}")
        AppData.products.delete(product.id)
        loadProducts()
    }

    fun doReturn() {
        view.finish()
    }
}