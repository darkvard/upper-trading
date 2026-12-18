package com.upper.trading.domain.repository

import com.upper.trading.domain.model.NotificationList

interface NotificationRepository {

    suspend fun listNotifications(): Result<NotificationList>

    suspend fun markNotificationRead(
        notificationId: String
    ): Result<Unit>

}
