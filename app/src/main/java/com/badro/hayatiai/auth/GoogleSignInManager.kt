package com.badro.hayatiai.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleSignInManager(private val context: Context) {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val credentialManager: CredentialManager = CredentialManager.create(context)

    suspend fun signInWithGoogle(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(com.badro.hayatiai.R.string.default_web_client_id))
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            // ⚡ لا تستخدم activity، الـ Credential Manager يحتاج context
            val result: GetCredentialResponse = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential
            val googleIdToken =
                credential.data.getString("com.google.android.libraries.identity.GOOGLE_ID_TOKEN")

            if (googleIdToken != null) {
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                firebaseAuth.signInWithCredential(firebaseCredential).await()
                onSuccess()
            } else {
                onFailure("Google ID Token is null")
            }
        } catch (e: GetCredentialException) {
            Log.e("GoogleSignInManager", "Error: ${e.message}")
            onFailure("Google sign-in failed: ${e.message}")
        } catch (e: Exception) {
            Log.e("GoogleSignInManager", "Error: ${e.message}")
            onFailure("Unexpected error: ${e.message}")
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    fun getCurrentUser() = firebaseAuth.currentUser
}
