package com.catalogue.poc.wishlist.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogue.poc.model.Product
import com.catalogue.poc.wishlist.api.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WishlistContent {
    data object Loading : WishlistContent

    data class Ready(val products: List<Product>) : WishlistContent
}

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val repository: WishlistRepository,
) : ViewModel() {
    val state: StateFlow<WishlistContent> = repository.items
        .map<List<Product>, WishlistContent> { WishlistContent.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WishlistContent.Loading)

    fun remove(productId: Int) {
        viewModelScope.launch { repository.remove(productId) }
    }
}
