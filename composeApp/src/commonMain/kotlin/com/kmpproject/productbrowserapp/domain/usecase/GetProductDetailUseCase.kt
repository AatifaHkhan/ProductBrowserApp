package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.domain.repository.ProductRepository

class GetProductDetailUseCase(
    private val repository: ProductRepository,
) {
    suspend operator fun invoke(id: Int): Product =
        repository.getProductDetail(id)
}
