package com.example.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class OrderRequest(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val itemsDescription: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val transactionId: String,
    val paymentStatus: String
)

data class OrderResponse(
    val url: String?,
    val headers: Map<String, String>?,
    val json: Map<String, Any>?
)

interface OrderApiService {
    @POST("post")
    suspend fun postOrder(@Body order: OrderRequest): retrofit2.Response<OrderResponse>
}

object RetrofitClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val orderApiService: OrderApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://httpbin.org/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OrderApiService::class.java)
    }
}
