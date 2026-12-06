package com.upper.trading.data.local.db.entity

import androidx.room.Entity

@Entity(tableName = "trading_snapshots", primaryKeys = ["session", "mode", "dataset"])
data class TradingSnapshotEntity(
    val session: String,
    val mode: String,
    val dataset: String,
    val payload: String
)
