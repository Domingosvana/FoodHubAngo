package com.ango.foodhub.ui.feature.auth.login


import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ango.foodhub.data.FoodApi
import com.ango.foodhub.data.FoodHubSession
import com.ango.foodhub.data.auth.GoogleAuthUiProvider
import com.ango.foodhub.data.model.OAuthRequest
import com.ango.foodhub.data.model.SignInRequest
import com.ango.foodhub.data.remote.ApiResponse
import com.ango.foodhub.data.remote.safeApiCall
import com.ango.foodhub.ui.constid.GoogleServiceClientID
import com.ango.foodhub.ui.feature.auth.BaseAuthViewModel

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel

class SignInViewModel @Inject constructor(
    override val foodApi: FoodApi,
    val session: FoodHubSession
) : BaseAuthViewModel(foodApi) {


  //  val googleAuthUiProvider = GoogleAuthUiProvider()

    override fun loading() {
        viewModelScope.launch {
            _uiState.value = SignInEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google Sign In failed"
            _uiState.value = SignInEvent.Error
        }
    }

    override fun onSocialLoginSucess(token: String) {
        viewModelScope.launch {
            session.storeToken(token)
            _uiState.value = SignInEvent.Success

            _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)
        }
    }


    private val _uiState = MutableStateFlow<SignInEvent>(SignInEvent.Nothing)

    val uiState = _uiState.asStateFlow()


    private val _navigationEvent = MutableSharedFlow<SigInNavigationEvent>()

    val navigationEvent = _navigationEvent.asSharedFlow()


    private val _email = MutableStateFlow("")

    val email = _email.asStateFlow()


    private val _password = MutableStateFlow("")

    val password = _password.asStateFlow()


    fun onEmailChange(email: String) {

        _email.value = email

    }


    fun onPasswordChange(password: String) {

        _password.value = password

    }


    fun onLoginClicked() {

        viewModelScope.launch {

            _navigationEvent.emit(SigInNavigationEvent.NavigateToSignUp)

        }

    }


    fun onSignInClick() {
        viewModelScope.launch {
            _uiState.value = SignInEvent.Loading
            val response = safeApiCall {
                foodApi.signIn(
                    SignInRequest(
                        email = email.value,
                        password = password.value
                    )
                )
            }
            when (response) {
                is ApiResponse.Success -> {
                    _uiState.value = SignInEvent.Success
                    session.storeToken(response.data.token)
                    _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)
                }

                else -> {
                    val errr = (response as? ApiResponse.Error)?.code ?: 0
                    error = "Sign In Failed"
                    errorDescription = "Failed to sign up"
                    when (errr) {
                        400 -> {
                            error = "Invalid Credintials"
                            errorDescription = "Please enter correct details."
                        }
                    }
                    _uiState.value = SignInEvent.Error
                }
            }
        }
    }

    /*fun onGoogleSignInClicked(context: Context) {
        initiateGoogleLogin()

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


    sealed class SigInNavigationEvent {

        object NavigateToSignUp : SigInNavigationEvent()

        object NavigateToHome : SigInNavigationEvent()

    }


    sealed class SignInEvent {

        object Nothing : SignInEvent()

        object Success : SignInEvent()

        object Error : SignInEvent()

        object Loading : SignInEvent()

    }


}





/*


@HiltViewModel
class SignInViewModel @Inject constructor(val foodApi: FoodApi) : ViewModel() {

    val googleAuthUiProvider = GoogleAuthUiProvider()


    private val _uiState = MutableStateFlow<SignInEvent>(SignInEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SigInNavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()




    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()



    fun onEmailChange(email: String) {
        _email.value = email
    }

    fun onPasswordChange(password: String) {
        _password.value = password
    }




    fun onLoginClicked(){
        viewModelScope.launch {
            _navigationEvent.emit(SigInNavigationEvent.NavigateToSignUp)
        }
    }


    fun onSignInClick() {

        viewModelScope.launch {
            _uiState.value = SignInEvent.Loading

            try{
                val response = foodApi.signIn(
                    SignInRequest(
                        email = email.value,
                        password = password.value
                    )
                )
                if (response.token.isNotEmpty()){
                    _uiState.value = SignInEvent.Success
                    _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)
                }
            }
            catch (e:Exception){
                e.printStackTrace()
                _uiState.value = SignInEvent.Error

            }




            //delay(2000)


        }



    }


    fun onGoogleSignInClicked(context: Context) {
        Log.d("TESTE_CLIQUE", "1. Clique detectado") // Se esse não aparecer, o problema é no Compose/Botão

        viewModelScope.launch {
            Log.d("TESTE_CLIQUE", "2. Dentro da Coroutine")
            _uiState.value = SignInEvent.Loading

            try {
                Log.d("TESTE_CLIQUE", "3. Chamando CredentialManager")
                val credentialManager = CredentialManager.create(context)

                Log.d("TESTE_CLIQUE", "4. Chamando provider.signIn com ID: $GoogleServiceClientID")
                val response = googleAuthUiProvider.signIn(context, credentialManager)

                Log.d("TESTE_CLIQUE", "5. Sucesso!")
            } catch (e: Exception) {
                // Use Log.wtf (What a Terrible Failure) para garantir que apareça em destaque
                Log.wtf("TESTE_CLIQUE", "ERRO CAPTURADO: ${e.message}", e)
            }
        }
    }

    sealed class SigInNavigationEvent {
        object NavigateToSignUp : SigInNavigationEvent()
        object NavigateToHome : SigInNavigationEvent()
    }

    sealed class SignInEvent {
        object Nothing : SignInEvent()
        object Success : SignInEvent()
        object Error : SignInEvent()
        object Loading : SignInEvent()
    }



}














/*

@HiltViewModel
class SignInViewModel @Inject constructor(
    val foodApi: FoodApi,
// val session: FoodHubSession
) :
    BaseAuthViewModel(foodApi) {

    private val _uiState = MutableStateFlow<SignInEvent>(SignInEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SigInNavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    fun onEmailChange(email: String) {
        _email.value = email
    }

    fun onPasswordChange(password: String) {
        _password.value = password
    }

    fun onSignInClick() {
        viewModelScope.launch {
            _uiState.value = SignInEvent.Loading
            val response = safeApiCall {
                foodApi.signIn(
                    SignInRequest(
                        email = email.value, password = password.value
                    )
                )
            }
            when (response) {
                is ApiResponse.Success -> {
                    _uiState.value = SignInEvent.Success
                    session.storeToken(response.data.token)
                    _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)
                }

                else -> {
                    val errr = (response as? ApiResponse.Error)?.code ?: 0
                    error = "Sign In Failed"
                    errorDescription = "Failed to sign up"
                    when (errr) {
                        400 -> {
                            error = "Invalid Credintials"
                            errorDescription = "Please enter correct details."
                        }
                    }
                    _uiState.value = SignInEvent.Error
                }
            }
        }
    }

    fun onSignUpClicked() {
        viewModelScope.launch {
            _navigationEvent.emit(SigInNavigationEvent.NavigateToSignUp)
        }
    }

    sealed class SigInNavigationEvent {
        object NavigateToSignUp : SigInNavigationEvent()
        object NavigateToHome : SigInNavigationEvent()
    }

    sealed class SignInEvent {
        object Nothing : SignInEvent()
        object Success : SignInEvent()
        object Error : SignInEvent()
        object Loading : SignInEvent()
    }

    override fun loading() {
        viewModelScope.launch {
            _uiState.value = SignInEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google Sign In Failed"
            _uiState.value = SignInEvent.Error
        }
    }

    override fun onFacebookError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Facebook Sign In Failed"
            _uiState.value = SignInEvent.Error
        }
    }

    override fun onSocialLoginSuccess(token: String) {
        viewModelScope.launch {
            session.storeToken(token)
            _uiState.value = SignInEvent.Success
            _navigationEvent.emit(SigInNavigationEvent.NavigateToHome)
        }
    }
}

 */