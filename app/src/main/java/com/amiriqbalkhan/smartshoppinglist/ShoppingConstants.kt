package com.amiriqbalkhan.smartshoppinglist

object ShoppingConstants {

    val categories = arrayOf(
        "Grocery",
        "Fruits",
        "Vegetables",
        "Drinks",
        "Household",
        "Electronics",
        "Other"
    )

    val priorities = arrayOf(
        "Low",
        "Medium",
        "High"
    )

    val filters = arrayOf(
        "All Items",
        "Remaining",
        "Purchased"
    )

    val sortOptions = arrayOf(
        "Newest",
        "Name A-Z",
        "Price Low-High",
        "Price High-Low",
        "Priority High-Low"
    )

    const val PREFS_NAME = "shopping_preferences"
    const val KEY_BUDGET = "shopping_budget"

    const val EXTRA_ID = "ITEM_ID"
    const val EXTRA_NAME = "ITEM_NAME"
    const val EXTRA_QUANTITY = "ITEM_QUANTITY"
    const val EXTRA_PRICE = "ITEM_PRICE"
    const val EXTRA_CATEGORY = "ITEM_CATEGORY"
    const val EXTRA_PRIORITY = "ITEM_PRIORITY"
    const val EXTRA_PURCHASED = "ITEM_PURCHASED"
    const val EXTRA_NOTES = "ITEM_NOTES"
    const val EXTRA_DATE = "ITEM_DATE"
}
