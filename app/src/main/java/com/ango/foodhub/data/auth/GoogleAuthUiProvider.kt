package com.ango.foodhub.data.auth

import android.content.Context
import android.util.Log


import com.ango.foodhub.ui.constid.GoogleServiceClientID

import androidx.credentials.Credential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import com.ango.foodhub.data.model.GoogleAccount
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/*

class GoogleAuthUiProvider {
    suspend fun  signIn(
        activityContext: Context,
        credentialManager: CredentialManager
    ): GoogleAccount{
        val creds = credentialManager.getCredential(
            activityContext,
            getCredentialRequest()

        ).credential
        return handleCredentials(creds)

    }

    fun handleCredentials(creds: Credential):GoogleAccount{
        when{
            creds is CustomCredential && creds.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                val googleIdTokenCredential = creds as GoogleIdTokenCredential
                Log.d("GoogleAuthUiProvider", "ID Token: ${googleIdTokenCredential.idToken}")

                return GoogleAccount(
                token = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName ?:"",
                    photoUrl = googleIdTokenCredential.profilePictureUri.toString()

                )
            }
            else -> throw IllegalArgumentException("Invalid credential type")

        }
    }


}


 private fun getCredentialRequest(): GetCredentialRequest{
    return GetCredentialRequest.Builder()
        .addCredentialOption(
            GetSignInWithGoogleOption.Builder(
                GoogleServiceClientID
            ).build()

        )
        .build()
}*/

/*
package com.ango.foodhub.data.auth

import android.content.Context
// REMOVA: import android.credentials.Credential
// REMOVA: import android.credentials.GetCredentialRequest

// USE ESTES:
import androidx.credentials.Credential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import com.ango.foodhub.data.model.GoogleAccount
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential


















class GoogleAuthUiProvider {
    suspend fun signIn(
        activityContext: Context,
        credentialManager: CredentialManager
    ): GoogleAccount {
        val creds = credentialManager.getCredential(
            activityContext,
            getCredentialRequest()
        ).credential
        return handleCredentials(creds)
    }

    fun handleCredentials(creds: Credential): GoogleAccount {
        when {
            creds is CustomCredential && creds.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                // A forma correta de criar o objeto a partir dos dados extras
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(creds.data)

                Log.d("GoogleAuthUiProvider", "Token obtido com sucesso!")

                return GoogleAccount(
                    token = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName ?: "",
                    photoUrl = googleIdTokenCredential.profilePictureUri.toString()
                )
            }
            else -> throw IllegalStateException("Tipo de credencial não reconhecido: ${creds.type}")
        }
    }

    private fun getCredentialRequest(): GetCredentialRequest {
        return GetCredentialRequest.Builder()
            .addCredentialOption(
                GetSignInWithGoogleOption.Builder(
                    GoogleServiceClientID
                ).build()
            )
            .build()
    }

}

*/







class GoogleAuthUiProvider {

    suspend fun signIn(
        activityContext: Context,
        credentialManager: CredentialManager
    ): GoogleAccount {
        // O .getCredential retorna um GetCredentialResponse,
        // e o .credential dentro dele é do tipo androidx.credentials.Credential
        val result = credentialManager.getCredential(
            context = activityContext,
            request = getCredentialRequest()
        )

        return handleCredentials(result.credential)
    }

    // O tipo aqui deve ser androidx.credentials.Credential
    private fun handleCredentials(creds: Credential): GoogleAccount {
        when {
            creds is CustomCredential && creds.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                // Aqui usamos a biblioteca da Google para converter a credencial customizada
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(creds.data)
                Log.d("GoogleIdTokenCredential","credencias da google: $googleIdTokenCredential")

                return GoogleAccount(
                    token = googleIdTokenCredential.idToken,
                    displayName = googleIdTokenCredential.displayName ?: "",
                    photoUrl = googleIdTokenCredential.profilePictureUri.toString()
                )
            }
            else -> throw IllegalArgumentException("Tipo de credencial inválido")
        }
    }

    private fun getCredentialRequest(): GetCredentialRequest {
        val googleIdOption = GetSignInWithGoogleOption.Builder(
            serverClientId = GoogleServiceClientID // Use a sua constante GoogleServiceClientID

        ).build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }
}


