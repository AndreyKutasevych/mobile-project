package com.example.price_comparer.views.productlist

import android.view.View
import com.example.price_comparer.models.Product

interface OnProductListener {
    fun onProductClick(product: Product, image: View)
    fun onProductLongClick(product: Product): Boolean
}