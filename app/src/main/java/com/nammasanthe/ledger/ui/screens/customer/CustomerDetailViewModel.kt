package com.nammasanthe.ledger.ui.screens.customer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammasanthe.ledger.data.Customer
import com.nammasanthe.ledger.data.SantheRepository
import com.nammasanthe.ledger.data.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerDetailViewModel @Inject constructor(
    private val repository: SantheRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val customerId: Int = checkNotNull(savedStateHandle["customerId"])

    val customer: StateFlow<Customer?> = repository.getCustomerById(customerId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<Transaction>> = repository.getTransactionsForCustomer(customerId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balance: StateFlow<Double> = transactions.map { list ->
        val credit = list.filter { it.type == "CREDIT" }.sumOf { it.amount }
        val payment = list.filter { it.type == "PAYMENT" }.sumOf { it.amount }
        credit - payment
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addTransaction(amount: Double, type: String, note: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    customerId = customerId,
                    amount = amount,
                    type = type,
                    note = note
                )
            )
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
    
    fun deleteCustomer() {
        viewModelScope.launch {
            customer.value?.let { repository.deleteCustomer(it) }
        }
    }
}
