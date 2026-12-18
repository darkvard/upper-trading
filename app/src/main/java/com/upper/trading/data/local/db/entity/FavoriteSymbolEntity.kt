package com.upper.trading.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "favorite_symbols",
    primaryKeys = ["owner_id", "symbol_id"],
    foreignKeys = [
        ForeignKey(
            entity = SymbolEntity::class,
            parentColumns = ["id"],
            childColumns = ["symbol_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["symbol_id"])],
)
data class FavoriteSymbolEntity(
    @ColumnInfo(name = "owner_id") val ownerId: String,
    @ColumnInfo(name = "symbol_id") val symbolId: String,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean,
    @ColumnInfo(name = "updated_at_millis") val updatedAtMillis: Long,
)
