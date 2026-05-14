package com.ango.foodhub

import android.animation.ObjectAnimator
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ango.foodhub.data.FoodApi
import com.ango.foodhub.data.FoodHubSession
import com.ango.foodhub.data.model.FoodItem
import com.ango.foodhub.ui.feature.auth.AuthScreen
import com.ango.foodhub.ui.feature.auth.login.SignInScreen
import com.ango.foodhub.ui.feature.auth.signupscreen.SignUpScreen
import com.ango.foodhub.ui.feature.food_item_details.FoodDetailsScreen
import com.ango.foodhub.ui.feature.home.HomeScreen
import com.ango.foodhub.ui.feature.restaurant_detail.RestaurantDetailsScreen
import com.ango.foodhub.ui.navigation.AuthScreen
import com.ango.foodhub.ui.navigation.FoodDetails
import com.ango.foodhub.ui.navigation.Home
import com.ango.foodhub.ui.navigation.Login
import com.ango.foodhub.ui.navigation.RestaurantDetails
import com.ango.foodhub.ui.navigation.SignUp
import com.ango.foodhub.ui.navigation.foodItemNavType
import com.ango.foodhub.ui.theme.FoodHubTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.typeOf


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    var showSplashScreen = true
//chamando api falso aqui
     @Inject
    lateinit var foodApi: FoodApi
    @Inject
    lateinit var session: FoodHubSession



    @OptIn(ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().apply{
            setKeepOnScreenCondition { showSplashScreen }
            setOnExitAnimationListener { screen ->
            val zoomX = ObjectAnimator.ofFloat(
                screen.iconView,
                View.SCALE_X,
                0.5f, 0f
            )
                val zoomY = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_Y,
                    0.5f,
                    0f
                )

                zoomX.duration = 500
                zoomY.duration = 500
                zoomX.interpolator = OvershootInterpolator()
                zoomY.interpolator = OvershootInterpolator()
                zoomX.doOnEnd {
                    screen.remove()
                }
                zoomY.doOnEnd {
                    screen.remove()
                }
                zoomY.start()
                zoomX.start()
            }
        }


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodHubTheme {

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier =Modifier.padding(innerPadding)){

                        val navController = rememberNavController()

                        SharedTransitionLayout() {
                            NavHost(
                                navController =  navController,
                                startDestination = if (session.getToken()!= null) Home else  AuthScreen,

                                enterTransition = {
                                    slideIntoContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                        animationSpec = tween(300)
                                    ) + fadeIn(animationSpec = tween(300))
                                },
                                exitTransition = {
                                    slideOutOfContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                        animationSpec = tween(300)
                                    )+ fadeOut(animationSpec = tween (300) )
                                },
                                popEnterTransition = {
                                    slideIntoContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                        animationSpec = tween(300)
                                    ) + fadeIn(animationSpec = tween(300))
                                },

                                popExitTransition = {
                                    slideOutOfContainer(
                                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                        animationSpec = tween(300)
                                    )+ fadeOut(animationSpec = tween (300) )
                                }
                            ){


                                composable<SignUp>{
                                    SignUpScreen(navController)
                                }

                                composable<AuthScreen>{
                                    AuthScreen(navController)
                                }

                                composable<Login>(
                                    enterTransition = {
                                        slideIntoContainer(
                                            towards = AnimatedContentTransitionScope.SlideDirection.Up,
                                            animationSpec = tween(300)
                                        ) + fadeIn(animationSpec = tween(300))
                                    },
                                    exitTransition = {
                                        slideOutOfContainer(
                                            towards = AnimatedContentTransitionScope.SlideDirection.Up,
                                            animationSpec = tween(300)
                                        )+ fadeOut(animationSpec = tween (300) )
                                    },
                                    popEnterTransition = {
                                        slideIntoContainer(
                                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                                            animationSpec = tween(300)
                                        ) + fadeIn(animationSpec = tween(300))
                                    },

                                    popExitTransition = {
                                        slideOutOfContainer(
                                            towards = AnimatedContentTransitionScope.SlideDirection.Down,
                                            animationSpec = tween(300)
                                        )+ fadeOut(animationSpec = tween (300) )
                                    }
                                ) {
                                    SignInScreen(navController)

                                }

                                //aqui chamamos o animatedVisibilityScope
                                composable<Home> {
                                    HomeScreen(navController, this)

                                }



                                composable<RestaurantDetails> {
                                    val route = it.toRoute<RestaurantDetails>()
                                    RestaurantDetailsScreen(

                                        navController,
                                        imageUrl = route.restaurantImageUrl,
                                        name = route.restaurantName,
                                        restaurantID = route.restaurantId,
                                        animatedVisibilityScope =this,

                                        // onde animatedVisibilityScope vai navegar nesta tela e chamamos ele
                                    )

                                }

                                composable<FoodDetails>(
                                    typeMap = mapOf(typeOf<FoodItem>() to foodItemNavType)
                                ) {
                                    val route = it.toRoute<FoodDetails>()
                                    FoodDetailsScreen(
                                        navController =navController,
                                        foodItem = route.foodItem,
                                        animatedVisibilityScope = this
                                    )

                                }




                            }



                        }

                    }
                        }


              //  }
            }
        }

        //chamando api
        if (::foodApi.isInitialized) {
            Log.d("Funcionando  MainActivity", "Funcionando FoodApi is initialized: $foodApi")
        }


        CoroutineScope(Dispatchers.IO).launch {
            delay(3000)
            showSplashScreen = false
        }

    }
}




















@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FoodHubTheme {
        Greeting("Android")
    }
}