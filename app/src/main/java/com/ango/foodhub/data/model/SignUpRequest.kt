package com.ango.foodhub.data.model

import kotlinx.serialization.Serializable


data class SignUpRequest(
    val name:String,
    val email:String,
    val password: String
)