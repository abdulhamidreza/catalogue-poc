package com.catalogue.poc.catalog.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogue.poc.catalog.api.CatalogRepository
import com.catalogue.poc.catalog.api.ListContent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoryViewModel @Inject constructor(
    repository: CatalogRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    val categoryName: String = savedState.get<String>("category").orEmpty()
    private val refresh = MutableStateFlow(0)

    val state: StateFlow<ListContent> = refresh
        .flatMapLatest { repository.category(categoryName) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListContent.Loading)

    fun retry() {
        refresh.update { it + 1 }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    repository: CatalogRepository,
) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var submitted by mutableStateOf<String?>(null)
        private set

    private val submit = MutableSharedFlow<String>(extraBufferCapacity = 1)

    val state: StateFlow<ListContent> = submit
        .flatMapLatest { repository.search(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ListContent.Ready(emptyList()),
        )

    fun onQueryChange(value: String) {
        query = value
    }

    fun search() {
        val term = query.trim()
        if (term.isEmpty()) return
        submitted = term
        submit.tryEmit(term)
    }

    fun retry() {
        submitted?.let { submit.tryEmit(it) }
    }
}
