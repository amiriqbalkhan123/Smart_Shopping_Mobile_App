package com.amiriqbalkhan.smartshoppinglist

data class ShoppingItem(
    val id: Int,
    var name: String,
    var quantity: Int,
    var price: Double,
    var category: String,
    var priority: String,
    var purchased: Boolean = false,
    var notes: String = "",
    var shoppingDate: String = ""
)
