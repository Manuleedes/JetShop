package com.lidigu.utils

import com.lidigu.BuildConfig

class Constants {

    companion object {
        val BASE_URL: String = BuildConfig.BASE_URL
        const val Ruppes = "₹"
        const val STRIPE = "STRIPE"
        const val COD = "COD"
        const val PAYTM = "PAYTM"
        val STRIPE_PUBLISHABLE_KEY: String = BuildConfig.STRIPE_PUBLISHABLE_KEY
    }

}