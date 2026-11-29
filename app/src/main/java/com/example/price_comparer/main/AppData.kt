package com.example.price_comparer.main

import android.content.Context
import com.example.price_comparer.models.ShoppingList
import java.io.File

object AppData {
    lateinit var products: ShoppingList
        private set
    private var currentUid: String? = null

    fun initialize(context: Context, uid: String) {
        if (uid == currentUid) return          // already loaded for this user
        products = ShoppingList(File(context.filesDir, "products_$uid.json"))
        currentUid = uid
    }

    fun clear() {
        currentUid = null
    }
}