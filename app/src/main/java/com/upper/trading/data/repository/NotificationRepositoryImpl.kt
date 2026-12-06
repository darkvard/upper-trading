package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.local.datasource.TradingCache
import com.upper.trading.data.remote.datasource.NotificationRemoteDataSource
import com.upper.trading.data.remote.dto.notification.toDomain
import com.upper.trading.domain.model.NotificationList
import com.upper.trading.domain.repository.NotificationRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationRepositoryImpl @Inject constructor(
    private val remote: NotificationRemoteDataSource,
    private val cache: TradingCache
) : NotificationRepository {

    override suspend fun listNotifications(): Result<NotificationList> = tradingResult {
        cache.notifications { remote.listNotifications() }.toDomain()
    }

    override suspend fun markNotificationRead(
        notificationId: String
    ): Result<Unit> = tradingResult {
        remote.markNotificationRead(notificationId)
    }

    override fun observeNotifications(): Flow<NotificationList?> =
        cache.observeNotifications().map { it?.toDomain() }

    override suspend fun refreshNotifications(): Result<NotificationList> = listNotifications()
}
