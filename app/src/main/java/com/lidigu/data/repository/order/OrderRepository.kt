package com.lidigu.data.repository.order

import com.lidigu.data.Resource
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.checkout.OrderDetailsResponse
import com.lidigu.data.models.coupon.ApplyCouponCodeResponse
import com.lidigu.data.models.order.UserOrderResponse
import com.lidigu.data.models.placeOrder.OrderRequest
import com.lidigu.data.models.placeOrder.PlaceOrderDetailsResponse
import com.lidigu.data.models.placeOrder.PlaceOrderResponse
import kotlinx.coroutines.flow.Flow


interface OrderRepository {
    suspend fun placeOrder(orderRequest: OrderRequest):  Flow<Resource<PlaceOrderResponse>>
    suspend fun placeOrderDetails(order_id: String, coupon_code: String,):  Flow<Resource<PlaceOrderDetailsResponse>>
    suspend fun removeCoupon(order_id: String, coupon_code: String,):  Flow<Resource<ApplyCouponCodeResponse>>
    suspend fun applyCoupon(order_id: String, coupon_code: String,):  Flow<Resource<ApplyCouponCodeResponse>>
    suspend fun cancelOrder(userId: String, orderId: String): Flow<Resource<CommonResponse>>
    suspend fun getUserOrders(userId: String): Flow<Resource<UserOrderResponse>>
    suspend fun createStripeIntent(amount: String, currency: String): Flow<Resource<Map<String, Any>>>
}
