package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.notification.NotificationListDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface NotificationApi {

    @GET("notifications")
    suspend fun listNotifications(): NotificationListDto

    @PATCH("notifications/{notificationId}/read")
    suspend fun markNotificationRead(
        @Path("notificationId") notificationId: String
    ): Response<Unit>
}
