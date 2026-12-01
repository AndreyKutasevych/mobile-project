package com.example.price_comparer.views.menu

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import com.example.price_comparer.helpers.ThemeSettings
import com.example.price_comparer.main.AppData
import com.example.price_comparer.views.login.LoginView
import com.example.price_comparer.views.map.ProductMapView
import com.example.price_comparer.views.product.ProductView
import com.example.price_comparer.views.productlist.ProductListView
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class MenuPresenter(private val view: MenuView) {

    private val auth = FirebaseAuth.getInstance()
    private val themeLabels = arrayOf("Light", "Dark", "Follow system")
    private val themeModes = intArrayOf(
        AppCompatDelegate.MODE_NIGHT_NO,
        AppCompatDelegate.MODE_NIGHT_YES,
        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    )

    init {
        view.showSignedInAs(auth.currentUser?.email ?: "unknown")
    }

    fun doViewProducts() {
        view.startActivity(Intent(view, ProductListView::class.java))
    }

    fun doViewMap() {
        view.startActivity(Intent(view, ProductMapView::class.java))
    }

    fun doAddProduct() {
        view.startActivity(Intent(view, ProductView::class.java))
    }

    fun doChooseTheme() {
        val selected = themeModes.indexOf(ThemeSettings.current(view)).coerceAtLeast(0)
        view.showThemeDialog(themeLabels, selected)
    }

    fun doSetTheme(index: Int) {
        Timber.i("Theme changed to ${themeLabels[index]}")
        ThemeSettings.save(view, themeModes[index])
    }

    fun doRequestSignOut() {
        view.showSignOutConfirmation()
    }

    fun doSignOut() {
        Timber.i("Signing out ${auth.currentUser?.email}")
        auth.signOut()
        AppData.clear()
        // Open login and clear the back stack so Back can't return to this user's screens
        val intent = Intent(view, LoginView::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        view.startActivity(intent)
    }
}