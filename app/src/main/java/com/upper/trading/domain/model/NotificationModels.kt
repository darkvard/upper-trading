package com.upper.trading.domain.model

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: NotificationType,
    val isRead: Boolean = false,
    val createdAt: String = "",
)

data class NotificationList(
    val unreadCount: Int = 0,
    val items: List<NotificationItem> = emptyList(),
)

enum class NotificationType {
    ORDER_FILLED,
    P2P_UPDATE,
    KYC_STATUS,
    PRICE_ALERT,
}
