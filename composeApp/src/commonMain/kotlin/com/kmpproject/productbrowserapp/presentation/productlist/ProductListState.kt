package com.kmpproject.productbrowserapp.presentation.productlist

import com.kmpproject.productbrowserapp.domain.model.Product

data class ProductState(
    val products: List<Product> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val sortBy: SortOption = SortOption.TITLE_ASC,
    val searchQuery: String = "",
    val total: Int = 0,
    val skip: Int = 0,
    val pageSize: Int = 20,
    val isLoading: Boolean = false,
    val quantityMap: Map<Int, Int> = emptyMap(),
    val errorMessage: String? = null,
) {
    /** True if there are more products to load (for "All" list pagination). */
    val hasMore: Boolean get() = products.size < total
    val currentPage: Int get() = if (pageSize > 0) skip / pageSize else 0
}

enum class SortOption(val sortBy: String, val order: String, val label: String) {
    TITLE_ASC("title", "asc", "Name A-Z"),
    TITLE_DESC("title", "desc", "Name Z-A"),
    PRICE_ASC("price", "asc", "Price Low"),
    PRICE_DESC("price", "desc", "Price High"),
    RATING_DESC("rating", "desc", "Rating"),
}
