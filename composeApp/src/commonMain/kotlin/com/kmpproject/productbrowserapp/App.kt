package com.kmpproject.productbrowserapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.kmpproject.productbrowserapp.data.remote.HttpClientFactory
import com.kmpproject.productbrowserapp.data.remote.ProductApi
import com.kmpproject.productbrowserapp.data.repository.ProductRepositoryImpl
import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.domain.usecase.GetCategoryListUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductDetailUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductsByCategoryUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductsUseCase
import com.kmpproject.productbrowserapp.domain.usecase.SearchProductsUseCase
import com.kmpproject.productbrowserapp.presentation.login.LoginScreen
import com.kmpproject.productbrowserapp.presentation.productdetail.ProductDetailScreen
import com.kmpproject.productbrowserapp.presentation.productlist.ProductListScreen
import com.kmpproject.productbrowserapp.presentation.productlist.ProductViewModel
import com.kmpproject.productbrowserapp.presentation.theme.AppTheme

/**
 * Root composable shared by Android and iOS (KMP commonMain).
 * Same UI: Login → Product list (search, sort, category, quantity, pagination) → Product detail.
 */
@Composable
@Preview
fun App() {
    AppTheme {
        val client = remember { HttpClientFactory.create() }
        val api = remember { ProductApi(client) }
        val repository = remember { ProductRepositoryImpl(api) }
        val viewModel = remember {
            ProductViewModel(
                getProductsUseCase = GetProductsUseCase(repository),
                searchProductsUseCase = SearchProductsUseCase(repository),
                getProductsByCategoryUseCase = GetProductsByCategoryUseCase(repository),
                getCategoryListUseCase = GetCategoryListUseCase(repository),
                getProductDetailUseCase = GetProductDetailUseCase(repository),
            )
        }

        var isLoggedIn by remember { mutableStateOf(false) }
        var selectedProduct by remember { mutableStateOf<Product?>(null) }

        when {
            !isLoggedIn -> LoginScreen(onLoginSuccess = { isLoggedIn = true })
            selectedProduct == null -> ProductListScreen(
                viewModel = viewModel,
                onProductClick = { productId ->
                    viewModel.getProductDetail(productId) { product ->
                        selectedProduct = product
                    }
                },
            )
            else -> ProductDetailScreen(
                product = selectedProduct!!,
                onBack = { selectedProduct = null },
            )
        }
    }
}
