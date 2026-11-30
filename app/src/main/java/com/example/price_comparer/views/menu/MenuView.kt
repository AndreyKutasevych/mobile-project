package com.example.price_comparer.views.menu

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.price_comparer.R

class MenuView : AppCompatActivity() {

    private lateinit var presenter: MenuPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        presenter = MenuPresenter(this)

        findViewById<Button>(R.id.viewProductsButton).setOnClickListener { presenter.doViewProducts() }
        findViewById<Button>(R.id.addProductButton).setOnClickListener { presenter.doAddProduct() }
        findViewById<Button>(R.id.themeButton).setOnClickListener { presenter.doChooseTheme() }
        findViewById<Button>(R.id.signOutButton).setOnClickListener { presenter.doRequestSignOut() }
        findViewById<Button>(R.id.viewMapButton).setOnClickListener { presenter.doViewMap() }
    }

    fun showSignedInAs(email: String) {
        findViewById<TextView>(R.id.signedInText).text = "Signed in as $email"
    }

    fun showThemeDialog(labels: Array<String>, selected: Int) {
        AlertDialog.Builder(this)
            .setTitle("Theme")
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                presenter.doSetTheme(which)
                dialog.dismiss()
            }
            .show()
    }

    fun showSignOutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Sign out?")
            .setMessage("Your list stays saved and will be here when you sign back in.")
            .setPositiveButton("Sign out") { _, _ -> presenter.doSignOut() }
            .setNegativeButton("Cancel", null)
            .show()
    }
}