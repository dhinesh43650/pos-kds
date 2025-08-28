package com.example.posapp.model


data class Order(
    val id: Int,
    val name: String,
    val quantity: Int,
    val status: String,
    val image: String,
    val price: Double // make sure price is Double
)
