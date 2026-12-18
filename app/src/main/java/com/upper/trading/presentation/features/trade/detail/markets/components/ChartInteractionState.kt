package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal sealed interface ChartInteraction {
    data object Idle : ChartInteraction
    data class InspectingPoint(val index: Int) : ChartInteraction
    data class ComparingRange(val start: Int, val end: Int) : ChartInteraction
}

/** Owns stable pointer IDs locally; endpoint order is always chronological. */
internal class ChartInteractionState {
    var anchorFraction by mutableFloatStateOf(0.5f)

    private val pointers = linkedMapOf<Int, Int>()
    var interaction: ChartInteraction by mutableStateOf(ChartInteraction.Idle)
        private set

    fun update(activePointers: List<Pair<Int, Int>>, pointCount: Int) {
        if (pointCount == 0) {
            clear()
            return
        }
        pointers.keys.retainAll(activePointers.map { it.first }.toSet())
        activePointers.forEach { (id, index) ->
            pointers[id] = index.coerceIn(0, pointCount - 1)
        }
        val endpoints = pointers.values.take(2).sorted()
        interaction = when (endpoints.size) {
            0 -> ChartInteraction.Idle
            1 -> ChartInteraction.InspectingPoint(endpoints.first())
            else -> ChartInteraction.ComparingRange(endpoints.first(), endpoints.last())
        }
    }

    fun clear() {
        pointers.clear()
        interaction = ChartInteraction.Idle
    }
}
