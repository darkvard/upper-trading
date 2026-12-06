package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockNotificationData
import okhttp3.Request
import javax.inject.Inject

class NotificationSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "notifications") ->
            SimulationResult(200, MockNotificationData.LIST_NOTIFICATIONS)

        request.matchesSimulationRoute("PATCH", "notifications", "*", "read") ->
            SimulationResult(204, "")

        else -> null
    }
}
