package com.catalogue.poc.catalog.impl

import androidx.lifecycle.SavedStateHandle
import com.catalogue.poc.catalog.api.CatalogRepository
import com.catalogue.poc.catalog.api.ListContent
import com.catalogue.poc.catalog.api.ProductSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModelTest {
    @Before fun setUp() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun retryReplacesAnErrorWithResults() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeCatalogRepository()
        val viewModel = CategoryViewModel(repository, SavedStateHandle(mapOf("category" to "electronics")))
        val values = mutableListOf<ListContent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { values.add(it) }
        }
        advanceUntilIdle()
        assertTrue(values.last() is ListContent.Failed)

        repository.fail = false
        viewModel.retry()
        advanceUntilIdle()
        val ready = values.last() as ListContent.Ready
        assertEquals("Top rated", ready.sections.first().title)
    }

    @Test
    fun blankSearchIsIgnoredAndTermsAreTrimmed() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeCatalogRepository()
        val viewModel = SearchViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        viewModel.onQueryChange("   ")
        viewModel.search()
        advanceUntilIdle()
        assertNull(viewModel.submitted)
        assertTrue(repository.searches.isEmpty())

        viewModel.onQueryChange("  backpack ")
        viewModel.search()
        advanceUntilIdle()
        assertEquals("backpack", viewModel.submitted)
        assertEquals(listOf("backpack"), repository.searches)
    }
}

private class FakeCatalogRepository : CatalogRepository {
    var fail = true

    override fun category(name: String): Flow<ListContent> = flow {
        emit(ListContent.Loading)
        if (fail) {
            emit(ListContent.Failed("We couldn't load this category."))
        } else {
            emit(ListContent.Ready(listOf(ProductSection("Top rated", emptyList()))))
        }
    }

    val searches = mutableListOf<String>()

    override fun search(query: String): Flow<ListContent> = flow {
        searches += query
        emit(ListContent.Ready(listOf(ProductSection("Results", emptyList()))))
    }
}
