package com.ango.foodhub.ui.feature.food_item_details

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ango.foodhub.R
import com.ango.foodhub.data.model.FoodItem
import com.ango.foodhub.ui.feature.restaurant_detail.RestaurantDetails
import com.ango.foodhub.ui.feature.restaurant_detail.RestaurantDetailsHeader


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.FoodDetailsScreen(
    navController: NavController,
    foodItem: FoodItem,
    animatedVisibilityScope: AnimatedVisibilityScope

) {
    var count: MutableState<Int> = remember { mutableStateOf(0) }

    Column(modifier = Modifier
        .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
        ) {
        RestaurantDetailsHeader(
            animatedVisibilityScope =animatedVisibilityScope,
            imageUrl = foodItem.imageUrl,
            onBackButton = {},
            restaurantID = foodItem.id,
            onFavoriteButton = {}
        )


        RestaurantDetails(
            animatedVisibilityScope =animatedVisibilityScope,
            title = foodItem.name,
            restaurantID = foodItem.id,
            description = foodItem.description
        )

        Row(
         modifier = Modifier
             .fillMaxWidth()

             .padding(16.dp)
        ){
            Text(
                text = "$${foodItem.price}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(Modifier.size(8.dp).weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(id = R.drawable.add), contentDescription = null,modifier = Modifier.clickable{count.value++})
                Spacer(Modifier.size(8.dp))
                Text(text = "${count.value}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(8.dp))
                Image(painterResource(id = R.drawable.minus), contentDescription = null,modifier = Modifier.clickable{count.value--})

            }
        }


        Spacer(Modifier.weight(1f))
        Button(onClick = {},modifier = Modifier.padding(8.dp)){
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(32.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(id = R.drawable.cart),contentDescription = null, )
                Spacer(Modifier.size(8.dp))
                Text(text = "Add to Cart".uppercase(),style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center )
            }
        }

    }

}
/*
@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun  previFoodDetailsScreen() {
    FoodDetailsScreen()

}

 */