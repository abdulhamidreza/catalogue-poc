package com.catalogue.poc.enquiry.api

object EnquiryRoute {
    const val pattern = "enquiry/{productId}"

    fun of(productId: Int): String = "enquiry/$productId"
}

const val THANK_YOU = "Thank you"

fun validateEnquiry(name: String, email: String, message: String): String? {
    if (name.isBlank()) {
        return "Enter your name."
    }
    val trimmed = email.trim()
    val at = trimmed.indexOf('@')
    val domain = if (at >= 0) trimmed.substring(at + 1) else ""
    if (at <= 0 || !domain.contains('.') || domain.startsWith('.') || domain.endsWith('.')) {
        return "Enter a valid email."
    }
    if (message.isBlank()) {
        return "Enter a message."
    }
    return null
}

interface EnquiryRepository {
    suspend fun submit(productId: Int, name: String, email: String, message: String)
}
