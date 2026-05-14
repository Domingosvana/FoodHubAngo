package com.ango.foodhub.data


import com.ango.foodhub.data.model.AuthResponse
import com.ango.foodhub.data.model.CategoriesResponse
import com.ango.foodhub.data.model.FooditemResponse
import com.ango.foodhub.data.model.OAuthRequest
import com.ango.foodhub.data.model.RestaurantsResponse
import com.ango.foodhub.data.model.SignInRequest
import com.ango.foodhub.data.model.SignUpRequest
import com.ango.foodhub.data.model.SignUpResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FoodApi {

    @GET("/categories")
    suspend fun getCategories(): Response<CategoriesResponse>

    @GET("/restaurants")
    suspend fun getRestaurants(
        @Query("lat")lat: Double,
        @Query("lon")lon: Double
    ): Response<RestaurantsResponse>





    @POST("/auth/signup")
    suspend fun signUp(@Body request: SignUpRequest):  Response<AuthResponse>



    @POST("/auth/login")
    suspend fun signIn(@Body request: SignInRequest):  Response<AuthResponse>


    @POST("/auth/oauth")
    suspend fun oAuth(@Body request: OAuthRequest): Response<AuthResponse>


    @GET("/restaurants/{restaurantId}/menu")
    suspend fun getFoodItemForRestaurant(@Path("restaurantId")restaurantId: String): Response<FooditemResponse>





}