package com.nammasanthe.ledger.di

import android.content.Context
import androidx.room.Room
import com.nammasanthe.ledger.data.CustomerDao
import com.nammasanthe.ledger.data.SantheLedgerDatabase
import com.nammasanthe.ledger.data.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SantheLedgerDatabase {
        return Room.databaseBuilder(
            context,
            SantheLedgerDatabase::class.java,
            "santhe_ledger.db"
        ).build()
    }

    @Provides
    fun provideCustomerDao(db: SantheLedgerDatabase): CustomerDao = db.customerDao()

    @Provides
    fun provideTransactionDao(db: SantheLedgerDatabase): TransactionDao = db.transactionDao()
}
