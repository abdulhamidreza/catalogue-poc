package com.catalogue.poc.product.impl

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogue.poc.model.Product
import com.catalogue.poc.product.api.ProductContent
import com.catalogue.poc.product.api.ProductRepository
import com.catalogue.poc.wishlist.api.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProductViewModel @Inject constructor(
    repository: ProductRepository,
    private val wishlist: WishlistRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val productId: Int = savedState.get<Int>("productId") ?: savedState.get<String>("productId")?.toIntOrNull() ?: -1
    private val refresh = MutableStateFlow(0)

    val state: StateFlow<ProductContent> = refresh
        .flatMapLatest { repository.product(productId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductContent.Loading)

    val saved: StateFlow<Boolean> = wishlist.isSaved(productId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun retry() {
        refresh.update { it + 1 }
    }

    fun toggleSaved(product: Product) {
        viewModelScope.launch { wishlist.toggle(product) }
    }
}
