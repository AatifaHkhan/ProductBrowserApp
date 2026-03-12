package com.kmpproject.productbrowserapp.domain.repository

import com.kmpproject.productbrowserapp.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(
        limit: Int = 20,
        skip: Int = 0,
        sortBy: String = "title",
        order: String = "asc",
    ): ProductRepository.Result

    suspend fun searchProducts(query: String): ProductRepository.Result

    suspend fun getProductsByCategory(category: String): ProductRepository.Result

    suspend fun getCategoryList(): List<String>

    suspend fun getProductDetail(id: Int): Product

    data class Result(
        val products: List<Product>,
        val total: Int,
        val skip: Int,
        val limit: Int,
    )
}
