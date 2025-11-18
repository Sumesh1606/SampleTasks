package com.example.shared.repository

import com.example.shared.network.ProductApi

class ProductRepository(private val api: ProductApi) {

    suspend fun getProducts() = api.getProducts()
}
