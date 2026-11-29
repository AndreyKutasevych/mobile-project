package com.example.price_comparer.models

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import timber.log.Timber

data class CloudProductList(var products: List<Product> = emptyList())

object CloudSync {

    private val db = FirebaseFirestore.getInstance()
    private fun userDoc(): DocumentReference? =
        FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
            db.collection("users").document(uid)
        }

    fun upload(products: List<Product>) {
        val doc = userDoc() ?: return
        doc.set(CloudProductList(products))
            .addOnSuccessListener { Timber.d("Uploaded ${products.size} products") }
            .addOnFailureListener { e -> Timber.e(e, "Upload failed") }
    }

    fun download(onDone: (List<Product>?) -> Unit) {
        val doc = userDoc() ?: return onDone(null)
        doc.get()
            .addOnSuccessListener { snapshot ->
                val products = snapshot.toObject(CloudProductList::class.java)?.products
                Timber.d("Downloaded ${products?.size ?: "no"} products")
                onDone(products)
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Download failed")
                onDone(null)
            }
    }
}