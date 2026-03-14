package com.lidigu.data.repository.cart
import com.lidigu.data.Resource
import com.lidigu.data.models.cart.CartResponse
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.checkout.OrderDetailsResponse
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    suspend fun getCartList(user_id: String): Flow<Resource<CartResponse>>
    suspend fun deleteCart(cartId: String): Flow<Resource<CommonResponse>>
    suspend fun addToCart(user_id: String, product_id: String,quantity: String): Flow<Resource<CommonResponse>>
    suspend fun removeFromCart(user_id: String, product_id: String,quantity: String): Flow<Resource<CommonResponse>>
    suspend fun getOrderDetails(user_id: String, coupon_code: String): Flow<Resource<OrderDetailsResponse>>

}