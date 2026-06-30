package com.example.cardmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cardmanager.data.local.dao.CashbackRuleDao
import com.example.cardmanager.data.local.dao.CreditCardDao
import com.example.cardmanager.data.local.entity.CashbackRuleEntity
import com.example.cardmanager.data.local.entity.CreditCardEntity

@Database(
    entities = [CreditCardEntity::class, CashbackRuleEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun creditCardDao(): CreditCardDao
    abstract fun cashbackRuleDao(): CashbackRuleDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE credit_cards ADD COLUMN logoUri TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
