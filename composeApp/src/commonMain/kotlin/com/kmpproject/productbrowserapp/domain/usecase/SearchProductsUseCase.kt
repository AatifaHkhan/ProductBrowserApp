package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.repository.ProductRepository

class SearchProductsUseCase(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(query: String): ProductRepository.Result =
        if (query.isBlank()) repository.getProducts() else repository.searchProducts(query)
}
