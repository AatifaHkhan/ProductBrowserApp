package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.domain.repository.ProductRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchProductsUseCaseTest {

    private val listResult = ProductRepository.Result(
        products = listOf(
            Product(1, "Phone", "d", null, 99.0, 4.5, "url", null),
        ),
        total = 1,
        skip = 0,
        limit = 20,
    )

    private val searchResult = ProductRepository.Result(
        products = listOf(
            Product(2, "Search Hit", "d", null, 50.0, 4.0, "url", null),
        ),
        total = 1,
        skip = 0,
        limit = 20,
    )

    private val fakeRepository = object : ProductRepository {
        override suspend fun getProducts(
            limit: Int,
            skip: Int,
            sortBy: String,
            order: String,
        ): ProductRepository.Result = listResult

        override suspend fun searchProducts(query: String): ProductRepository.Result = searchResult

        override suspend fun getProductsByCategory(category: String): ProductRepository.Result =
            error("not used")

        override suspend fun getCategoryList(): List<String> = emptyList()

        override suspend fun getProductDetail(id: Int): Product = error("not used")
    }

    @Test
    fun blank_query_returns_getProducts_result() = runBlocking {
        val useCase = SearchProductsUseCase(fakeRepository)
        val result = useCase("")
        assertEquals(listResult.products, result.products)
        assertEquals(listResult.total, result.total)
    }

    @Test
    fun non_blank_query_returns_searchProducts_result() = runBlocking {
        val useCase = SearchProductsUseCase(fakeRepository)
        val result = useCase("laptop")
        assertEquals(searchResult.products, result.products)
        assertEquals(searchResult.total, result.total)
    }
}
