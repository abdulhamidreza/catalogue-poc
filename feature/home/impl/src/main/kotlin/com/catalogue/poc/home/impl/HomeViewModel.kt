package com.catalogue.poc.home.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.home.api.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: HomeRepository,
) : ViewModel() {
    private val refresh = MutableStateFlow(0)

    val state: StateFlow<HomeContent> = refresh
        .flatMapLatest { repository.featured() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeContent.Loading)

    fun retry() {
        refresh.update { it + 1 }
    }
}
