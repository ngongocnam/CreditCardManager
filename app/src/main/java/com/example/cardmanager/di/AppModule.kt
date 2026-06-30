package com.example.cardmanager.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.example.cardmanager.data.local.AppDatabase
import com.example.cardmanager.data.local.dao.CashbackRuleDao
import com.example.cardmanager.data.local.dao.CreditCardDao
import com.example.cardmanager.data.repository.CreditCardRepositoryImpl
import com.example.cardmanager.domain.repository.CreditCardRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import javax.inject.Singleton

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "card_manager.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

    @Provides @Singleton
    fun provideCreditCardDao(db: AppDatabase): CreditCardDao = db.creditCardDao()

    @Provides @Singleton
    fun provideCashbackRuleDao(db: AppDatabase): CashbackRuleDao = db.cashbackRuleDao()

    @Provides @Singleton
    fun provideWorkManager(@ApplicationContext ctx: Context): WorkManager =
        WorkManager.getInstance(ctx)

    @Provides @Singleton @ApplicationScope
    fun provideAppScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindCreditCardRepository(impl: CreditCardRepositoryImpl): CreditCardRepository
}
