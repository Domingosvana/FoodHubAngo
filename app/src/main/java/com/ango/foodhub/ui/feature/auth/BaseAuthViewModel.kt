package com.ango.foodhub.ui.feature.auth

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ango.foodhub.data.FoodApi
import com.ango.foodhub.data.auth.GoogleAuthUiProvider
import com.ango.foodhub.data.model.OAuthRequest
import com.ango.foodhub.data.remote.ApiResponse
import com.ango.foodhub.data.remote.safeApiCall
import kotlinx.coroutines.launch

abstract class BaseAuthViewModel(open val foodApi: FoodApi): ViewModel() {

    var error : String = ""
    var errorDescription = ""
  private val googleAuthUiProvider = GoogleAuthUiProvider()

    abstract fun loading()

    abstract fun onGoogleError(msg:String)
    //abstract fun (msg: String)
    abstract fun onSocialLoginSucess(token: String)


    fun onGoogleClicked(context: ComponentActivity) {
        initiateGoogleLogin(context)
    }



  protected  fun initiateGoogleLogin(context: ComponentActivity) {

      viewModelScope.launch {

          loading()

          try {
              val response =
                  googleAuthUiProvider.signIn(context, CredentialManager.create(context))

              fetchFoodAppToken(response.token,"google"){
                  onGoogleError(it)
              }
              /*  if (response != null){
                      val request = OAuthRequest(
                          token = response.token, provider = "google"
                      )
                      val res = foodApi.oAuth(request)
                      if(res.token.isNotEmpty()){
                          onSocialLoginSucess(res.token)
                      }else{
                          onGoogleError("Failed")
                      }

                  }else{
                      onGoogleError("failed")
                  }
                  */

          } catch (e: Throwable) {
              onGoogleError(e.message.toString())
          }
// Se chegou aqui sem lançar exceção, temos um objeto
// ISSO AQUI É ESSENCIAL PARA VOCÊ VER O ERRO NO LOGCAT
          // Log.e("GOOGLE_ERROR", "Erro detalhado: ${e.message}")
          // _uiState.value = SignInEvent.Error
      }
  }

          fun fetchFoodAppToken(token:String,provider:String,onError:(String) -> Unit){
          viewModelScope.launch {
              val request = OAuthRequest(token = token, provider = provider)

              val res = safeApiCall { foodApi.oAuth(request) }

              when(res){
                  is ApiResponse.Success -> {onSocialLoginSucess(res.data.token)}

                  else ->{
                      val error = (res as? ApiResponse.Error)?.code
                      if(error != null){
                          when(error){
                              401 -> onError("Invalid Token")
                              500 -> onError("Server Error")
                              404 -> onError("Failed")
                              else -> onError("Failed")
                          }

                      }else {
                          onError("Failed")
                      }
                  }
              }

          }




  }





}