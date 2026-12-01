package com.example.price_comparer.views.product

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.price_comparer.R
import com.example.price_comparer.helpers.showProductImage
import com.example.price_comparer.models.Product

class ProductView : AppCompatActivity() {

    private lateinit var presenter: ProductPresenter

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var imagePreview: ImageView

    private lateinit var departmentInput: AutoCompleteTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)
        departmentInput = findViewById(R.id.departmentInput)
        val departments = resources.getStringArray(R.array.departments)
        departmentInput.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                departments
            )
        )

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        priceInput = findViewById(R.id.priceInput)
        imagePreview = findViewById(R.id.imageViewAdd)

        presenter = ProductPresenter(this)

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            presenter.doAddOrSave(
                titleInput.text.toString().trim(),
                descriptionInput.text.toString().trim(),
                priceInput.text.toString(),
                departmentInput.text.toString()
            )
        }
        findViewById<Button>(R.id.cancelButton).setOnClickListener { presenter.doCancel() }
        findViewById<Button>(R.id.imagePickerButton).setOnClickListener { presenter.doSelectImage() }
        findViewById<Button>(R.id.setLocationButton).setOnClickListener { presenter.doSetLocation() }
    }

    fun showProduct(product: Product) {
        findViewById<TextView>(R.id.formTitle).text = "Edit Product"
        imagePreview.transitionName = "product_image_${product.id}"
        titleInput.setText(product.title)
        descriptionInput.setText(product.description)
        priceInput.setText(product.price.toString())
        departmentInput.setText(product.department, false)
        updateImage(product.imageUri?.let { Uri.parse(it) })
        showLocation(product.latitude, product.longitude)
    }

    fun showLocation(latitude: Double?, longitude: Double?) {
        findViewById<TextView>(R.id.locationText).text =
            if (latitude != null && longitude != null)
                "📍 %.4f, %.4f".format(latitude, longitude)
            else
                "No shop location set"
    }

    fun updateImage(uri: Uri?) {
        imagePreview.showProductImage(uri)
    }

    fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun showError(message: String) {
        titleInput.error = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}