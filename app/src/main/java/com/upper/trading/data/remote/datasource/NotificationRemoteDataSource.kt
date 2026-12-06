package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.NotificationApi
import com.upper.trading.data.remote.dto.notification.NotificationListDto
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class NotificationRemoteDataSource @Inject constructor(
    private val api: NotificationApi,
    private val json: Json
) {

    suspend fun listNotifications(): NotificationListDto = safeApiCall(json) {
        api.listNotifications()
    }

    suspend fun markNotificationRead(
        notificationId: String
    ): Unit = safeApiCall(json) {
        val response = api.markNotificationRead(notificationId)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
