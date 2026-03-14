package com.lidigu.data.remote

import com.lidigu.data.models.cart.CartResponse
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.coupon.CouponsResponse
import com.lidigu.data.models.ProductResponse
import com.lidigu.data.models.auth.RegisterRequest
import com.lidigu.data.models.auth.RegisterResponse
import com.lidigu.data.models.auth.UserResponse
import com.lidigu.data.models.address.AddressResponse
import com.lidigu.data.models.appInfo.AppInfoResponse
import com.lidigu.data.models.blogs.BlogResponse
import com.lidigu.data.models.checkout.OrderDetailsResponse
import com.lidigu.data.models.coupon.ApplyCouponCodeResponse
import com.lidigu.data.models.details.ProductDetailsResponse
import com.lidigu.data.models.home.CategoryDetailsResponse
import com.lidigu.data.models.home.HomeResponse
import com.lidigu.data.models.order.UserOrderResponse
import com.lidigu.data.models.placeOrder.OrderRequest
import com.lidigu.data.models.placeOrder.PlaceOrderDetailsResponse
import com.lidigu.data.models.placeOrder.PlaceOrderResponse
import com.lidigu.data.models.placeOrder.PurchasePrimeRequest
import com.lidigu.data.models.refer.ReferResponse
import com.lidigu.data.models.wallet.WalletHistoryResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {

    @POST("register")
    suspend fun registerUser(@Body registerRequest: RegisterRequest): RegisterResponse

    @GET("get_app_info")
    suspend fun getAppInfo(): AppInfoResponse

    @FormUrlEncoded
    @POST("verify_otp")
    suspend fun verifyOtp(
        @Field("email") email: String,
        @Field("otp") otp: String
    ): RegisterResponse

    @FormUrlEncoded
    @POST("login")
    suspend fun userLogin(
        @Field("email") email: String,
        @Field("password") password: String
    ): RegisterResponse

    @FormUrlEncoded
    @POST("forgot_password")
    suspend fun forgotPassword(
        @Field("email") email: String
    ): RegisterResponse

    @FormUrlEncoded
    @POST("reset_password")
    suspend fun resetPassword(
        @Field("email") email: String,
        @Field("otp") otp: String,
        @Field("new_password") new_password: String
    ): RegisterResponse

    @Multipart
    @POST("update_user")
    suspend fun updateUser(
        @Part("user_id") userId: RequestBody,
        @Part("first_name") fname: RequestBody,
        @Part("last_name") lname: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part profile_image: MultipartBody.Part? // optional
    ): CommonResponse

    @FormUrlEncoded
    @POST("update_fcm_token")
    suspend fun updateFcmToken(
        @Field("user_id") userId: String,
        @Field("fcm_token") fcmToken: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("get_user")
    suspend fun getUserData(
        @Field("user_id") user_id: String
    ): UserResponse

    @GET("get_slider_category_product")
    suspend fun getSliderCategoryProduct(
        @Query("user_id") userId: String?
    ): HomeResponse

    @FormUrlEncoded
    @POST("get_productDetails")
    suspend fun getProductDetails(
        @Field("user_id") user_id: String,
        @Field("product_id") product_id: String,
    ): ProductDetailsResponse


    @FormUrlEncoded
    @POST("add_to_cart")
    suspend fun addToCart(
        @Field("user_id") user_id: String,
        @Field("product_id") product_id: String,
        @Field("quantity") quantity: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("remove_from_cart")
    suspend fun removeFromCart(
        @Field("user_id") user_id: String,
        @Field("product_id") product_id: String,
        @Field("quantity") quantity: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("get_cart_items")
    suspend fun getCartList(
        @Field("user_id") user_id: String
    ): CartResponse

    @FormUrlEncoded
    @POST("delete_cart_item")
    suspend fun deleteCart(
        @Field("cart_id") cartId: String
    ): CommonResponse


    @GET("getCouponCode")
    suspend fun getCouponCode(): CouponsResponse


    @FormUrlEncoded
    @POST("add_address")
    suspend fun addAddress(
        @Field("user_id") userId: String,
        @Field("address") address: String,
        @Field("city") city: String,
        @Field("state") state: String,
        @Field("zip_code") zipCode: String,
        @Field("country") country: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("type") type: String,
        @Field("google_address") google_address: String,
        @Field("default_address") default_address: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("update_address")
    suspend fun updateAddress(
        @Field("address_id") addressId: String,
        @Field("user_id") userId: String,
        @Field("address") address: String,
        @Field("city") city: String,
        @Field("state") state: String,
        @Field("zip_code") zipCode: String,
        @Field("country") country: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("google_address") google_address: String,
        @Field("type") type: String
    ):CommonResponse

    @FormUrlEncoded
    @POST("list_addresses")
    suspend fun listAddresses(
        @Field("user_id") userId: String
    ): AddressResponse

    @FormUrlEncoded
    @POST("delete_address")
    suspend fun deleteAddress(
        @Field("address_id") address_id: String,
        @Field("user_id") user_id: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("setDefaultAddress")
    suspend fun setDefaultAddress(
        @Field("address_id") address_id: String,
        @Field("user_id") user_id: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("add_update_review")
    suspend fun add_update_review(
        @Field("user_id") userId: String,
        @Field("product_id") productId: String,
        @Field("rating") rating: Float,
        @Field("title") title: String,
        @Field("comment") comment: String?
    ): CommonResponse

    @GET("search")
    suspend fun searchProducts(
        @Query("product_name") productName: String,
        @Query("rating") rating: String
    ): ProductResponse

    @GET("list_products_by_category")
    suspend fun listProductsByCategory(
        @Query("category_id") category_id: String): CategoryDetailsResponse

    @GET("list_products_by_brand")
    suspend fun listProductsByBrand(
        @Query("brand_id") brand_id: String): CategoryDetailsResponse

    @GET("all_product_list")
    suspend fun getAllProducts(@Query("page") page: Int): ProductResponse

    @FormUrlEncoded
    @POST("GetOrderDetails")
    suspend fun getOrderDetails(
        @Field("user_id") userId: String,
        @Field("coupon_code") couponCode: String?
    ): OrderDetailsResponse

    @POST("place_order")
    suspend fun placeOrder(@Body orderRequest: OrderRequest): PlaceOrderResponse


    @FormUrlEncoded
    @POST("get_placeorder_details")
    suspend fun getPlaceOrderDetails(
        @Field("order_id") order_id: String,
        @Field("coupon_code") coupon_code: String,
    ): PlaceOrderDetailsResponse

    @FormUrlEncoded
    @POST("apply_coupon")
    suspend fun applyCoupon(
        @Field("order_id") order_id: String,
        @Field("coupon_code") coupon_code: String,
    ): ApplyCouponCodeResponse


    @FormUrlEncoded
    @POST("remove_coupon")
    suspend fun removeCoupon(
        @Field("order_id") order_id: String,
        @Field("coupon_code") coupon_code: String,
    ): ApplyCouponCodeResponse

    @FormUrlEncoded
    @POST("create-stripe-intent")
    suspend fun createStripeIntent(
        @Field("amount") amount: String,
        @Field("currency") currency: String
    ): Map<String, Any>

    @FormUrlEncoded
    @POST("initiate_payment")
    suspend fun initiatePayment(
        @Field("order_id") orderId: String,
        @Field("user_id") userId: String,
        @Field("payment_method") paymentMethod: String,
        @Field("amount") amount: String,
        @Field("currency") currency: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("verify_payment")
    suspend fun verifyPayment(
        @Field("user_id") user_id: String,
        @Field("order_id") orderId: String,
        @Field("transaction_id") transactionId: String,
        @Field("status") status: String,
        @Field("gateway_response") gatewayResponse: String,
        @Field("planName") planName: String,
        @Field("planPrice") planPrice: String,
    ): CommonResponse


    @FormUrlEncoded
    @POST("cancel_order")
    suspend fun cancelOrder(
        @Field("user_id") userId: String,
        @Field("order_id") orderId: String
    ): CommonResponse

    @FormUrlEncoded
    @POST("getUserOrder")
    suspend fun getUserOrders(
        @Field("user_id") userId: String,
        @Field("order_id") orderId: String
    ): UserOrderResponse

    @GET("get_blogs")
    suspend fun getBlogs(): BlogResponse

    @Headers("Content-Type: application/json")
    @POST("purchase_prime_membership")
    suspend fun purchasePrimeMembership(
        @Body request: PurchasePrimeRequest
    ):CommonResponse

    @FormUrlEncoded
    @POST("referral_history")
    suspend fun getReferralHistory(
        @Field("user_id") userId: String
    ): ReferResponse

    @FormUrlEncoded
    @POST("wallet_history")
    suspend fun getWalletHistory(
        @Field("user_id") userId: String
    ): WalletHistoryResponse

}
