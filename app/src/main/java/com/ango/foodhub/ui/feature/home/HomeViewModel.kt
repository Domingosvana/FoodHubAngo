package com.ango.foodhub.ui.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ango.foodhub.data.FoodApi
import com.ango.foodhub.data.model.Category
import com.ango.foodhub.data.model.Restaurants
import com.ango.foodhub.data.remote.ApiResponse
import com.ango.foodhub.data.remote.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(private val foodApi: FoodApi): ViewModel() {


    private val _uiState = MutableStateFlow<HomeScreenState>(HomeScreenState.Loading)
    val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<HomeScreenNavigationEvents?>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    var categories = emptyList<Category>()
    var restaurants = emptyList<Restaurants>()


    init{
        viewModelScope.launch {
          categories = getCategories()
          restaurants = getPopularRestaurants()

            if (categories.isNotEmpty() && restaurants.isNotEmpty()){
                _uiState.value = HomeScreenState.Success

            }else {
                _uiState.value = HomeScreenState.Empty
            }
        }

    }

  suspend  fun getCategories(): List<Category>{

            var list = emptyList<Category>()
            val response = safeApiCall {
                foodApi.getCategories()
            }

            when(response){
                is ApiResponse.Success -> {
                    list = response.data.data
                   // _uiState.value = HomeScreenState.Success
                }
              //  is ApiResponse.Error -> {
                //    _uiState.value = HomeScreenState.Empty
                //}

                else -> {
                 //   _uiState.value = HomeScreenState.Empty
                }
            }

        return list

    }

   suspend fun getPopularRestaurants(): List<Restaurants>{

        var list = emptyList<Restaurants>()
        val response = safeApiCall {
            foodApi.getRestaurants(40.7128,-74.0060)
        }

        when(response){
            is ApiResponse.Success -> {
                list = response.data.data
               // _uiState.value = HomeScreenState.Success
            }
          //  is ApiResponse.Error -> {
               // _uiState.value = HomeScreenState.Empty
           // }

            else -> {

            }
        }
       return list




    }



    fun onRestaurantSelected(it:Restaurants){
        viewModelScope.launch {
            _navigationEvent.emit(
                HomeScreenNavigationEvents.NavigateToDetail(
                    it.name,
                    it.imageUrl,
                    it.id
                )
            )
        }
    }








    sealed class HomeScreenState{
        object Loading: HomeScreenState()
        object Empty: HomeScreenState()
        object Success: HomeScreenState()
    }


    sealed class HomeScreenNavigationEvents{
        data class NavigateToDetail(
            val name:String, val imageUrl:String,val id: String
        ): HomeScreenNavigationEvents()
    }



}