package com.example.price_comparer.views.productlist

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.price_comparer.R
import com.example.price_comparer.models.Product
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class ProductListView : AppCompatActivity(), OnProductListener {

    private lateinit var presenter: ProductListPresenter
    private lateinit var adapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        adapter = ProductAdapter(emptyList(), this)
        recyclerView = findViewById(R.id.productsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        emptyState = findViewById(R.id.emptyState)

        presenter = ProductListPresenter(this)

        findViewById<TextInputEditText>(R.id.searchInput).doAfterTextChanged { text ->
            presenter.doSearch(text.toString())
        }

        setUpDepartmentChips()

        findViewById<FloatingActionButton>(R.id.addFab).setOnClickListener { presenter.doAddProduct() }
        findViewById<Button>(R.id.returnButton).setOnClickListener { presenter.doReturn() }
    }

    private fun setUpDepartmentChips() {
        val chipGroup = findViewById<ChipGroup>(R.id.departmentChips)
        val options = listOf("All") + resources.getStringArray(R.array.departments)

        for (name in options) {
            val chip = Chip(this).apply {
                text = name
                isCheckable = true
                isChecked = (name == "All")
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chip = group.findViewById<Chip>(checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener)
            val name = chip.text.toString()
            presenter.doFilterDepartment(if (name == "All") null else name)
        }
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
        recyclerView.visibility = View.VISIBLE
        emptyState.visibility = View.GONE
    }

    fun showEmptyState(title: String, message: String) {
        adapter.updateProducts(emptyList())
        recyclerView.visibility = View.GONE
        emptyState.visibility = View.VISIBLE
        findViewById<TextView>(R.id.emptyTitle).text = title
        findViewById<TextView>(R.id.emptyMessage).text = message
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