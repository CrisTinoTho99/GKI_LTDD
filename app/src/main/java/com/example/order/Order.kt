package com.example.order

data class Order(
    val id: Int,
    val product_name: String,
    val customer_name: String,
    val date_ordered: String
)
