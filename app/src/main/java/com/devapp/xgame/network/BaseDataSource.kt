package com.devapp.xgame.network

import android.content.Context
import com.devapp.xgame.common.isNetworkAvailable
import com.devapp.xgame.helper.DialogSnackBarUtils
import retrofit2.Response

abstract class BaseDataSource(private val mContext: Context) {

    /**
     * Try catch trong này
     * map data sang Resource
     */

    suspend fun <T : Any> safeApiCall(
        apiCall: suspend () -> Response<T>,
    ): Resource<T> {
        try {
            if (!mContext.isNetworkAvailable()) {
                DialogSnackBarUtils.showDisconnectSnackBar()
                return Resource.error("Không có kết nối mạng")
            }
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    return Resource.success(body)
                }
            }
            val errorBody = response.errorBody()?.string() ?: "Lỗi"
            if (response.code() == 400) {
                try {
                    return Resource.error(errorBody)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            return Resource.error(
                "${response.code()}|${response.message()}",
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return Resource.error(e.message ?: "Lỗi")
        }
    }
}