package com.example.price_comparer.helpers

import android.net.Uri
import android.widget.ImageView
import timber.log.Timber

fun ImageView.showProductImage(uri: Uri?) {
    if (uri != null) {
        try {
            setImageURI(uri)
            if (drawable != null) return
        } catch (e: SecurityException) {
            Timber.w("No permission for image $uri, using placeholder")
        }
    }
    setImageResource(android.R.drawable.ic_menu_gallery)
}