package com.example.price_comparer.views.productlist

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.price_comparer.R
import com.example.price_comparer.helpers.showProductImage
import com.example.price_comparer.models.Product
import timber.log.Timber

class ProductAdapter(
    private var products: List<Product>,
    private val listener: OnProductListener
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.titleText)
        val descriptionText: TextView = itemView.findViewById(R.id.descriptionText)
        val priceText: TextView = itemView.findViewById(R.id.priceText)
        val productImage: ImageView =
            itemView.findViewById(R.id.productImage)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]

        holder.titleText.text = "${product.id}: ${product.title}"
        holder.descriptionText.text = product.description
        holder.priceText.text = String.format("€%.2f", product.price)

        holder.productImage.transitionName = "product_image_${product.id}"

        holder.itemView.setOnClickListener {
            listener.onProductClick(product, holder.productImage)
        }
        holder.descriptionText.text =
            if (product.department.isBlank()) product.description
            else "${product.department} · ${product.description}"
        holder.itemView.setOnLongClickListener {
            Timber.d("Item long-pressed id=${product.id}")
            listener.onProductLongClick(product)
        }
        val imageUri = product.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.productImage.showProductImage(product.imageUri?.let { Uri.parse(it) })
        } else {
            holder.productImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}