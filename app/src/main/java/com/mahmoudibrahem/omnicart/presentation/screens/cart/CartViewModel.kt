package com.mahmoudibrahem.omnicart.presentation.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmoudibrahem.omnicart.core.util.onResponse
import com.mahmoudibrahem.omnicart.domain.usecase.ChangeQuantityUseCase
import com.mahmoudibrahem.omnicart.domain.usecase.DeleteFromCartUseCase
import com.mahmoudibrahem.omnicart.domain.usecase.GetCartUseCase
import com.mahmoudibrahem.omnicart.domain.usecase.UpsertInWishlistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class CartViewModel @Inject constructor(
    private val getCartUseCase: GetCartUseCase,
    private val upsertInWishlistUseCase: UpsertInWishlistUseCase,
    private val deleteFromCartUseCase: DeleteFromCartUseCase,
    private val changeQuantityUseCase: ChangeQuantityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartScreenUIState())
    val uiState = _uiState.asStateFlow()

    init {
        getMyCart()
    }

    private fun getMyCart() {
        viewModelScope.launch(Dispatchers.IO) {
            getCartUseCase()
                .onResponse(
                    onLoading = {
                        _uiState.update { it.copy(isLoading = true) }
                    },
                    onSuccess = { response ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                cartItems = response!!.toMutableList()
                            )
                        }
                    },
                    onFailure = {}
                )
        }
    }

    // ---------------- COUPON LOGIC ----------------

    fun applyCoupon() {
        val items = uiState.value.cartItems

        val cartTotal = items.sumOf {
            it.price.toDouble() * it.quantity
        }

        if (cartTotal < 1000) {
            _uiState.update {
                it.copy(
                    couponDiscount = 0.0,
                    couponApplied = false,
                    couponError = "Minimum cart value should be ₹1000"
                )
            }
            return
        }

        val eligibleAmount = items
            .filter { !it.isDiscounted }
            .sumOf { it.price.toDouble() * it.quantity }

        if (eligibleAmount == 0.0) {
            _uiState.update {
                it.copy(
                    couponDiscount = 0.0,
                    couponApplied = false,
                    couponError = "Coupon not applicable on discounted items"
                )
            }
            return
        }

        val discount = eligibleAmount * 0.20
        val finalDiscount = min(discount, 300.0)

        _uiState.update {
            it.copy(
                couponDiscount = finalDiscount,
                couponApplied = true,
                couponError = null
            )
        }
    }

    private fun resetCoupon() {
        _uiState.update {
            it.copy(
                couponDiscount = 0.0,
                couponApplied = false,
                couponError = null
            )
        }
    }

    // ---------------- CART ACTIONS ----------------

    fun upsertInWishlist(productID: String) {
        val newList = uiState.value.cartItems.map {
            it.copy(isFav = if (it.id == productID) !it.isFav else it.isFav)
        }
        _uiState.update { it.copy(cartItems = newList.toMutableList()) }

        viewModelScope.launch(Dispatchers.IO) {
            upsertInWishlistUseCase(productID)
        }
    }

    fun deleteFromCart(productID: String) {
        val newList = uiState.value.cartItems.toMutableList()
        newList.removeIf { it.id == productID }

        _uiState.update { it.copy(cartItems = newList) }
        resetCoupon()

        viewModelScope.launch(Dispatchers.IO) {
            deleteFromCartUseCase(productID)
        }
    }

    fun onChangeQuantity(productID: String, isIncrease: Boolean) {
        val newList = uiState.value.cartItems.map {
            it.copy(
                quantity = if (it.id == productID) {
                    if (isIncrease) it.quantity + 1 else maxOf(1, it.quantity - 1)
                } else it.quantity
            )
        }

        _uiState.update { it.copy(cartItems = newList.toMutableList()) }
        resetCoupon()

        viewModelScope.launch(Dispatchers.IO) {
            changeQuantityUseCase(productID, isIncrease)
        }
    }
}
