package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val costPrice: Double,
    val qty: Double,
    val unit: String
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val unit: String,
    val category: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val stock: Double,
    val alertLimit: Double,
    val expiryDate: String // YYYY-MM-DD or empty
)

@Entity(tableName = "khata_accounts")
data class KhataEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val balance: Double // Total outstanding debt/udhaar
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val discount: Double,
    val totalPayable: Double,
    val paymentType: String, // "नकद", "UPI", "उधारी", "नकद (उधारी चुकाया)"
    val customerId: String,
    val customerName: String,
    val cashReceived: Double,
    val changeReturned: Double,
    val timestamp: Long
)
