package com.example.price_comparer.views.productlist

import com.example.price_comparer.models.Product

interface OnProductListener {
    fun onProductClick(product: Product)
    fun onProductLongClick(product: Product): Boolean
}