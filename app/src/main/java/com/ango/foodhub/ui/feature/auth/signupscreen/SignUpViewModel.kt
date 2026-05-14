package com.ango.foodhub.ui.feature.auth.signupscreen

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ango.foodhub.data.FoodApi
import com.ango.foodhub.data.FoodHubSession
import com.ango.foodhub.data.model.SignUpRequest
import com.ango.foodhub.data.remote.ApiResponse
import com.ango.foodhub.data.remote.safeApiCall
import com.ango.foodhub.ui.feature.auth.AuthScreenViewModel.AuthEvent
import com.ango.foodhub.ui.feature.auth.AuthScreenViewModel.AuthNavigationEvent
import com.ango.foodhub.ui.feature.auth.BaseAuthViewModel
import com.ango.foodhub.ui.feature.auth.login.SignInViewModel.SigInNavigationEvent
import com.ango.foodhub.ui.feature.auth.login.SignInViewModel.SignInEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SignUpViewModel @Inject constructor(
    override val foodApi: FoodApi,
    val session: FoodHubSession
) : BaseAuthViewModel(foodApi) {

    private val _uiState = MutableStateFlow<SignupEvent>(SignupEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SigupNavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()



    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()


    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    fun onEmailChange(email: String) {
        _email.value = email
    }

    fun onPasswordChange(password: String) {
        _password.value = password
    }

    fun onNameChange(name: String) {
        _name.value = name
    }


    fun onLoginClicked(){
        viewModelScope.launch {
            _navigationEvent.emit(SigupNavigationEvent.NavigateToLogin)
        }
    }
//lingohut
//ifixit
   fun onSignUpClick() {
    _uiState.value = SignupEvent.Loading
    viewModelScope.launch {


        // delay(2000)
        //  _uiState.value = SignupEvent.Success
        //_navigationEvent.emit(SigupNavigationEvent.NavigateToHome)


        try {
            val response = safeApiCall {
                foodApi.signUp(
                    SignUpRequest(
                        name = name.value,
                        email = email.value,
                        password = password.value
                    )
                )
            }

            when(response){
                is ApiResponse.Success -> {
                        _uiState.value = SignupEvent.Success
                    session.storeToken(response.data.token)
                        _navigationEvent.emit(SigupNavigationEvent.NavigateToHome)

                }

                else -> {
                    val erro = (response as? ApiResponse.Error)?.code?:0
                    error = "Sign In Failed"
                    errorDescription = "Failed to sing up"
                    when(erro){
                        400 ->{
                            error = "Invalid Credintials"
                            errorDescription = "Please enter correct detail"
                        }
                    }
                    _uiState.value = SignupEvent.Error
                }
            }


        } catch (e: Exception) {
            e.printStackTrace()
            _uiState.value = SignupEvent.Error

        }

        //delay(2000)

    }
}




    override fun loading() {
        viewModelScope.launch {
            _uiState.value =SignupEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google Sign In Failed"
            _uiState.value = SignupEvent.Error
            //_navigationEvent.emit(SigupNavigationEvent.ShowErrorDialog)
        }
    }

    override fun onSocialLoginSucess(token: String) {
        viewModelScope.launch {
            session.storeToken(token)
            _uiState.value = SignupEvent.Success
            _navigationEvent.emit( SigupNavigationEvent.NavigateToHome)
        }
    }






   /* fun onGoogleSignInClicked(context: Context) {
        initiateGoogleLogin(foodApi, context as ComponentActivity)

        /*  viewModelScope.launch {

              _uiState.value = SignInEvent.Loading

              try {

                  val response = googleAuthUiProvider.signIn(

                      context,

                      CredentialManager.create(context)

                  )


  // Se chegou aqui sem lançar exceção, temos um objeto

                  _uiState.value = SignInEvent.Success

                  _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)


              } catch (e: Exception) {

  // ISSO AQUI É ESSENCIAL PARA VOCÊ VER O ERRO NO LOGCAT

                  Log.e("GOOGLE_ERROR", "Erro detalhado: ${e.message}")

                  e.printStackTrace()

                  _uiState.value = SignInEvent.Error

              }

          }

          */

    }

    */








    sealed class SigupNavigationEvent {
        object NavigateToHome : SigupNavigationEvent()
        object NavigateToLogin : SigupNavigationEvent()


    }


    sealed class SignupEvent {
        object Nothing : SignupEvent()
        object Loading : SignupEvent()
        object Success : SignupEvent()

        object Error : SignupEvent()


    }



}