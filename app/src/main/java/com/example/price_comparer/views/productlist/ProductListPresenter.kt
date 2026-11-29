package com.example.price_comparer.views.productlist

import android.content.Intent
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.Product
import com.example.price_comparer.views.product.ProductView
import timber.log.Timber

class ProductListPresenter(private val view: ProductListView) {

    fun loadProducts() {
        view.showProducts(AppData.products.findAll())
    }

    fun doEditProduct(product: Product) {
        Timber.d("Editing product id=${product.id}")
        val intent = Intent(view, ProductView::class.java)
        intent.putExtra("id", product.id)
        view.startActivity(intent)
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