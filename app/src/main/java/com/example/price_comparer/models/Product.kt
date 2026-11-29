package com.example.price_comparer.models

data class Product (
    var id: Long = 0L,
    var title: String = "",
    var price: Double = 0.0,
    var description: String = "",
    var imageUri: String? = null,
    var department: String = "",
    )
{
fun validate() {
    require(title.isNotBlank()) {
        "Name must not be empty."
    }
}
}