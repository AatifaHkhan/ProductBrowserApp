package com.kmpproject.productbrowserapp.presentation.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.util.logD

@Composable
fun ProductDetailScreen(
    product: Product,
    onBack: () -> Unit = {},
) {
    LaunchedEffect(product.id) {
        logD("ProductDetailScreen: id=${product.id}, title=${product.title}, thumbnail=${product.thumbnail}")
    }
    Column(modifier = Modifier.padding(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "🖼 ${product.title.take(20)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (product.brand != null) {
            Text(text = product.brand, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(text = product.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Price: $${product.price}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Rating: ${product.rating}", style = MaterialTheme.typography.bodyMedium)
    }
}
