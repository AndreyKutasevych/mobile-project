package com.example.price_comparer.models

import android.widget.ImageView
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import timber.log.Timber
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class ShoppingList(private val file: File) {
    private val products = ArrayList<Product>()
    private lateinit var imagePreview: ImageView
    private val lastId = AtomicLong(0L)
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }
    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<Product>>() {}.type

        val loaded: ArrayList<Product> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        products.clear()
        products.addAll(loaded)

        lastId.set(products.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(products))
        CloudSync.upload(products)
    }



    fun findAll(): List<Product> {
        return products
    }

    fun create(product: Product) {
        product.validate()
        product.id = lastId.incrementAndGet()
        products.add(product)
        Timber.i("Created product id=${product.id}, title=${product.title}")
        save()
    }

    fun update(product: Product): Boolean {
        product.validate()
        val foundProduct = findOne(product.id)
        return if (foundProduct != null) {
            foundProduct.title = product.title
            foundProduct.description = product.description
            foundProduct.price = product.price
            foundProduct.imageUri = product.imageUri
            foundProduct.department = product.department
            foundProduct.latitude = product.latitude
            foundProduct.longitude = product.longitude
            Timber.i("Updated product id=${product.id}")
            save()
            true
        } else {
            Timber.w("Update failed: id=${product.id} not found")
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundProduct = findOne(id)
        return if (foundProduct != null) {
            products.remove(foundProduct)
            Timber.i("Deleted product id=$id")
            save()
            true
        } else {
            Timber.w("Delete failed: id=$id not found")
            false
        }
    }

    fun findOne(id: Long): Product? {
        return products.find { p -> p.id == id }
    }
    fun replaceAll(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        lastId.set(products.maxOfOrNull { it.id } ?: 0L)
        save()
    }
}