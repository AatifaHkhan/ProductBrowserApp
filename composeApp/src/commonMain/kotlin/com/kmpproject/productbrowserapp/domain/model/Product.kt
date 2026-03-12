package com.kmpproject.productbrowserapp.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val brand: String? = null,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
    val category: String? = null,
)


