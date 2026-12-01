package com.upper.trading.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "linked_cards")
data class CardEntity(
    @PrimaryKey val id: String,
    val brand: String,
    val maskedNumber: String,
    val nameOnCard: String,
    val expiryMmYy: String,
    val isVerified: Boolean,
    val isDefault: Boolean,
    val cardFingerprint: String? = null
)
