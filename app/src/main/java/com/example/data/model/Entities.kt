package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,
    val name: String,
    val phone: String = "",
    val availableBalance: Double = 50000.0,
    val initialBalance: Double = 50000.0,
    val role: String = "User" // "User" or "Admin"
)

@Entity(tableName = "trades")
data class TradeItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val symbol: String,               // e.g. BTC/USD, AAPL, EUR/USD
    val tradeType: String,            // "BUY" or "SELL"
    val assetCategory: String,        // "Crypto", "Stock", "Forex"
    val entryPrice: Double,
    val exitPrice: Double = 0.0,
    val quantity: Double,
    val profitLoss: Double = 0.0,     // entryPrice - exitPrice (or reverse for SELL) * quantity
    val status: String = "CLOSED",    // "OPEN" or "CLOSED"
    val timestamp: Long = System.currentTimeMillis(),
    val durationMinutes: Int = 45,
    val notes: String = ""
)

@Entity(tableName = "notifications")
data class TradeNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val message: String,
    val type: String = "INFO",       // "INFO", "ALERT", "PROFIT", "SYSTEM"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "equity_history")
data class EquitySnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val totalEquity: Double,
    val dateString: String,           // e.g. "May 20"
    val timestamp: Long = System.currentTimeMillis()
)
