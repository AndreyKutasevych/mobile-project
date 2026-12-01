package com.example.price_comparer.models

data class Product(
    var id: Long = 0L,
    var title: String = "",
    var price: Double = 0.0,
    var description: String = "",
    var imageUri: String? = null,
    var department: String = "",
    var latitude: Double? = null,
    var longitude: Double? = null,
) {
    fun validate() {
        require(title.isNotBlank()) { "Name must not be empty." }
        latitude?.let {
            require(it.isFinite() && it in -90.0..90.0) { "Latitude must be between -90 and 90." }
        }
        longitude?.let {
            require(it.isFinite() && it in -180.0..180.0) { "Longitude must be between -180 and 180." }
        }
    }

    fun hasLocation(): Boolean = latitude != null && longitude != null
}