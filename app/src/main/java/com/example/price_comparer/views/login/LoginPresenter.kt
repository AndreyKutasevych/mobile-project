package com.example.price_comparer.views.login

import android.content.Intent
import android.util.Patterns
import com.example.price_comparer.views.menu.MenuView
import com.example.price_comparer.main.AppData
import com.example.price_comparer.models.CloudSync
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber

class LoginPresenter(private val view: LoginView) {
    var isLoading = false
        private set

    private val auth = FirebaseAuth.getInstance()

    fun isSignedIn(): Boolean = auth.currentUser != null

    fun doSignIn(email: String, password: String) {
        if (!validate(email, password)) return
        view.setBusy(true)
        handleResult(auth.signInWithEmailAndPassword(email, password), "Sign in")
    }

    fun doRegister(email: String, password: String) {
        if (!validate(email, password)) return
        view.setBusy(true)
        handleResult(auth.createUserWithEmailAndPassword(email, password), "Registration")
    }
    private fun handleResult(task: Task<AuthResult>, action: String) {
        task.addOnCompleteListener(view) { result ->
            view.setBusy(false)
            if (result.isSuccessful) {
                Timber.i("$action succeeded")
                doOpenMain()
            } else {
                Timber.w(result.exception, "$action failed")
                view.showError(result.exception?.message ?: "$action failed")
            }
        }
    }

    private fun validate(email: String, password: String): Boolean {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            view.showEmailError("Enter a valid email")
            return false
        }
        if (password.length < 6) {
            view.showPasswordError("At least 6 characters")
            return false
        }
        return true
    }

    fun doOpenMain() {
        isLoading = true
        val uid = auth.currentUser!!.uid
        AppData.initialize(view, uid)

        CloudSync.download { cloudProducts ->
            if (cloudProducts != null) {
                AppData.products.replaceAll(cloudProducts)
            } else {
                CloudSync.upload(AppData.products.findAll())
            }
            isLoading = false
            view.startActivity(Intent(view, MenuView::class.java))
            view.finish()
        }
    }
}