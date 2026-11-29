package com.example.price_comparer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.price_comparer.helpers.ThemeSettings
import com.example.price_comparer.main.AppData
import com.example.price_comparer.views.productlist.ProductListView
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.d("MainActivity created")

        findViewById<Button>(R.id.viewProductsButton).setOnClickListener {
            startActivity(Intent(this, ProductListView::class.java))
        }

        findViewById<Button>(R.id.addProductButton).setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        findViewById<Button>(R.id.themeButton).setOnClickListener {
            showThemeDialog()
        }
        findViewById<TextView>(R.id.signedInText).text =
            "Signed in as ${FirebaseAuth.getInstance().currentUser?.email ?: "unknown"}"

        findViewById<Button>(R.id.signOutButton).setOnClickListener {
            confirmSignOut()
        }
    }

    private fun confirmSignOut() {
        AlertDialog.Builder(this)
            .setTitle("Sign out?")
            .setMessage("Your list stays saved and will be here when you sign back in.")
            .setPositiveButton("Sign out") { _, _ -> signOut() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun signOut() {
        Timber.i("Signing out ${FirebaseAuth.getInstance().currentUser?.email}")
        FirebaseAuth.getInstance().signOut()
        AppData.clear()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun showThemeDialog() {
        val labels = arrayOf("Light", "Dark", "Follow system")
        val modes = intArrayOf(
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
        val selected = modes.indexOf(ThemeSettings.current(this)).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Theme")
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                Timber.i("Theme changed to ${labels[which]}")
                ThemeSettings.save(this, modes[which])
                dialog.dismiss()
            }
            .show()
    }
}