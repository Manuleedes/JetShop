package com.lidigu.data.repository.payment

import com.lidigu.data.Resource
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.placeOrder.PurchasePrimeRequest
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    suspend fun initiatePayment(
        orderId: String,
        userId: String,
        paymentMethod: String,
        amount: Double,
        currency: String
    ): Flow<Resource<CommonResponse>>

    suspend fun verifyPayment(
        user_id: String,
        orderId: String,
        transactionId: String,
        status: String,
        gatewayResponse: String,
        planName: String,
        planPrice: String
    ): Flow<Resource<CommonResponse>>
    suspend fun purchasePrimeMembership(request: PurchasePrimeRequest): Flow<Resource<CommonResponse>>

    suspend fun createStripeIntent(amount: String, currency: String): Flow<Resource<Map<String, Any>>>

}