package com.mahmoudibrahem.omnicart.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahmoudibrahem.omnicart.domain.model.CartItem

@Composable
fun CartItemDesign(
    cartItem: CartItem,
    onLoveClicked: (String) -> Unit,
    onDeleteClicked: (String) -> Unit,
    onIncreaseQuantity: (String) -> Unit,
    onDecreaseQuantity: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(cartItem.product, style = MaterialTheme.typography.bodyLarge)
                Text("₹${cartItem.price}")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("-", Modifier.clickable { onDecreaseQuantity(cartItem.id) }.padding(8.dp))
                Text("${cartItem.quantity}")
                Text("+", Modifier.clickable { onIncreaseQuantity(cartItem.id) }.padding(8.dp))
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("❤️", Modifier.clickable { onLoveClicked(cartItem.id) })
                Text("🗑️", Modifier.clickable { onDeleteClicked(cartItem.id) })
            }
        }
    }
}

