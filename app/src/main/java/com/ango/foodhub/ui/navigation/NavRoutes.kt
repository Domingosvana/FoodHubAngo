package com.ango.foodhub.ui.navigation

import com.ango.foodhub.data.model.FoodItem
import kotlinx.serialization.Serializable




@Serializable
sealed interface NavRoute

@Serializable
object Login : NavRoute

@Serializable
object SignUp : NavRoute

@Serializable
object Home : NavRoute

@Serializable
object AuthScreen : NavRoute

@Serializable
data class RestaurantDetails(
    val restaurantId: String,
    val restaurantName: String,
    val restaurantImageUrl:String,
    //val restaurantDescription: String
)


@Serializable
data class FoodDetails (
        val foodItem: FoodItem
        )