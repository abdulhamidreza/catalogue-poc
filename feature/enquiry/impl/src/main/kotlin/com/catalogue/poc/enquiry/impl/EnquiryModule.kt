package com.catalogue.poc.enquiry.impl

import com.catalogue.poc.enquiry.api.EnquiryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EnquiryModule {
    @Binds
    @Singleton
    abstract fun bindEnquiryRepository(impl: EnquiryRepositoryImpl): EnquiryRepository
}
