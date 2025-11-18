package com.example.shared.network

import com.example.shared.models.ProductResponse
import retrofit2.http.GET

actual interface ProductApi {
    @GET("products")
    actual suspend fun getProducts(): ProductResponse
}
