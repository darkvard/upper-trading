package com.upper.trading.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.upper.trading.data.local.db.entity.CardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM linked_cards")
    fun observeAllCards(): Flow<List<CardEntity>>

    @Query("SELECT * FROM linked_cards")
    suspend fun getAllCardsOnce(): List<CardEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM linked_cards WHERE card_fingerprint = :fingerprint AND is_verified = 1)")
    suspend fun existsByFingerprint(fingerprint: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<CardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: CardEntity)

    @Query("DELETE FROM linked_cards WHERE id = :cardId")
    suspend fun deleteById(cardId: String)

    @Query("DELETE FROM linked_cards")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAllPreservingFingerprints(cards: List<CardEntity>) {
        if (cards.isEmpty()) {
            deleteAll()
            return
        }
        val existingFingerprints = getAllCardsOnce().associate { it.id to it.cardFingerprint }
        deleteAll()
        val merged = cards.map { entity ->
            if (entity.cardFingerprint != null) entity
            else entity.copy(cardFingerprint = existingFingerprints[entity.id])
        }
        insertAll(merged)
    }
}
