package com.example.price_comparer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import timber.log.Timber
import kotlin.random.Random
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.Product

class AddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    private var editingId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        priceInput = findViewById(R.id.priceInput)

        findViewById<Button>(R.id.saveButton).setOnClickListener { saveProduct() }
        findViewById<Button>(R.id.cancelButton).setOnClickListener { finish() }
        findViewById<Button>(R.id.imagePickerButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }
        imagePreview = findViewById(R.id.imageViewAdd)

        editingId = intent.getLongExtra("id", -1L).takeIf { it != -1L }

        editingId?.let {
            Timber.d("Editing product id=$it")
            findViewById<TextView>(R.id.formTitle).text = "Edit Product"
            loadExistingProduct(it)
        }
    }

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access.
                }
                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    private fun loadExistingProduct(id: Long) {
        val product = AppData.products.findOne(id)

        if (product == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        titleInput.setText(product.title)
        descriptionInput.setText(product.description)
        priceInput.setText(product.price.toString())
        selectedImageUri = product.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }

    }

    private fun saveProduct() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        // Blank price -> random default (intentional)
        val price = priceInput.text.toString().toDoubleOrNull()
            ?: ((Random.nextDouble(1.0, 10.0) * 100).toInt() / 100.0)

        val product = Product(
            id = editingId ?: 0L,
            title = title,
            description = description,
            price = price,
            imageUri = selectedImageUri?.toString()   // ← the missing part
        )

        try {
            if (editingId == null) {
                AppData.products.create(product)
                Toast.makeText(this, "Product created", Toast.LENGTH_SHORT).show()
            } else {
                AppData.products.update(product)
                Toast.makeText(this, "Product updated", Toast.LENGTH_SHORT).show()
            }
            finish()
        } catch (e: IllegalArgumentException) {
            // Thrown by Product.validate() inside create()/update()
            Timber.w("Save rejected: ${e.message}")
            if (title.isBlank()) titleInput.error = e.message
            Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
        }
    }
}