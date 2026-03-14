package com.lidigu.data.repository.refer// data/repository/AuthRepository.kt
import com.lidigu.data.Resource
import com.lidigu.data.models.address.AddressRequest
import com.lidigu.data.models.address.AddressUpdateRequest
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.coupon.CouponsResponse
import com.lidigu.data.models.address.AddressResponse
import com.lidigu.data.models.blogs.BlogResponse
import com.lidigu.data.models.refer.ReferResponse
import com.lidigu.data.models.wallet.WalletHistoryResponse
import kotlinx.coroutines.flow.Flow

interface ReferRepository {
    suspend fun getReferralHistory(userId: String):Flow< Resource<ReferResponse>>
    suspend fun getWalletHistory(userId: String):Flow< Resource<WalletHistoryResponse>>
}