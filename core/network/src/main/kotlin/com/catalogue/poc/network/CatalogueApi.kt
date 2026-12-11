package com.catalogue.poc.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogueApi {
    @GET("api/products/featured")
    suspend fun featured(): ProductListDto

    @GET("api/categories")
    suspend fun categories(): CategoryListDto

    @GET("api/categories/{category}/products")
    suspend fun category(@Path("category") category: String): CategoryPageDto

    @GET("api/products/search")
    suspend fun search(@Query("q") query: String): ProductListDto

    @GET("api/products/{id}")
    suspend fun product(@Path("id") id: Int): ProductDetailDto

    @POST("api/enquiries")
    suspend fun enquire(@Body body: EnquiryBodyDto): EnquiryAcceptedDto
}

data class ProductListDto(val products: List<ProductDto>)

data class CategoryListDto(val categories: List<String>)

data class CategoryPageDto(
    val topRated: List<ProductDto>,
    val additional: List<ProductDto>,
)

data class ProductDetailDto(val product: ProductDto)

data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rating: RatingDto,
)

data class RatingDto(val rate: Double, val count: Int)

data class EnquiryBodyDto(
    val name: String,
    val email: String,
    val message: String,
    val productId: Int,
)

data class EnquiryAcceptedDto(val status: String)

fun ProductDto.toProduct(baseUrl: String) = com.catalogue.poc.model.Product(
    id = id,
    title = title,
    price = price,
    description = description,
    category = category,
    imageUrl = if (image.startsWith("/")) baseUrl.trimEnd('/') + image else image,
    rating = rating.rate,
    ratingCount = rating.count,
)
