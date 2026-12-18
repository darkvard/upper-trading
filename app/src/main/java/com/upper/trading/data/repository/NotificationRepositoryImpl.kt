package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.NotificationRemoteDataSource
import com.upper.trading.data.remote.dto.notification.toDomain
import com.upper.trading.domain.model.NotificationList
import com.upper.trading.domain.repository.NotificationRepository
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val remote: NotificationRemoteDataSource,
) : NotificationRepository {

    override suspend fun listNotifications(): Result<NotificationList> = tradingResult {
        remote.listNotifications().toDomain()
    }

    override suspend fun markNotificationRead(
        notificationId: String
    ): Result<Unit> = tradingResult {
        remote.markNotificationRead(notificationId)
    }

}
