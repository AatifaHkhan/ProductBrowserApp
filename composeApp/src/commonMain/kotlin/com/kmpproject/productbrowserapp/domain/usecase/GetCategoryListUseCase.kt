package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.repository.ProductRepository

class GetCategoryListUseCase(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(): List<String> =
        repository.getCategoryList()
}
