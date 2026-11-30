package com.example.price_comparer.views.product

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.Product
import timber.log.Timber
import kotlin.random.Random
import com.example.price_comparer.views.editlocation.EditLocationView

class ProductPresenter(private val view: ProductView) {

    var product = Product()
    var edit = false
    private lateinit var imageIntentLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var mapIntentLauncher: ActivityResultLauncher<Intent>

    init {
        val id = view.intent.getLongExtra("id", -1L)
        if (id != -1L) {
            val existing = AppData.products.findOne(id)
            if (existing != null) {
                edit = true
                product = existing.copy()
                view.showProduct(product)
            } else {
                view.showMessage("Product not found")
                view.finish()
            }
        }
        registerImagePickerCallback()
        registerImagePickerCallback()
        registerMapCallback()
    }
    fun doSetLocation() {
        val intent = Intent(view, EditLocationView::class.java)
        if (product.hasLocation()) {
            intent.putExtra("latitude", product.latitude!!)
            intent.putExtra("longitude", product.longitude!!)
        }
        mapIntentLauncher.launch(intent)
    }

    private fun registerMapCallback() {
        mapIntentLauncher =
            view.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.let { data ->
                        product.latitude = data.getDoubleExtra("latitude", 0.0)
                        product.longitude = data.getDoubleExtra("longitude", 0.0)
                        Timber.i("Location set: ${product.latitude}, ${product.longitude}")
                        view.showLocation(product.latitude, product.longitude)
                    }
                }
            }
    }



    fun doAddOrSave(title: String, description: String, priceText: String, department: String) {
        product.title = title
        product.description = description
        product.department = department
        product.price = priceText.toDoubleOrNull()
            ?: ((Random.nextDouble(1.0, 10.0) * 100).toInt() / 100.0)

        try {
            if (edit) {
                AppData.products.update(product)
                view.showMessage("Product updated")
            } else {
                AppData.products.create(product)
                view.showMessage("Product created")
            }
            view.finish()
        } catch (e: IllegalArgumentException) {
            // Thrown by Product.validate()
            Timber.w("Save rejected: ${e.message}")
            view.showError(e.message ?: "Invalid product")
        }
    }

    fun doCancel() {
        view.finish()
    }

    fun doSelectImage() {
        imageIntentLauncher.launch(arrayOf("image/*"))
    }

    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            view.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    try {
                        view.contentResolver.takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some providers may not grant persistable access.
                    }
                    product.imageUri = uri.toString()
                    view.updateImage(uri)
                }
            }
    }
}