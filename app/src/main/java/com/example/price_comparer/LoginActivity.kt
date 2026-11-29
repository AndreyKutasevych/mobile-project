package com.example.price_comparer

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.CloudSync
import com.example.price_comparer.views.menu.MenuView
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class LoginActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (auth.currentUser != null) {
            openMain()
            return
        }

        setContentView(R.layout.activity_login)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        registerButton = findViewById(R.id.registerButton)

        loginButton.setOnClickListener { signIn() }
        registerButton.setOnClickListener { register() }
    }

    private fun signIn() {
        val (email, password) = readInputs() ?: return
        setBusy(true)
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                setBusy(false)
                if (task.isSuccessful) {
                    Timber.i("Signed in as $email")
                    openMain()
                } else {
                    Timber.w(task.exception, "Sign in failed")
                    Toast.makeText(this, task.exception?.message ?: "Sign in failed", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun register() {
        val (email, password) = readInputs() ?: return
        setBusy(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                setBusy(false)
                if (task.isSuccessful) {
                    Timber.i("Registered $email")
                    openMain()
                } else {
                    Timber.w(task.exception, "Registration failed")
                    Toast.makeText(this, task.exception?.message ?: "Registration failed", Toast.LENGTH_LONG).show()
                }
            }
    }

    // Returns (email, password) if valid, otherwise shows the error and returns null.
    private fun readInputs(): Pair<String, String>? {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Enter a valid email"
            return null
        }
        if (password.length < 6) {
            passwordInput.error = "At least 6 characters"
            return null
        }
        return email to password
    }

    private fun setBusy(busy: Boolean) {
        loginButton.isEnabled = !busy
        registerButton.isEnabled = !busy
    }

    private fun openMain() {
        val uid = auth.currentUser!!.uid
        AppData.initialize(this, uid)

        CloudSync.download { cloudProducts ->
            if (cloudProducts != null) {
                AppData.products.replaceAll(cloudProducts)
            } else {
                CloudSync.upload(AppData.products.findAll())
            }
            startActivity(Intent(this, MenuView::class.java))
            finish()
        }
    }
}