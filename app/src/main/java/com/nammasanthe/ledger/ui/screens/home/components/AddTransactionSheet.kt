package com.nammasanthe.ledger.ui.screens.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.data.Customer
import com.nammasanthe.ledger.ui.components.NumericKeypad

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    onAddTransaction: (Int, Double, String, String) -> Unit,
    onAddCustomer: (String, String) -> Unit,
    customers: List<Customer>
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        var step by remember { mutableIntStateOf(1) }
        var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
        var amountText by remember { mutableStateOf("") }
        var transactionType by remember { mutableStateOf("CREDIT") } // CREDIT or PAYMENT
        var showNewCustomerDialog by remember { mutableStateOf(false) }

        if (step == 1) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    stringResource(R.string.select_customer),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    item {
                        Card(
                            onClick = { showNewCustomerDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Box(modifier = Modifier.padding(16.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    "+ ${stringResource(R.string.new_customer)}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    items(customers) { customer ->
                        Card(
                            onClick = { 
                                selectedCustomer = customer
                                step = 2
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, com.nammasanthe.ledger.ui.theme.Divider)
                        ) {
                            Box(modifier = Modifier.padding(16.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(customer.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { step = 1 }) {
                        Icon(Icons.Default.Close, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            selectedCustomer?.name ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Current Balance: ₹0.00", // Would be actual balance in real app
                            style = MaterialTheme.typography.bodySmall,
                            color = com.nammasanthe.ledger.ui.theme.TextSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Amount Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "₹ ${if (amountText.isEmpty()) "0" else amountText}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.5).sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Type Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TypeToggleButton(
                        text = "Udari 🔴",
                        isSelected = transactionType == "CREDIT",
                        selectedColor = com.nammasanthe.ledger.ui.theme.Error,
                        selectedBg = com.nammasanthe.ledger.ui.theme.AccentUdari,
                        onClick = { transactionType = "CREDIT" },
                        modifier = Modifier.weight(1f)
                    )
                    TypeToggleButton(
                        text = "Payment 🟢",
                        isSelected = transactionType == "PAYMENT",
                        selectedColor = com.nammasanthe.ledger.ui.theme.Secondary,
                        selectedBg = com.nammasanthe.ledger.ui.theme.AccentPayment,
                        onClick = { transactionType = "PAYMENT" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                NumericKeypad(
                    onNumberClick = { char -> 
                        if (char == "." && amountText.contains(".")) return@NumericKeypad
                        if (amountText.length < 10) amountText += char
                    },
                    onDeleteClick = { if (amountText.isNotEmpty()) amountText = amountText.dropLast(1) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            onAddTransaction(selectedCustomer!!.id, amount, transactionType, "")
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Confirm Transaction", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showNewCustomerDialog) {
            var name by remember { mutableStateOf("") }
            var phone by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showNewCustomerDialog = false },
                title = { Text(stringResource(R.string.new_customer)) },
                text = {
                    Column {
                        TextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.name)) })
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(value = phone, onValueChange = { phone = it }, label = { Text(stringResource(R.string.phone)) })
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (name.isNotEmpty()) {
                            onAddCustomer(name, phone)
                            showNewCustomerDialog = false
                        }
                    }) { Text(stringResource(R.string.confirm)) }
                }
            )
        }
    }
}

@Composable
fun TypeToggleButton(
    text: String,
    isSelected: Boolean,
    selectedColor: Color,
    selectedBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) selectedBg else Color.Transparent,
        border = BorderStroke(1.dp, if (isSelected) selectedColor else com.nammasanthe.ledger.ui.theme.Divider)
    ) {
        Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (isSelected) selectedColor else com.nammasanthe.ledger.ui.theme.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
