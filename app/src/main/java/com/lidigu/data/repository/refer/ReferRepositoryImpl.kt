package com.lidigu.data.repository.refer// data/repository/AuthRepositoryImpl.kt
import com.lidigu.data.Resource
import com.lidigu.data.models.address.AddressRequest
import com.lidigu.data.models.address.AddressUpdateRequest
import com.lidigu.data.models.CommonResponse
import com.lidigu.data.models.coupon.CouponsResponse
import com.lidigu.data.models.address.AddressResponse
import com.lidigu.data.models.blogs.BlogResponse
import com.lidigu.data.models.refer.ReferResponse
import com.lidigu.data.models.wallet.WalletHistoryResponse
import com.lidigu.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject


class ReferRepositoryImpl @Inject constructor(private val apiService: ApiService) :
    ReferRepository {


    override suspend fun getReferralHistory(userId: String): Flow<Resource<ReferResponse>> {
        return flow {
            try {
                emit(Resource.Loading)
                val response =
                    apiService.getReferralHistory(userId)
                if (response.status == "error") {
                    emit(Resource.Error(response.message ?: "Error occurred"))
                } else {
                    emit(Resource.Success(response))
                }
            } catch (e: Exception) {
                emit(Resource.Error(e.localizedMessage ?: "Network error"))
            }
        }
    }

    override suspend fun getWalletHistory(userId: String): Flow<Resource<WalletHistoryResponse>> {
        return flow {
            try {
                emit(Resource.Loading)
                val response =
                    apiService.getWalletHistory(userId)
                if (response.status == "error") {
                    emit(Resource.Error(response.message ?: "Error occurred"))
                } else {
                    emit(Resource.Success(response))
                }
            } catch (e: Exception) {
                emit(Resource.Error(e.localizedMessage ?: "Network error"))
            }
        }
    }
}
