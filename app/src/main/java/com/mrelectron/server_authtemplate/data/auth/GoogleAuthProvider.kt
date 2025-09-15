package com.mrelectron.server_authtemplate.data.auth

import android.content.Context
import androidx.credentials.Credential
import com.mrelectron.server_authtemplate.data.model.GoogleAccount
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.mrelectron.server_authtemplate.GoogleServerClient

class GoogleAuthProvider {
    suspend fun singIn(
        activityContext : Context,
        credentialMangager : CredentialManager,

    ): GoogleAccount {
        val creds = credentialMangager.getCredential(
            activityContext,
            getCredentaialRequest()
        )
        return handelCredential(creds.credential)

    }

    // Handel for errors
    fun handelCredential(creds : Credential): GoogleAccount{
        when {
            creds is CustomCredential && creds.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(creds.data)
                return GoogleAccount(
                    token = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName ?: "",
                    profileUri = googleIdTokenCredential.profilePictureUri.toString()
                )
            }

            else -> {
                throw IllegalStateException("Invalid credential type")
            }
        }
    }

    private fun getCredentaialRequest(): GetCredentialRequest{
            return GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetSignInWithGoogleOption.Builder(
                        GoogleServerClient // Make sure replace with your client id
                    ).build()
                ).build()
    }
}
