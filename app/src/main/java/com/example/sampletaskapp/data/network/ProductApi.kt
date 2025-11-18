package com.example.sampletaskapp.data.network

import com.example.sampletaskapp.data.model.ProductResponse
import retrofit2.http.GET

interface ProductApi {
    @GET("products")
    suspend fun getProducts(): ProductResponse
}
