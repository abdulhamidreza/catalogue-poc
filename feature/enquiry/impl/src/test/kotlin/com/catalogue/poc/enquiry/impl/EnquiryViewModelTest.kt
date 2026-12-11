package com.catalogue.poc.enquiry.impl

import androidx.lifecycle.SavedStateHandle
import com.catalogue.poc.enquiry.api.EnquiryField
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
        assertEquals("Enter your name.", viewModel.fieldErrors[EnquiryField.Name])
        assertEquals("Enter a valid email.", viewModel.fieldErrors[EnquiryField.Email])
        assertNull(viewModel.fieldErrors[EnquiryField.Message])
        assertNull(viewModel.error)
        assertNull(viewModel.thankYou)
    }

    @Test
    fun editingAFieldClearsOnlyThatError() = runTest {
        val viewModel = EnquiryViewModel(RecordingEnquiryRepository(), SavedStateHandle(mapOf("productId" to 3)))
        viewModel.submit()
        viewModel.onName("Ada")
        assertNull(viewModel.fieldErrors[EnquiryField.Name])
        assertEquals("Enter a valid email.", viewModel.fieldErrors[EnquiryField.Email])
    }

    @Test
    fun validFormSendsOnceAndThanksTheUser() = runTest {
        val repository = RecordingEnquiryRepository()
        val viewModel = EnquiryViewModel(
            repository,
            SavedStateHandle(mapOf("productId" to 3, "title" to "Mens Cotton Jacket")),
        )
        viewModel.onName("Ada")
        viewModel.onEmail("ada@example.com")
        viewModel.onMessage("In stock?")
        viewModel.submit()
        viewModel.submit()
        assertEquals(1, repository.calls)
        assertEquals("Thank you", viewModel.thankYou)
        assertEquals("Mens Cotton Jacket", viewModel.productTitle)
    }
}

private class RecordingEnquiryRepository : EnquiryRepository {
    var calls = 0

    override suspend fun submit(productId: Int, name: String, email: String, message: String) {
        calls += 1
    }
}
