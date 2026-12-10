package com.catalogue.poc.enquiry.impl

import androidx.lifecycle.SavedStateHandle
import com.catalogue.poc.enquiry.api.EnquiryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EnquiryViewModelTest {
    @Before fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun invalidFormDoesNotCallTheApi() = runTest {
        val repository = RecordingEnquiryRepository()
        val viewModel = EnquiryViewModel(repository, SavedStateHandle(mapOf("productId" to 3)))
        viewModel.onEmail("not-an-email")
        viewModel.onMessage("Hello")
        viewModel.submit()
        assertEquals(0, repository.calls)
        assertEquals("Enter your name.", viewModel.error)
        assertNull(viewModel.thankYou)
    }
}

private class RecordingEnquiryRepository : EnquiryRepository {
    var calls = 0

    override suspend fun submit(productId: Int, name: String, email: String, message: String) {
        calls += 1
    }
}
