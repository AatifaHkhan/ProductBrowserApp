package com.kmpproject.productbrowserapp.domain.usecase

import com.kmpproject.productbrowserapp.domain.model.Product
import com.kmpproject.productbrowserapp.domain.repository.ProductRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class GetProductsUseCaseTest {

    private val product1 = Product(
        id = 1,
        title = "Product One",
        description = "Desc",
        brand = "Brand",
        price = 10.0,
        rating = 4.5,
        thumbnail = "https://example.com/1.jpg",
        category = "smartphones",
    )

    private val product2 = Product(
        id = 2,
        title = "Product Two",
        description = "Desc 2",
        brand = "Brand",
        price = 20.0,
        rating = 4.0,
        thumbnail = "https://example.com/2.jpg",
        category = "laptops",
    )

    private val fakeResult = ProductRepository.Result(
        products = listOf(product1, product2),
        total = 100,
        skip = 0,
        limit = 20,
    )

    private val fakeRepository = object : ProductRepository {
        override suspend fun getProducts(
            limit: Int,
            skip: Int,
            sortBy: String,
            order: String,
        ): ProductRepository.Result = fakeResult

        override suspend fun searchProducts(query: String): ProductRepository.Result =
            error("not used")

        override suspend fun getProductsByCategory(category: String): ProductRepository.Result =
            error("not used")

        override suspend fun getCategoryList(): List<String> = emptyList()

        override suspend fun getProductDetail(id: Int): Product = error("not used")
    }

    @Test
    fun invoke_returns_repository_result() = runBlocking {
        val useCase = GetProductsUseCase(fakeRepository)
        val result = useCase(limit = 20, skip = 0, sortBy = "title", order = "asc")
        assertEquals(fakeResult.products, result.products)
        assertEquals(100, result.total)
        assertEquals(0, result.skip)
        assertEquals(20, result.limit)
    }

    @Test
    fun invoke_with_custom_params_forwards_to_repository() = runBlocking {
        var receivedSkip = -1
        var receivedLimit = -1
        val repo = object : ProductRepository {
            override suspend fun getProducts(
                limit: Int,
                skip: Int,
                sortBy: String,
                order: String,
            ): ProductRepository.Result {
                receivedSkip = skip
                receivedLimit = limit
                return fakeResult
            }
            override suspend fun searchProducts(query: String): ProductRepository.Result = error("n/a")
            override suspend fun getProductsByCategory(category: String): ProductRepository.Result = error("n/a")
            override suspend fun getCategoryList(): List<String> = emptyList()
            override suspend fun getProductDetail(id: Int): Product = error("n/a")
        }
        GetProductsUseCase(repo)(limit = 10, skip = 30, sortBy = "price", order = "desc")
        assertEquals(30, receivedSkip)
        assertEquals(10, receivedLimit)
    }
}
