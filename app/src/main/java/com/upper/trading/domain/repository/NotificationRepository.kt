package com.upper.trading.domain.repository

import com.upper.trading.domain.model.NotificationList
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    suspend fun listNotifications(): Result<NotificationList>

    suspend fun markNotificationRead(
        notificationId: String
    ): Result<Unit>

    fun observeNotifications(): Flow<NotificationList?>

    suspend fun refreshNotifications(): Result<NotificationList>
}
