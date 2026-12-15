package com.servistrack.app.ui.auth

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import java.util.concurrent.ConcurrentHashMap

/**
 * Helper untuk Google Sign-In menggunakan legacy Google Sign-In API
 * Lebih stabil dan tidak memerlukan google-services.json untuk basic profile
 */
class GoogleSignInHelper(private val activity: Activity) {

    private val googleSignInClient: GoogleSignInClient = GoogleSignIn.getClient(
        activity,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
    )

    /**
     * Memulai alur Google Sign-In
     */
    fun signIn(callback: GoogleSignInCallback) {
        val requestId = System.currentTimeMillis().toString()
        CALLBACKS[requestId] = callback

        val signInIntent = googleSignInClient.signInIntent
        signInIntent.putExtra(EXTRA_REQUEST_ID, requestId)
        activity.startActivityForResult(signInIntent, REQUEST_CODE_GOOGLE_SIGN_IN)
    }

    /**
     * Handle hasil dari onActivityResult
     * Harus dipanggil di MainActivity.onActivityResult()
     */
    fun handleSignInResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode == REQUEST_CODE_GOOGLE_SIGN_IN && data != null) {
            val requestId = data.getStringExtra(EXTRA_REQUEST_ID)
            val callback = requestId?.let { CALLBACKS.remove(it) }
            if (callback == null) return true

            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task, callback)
            return true
        }
        return false
    }

    private fun handleSignInResult(
        task: Task<GoogleSignInAccount>,
        callback: GoogleSignInCallback
    ) {
        try {
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                callback.onGoogleSignInSuccess(account)
            } else {
                callback.onGoogleSignInError(Exception("Google account is null"))
            }
        } catch (e: ApiException) {
            Log.e("GoogleSignIn", "Sign in failed: ${e.statusCode}", e)
            callback.onGoogleSignInError(e)
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "Sign in error", e)
            callback.onGoogleSignInError(e)
        }
    }

    fun signOut() {
        googleSignInClient.signOut()
    }

    companion object {
        const val REQUEST_CODE_GOOGLE_SIGN_IN = 9001
        private const val EXTRA_REQUEST_ID = "google_sign_in_request_id"
        private val CALLBACKS = ConcurrentHashMap<String, GoogleSignInCallback>()
    }
}
