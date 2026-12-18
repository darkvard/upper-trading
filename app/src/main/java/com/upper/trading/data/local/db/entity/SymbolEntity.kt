package com.upper.trading.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trading_symbols",
    indices = [Index(value = ["symbol"]), Index(value = ["asset_category"])],
)
data class SymbolEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "symbol")
    val symbol: String,
    @ColumnInfo(name = "base_asset")
    val baseAsset: String,
    @ColumnInfo(name = "base_name")
    val baseName: String,
    @ColumnInfo(name = "quote_asset")
    val quoteAsset: String,
    @ColumnInfo(name = "last_price")
    val lastPrice: String,
    @ColumnInfo(name = "local_fiat_display")
    val localFiatDisplay: String,
    @ColumnInfo(name = "change_24h_percent")
    val change24HPercent: Double,
    @ColumnInfo(name = "high_24h")
    val high24H: String,
    @ColumnInfo(name = "low_24h")
    val low24H: String,
    @ColumnInfo(name = "volume_24h_quote")
    val volume24HQuote: String,
    @ColumnInfo(name = "is_hot")
    val isHot: Boolean,
    @ColumnInfo(name = "asset_category")
    val assetCategory: String?,
    @ColumnInfo(name = "cached_at_millis")
    val cachedAtMillis: Long,
)
