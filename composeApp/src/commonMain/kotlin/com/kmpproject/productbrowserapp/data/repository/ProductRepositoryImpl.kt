package com.kmpproject.productbrowserapp.data.repository

import com.kmpproject.productbrowserapp.data.mapper.toDomain
import com.kmpproject.productbrowserapp.data.remote.ProductApi
import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val api: ProductApi,
) : ProductRepository {

    override suspend fun getProducts(
        limit: Int,
        skip: Int,
        sortBy: String,
        order: String,
    ): ProductRepository.Result {
        val response = api.getProducts(limit = limit, skip = skip, sortBy = sortBy, order = order)
        return ProductRepository.Result(
            products = response.products.map { it.toDomain() },
            total = response.total,
            skip = response.skip,
            limit = response.limit,
        )
    }

    override suspend fun searchProducts(query: String): ProductRepository.Result {
        val response = api.searchProducts(query)
        return ProductRepository.Result(
            products = response.products.map { it.toDomain() },
            total = response.total,
            skip = response.skip,
            limit = response.limit,
        )
    }

    override suspend fun getProductsByCategory(category: String): ProductRepository.Result {
        val response = api.getProductsByCategory(category)
        return ProductRepository.Result(
            products = response.products.map { it.toDomain() },
            total = response.total,
            skip = response.skip,
            limit = response.limit,
        )
    }

    override suspend fun getCategoryList(): List<String> =
        api.getCategoryList()

    override suspend fun getProductDetail(id: Int): Product =
        api.getProduct(id).toDomain()
}
