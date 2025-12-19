package com.mahmoudibrahem.omnicart.presentation.screens.cart

import com.mahmoudibrahem.omnicart.domain.model.CartItem

data class CartScreenUIState(
    val isLoading: Boolean = true,
    val cartItems: MutableList<CartItem> = mutableListOf(),

    // 🔴 Coupon related
    val couponDiscount: Double = 0.0,
    val couponApplied: Boolean = false,
    val couponError: String? = null
)
