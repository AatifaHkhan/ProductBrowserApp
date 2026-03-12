package com.kmpproject.productbrowserapp.presentation.productlist

import com.kmpproject.productbrowserapp.domain.usecase.GetCategoryListUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductDetailUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductsByCategoryUseCase
import com.kmpproject.productbrowserapp.domain.usecase.GetProductsUseCase
import com.kmpproject.productbrowserapp.domain.usecase.SearchProductsUseCase
import com.kmpproject.productbrowserapp.util.logD
import com.kmpproject.productbrowserapp.util.logE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val getCategoryListUseCase: GetCategoryListUseCase,
    private val getProductDetailUseCase: GetProductDetailUseCase,
) {

    private val _state = MutableStateFlow(ProductState())
    val state: StateFlow<ProductState> = _state.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main)
    private val pageSize = 20

    fun loadProducts(append: Boolean = false) {
        scope.launch {
            logD("loadProducts: append=$append, category=${_state.value.selectedCategory}, query=${_state.value.searchQuery}")
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val current = _state.value
                val canAppend = current.selectedCategory == null && current.searchQuery.isBlank()
                val actualAppend = append && canAppend && current.products.isNotEmpty()
                val nextSkip = if (actualAppend) current.products.size else 0

                val category = current.selectedCategory
                val result = when {
                    current.searchQuery.isNotBlank() ->
                        searchProductsUseCase(current.searchQuery)
                    category != null ->
                        getProductsByCategoryUseCase(category)
                    else ->
                        getProductsUseCase(
                            limit = pageSize,
                            skip = nextSkip,
                            sortBy = current.sortBy.sortBy,
                            order = current.sortBy.order,
                        )
                }
                val products = if (actualAppend) current.products + result.products else result.products
                logD("loadProducts: success, count=${products.size}, total=${result.total}, append=$actualAppend")
                _state.update {
                    it.copy(
                        products = products,
                        total = result.total,
                        skip = nextSkip,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            }.onFailure { throwable ->
                logE("loadProducts: failed - ${throwable.message}")
                logE(throwable)
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Something went wrong while loading products.",
                    )
                }
            }
        }
    }

    fun loadCategories() {
        scope.launch {
            runCatching { getCategoryListUseCase() }
                .onSuccess { list ->
                    _state.update { it.copy(categories = list) }
                }
        }
    }

    fun search(query: String) {
        _state.update { it.copy(searchQuery = query.trim()) }
        loadProducts(append = false)
    }

    fun setCategory(category: String?) {
        _state.update { it.copy(selectedCategory = category) }
        loadProducts(append = false)
    }

    fun setSort(sortOption: SortOption) {
        _state.update { it.copy(sortBy = sortOption) }
        loadProducts(append = false)
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.isLoading) return
        if (current.selectedCategory != null) return
        loadProducts(append = true)
    }

    fun setQuantity(productId: Int, quantity: Int) {
        _state.update { state ->
            val newMap = state.quantityMap.toMutableMap()
            if (quantity <= 0) newMap.remove(productId) else newMap[productId] = quantity
            state.copy(quantityMap = newMap)
        }
    }

    fun getQuantity(productId: Int): Int = _state.value.quantityMap[productId] ?: 0

    fun getProductDetail(id: Int, onResult: (com.kmpproject.productbrowserapp.domain.model.Product?) -> Unit) {
        scope.launch {
            logD("getProductDetail: id=$id")
            runCatching { getProductDetailUseCase(id) }
                .onSuccess { product ->
                    logD("getProductDetail: success id=$id, thumbnail=${product.thumbnail}")
                    onResult(product)
                }
                .onFailure { t ->
                    logE("getProductDetail: failed id=$id - ${t.message}")
                    logE(t)
                    onResult(null)
                }
        }
    }
}
