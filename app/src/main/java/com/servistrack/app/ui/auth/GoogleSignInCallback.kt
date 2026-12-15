package com.servistrack.app.ui.auth

import com.google.android.gms.auth.api.signin.GoogleSignInAccount

/**
 * Callback interface untuk Google Sign-In
 */
interface GoogleSignInCallback {
    fun onGoogleSignInSuccess(account: GoogleSignInAccount)
    fun onGoogleSignInError(exception: Exception)
}
