package com.kmpproject.productbrowserapp.data.mapper

import com.kmpproject.productbrowserapp.data.model.ProductDto
import com.kmpproject.productbrowserapp.domain.model.Product

fun ProductDto.toDomain(): Product =
    Product(
        id = id,
        title = title,
        description = description,
        brand = brand,
        price = price,
        rating = rating,
        thumbnail = thumbnail,
        category = category,
    )

