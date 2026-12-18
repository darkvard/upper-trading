package com.upper.trading.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "linked_cards")
data class CardEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "brand") val brand: String,
    @ColumnInfo(name = "masked_number") val maskedNumber: String,
    @ColumnInfo(name = "name_on_card") val nameOnCard: String,
    @ColumnInfo(name = "expiry_mm_yy") val expiryMmYy: String,
    @ColumnInfo(name = "is_verified") val isVerified: Boolean,
    @ColumnInfo(name = "is_default") val isDefault: Boolean,
    @ColumnInfo(name = "card_fingerprint") val cardFingerprint: String? = null,
)
