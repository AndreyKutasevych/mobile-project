package com.example.price_comparer.views.productlist

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.price_comparer.R
import com.example.price_comparer.models.Product

class ProductListView : AppCompatActivity(), OnProductListener {

    private lateinit var presenter: ProductListPresenter
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        // The view itself listens for item clicks (implements OnProductListener)
        adapter = ProductAdapter(emptyList(), this)
        val recyclerView = findViewById<RecyclerView>(R.id.productsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        presenter = ProductListPresenter(this)

        findViewById<Button>(R.id.returnButton).setOnClickListener { presenter.doReturn() }
    }

    override fun onResume() {
        super.onResume()
        presenter.loadProducts()
    }

    override fun onProductClick(product: Product, image: View) {
        presenter.doEditProduct(product, image)
    }

    override fun onProductLongClick(product: Product): Boolean {
        presenter.doRequestDelete(product)
        return true
    }

    fun showProducts(products: List<Product>) {
        adapter.updateProducts(products)
    }

    fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Delete this product?")
            .setMessage(product.title)
            .setPositiveButton("Delete") { _, _ -> presenter.doDelete(product) }
            .setNegativeButton("Cancel", null)
            .show()
    }
}