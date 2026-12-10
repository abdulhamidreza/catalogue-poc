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
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: HomeRepository,
) : ViewModel() {
    private val refresh = MutableStateFlow(0)
    private var resumedOnce = false

    val state: StateFlow<HomeContent> = refresh
        .flatMapLatest { repository.featured() }
        .scan<HomeContent, HomeContent>(HomeContent.Loading) { previous, next -> mergeHome(previous, next) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeContent.Loading)

    fun retry() {
        refresh.update { it + 1 }
    }

    fun onResume() {
        if (resumedOnce) retry() else resumedOnce = true
    }
}

/**
 * A refresh first re-emits the saved rows, which carry no categories and no offline flag.
 * Keeping what is already on screen avoids chips and the banner blinking while the request runs.
 */
internal fun mergeHome(previous: HomeContent, next: HomeContent): HomeContent {
    if (previous !is HomeContent.Ready) return next
    return when {
        next is HomeContent.Loading -> HomeContent.Ready(previous.snapshot.copy(refreshing = true))
        next is HomeContent.Ready && next.snapshot.refreshing -> HomeContent.Ready(
            next.snapshot.copy(
                categories = next.snapshot.categories.ifEmpty { previous.snapshot.categories },
                offline = previous.snapshot.offline,
            ),
        )
        else -> next
    }
}
