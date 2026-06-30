package com.example.cardmanager.data.local.dao

import androidx.room.*
import com.example.cardmanager.data.local.entity.CreditCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CreditCardDao {

    @Query("SELECT * FROM credit_cards WHERE isActive = 1 ORDER BY bankName ASC")
    fun getAllCards(): Flow<List<CreditCardEntity>>

    @Query("SELECT * FROM credit_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Int): CreditCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CreditCardEntity): Long

    @Update
    suspend fun updateCard(card: CreditCardEntity)

    @Query("UPDATE credit_cards SET currentUsedAmount = :amount WHERE id = :cardId")
    suspend fun updateUsedAmount(cardId: Int, amount: Long)

    @Query("UPDATE credit_cards SET currentUsedAmount = 0 WHERE id = :cardId")
    suspend fun resetUsedAmount(cardId: Int)

    @Query("UPDATE credit_cards SET isActive = 0 WHERE id = :cardId")
    suspend fun softDeleteCard(cardId: Int)

    @Query("SELECT COUNT(*) FROM credit_cards WHERE isActive = 1")
    suspend fun getActiveCardCount(): Int
}
