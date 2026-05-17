package com.nammasanthe.ledger.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SantheRepository @Inject constructor(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao
) {
    fun getAllCustomers() = customerDao.getAllCustomers()
    fun getCustomerById(id: Int) = customerDao.getCustomerById(id)
    suspend fun insertCustomer(customer: Customer) = customerDao.insertCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) = customerDao.deleteCustomer(customer)
    fun searchCustomers(query: String) = customerDao.searchCustomers(query)

    fun getTransactionsForCustomer(customerId: Int) = transactionDao.getTransactionsForCustomer(customerId)
    fun getTransactionsByDate(startMs: Long, endMs: Long) = transactionDao.getTransactionsByDate(startMs, endMs)
    suspend fun insertTransaction(transaction: Transaction) = transactionDao.insertTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.deleteTransaction(transaction)
    fun getTotalOutstanding() = transactionDao.getTotalOutstanding()
}
