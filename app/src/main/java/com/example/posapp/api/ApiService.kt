package com.example.posapp.api

import com.example.posapp.model.Order
import com.example.posapp.model.OrderResponse
import com.example.posapp.model.Product
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

data class OrderRequest(
    val product_id: Int,
    val quantity: Int
)

data class StatusRequest(
    val order_id: Int,
    val status: String
)

interface ApiService {
    @GET("get_products.php")
    fun getProducts(): Call<List<Product>>

    @Headers("Content-Type: application/json")
    @POST("submit_order.php")
    fun submitOrder(@Body order: OrderRequest): Call<OrderResponse>

    @GET("get_orders.php")
    fun getOrders(): Call<List<Order>>

    @Headers("Content-Type: application/json")
    @POST("update_status.php")
    fun updateStatus(@Body req: StatusRequest): Call<OrderResponse>
}
