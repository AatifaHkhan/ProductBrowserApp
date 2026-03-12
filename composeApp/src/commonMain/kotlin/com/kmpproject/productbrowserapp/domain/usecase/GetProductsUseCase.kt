package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.repository.ProductRepository

class GetProductsUseCase(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(
        limit: Int = 20,
        skip: Int = 0,
        sortBy: String = "title",
        order: String = "asc",
    ): ProductRepository.Result =
        repository.getProducts(limit = limit, skip = skip, sortBy = sortBy, order = order)
}
