package com.mahmoudibrahem.omnicart.domain.model

data class CartItem(
    val product: String,
    val quantity: Int,
    val id: String,
    val discount: Number?,      // null = no discount
    val price: Number,
    val isFav: Boolean,
    val image: String,

    // ✅ Mixed tax per product
    val taxPercent: Int = 5     // default = 5%, can be 18%
) {
    val isDiscounted: Boolean
        get() = discount != null
}
