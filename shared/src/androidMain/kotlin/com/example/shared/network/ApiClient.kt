package com.example.shared.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

actual object ApiClient {
    actual val api: ProductApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductApi::class.java)
    }
}
