package com.lidigu.presentation.screens.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lidigu.data.Resource
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.placeOrder.PurchasePrimeRequest
import com.lidigu.data.repository.payment.PaymentRepository
import com.lidigu.presentation.components.Plan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val repository: PaymentRepository
) : ViewModel() {

    // State for Initiate Payment API
    private val _initiatePayment = MutableStateFlow<Resource<CommonResponse?>?>(null)
    val initiatePayment: StateFlow<Resource<CommonResponse?>?> = _initiatePayment

    // State for Verify Payment API
    private val _verifyPayment = MutableStateFlow<Resource<CommonResponse?>?>(null)
    val verifyPayment: StateFlow<Resource<CommonResponse?>?> = _verifyPayment

    // State for Purchase Prime Membership
    private val _purchasePrimeMembership = MutableStateFlow<Resource<CommonResponse>?>(null)
    val purchasePrimeMembership: StateFlow<Resource<CommonResponse>?> = _purchasePrimeMembership

    // State for Stripe intent creation
    private val _stripeIntent = MutableStateFlow<Resource<Map<String, Any>>?>(null)
    val stripeIntent: StateFlow<Resource<Map<String, Any>>?> = _stripeIntent

    private val _selectedPlan = MutableStateFlow<Plan?>(null)
    val selectedPlan: StateFlow<Plan?> = _selectedPlan

    fun setSelectedPlan(plan: Plan?) {
        _selectedPlan.value = plan
    }

    fun purchasePrimeMembership(request: PurchasePrimeRequest) {
        viewModelScope.launch {
            _purchasePrimeMembership.value = Resource.Loading
            repository.purchasePrimeMembership(request).collect { response ->
                _purchasePrimeMembership.value = response
            }
        }
    }

    fun initiatePayment(orderId: String, userId: String, paymentMethod: String, amount: Double, currency: String) {
        viewModelScope.launch {
            repository.initiatePayment(orderId, userId, paymentMethod, amount, currency).collect { response ->
                _initiatePayment.value = response
            }
        }
    }

    fun verifyPayment(userId: String, orderId: String, transactionId: String, status: String, gatewayResponse: String, planName: String, planPrice: String) {
        viewModelScope.launch {
            _verifyPayment.value = Resource.Loading
            delay(3000)
            repository.verifyPayment(userId, orderId, transactionId, status, gatewayResponse, planName, planPrice).collect { response ->
                _verifyPayment.value = response
            }
        }
    }

    fun createStripeIntent(amount: String, currency: String, onResult: (Resource<Map<String, Any>>) -> Unit) {
        viewModelScope.launch {
            repository.createStripeIntent(amount, currency).collect { response ->
                _stripeIntent.value = response
                onResult(response)
            }
        }
    }
}
