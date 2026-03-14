package com.lidigu.presentation.screens.home

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lidigu.data.Resource
import com.lidigu.data.models.placeOrder.PurchasePrimeRequest
import com.lidigu.presentation.components.CenteredCircularProgressIndicator
import com.lidigu.presentation.components.Plan
import com.lidigu.presentation.components.PrimeSubscriptionScreen
import com.lidigu.presentation.components.Spacer_10dp
import com.lidigu.presentation.components.Spacer_20dp
import com.lidigu.presentation.components.TitleSmall
import com.lidigu.presentation.screens.payment.ErrorDialog
import com.lidigu.presentation.screens.payment.PaymentViewModel
import com.lidigu.presentation.screens.payment.SuccessDialog
import com.lidigu.ui.theme.Montserrat
import com.lidigu.utils.Constants
import com.lidigu.utils.Constants.Companion.Ruppes
import com.lidigu.utils.IncludeApp
import com.lidigu.utils.UserDataStore
import com.lidigu.R
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class PrimePayScreen : ComponentActivity() {

    private val paymentViewModel: PaymentViewModel by viewModels()
    private var userId: String = ""

    private lateinit var paymentSheet: PaymentSheet
    private var pendingPlan: Plan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PaymentConfiguration.init(applicationContext, Constants.STRIPE_PUBLISHABLE_KEY)

        paymentSheet = PaymentSheet(this) { result ->
            handlePaymentSheetResult(result)
        }

        userId = intent.getStringExtra("user_id") ?: ""
        val appName = intent.getStringExtra("appName") ?: ""
        val amount = intent.getStringExtra("amount") ?: "0"
        val email = intent.getStringExtra("email") ?: ""
        val contact = intent.getStringExtra("contact") ?: ""

        Log.d("PrimePayScreen", "✅ userId: $userId, amount: $amount")

        setContent {
            MaterialTheme {
                val verifyPurchasePrimeMembershipState by paymentViewModel.purchasePrimeMembership.collectAsState()
                val context = LocalContext.current

                var showErrorDialog by remember { mutableStateOf(false) }
                var errorMessage by remember { mutableStateOf("") }
                var showSuccessDialog by remember { mutableStateOf(false) }
                var successMessage by remember { mutableStateOf("") }

                LaunchedEffect(verifyPurchasePrimeMembershipState) {
                    verifyPurchasePrimeMembershipState?.let { state ->
                        when (state) {
                            is Resource.Success -> {
                                Log.d("PrimePayScreen", "✅ Purchase Verified Successfully!")
                                Toast.makeText(context, state.data.message, Toast.LENGTH_SHORT).show()
                                finishWithResult(true)
                            }
                            is Resource.Error -> {
                                Log.e("PrimePayScreen", "❌ Purchase Error: ${state.message}")
                                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                                finishWithResult(false)
                            }
                            else -> {}
                        }
                    }
                }

                PrimeStartPaymentScreen(
                    appName = appName,
                    amount = amount,
                    email = email,
                    contact = contact,
                    paymentViewModel = paymentViewModel,
                    onPayClick = { amountInCents, plan ->
                        pendingPlan = plan
                        launchStripePaymentSheet(amountInCents.toString())
                    }
                )

                if (showSuccessDialog) {
                    SuccessDialog(
                        message = successMessage,
                        onDismiss = {
                            showSuccessDialog = false
                            finishWithResult(true)
                        }
                    )
                }

                if (showErrorDialog) {
                    ErrorDialog(
                        errorMessage = errorMessage,
                        onDismiss = {
                            showErrorDialog = false
                            finishWithResult(false)
                        },
                        onRetry = { showErrorDialog = false }
                    )
                }
            }
        }
    }

    private fun launchStripePaymentSheet(amount: String) {
        paymentViewModel.createStripeIntent(amount, "INR") { result ->
            when (result) {
                is Resource.Success -> {
                    val clientSecret = result.data["client_secret"] as? String
                    if (clientSecret != null) {
                        paymentSheet.presentWithPaymentIntent(
                            clientSecret,
                            PaymentSheet.Configuration(merchantDisplayName = "JetShop")
                        )
                    } else {
                        Toast.makeText(this, "Invalid payment response", Toast.LENGTH_SHORT).show()
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this, "Payment error: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun handlePaymentSheetResult(result: PaymentSheetResult) {
        val plan = pendingPlan
        when (result) {
            is PaymentSheetResult.Completed -> {
                Toast.makeText(this, "Payment Successful!", Toast.LENGTH_SHORT).show()
                Log.d("Stripe", "✅ Payment Successful for plan: ${plan?.name}")

                val request = PurchasePrimeRequest(
                    user_id = userId.toInt(),
                    plan_name = plan?.name ?: "null",
                    plan_price = plan?.price ?: 0,
                    amount_paid = plan?.price ?: 0,
                    payment_method = "Stripe",
                    transaction_id = "stripe_${System.currentTimeMillis()}",
                    transaction_status = "success"
                )
                paymentViewModel.purchasePrimeMembership(request)
            }
            is PaymentSheetResult.Failed -> {
                val errorMsg = result.error.localizedMessage ?: "Payment failed"
                Toast.makeText(this, "Payment Failed: $errorMsg", Toast.LENGTH_SHORT).show()
                Log.e("Stripe", "❌ $errorMsg")

                val request = PurchasePrimeRequest(
                    user_id = userId.toInt(),
                    plan_name = plan?.name ?: "null",
                    plan_price = plan?.price ?: 0,
                    amount_paid = plan?.price ?: 0,
                    payment_method = "Stripe",
                    transaction_id = "failed",
                    transaction_status = "failed"
                )
                paymentViewModel.purchasePrimeMembership(request)
            }
            is PaymentSheetResult.Canceled -> {
                Toast.makeText(this, "Payment Canceled", Toast.LENGTH_SHORT).show()
                Log.d("Stripe", "⚠️ Payment Canceled")
            }
        }
    }

    private fun finishWithResult(isSuccess: Boolean) {
        Log.d("finishWithResult", "✅: $isSuccess")
        finish()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimeStartPaymentScreen(
    appName: String,
    amount: String,
    email: String,
    contact: String,
    paymentViewModel: PaymentViewModel,
    onPayClick: (Int, Plan?) -> Unit,
) {
    val context = LocalContext.current as Activity
    var showPrimeSubscribe by remember { mutableStateOf(true) }

    var payableAmountInPaise by remember {
        mutableStateOf((amount.toDouble() * 100).toInt())
    }

    var selectedPlan by remember { mutableStateOf<Plan?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { TitleSmall(text = "Select Plan") },
                navigationIcon = {
                    IconButton(onClick = { context.finish() }) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White.copy(alpha = 0.2f),
                    titleContentColor = Color.White
                )
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                AnimatedVisibility(
                    visible = showPrimeSubscribe,
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
                ) {
                    PrimeSubscriptionScreen(
                        onPlanSelect = { plan ->
                            if (selectedPlan == plan) {
                                selectedPlan = null
                                payableAmountInPaise = (amount.toDouble() * 100).toInt()
                            } else {
                                selectedPlan = plan
                                payableAmountInPaise =
                                    (amount.toDouble() * 100).toInt() + (plan!!.price * 100)
                            }
                        },
                        onNoThanks = { showPrimeSubscribe = false },
                        selectedPlan = selectedPlan
                    )
                }
                paymentViewModel.setSelectedPlan(selectedPlan)
                Spacer_20dp()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .background(Color.White)
                        .border(1.dp, Color.Gray, shape = RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    val payableAmountInRupees = payableAmountInPaise / 100.0

                    Text(
                        text = "Payment Details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        fontFamily = Montserrat,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    IncludeApp().CustomDivider(Modifier.padding(vertical = 16.dp))
                    selectedPlan?.let {
                        OrderSummaryPrimeRow(
                            "Selected Plan Name",
                            it.name.replaceFirstChar { c ->
                                if (c.isLowerCase()) c.titlecase(Locale.getDefault()) else c.toString()
                            }
                        )
                        OrderSummaryPrimeRow("Selected Plan", Ruppes + it.priceInRupees())
                    }
                    OrderSummaryPrimeRow("Final Amount", Ruppes + payableAmountInRupees.toString(), true)
                    IncludeApp().CustomDivider(Modifier.padding(vertical = 16.dp))

                    Button(
                        onClick = {
                            if (selectedPlan != null) {
                                onPayClick(payableAmountInPaise, selectedPlan)
                            } else {
                                Toast.makeText(context, "Select the plan", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pay with Stripe", fontFamily = Montserrat)
                    }
                }
            }
        }
    )
}


@Composable
fun OrderSummaryPrimeRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "$label:",
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontFamily = Montserrat
        )
        Text(
            value,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontFamily = Montserrat
        )
    }
}