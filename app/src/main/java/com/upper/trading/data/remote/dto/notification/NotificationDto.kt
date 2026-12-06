package com.upper.trading.data.remote.dto.notification

import com.upper.trading.domain.model.NotificationItem
import com.upper.trading.domain.model.NotificationList
import com.upper.trading.domain.model.NotificationType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificationItemDto(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: NotificationTypeDto,
    @SerialName("is_read")
    val isRead: Boolean = false,
    @SerialName("created_at")
    val createdAt: String = "",
)

@Serializable
data class NotificationListDto(
    @SerialName("unread_count")
    val unreadCount: Int = 0,
    val items: List<NotificationItemDto> = emptyList(),
)

@Serializable
enum class NotificationTypeDto {
    ORDER_FILLED,
    P2P_UPDATE,
    KYC_STATUS,
    PRICE_ALERT,
}

internal fun NotificationItemDto.toDomain(): NotificationItem = NotificationItem(
    id = id,
    title = title,
    body = body,
    type = type.toDomain(),
    isRead = isRead,
    createdAt = createdAt
)

internal fun NotificationListDto.toDomain(): NotificationList = NotificationList(
    unreadCount = unreadCount,
    items = items.map { it.toDomain() }
)

internal fun NotificationTypeDto.toDomain(): NotificationType = NotificationType.valueOf(name)
