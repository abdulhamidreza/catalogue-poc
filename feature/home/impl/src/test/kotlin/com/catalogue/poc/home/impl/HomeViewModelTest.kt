package com.catalogue.poc.home.impl

import com.catalogue.poc.home.api.HomeContent
import com.catalogue.poc.home.api.HomeRepository
import com.catalogue.poc.home.api.HomeSnapshot
import com.catalogue.poc.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun retryRecoversAfterAnError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeHomeRepository(HomeContent.Failed("We couldn't load featured products."))
        val viewModel = HomeViewModel(repository)
        val values = mutableListOf<HomeContent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { values.add(it) }
        }
        advanceUntilIdle()
        assertTrue(values.last() is HomeContent.Failed)

        repository.next.value = HomeContent.Ready(
            HomeSnapshot(products = listOf(sample()), categories = emptyList(), offline = false),
        )
        viewModel.retry()
        advanceUntilIdle()
        assertTrue(values.last() is HomeContent.Ready)
    }

    @Test
    fun offlineSnapshotIsVisible() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeHomeRepository(
            HomeContent.Ready(
                HomeSnapshot(products = listOf(sample()), categories = emptyList(), offline = true),
            ),
        )
        val viewModel = HomeViewModel(repository)
        val values = mutableListOf<HomeContent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { values.add(it) }
        }
        advanceUntilIdle()
        val ready = values.last() as HomeContent.Ready
        assertTrue(ready.snapshot.offline)
        assertTrue(ready.snapshot.products.size == 1)
    }

    @Test
    fun firstResumeDoesNotRefetchButLaterResumesDo() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repository = FakeHomeRepository(HomeContent.Failed("We couldn't load featured products."))
        val viewModel = HomeViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        advanceUntilIdle()
        viewModel.onResume()
        advanceUntilIdle()
        assertEquals(1, repository.calls)
        viewModel.onResume()
        advanceUntilIdle()
        assertEquals(2, repository.calls)
    }

    @Test
    fun refreshKeepsCategoriesAndTheBannerOnScreen() {
        val shown = HomeContent.Ready(
            HomeSnapshot(products = listOf(sample()), categories = listOf("electronics"), offline = true),
        )
        val cached = HomeContent.Ready(
            HomeSnapshot(products = listOf(sample()), categories = emptyList(), offline = false, refreshing = true),
        )
        val merged = mergeHome(shown, cached) as HomeContent.Ready
        assertEquals(listOf("electronics"), merged.snapshot.categories)
        assertTrue(merged.snapshot.offline)
        assertTrue(merged.snapshot.refreshing)
    }

    @Test
    fun aFinishedRequestReplacesTheMergedState() {
        val shown = HomeContent.Ready(
            HomeSnapshot(products = listOf(sample()), categories = listOf("electronics"), offline = true),
        )
        val fresh = HomeContent.Ready(
            HomeSnapshot(products = listOf(sample()), categories = listOf("jewelery"), offline = false),
        )
        assertEquals(fresh, mergeHome(shown, fresh))
        assertFalse((mergeHome(shown, HomeContent.Loading) as HomeContent.Ready).snapshot.products.isEmpty())
    }
}

private class FakeHomeRepository(initial: HomeContent) : HomeRepository {
    val next = MutableStateFlow(initial)
    var calls = 0

    override fun featured(): Flow<HomeContent> = flow {
        calls++
        emit(HomeContent.Loading)
        emit(next.value)
    }
}

private fun sample() = Product(3, "Jacket", 10.0, "Warm", "men's clothing", "", 4.7, 1)
