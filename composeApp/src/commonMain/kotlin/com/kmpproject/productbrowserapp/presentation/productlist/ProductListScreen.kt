package com.kmpproject.productbrowserapp.presentation.productlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.kmpproject.productbrowserapp.presentation.components.ProductItem
import com.kmpproject.productbrowserapp.presentation.theme.BlueGradientEnd
import com.kmpproject.productbrowserapp.presentation.theme.BlueGradientStart
import com.kmpproject.productbrowserapp.presentation.theme.White

@Composable
fun ProductListScreen(
    viewModel: ProductViewModel,
    onProductClick: (Int) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
        viewModel.loadCategories()
    }

    LaunchedEffect(listState.layoutInfo, state.products.size, state.hasMore, state.isLoading) {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val total = state.products.size
        if (total > 0 && lastVisible >= total - 3 && state.hasMore && !state.isLoading) {
            viewModel.loadMore()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(BlueGradientStart, BlueGradientEnd),
                    ),
                )
                .padding(16.dp),
        ) {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.search(it)
                    },
                    placeholder = { Text("Search...", color = White.copy(alpha = 0.8f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = White,
                        unfocusedBorderColor = White.copy(alpha = 0.7f),
                        cursorColor = White,
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Category row: "All" + API categories (so filter slugs match DummyJSON)
                val categoriesToShow = if (state.categories.isNotEmpty()) {
                    state.categories
                } else {
                    listOf("smartphones", "laptops", "furniture", "groceries", "fragrances", "skincare")
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        TextButton(onClick = { viewModel.setCategory(null) }) {
                            Text(
                                text = "All",
                                color = if (state.selectedCategory == null) White else White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    items(categoriesToShow) { slug ->
                        val selected = state.selectedCategory == slug
                        val label = slug.split("-").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        TextButton(
                            onClick = { viewModel.setCategory(slug) },
                        ) {
                            Text(
                                text = label,
                                color = if (selected) White else White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }

        if (state.errorMessage != null && state.products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Oops! Something went wrong.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Red,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Red.copy(alpha = 0.8f),
                    )
                }
            }
        } else if (state.isLoading && state.products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = BlueGradientStart)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(state.products) { product ->
                    ProductItem(
                        product = product,
                        quantity = viewModel.getQuantity(product.id),
                        onQuantityChange = { viewModel.setQuantity(product.id, it) },
                        onClick = { onProductClick(product.id) },
                    )
                }
                if (state.isLoading && state.products.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = BlueGradientStart)
                        }
                    }
                }
            }
        }
    }
}
