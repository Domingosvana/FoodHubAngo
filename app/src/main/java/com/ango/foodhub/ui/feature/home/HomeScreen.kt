package com.ango.foodhub.ui.feature.home


import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.TopStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.ango.foodhub.R
import com.ango.foodhub.data.model.Category
import com.ango.foodhub.data.model.Restaurants
import com.ango.foodhub.ui.feature.restaurant_detail.RestaurantDetails
import com.ango.foodhub.ui.theme.Typography
import kotlinx.coroutines.flow.collectLatest

// implemetando uma funcao de extencao para animacao
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.HomeScreen(
    navController: NavController,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: HomeViewModel = hiltViewModel()) {

    LaunchedEffect( Unit ) {
        viewModel.navigationEvent.collectLatest {
            when(it){
                is HomeViewModel.HomeScreenNavigationEvents.NavigateToDetail -> {
                    navController.navigate(
                        com.ango.foodhub.ui.navigation.RestaurantDetails(
                            it.id,
                            it.name,
                            it.imageUrl
                        )
                    )
                }
                else -> {}
            }
        }
    }




    Column(modifier = Modifier.fillMaxSize()) {
        val uiState = viewModel.uiState.collectAsState()
        when(uiState.value){

            is HomeViewModel.HomeScreenState.Loading -> {
                Text(text = "Loading")
            }

            is HomeViewModel.HomeScreenState.Empty ->{
                Text(text = "Empty")
            }

            is HomeViewModel.HomeScreenState.Success ->{
                val categories = viewModel.categories
                CategoriesList(categories = categories, onCategorySelected  = {navController.navigate("category/${it.id}")})

                RestaurantList(
                    restaurant = viewModel.restaurants,
                    onRestaurantSelected = { viewModel.onRestaurantSelected(it) },
                    animatedVisibilityScope = animatedVisibilityScope
                )
            }
        }
    }




}













@Composable
fun CategoriesList(categories: List<Category>,onCategorySelected:(Category)-> Unit) {

    LazyRow() {
        items(categories){
           CategoryItem(category = it, onCategorySelected = onCategorySelected)
        }
    }



}



// implemetando uma funcao de extencao para animacao

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantList(
    animatedVisibilityScope: AnimatedVisibilityScope,
    restaurant: List<Restaurants>, 
    onRestaurantSelected:(Restaurants)-> Unit) {

    Column() {
        Row() {
            Text(
                text = "Popular Restaurants",
                style = Typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
            Spacer(Modifier.weight(1f))

            TextButton(onClick = {}) {
                Text(text = "View All", style =Typography.bodySmall )
            }
        }
    }


    LazyRow() {
        items(restaurant){
            RestaurantItem(
                restaurants = it, onRestaurantSelected = onRestaurantSelected,
                animatedVisibilityScope =animatedVisibilityScope            )
        }
    }



}

// implemetando uma funcao de extencao para animacao
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantItem(
    animatedVisibilityScope: AnimatedVisibilityScope,
    restaurants: Restaurants,
    onRestaurantSelected: (Restaurants) -> Unit) {

    Box(
        modifier = Modifier
            .padding(8.dp)
            .width(250.dp)
            .height(229.dp)
            .shadow(16.dp, shape = RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable{onRestaurantSelected(restaurants)}
            .clip(RoundedCornerShape(16.dp))
    ){





        Column(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = restaurants.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key ="image/${restaurants.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    ),
                    //.sharedElement(
                    //    state =,
                     //   animatedVisibilityScope =
                   // ) ,
                contentScale = ContentScale.Crop
            )

           // Spacer(Modifier.size(8.dp))

            Column(
                modifier = Modifier
                   // .background(color = Color.Black.copy(0.5f))
                   // .clip(RoundedCornerShape(16.dp))
                  //  .weight(2.5f)
                    .background(Color.White)
                    .padding(12.dp)
                    .clickable{onRestaurantSelected(restaurants)}
            ) {

                Text(
                    text = restaurants.name,
                    style = Typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .sharedElement(
                        sharedContentState = rememberSharedContentState(key ="title/${restaurants.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        )

                )


                Row(){
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.ic_delivery),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .padding(end = 8.dp)
                                .size(12.dp)
                        )
                        Text(
                            text = "Free Delivery",
                            style = Typography.bodySmall,
                            color = Color.Gray
                        )
                    }


                    Spacer(Modifier.size(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ){
                        Image(
                            painter = painterResource(id = R.drawable.timer),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .padding(end = 8.dp)
                                .size(12.dp)
                        )
                        Text(
                            text = "Free Delivery",
                            style = Typography.bodySmall,
                            color = Color.Gray
                        )
                    }






                }


            }

        }

        Row(
            modifier = Modifier
                .align(TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White)
                .padding(horizontal = 8.dp, vertical = 8.dp ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "4.5",
                style = Typography.titleSmall,
             //   color = Color.White,
                modifier = Modifier
               //     .background(Color.Black)
                    .padding(4.dp)
                  //  .clip(RoundedCornerShape(4.dp))

            )
            Spacer(Modifier.size(4.dp))

            Image(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier
                    .size(12.dp),
                colorFilter = ColorFilter.tint(Color.Yellow)
            )

            Text(
                text = "(25)",
                style = Typography.bodySmall,
                color = Color.Gray
            )


        }





    }



}




@Composable
fun CategoryItem(category: Category, onCategorySelected: (Category)-> Unit ) {

    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onCategorySelected(category) }
            .clip(RoundedCornerShape(45.dp))
            .height(90.dp)
            .width(60.dp)
            .shadow(
                16.dp,
                shape = RoundedCornerShape(45.dp),
                ambientColor = Color.Gray.copy(alpha = 0.8f),
                spotColor = Color.Gray.copy(alpha = 0.8f)

            )
            .background(color = Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally



    ) {
        AsyncImage(
            model = category.imageUrl, contentDescription = null,
            modifier =  Modifier
                .size(40.dp)
                .shadow(
                    8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Cyan.copy(alpha = 0.8f),
                    spotColor = Color.Cyan.copy(alpha = 0.8f)

                )
                .clip(CircleShape),
            contentScale = ContentScale.Inside
        )

        Spacer(Modifier.size(8.dp))

        Text(text = category.name,
            style = TextStyle(fontSize = 10.sp),
            textAlign = TextAlign.Center
            )

    }




}