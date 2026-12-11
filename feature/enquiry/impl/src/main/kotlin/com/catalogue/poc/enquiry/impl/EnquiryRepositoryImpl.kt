package com.catalogue.poc.enquiry.impl

import com.catalogue.poc.enquiry.api.EnquiryRepository
import com.catalogue.poc.network.CatalogueApi
import com.catalogue.poc.network.EnquiryBodyDto
import javax.inject.Inject

class EnquiryRepositoryImpl @Inject constructor(
    private val api: CatalogueApi,
) : EnquiryRepository {
    override suspend fun submit(productId: Int, name: String, email: String, message: String) {
        api.enquire(
            EnquiryBodyDto(
                name = name.trim(),
                email = email.trim(),
                message = message.trim(),
                productId = productId,
            ),
        )
    }
}
