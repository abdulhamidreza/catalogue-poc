package com.catalogue.poc.enquiry.api

object EnquiryRoute {
    const val pattern = "enquiry/{productId}?title={title}"

    fun of(productId: Int, title: String = ""): String {
        val encoded = java.net.URLEncoder.encode(title, Charsets.UTF_8.name()).replace("+", "%20")
        return "enquiry/$productId?title=$encoded"
    }
}

const val THANK_YOU = "Thank you"

enum class EnquiryField { Name, Email, Message }

fun enquiryErrors(name: String, email: String, message: String): Map<EnquiryField, String> = buildMap {
    if (name.isBlank()) {
        put(EnquiryField.Name, "Enter your name.")
    }
    val trimmed = email.trim()
    val at = trimmed.indexOf('@')
    val domain = if (at >= 0) trimmed.substring(at + 1) else ""
    if (at <= 0 || !domain.contains('.') || domain.startsWith('.') || domain.endsWith('.')) {
        put(EnquiryField.Email, "Enter a valid email.")
    }
    if (message.isBlank()) {
        put(EnquiryField.Message, "Enter a message.")
    }
}

fun validateEnquiry(name: String, email: String, message: String): String? =
    enquiryErrors(name, email, message).values.firstOrNull()

interface EnquiryRepository {
    suspend fun submit(productId: Int, name: String, email: String, message: String)
}
