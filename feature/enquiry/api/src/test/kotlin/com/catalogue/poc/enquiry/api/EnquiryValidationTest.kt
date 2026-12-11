package com.catalogue.poc.enquiry.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EnquiryValidationTest {
    @Test
    fun rejectsBlankName() {
        assertEquals("Enter your name.", validateEnquiry(" ", "ada@example.com", "Hello"))
    }

    @Test
    fun rejectsInvalidEmail() {
        assertEquals("Enter a valid email.", validateEnquiry("Ada", "not-an-email", "Hello"))
    }

    @Test
    fun rejectsBlankMessage() {
        assertEquals("Enter a message.", validateEnquiry("Ada", "ada@example.com", "  "))
    }

    @Test
    fun reportsEveryInvalidFieldAtOnce() {
        assertEquals(
            setOf(EnquiryField.Name, EnquiryField.Email, EnquiryField.Message),
            enquiryErrors("", "nope", "").keys,
        )
    }

    @Test
    fun encodesTheProductTitleInTheRoute() {
        assertEquals("enquiry/3?title=Mens%20Cotton%20Jacket", EnquiryRoute.of(3, "Mens Cotton Jacket"))
    }

    @Test
    fun acceptsACompleteForm() {
        assertNull(validateEnquiry("Ada Lovelace", "ada@example.com", "Is this in stock?"))
    }
}
