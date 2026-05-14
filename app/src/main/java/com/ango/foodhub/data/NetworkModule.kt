package com.ango.foodhub.data

import android.content.Context
import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            //.baseUrl("http://10.0.2.2:8080/")

            .baseUrl("http://192.168.0.226:8080")


           // .baseUrl("http://192.168.0.236:5555")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    }

    @Provides
    fun provideFoodApi(retrofit:Retrofit):FoodApi{
        return retrofit.create(FoodApi::class.java)
    }



    @Provides
    fun providesSession(@ApplicationContext context: Context): FoodHubSession{
        return FoodHubSession(context)
    }

//object FoodApiodApi{}


}