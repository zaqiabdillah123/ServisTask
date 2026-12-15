package com.servistrack.app.ui.auth

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.FacebookSdk
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import org.json.JSONObject
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

/**
 * Helper untuk Facebook Login (Facebook Android SDK 17.1.0)
 */
class FacebookLoginHelper(private val activity: Activity) {

    private val callbackManager = CallbackManager.Factory.create()
    private var loginCallback: FacebookLoginCallback? = null

    init {
        if (!FacebookSdk.isInitialized()) {
            FacebookSdk.sdkInitialize(activity.applicationContext)
        }
    }

    fun login(callback: FacebookLoginCallback) {
        this.loginCallback = callback

        LoginManager.getInstance().logInWithReadPermissions(
            activity,
            listOf("public_profile", "email")
        )
        LoginManager.getInstance()
            .registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                override fun onSuccess(loginResult: LoginResult) {
                    fetchUserProfile(loginResult.accessToken)
                }

                override fun onCancel() {
                    loginCallback?.onFacebookLoginError(Exception("Facebook login dibatalkan"))
                    loginCallback = null
                }

                override fun onError(error: FacebookException) {
                    Log.e("FacebookLogin", "Login error", error)
                    loginCallback?.onFacebookLoginError(error)
                    loginCallback = null
                }
            })
    }

    private fun fetchUserProfile(accessToken: AccessToken) {
        val request = GraphRequest.newMeRequest(accessToken) { jsonObject, response ->
            if (response?.error != null) {
                val errorMessage = response.error?.errorMessage ?: "Unknown error"
                Log.e("FacebookLogin", "Graph error: $errorMessage")
                loginCallback?.onFacebookLoginError(Exception(errorMessage))
            } else {
                val profile = parseProfile(jsonObject, accessToken.userId)
                loginCallback?.onFacebookLoginSuccess(profile)
            }
            loginCallback = null
        }

        val parameters = android.os.Bundle().apply {
            putString("fields", "id,name,email,picture.type(large)")
        }
        request.parameters = parameters
        request.executeAsync()
    }

    private fun parseProfile(json: JSONObject?, userId: String?): FacebookProfile {
        val id = json?.optString("id") ?: userId ?: ""
        val name = json?.optString("name") ?: ""
        val email = json?.optString("email") ?: ""
        val pictureUrl =
            json?.optJSONObject("picture")?.optJSONObject("data")?.optString("url") ?: ""
        return FacebookProfile(id = id, name = name, email = email, pictureUrl = pictureUrl)
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return callbackManager.onActivityResult(requestCode, resultCode, data)
    }

    fun logout() {
        LoginManager.getInstance().logOut()
    }
}

data class FacebookProfile(
    val id: String,
    val name: String,
    val email: String,
    val pictureUrl: String
)

interface FacebookLoginCallback {
    fun onFacebookLoginSuccess(profile: FacebookProfile)
    fun onFacebookLoginError(exception: Exception)
}
