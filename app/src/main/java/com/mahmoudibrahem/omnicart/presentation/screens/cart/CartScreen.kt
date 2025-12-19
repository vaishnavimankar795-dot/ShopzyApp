package com.mahmoudibrahem.omnicart.presentation.screens.cart

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.*
import com.mahmoudibrahem.omnicart.R
import com.mahmoudibrahem.omnicart.core.util.calcItemsPrice
import com.mahmoudibrahem.omnicart.domain.model.CartItem
import com.mahmoudibrahem.omnicart.presentation.components.*
import kotlinx.coroutines.delay

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: CartViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToAddress: () -> Unit = {},
    onNavigateToAccount: () -> Unit = {},
    onNavigateToOffer: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = 2,
                onNavigateToHome = onNavigateToHome,
                onNavigateToExplore = onNavigateToExplore,
                onNavigateToAccount = onNavigateToAccount,
                onNavigateToOffer = onNavigateToOffer
            )
        }
    ) {
        CartScreenContent(
            uiState = uiState,
            onLoveClicked = viewModel::upsertInWishlist,
            onDeleteClicked = viewModel::deleteFromCart,
            onIncreaseQuantity = { viewModel.onChangeQuantity(it, true) },
            onDecreaseQuantity = { viewModel.onChangeQuantity(it, false) },
            onCheckOutClicked = onNavigateToAddress,
            onBackToHomeClicked = onNavigateToHome,
            onApplyCoupon = viewModel::applyCoupon
        )
    }
}

@Composable
private fun CartScreenContent(
    uiState: CartScreenUIState,
    onLoveClicked: (String) -> Unit,
    onDeleteClicked: (String) -> Unit,
    onIncreaseQuantity: (String) -> Unit,
    onDecreaseQuantity: (String) -> Unit,
    onCheckOutClicked: () -> Unit,
    onBackToHomeClicked: () -> Unit,
    onApplyCoupon: () -> Unit
) {
    var showSuccessAnimation by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {

        ScreenHeader()

        AnimatedVisibility(uiState.isLoading) {
            LoadingState()
        }

        AnimatedVisibility(uiState.cartItems.isEmpty() && !uiState.isLoading) {
            EmptyState(onBackToHomeClicked)
        }

        AnimatedVisibility(uiState.cartItems.isNotEmpty() && !uiState.isLoading) {
            LazyColumn(Modifier.padding(16.dp)) {

                items(uiState.cartItems.size) { index ->
                    CartItemDesign(
                        cartItem = uiState.cartItems[index],
                        onLoveClicked = onLoveClicked,
                        onDeleteClicked = onDeleteClicked,
                        onIncreaseQuantity = onIncreaseQuantity,
                        onDecreaseQuantity = onDecreaseQuantity
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item {
                    TotalPriceSection(
                        cartItems = uiState.cartItems,
                        couponDiscount = uiState.couponDiscount,
                        couponError = uiState.couponError,
                        onApplyCoupon = onApplyCoupon
                    )
                }
            }
        }
    }

    if (showSuccessAnimation) {
        CheckoutSuccessAnimation {
            showSuccessAnimation = false
            onCheckOutClicked()
        }
    }
}

/* ---------- UI ---------- */

@Composable
private fun ScreenHeader() {
    Text(
        modifier = Modifier.padding(16.dp),
        text = stringResource(R.string.your_cart),
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun LoadingState() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(onBackToHomeClicked: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your cart is empty")
        Spacer(modifier = Modifier.height(16.dp))
        MainButton(
            text = "Back to Home",
            onClick = onBackToHomeClicked
        )
    }
}

@Composable
private fun TotalPriceSection(
    cartItems: List<CartItem>,
    couponDiscount: Double,
    couponError: String?,
    onApplyCoupon: () -> Unit
) {
    val itemsTotal = cartItems.calcItemsPrice()

    // ✅ SAFE TAX CALCULATION (NO CRASH)
    val taxTotal = cartItems.sumOf {
        val price = it.price.toString().toDoubleOrNull() ?: 0.0
        (price * it.quantity * it.taxPercent) / 100
    }

    Column(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .padding(16.dp)
    ) {
        Text("Total: ₹${(itemsTotal + taxTotal - couponDiscount).toInt()}")
        Spacer(modifier = Modifier.height(8.dp))
        MainButton(
            text = "Apply Coupon",
            onClick = onApplyCoupon
        )
    }
}

@Composable
fun CheckoutSuccessAnimation(
    onAnimationFinished: () -> Unit
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.success_confetti)
    )

    LaunchedEffect(Unit) {
        delay(2000)
        onAnimationFinished()
    }

    Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            contentAlignment = Alignment.Center
        ) {
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever
            )
        }
    }
}
