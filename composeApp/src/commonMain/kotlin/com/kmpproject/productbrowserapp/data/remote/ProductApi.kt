package com.kmpproject.productbrowserapp.data.remote

import com.kmpproject.productbrowserapp.data.model.ProductDto
import com.kmpproject.productbrowserapp.data.model.ProductResponse
import com.kmpproject.productbrowserapp.util.logD
import com.kmpproject.productbrowserapp.util.logE
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class ProductApi(
    private val client: HttpClient,
) {

    suspend fun getProducts(
        limit: Int = 20,
        skip: Int = 0,
        sortBy: String = "title",
        order: String = "asc",
    ): ProductResponse {
        logD("ProductApi.getProducts: limit=$limit skip=$skip sortBy=$sortBy order=$order")
        return try {
            client
                .get("https://dummyjson.com/products") {
                    parameter("limit", limit)
                    parameter("skip", skip)
                    parameter("sortBy", sortBy)
                    parameter("order", order)
                }
                .body()
        } catch (e: Throwable) {
            logE("ProductApi.getProducts failed: ${e.message}")
            throw e
        }
    }

    suspend fun searchProducts(query: String): ProductResponse =
        client
            .get("https://dummyjson.com/products/search") {
                parameter("q", query)
            }
            .body()

    suspend fun getProductsByCategory(category: String): ProductResponse {
        logD("ProductApi.getProductsByCategory: category=$category")
        return try {
            client
                .get("https://dummyjson.com/products/category/$category")
                .body()
        } catch (e: Throwable) {
            logE("ProductApi.getProductsByCategory failed: ${e.message}")
            throw e
        }
    }

    suspend fun getCategoryList(): List<String> =
        client
            .get("https://dummyjson.com/products/category-list")
            .body()

    suspend fun getProduct(id: Int): ProductDto {
        logD("ProductApi.getProduct: id=$id url=https://dummyjson.com/products/$id")
        return try {
            client.get("https://dummyjson.com/products/$id").body()
        } catch (e: Throwable) {
            logE("ProductApi.getProduct failed id=$id: ${e.message}")
            throw e
        }
    }
}
