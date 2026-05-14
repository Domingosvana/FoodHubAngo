package com.ango.foodhub.ui.feature.restaurant_detail


import android.widget.Space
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.ango.foodhub.R
import com.ango.foodhub.data.model.FoodItem
import com.ango.foodhub.gridItems
import com.ango.foodhub.ui.navigation.FoodDetails

// implemetando uma funcao de extencao para animacao onde vai receber a animacao
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantDetailsScreen(

    navController: NavController,
    imageUrl:String,
    name: String,
    restaurantID: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: RestaurantViewModel = hiltViewModel()
)  {

    LaunchedEffect(restaurantID) {
        viewModel.getFoodItem(restaurantID)
    }

    val uiState = viewModel.uiState.collectAsState()

    LazyColumn( modifier = Modifier.fillMaxSize()) {
        item{
            RestaurantDetailsHeader(
                imageUrl = imageUrl,
                onBackButton = { navController.popBackStack() },
                onFavoriteButton = {},
                animatedVisibilityScope =animatedVisibilityScope,
                restaurantID = restaurantID
            )
        }

        item {
            RestaurantDetails(
                title = name,
                description = "eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee",
                animatedVisibilityScope = animatedVisibilityScope,
                restaurantID = restaurantID,
            )
        }

        when(uiState.value){
            is RestaurantViewModel.RestaurantEvent.Loading ->{
                item{
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text(text = "Loading")
                    }
                }
            }

            is RestaurantViewModel.RestaurantEvent.Success -> {
                val foodItems = (uiState.value as RestaurantViewModel.RestaurantEvent.Success).foodItem
                if (foodItems.isNotEmpty()){
                    gridItems(foodItems,2){foodItems ->
                        FoodItemView(
                            foodItem = foodItems,
                            animatedVisibilityScope = animatedVisibilityScope
                        ){
                            navController.navigate(FoodDetails(foodItems))
                        }
                       // Text(text = foodItems.name)
                    }
                }
                else{
                     item{
                         Text(text = "No food items")
                     }
                }


            }

            is RestaurantViewModel.RestaurantEvent.Error -> {
                item{
                    Text(text = "Error")
                }
            }


            RestaurantViewModel.RestaurantEvent.Nothing -> {}

    }


    }


}



// implemetando uma funcao de extencao para animacao onde vai receber a animacao

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantDetails(
    animatedVisibilityScope: AnimatedVisibilityScope,
    title:String,
    restaurantID: String,
    description:String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(text = title, style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .sharedElement(
                    sharedContentState = rememberSharedContentState(key ="title/${restaurantID}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                )
        )
        Spacer(modifier = Modifier.size(8.dp))

        Row{
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "4.5",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            )

            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "30+",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            )


            Spacer(modifier = Modifier.size(8.dp))
            TextButton(onClick = {}) {
                Text(
                    text = "View All Reviews",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }


        }

        Spacer(modifier = Modifier.size(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 8.dp)
        )




    }



}






@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.RestaurantDetailsHeader(
   // name: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
    imageUrl: String,
    onBackButton:() -> Unit,
    restaurantID: String,
    onFavoriteButton:() -> Unit
) {

    Box(modifier = Modifier.fillMaxWidth()){
        AsyncImage(
            model = imageUrl, contentDescription = null, modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(
                    RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                )
                .sharedElement(
                    sharedContentState = rememberSharedContentState(key ="image/${restaurantID}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                )
            ,
            contentScale = ContentScale.Crop
        )

        IconButton(onClick = {onBackButton()},
            modifier = Modifier
                .padding(16.dp)
                .size(48.dp)
                .align(Alignment.TopStart)
            ) {
            Image(painter = painterResource(id = R.drawable.back),contentDescription = null)
        }



        IconButton(onClick = {onFavoriteButton()},
            modifier = Modifier
                .padding(16.dp)
                .size(48.dp)
                .align(Alignment.TopEnd)
        ) {
            Image(painter = painterResource(id = R.drawable.favorite),contentDescription = null)
        }
    }

}


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.FoodItemView(
    animatedVisibilityScope: AnimatedVisibilityScope,
    foodItem: FoodItem,
    onClick:(FoodItem) -> Unit ) {

    Column(
        modifier = Modifier
            .padding(8.dp)
            .width(162.dp)
            .height(216.dp)
            .shadow(
                16.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color.Gray.copy(alpha = 0.8f),
                spotColor = Color.Gray.copy(alpha = 0.8f)
            )
            .background(Color.White)
            .clickable{onClick.invoke(foodItem)}
            .sharedElement(
                sharedContentState = rememberSharedContentState(key ="title/${foodItem}"),
                animatedVisibilityScope = animatedVisibilityScope,
            )
            .clip(RoundedCornerShape(16.dp))
    ) {

        Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(147.dp)

        ){
            AsyncImage(
                model = foodItem.imageUrl,contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key ="image/${foodItem.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    ),
                    //.aspectRatio(1f),
                contentScale = ContentScale.Crop
            )

            Text(
                text = "$${foodItem.price}",style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key ="title/${foodItem.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                    .align (Alignment.TopStart)
            )
          //  Button(
           //     onClick = {},
             //   modifier = Modifier
                 //   .padding(8.dp)
                //    .align(Alignment.TopEnd)
            ///) {
                Image(
                    painter = painterResource(id = R.drawable.favorite),
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .align(Alignment.TopEnd)
                )
          //  }

          Row(modifier = Modifier
              .align(Alignment.BottomStart)
              .clip(RoundedCornerShape(16.dp))
              .padding(horizontal = 8.dp)
              .background(Color.White),
              verticalAlignment = Alignment.CenterVertically){
              Text(
                  text = "4.5",style = MaterialTheme.typography.titleSmall,
                  maxLines = 1
              )
              Spacer(modifier = Modifier.size(8.dp))
              Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp)
              )
              Spacer(Modifier.size(8.dp))
              Text(
                  text = "(21)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.Gray,
                  maxLines = 1
              )
          }




        }



        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = foodItem.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                modifier = Modifier
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key ="title/${foodItem.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    )

            )

            Text(
                text = "$${foodItem.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 1,
                modifier = Modifier
                   // .sharedElement(
                        //sharedContentState = rememberSharedContentState(key ="title/${foodItem.id}"),
                      //  animatedVisibilityScope = animatedVisibilityScope,
                    //)

            )
        }



    }

}














