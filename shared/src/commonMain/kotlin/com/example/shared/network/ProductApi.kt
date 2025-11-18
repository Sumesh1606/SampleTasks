package com.example.shared.network

import com.example.shared.models.ProductResponse

expect interface ProductApi {
    suspend fun getProducts(): ProductResponse
}
