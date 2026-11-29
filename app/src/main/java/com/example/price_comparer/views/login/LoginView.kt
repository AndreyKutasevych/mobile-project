package com.example.price_comparer.views.login

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.price_comparer.R

class LoginView : AppCompatActivity() {

    private lateinit var presenter: LoginPresenter

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_Pricecomparer)
        presenter = LoginPresenter(this)
        splash.setKeepOnScreenCondition { presenter.isLoading }

        if (presenter.isSignedIn()) {
            presenter.doOpenMain()
            return
        }

        setContentView(R.layout.activity_login)

        setContentView(R.layout.activity_login)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        registerButton = findViewById(R.id.registerButton)

        loginButton.setOnClickListener {
            presenter.doSignIn(emailInput.text.toString().trim(), passwordInput.text.toString())
        }
        registerButton.setOnClickListener {
            presenter.doRegister(emailInput.text.toString().trim(), passwordInput.text.toString())
        }
    }

    fun showEmailError(message: String) {
        emailInput.error = message
    }

    fun showPasswordError(message: String) {
        passwordInput.error = message
    }

    fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    fun setBusy(busy: Boolean) {
        loginButton.isEnabled = !busy
        registerButton.isEnabled = !busy
        findViewById<View>(R.id.loginProgress).visibility = if (busy) View.VISIBLE else View.GONE
    }
}