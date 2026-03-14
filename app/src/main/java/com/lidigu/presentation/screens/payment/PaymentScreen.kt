package com.lidigu.presentation.screens.payment

import android.app.Activity
import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.lifecycle.lifecycleScope
import com.lidigu.data.Resource
import com.lidigu.presentation.components.CenteredCircularProgressIndicator
import com.lidigu.presentation.components.Plan
import com.lidigu.presentation.components.PrimeSubscriptionScreen
import com.lidigu.presentation.components.Spacer_10dp
import com.lidigu.presentation.components.Spacer_20dp
import com.lidigu.presentation.components.TitleSmall
import com.lidigu.presentation.screens.cart.OrderSummaryRow
import com.lidigu.presentation.screens.home.HomeViewModel
import com.lidigu.ui.theme.AppMainTypography
import com.lidigu.utils.Constants
import com.lidigu.utils.IncludeApp
import com.lidigu.utils.UserDataStore
import com.lidigu.R
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PaymentScreen : ComponentActivity() {

    private val paymentViewModel: PaymentViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private var orderID: String = ""
    private var userId: String = ""
    private var selectedPlan: Plan? = null

    private lateinit var paymentSheet: PaymentSheet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PaymentConfiguration.init(applicationContext, Constants.STRIPE_PUBLISHABLE_KEY)

        paymentSheet = PaymentSheet(this) { result ->
            handlePaymentSheetResult(result)
        }

        // ✅ Extracting Intent Data
        userId = intent.getStringExtra("user_id") ?: ""
        orderID = intent.getStringExtra("orderId") ?: ""
        val appName = intent.getStringExtra("appName") ?: ""
        val amount = intent.getStringExtra("amount") ?: "0"
        val email = intent.getStringExtra("email") ?: ""
        val contact = intent.getStringExtra("contact") ?: ""

        Log.d("PaymentScreen", "✅ userId: $userId, orderID: $orderID, amount: $amount")

        setContent {
            MaterialTheme {
                val verifyPaymentState by paymentViewModel.verifyPayment.collectAsState()

                var showErrorDialog by remember { mutableStateOf(false) }
                var errorMessage by remember { mutableStateOf("") }

                LaunchedEffect(verifyPaymentState) {
                    verifyPaymentState?.let { state ->
                        when (state) {
                            is Resource.Success -> {
                                Log.d("PaymentScreen", " Payment Verified Successfully!")
                                finishWithResult(true)
                            }
                            is Resource.Error -> {
                                Log.e("PaymentScreen", " Verification Error: ${state.message}")
                                finishWithResult(false)
                            }
                            else -> {}
                        }
                    }
                }

                StartPaymentScreen(
                    orderID = orderID,
                    appName = appName,
                    amount = amount,
                    email = email,
                    contact = contact,
                    paymentViewModel = paymentViewModel,
                    homeViewModel = homeViewModel,
                    onPlanSelected = {
                        selectedPlan = it
                        Log.d("SelectedPlan", "Plan selected: ${it?.name} - ₹${it?.price}")
                    },
                    onPayClick = { amountInCents, plan ->
                        selectedPlan = plan
                        launchStripePaymentSheet(amountInCents.toString())
                    }
                )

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
        when (result) {
            is PaymentSheetResult.Completed -> {
                Toast.makeText(this, "Payment Successful!", Toast.LENGTH_SHORT).show()
                Log.d("Stripe", "✅ Payment Successful")
                paymentViewModel.verifyPayment(
                    userId = userId,
                    orderId = orderID,
                    transactionId = "stripe_${System.currentTimeMillis()}",
                    status = "SUCCESS",
                    gatewayResponse = "Stripe PaymentSheet completed",
                    planName = selectedPlan?.name ?: "",
                    planPrice = (selectedPlan?.price ?: "0").toString()
                )
            }
            is PaymentSheetResult.Failed -> {
                val errorMsg = result.error.localizedMessage ?: "Payment failed"
                Toast.makeText(this, "Payment Failed: $errorMsg", Toast.LENGTH_SHORT).show()
                Log.e("Stripe", " $errorMsg")
                paymentViewModel.verifyPayment(
                    userId = userId,
                    orderId = orderID,
                    transactionId = "FAILED",
                    status = "FAILED",
                    gatewayResponse = errorMsg,
                    planName = selectedPlan?.name ?: "",
                    planPrice = (selectedPlan?.price ?: 0).toString()
                )
            }
            is PaymentSheetResult.Canceled -> {
                Toast.makeText(this, "Payment Canceled", Toast.LENGTH_SHORT).show()
                Log.d("Stripe", "⚠️ Payment Canceled")
            }
        }
    }

    private fun finishWithResult(isSuccess: Boolean) {
        val resultIntent = Intent().apply {
            putExtra("order_id", orderID)
        }
        setResult(if (isSuccess) Activity.RESULT_OK else Activity.RESULT_CANCELED, resultIntent)
        Log.d("finishWithResult", "✅: orderID: $orderID $isSuccess")
        finish()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartPaymentScreen(
    orderID: String,
    appName: String,
    amount: String,
    email: String,
    contact: String,
    paymentViewModel: PaymentViewModel,
    homeViewModel: HomeViewModel,
    onPlanSelected: (Plan?) -> Unit,
    onPayClick: (Int, Plan?) -> Unit,
) {
    val context = LocalContext.current as Activity
    var showPrimeSubscribe by remember { mutableStateOf(true) }

    var payableAmountInPaise by remember {
        mutableStateOf((amount.toDouble() * 100).toInt())
    }

    var selectedPlan by remember { mutableStateOf<Plan?>(null) }
    val userIsPrimeActive by homeViewModel.userIsPrimeActive.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { TitleSmall(text = "Payment") },
                navigationIcon = {
                    IconButton(onClick = { context.finish() }) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (userIsPrimeActive != "1") {
                    AnimatedVisibility(
                        visible = showPrimeSubscribe,
                        exit = fadeOut() + slideOutVertically { -it }
                    ) {
                        PrimeSubscriptionScreen(
                            onPlanSelect = { plan ->
                                selectedPlan = if (selectedPlan == plan) {
                                    onPlanSelected(null)
                                    payableAmountInPaise = (amount.toDouble() * 100).toInt()
                                    null
                                } else {
                                    onPlanSelected(plan)
                                    payableAmountInPaise =
                                        (amount.toDouble() * 100).toInt() + (plan!!.price * 100)
                                    plan
                                }
                            },
                            onNoThanks = { showPrimeSubscribe = false },
                            selectedPlan = selectedPlan
                        )
                    }
                }

                Spacer_20dp()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .background(Color.White)
                        .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val payableAmountInRupees = payableAmountInPaise / 100.0

                    Text(
                        text = "Payment Details",
                        style = AppMainTypography.subHeader,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    IncludeApp().CustomDivider(Modifier.padding(vertical = 16.dp))
                    OrderSummaryRow("Cart Amount", amount)
                    selectedPlan?.let {
                        OrderSummaryRow("Selected Plan", it.priceInRupees())
                    }
                    OrderSummaryRow("Final Amount", payableAmountInRupees.toString(), true)
                    IncludeApp().CustomDivider(Modifier.padding(vertical = 16.dp))

                    Button(
                        onClick = { onPayClick(payableAmountInPaise, selectedPlan) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pay with Stripe", style = AppMainTypography.labelLarge)
                    }
                }
            }
        }
    )
}


@Composable
fun PaymentLoadingDialog() {
    Dialog(onDismissRequest = { }) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CenteredCircularProgressIndicator()
                Spacer_10dp()
                Text(
                    text = "Verifying Payment...",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun SuccessDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Success") },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}


@Composable
fun ErrorDialog(
    errorMessage: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Payment Error", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = " $errorMessage", color = Color.Red)
            }
        },
        confirmButton = {
            Button(onClick = onRetry) {
                Text("Retry Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}