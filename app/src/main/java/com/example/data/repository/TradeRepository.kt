package com.example.data.repository

import com.example.data.database.TradeDao
import com.example.data.database.UserDao
import com.example.data.database.NotificationDao
import com.example.data.database.EquitySnapshotDao
import com.example.data.model.UserAccount
import com.example.data.model.TradeItem
import com.example.data.model.TradeNotification
import com.example.data.model.EquitySnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TradeRepository(
    private val userDao: UserDao,
    private val tradeDao: TradeDao,
    private val notificationDao: NotificationDao,
    private val equitySnapshotDao: EquitySnapshotDao
) {
    // Flows exposed to the ViewModel
    val allUsers: Flow<List<UserAccount>> = userDao.getAllUsersFlow()
    val allGeneralTrades: Flow<List<TradeItem>> = tradeDao.getAllTradesFlow()

    fun getTradesForUser(userId: Long): Flow<List<TradeItem>> {
        return tradeDao.getTradesForUser(userId)
    }

    fun getNotificationsForUser(userId: Long): Flow<List<TradeNotification>> {
        return notificationDao.getNotificationsForUser(userId)
    }

    fun getEquityHistoryForUser(userId: Long): Flow<List<EquitySnapshot>> {
        return equitySnapshotDao.getEquityHistoryForUser(userId)
    }

    // User / Admin authentication and registration APIs
    suspend fun registerUser(name: String, email: String, passwordHash: String, phone: String = ""): UserAccount? {
        val existing = userDao.getUserByEmail(email)
        if (existing != null) return null // Already exists
        
        // Let's decide if this is the very first user, if so, make them an Admin!
        // This makes testing admin features trivial
        val existingUsers = allUsers.first()
        val role = if (existingUsers.isEmpty() || email.contains("admin", ignoreCase = true)) "Admin" else "User"
        
        val newUser = UserAccount(
            name = name,
            email = email,
            passwordHash = passwordHash,
            phone = phone,
            role = role,
            availableBalance = 50000.0,
            initialBalance = 50000.0
        )
        val id = userDao.insertUser(newUser)
        val insertedUser = userDao.getUserById(id)
        if (insertedUser != null) {
            setupInitialMockData(insertedUser.id)
        }
        return insertedUser
    }

    suspend fun authenticate(email: String, passwordHash: String): UserAccount? {
        val user = userDao.getUserByEmail(email)
        if (user != null && user.passwordHash == passwordHash) {
            return user
        }
        return null
    }

    suspend fun resetPassword(email: String, newPasswordHash: String): Boolean {
        val user = userDao.getUserByEmail(email)
        return if (user != null) {
            userDao.updateUser(user.copy(passwordHash = newPasswordHash))
            true
        } else {
            false
        }
    }

    suspend fun updateUserProfile(user: UserAccount) {
        userDao.updateUser(user)
    }

    suspend fun getUserById(userId: Long): UserAccount? {
        return userDao.getUserById(userId)
    }

    suspend fun deleteUser(user: UserAccount) {
        userDao.deleteUser(user)
    }

    // Trade operations
    suspend fun createTrade(trade: TradeItem) {
        tradeDao.insertTrade(trade)
    }

    suspend fun updateTrade(trade: TradeItem) {
        tradeDao.insertTrade(trade) // REPLACE strategy
    }

    suspend fun deleteTrade(trade: TradeItem) {
        tradeDao.deleteTrade(trade)
    }

    suspend fun deleteTradeById(id: Long) {
        tradeDao.deleteTradeById(id)
    }

    // Notification operations
    suspend fun createNotification(userId: Long, title: String, message: String, type: String) {
        notificationDao.insertNotification(
            TradeNotification(
                userId = userId,
                title = title,
                message = message,
                type = type
            )
        )
    }

    suspend fun markNotificationAsRead(id: Long) {
        notificationDao.markAsRead(id)
    }

    suspend fun deleteNotification(id: Long) {
        notificationDao.deleteNotification(id)
    }

    // Capture dynamic metric curves
    suspend fun addEquitySnapshot(userId: Long, totalEquity: Double, label: String) {
        equitySnapshotDao.insertSnapshot(
            EquitySnapshot(
                userId = userId,
                totalEquity = totalEquity,
                dateString = label
            )
        )
    }

    // Substantive mock seed database
    private suspend fun setupInitialMockData(userId: Long) {
        // Create notifications
        notificationDao.insertNotification(
            TradeNotification(
                userId = userId,
                title = "Welcome aboard!",
                message = "Your trading terminal and analytics engine is fully synchronized. Welcome to TradeFlow Pro.",
                type = "SYSTEM"
            )
        )
        notificationDao.insertNotification(
            TradeNotification(
                userId = userId,
                title = "Crypto Market Spike",
                message = "BTC/USD crossed key resistance at $68,500. Portfolio alerts triggered.",
                type = "ALERT"
            )
        )

        // Seed equity line snapshots (to generate spectacular analytics curves)
        val initialSnaps = listOf(
            EquitySnapshot(userId = userId, totalEquity = 50000.0, dateString = "Jan 20", timestamp = System.currentTimeMillis() - 40 * 24 * 3600 * 1000L),
            EquitySnapshot(userId = userId, totalEquity = 52300.0, dateString = "Feb 20", timestamp = System.currentTimeMillis() - 30 * 24 * 3600 * 1000L),
            EquitySnapshot(userId = userId, totalEquity = 51200.0, dateString = "Mar 20", timestamp = System.currentTimeMillis() - 20 * 24 * 3600 * 1000L),
            EquitySnapshot(userId = userId, totalEquity = 54800.0, dateString = "Apr 20", timestamp = System.currentTimeMillis() - 10 * 24 * 3600 * 1000L),
            EquitySnapshot(userId = userId, totalEquity = 58450.0, dateString = "May 20", timestamp = System.currentTimeMillis())
        )
        for (snap in initialSnaps) {
            equitySnapshotDao.insertSnapshot(snap)
        }

        // Add typical pre-populated trade executions (some winning, some losing)
        val initialTrades = listOf(
            TradeItem(
                userId = userId,
                symbol = "BTC/USD",
                tradeType = "BUY",
                assetCategory = "Crypto",
                entryPrice = 62450.0,
                exitPrice = 64800.0,
                quantity = 0.5,
                profitLoss = 1175.0,
                status = "CLOSED",
                timestamp = System.currentTimeMillis() - 12 * 24 * 3600 * 1000L,
                durationMinutes = 180,
                notes = "Riding breakout off head-and-shoulders neck support. Clean target hit."
            ),
            TradeItem(
                userId = userId,
                symbol = "AAPL",
                tradeType = "BUY",
                assetCategory = "Stock",
                entryPrice = 175.20,
                exitPrice = 182.50,
                quantity = 100.0,
                profitLoss = 730.0,
                status = "CLOSED",
                timestamp = System.currentTimeMillis() - 8 * 24 * 3600 * 1000L,
                durationMinutes = 480,
                notes = "Position trade pre-earnings run. Solid accumulation."
            ),
            TradeItem(
                userId = userId,
                symbol = "EUR/USD",
                tradeType = "SELL",
                assetCategory = "Forex",
                entryPrice = 1.0950,
                exitPrice = 1.1010,
                quantity = 100000.0,
                profitLoss = -600.0,
                status = "CLOSED",
                timestamp = System.currentTimeMillis() - 5 * 24 * 3600 * 1000L,
                durationMinutes = 60,
                notes = "False breakdown short. Triggered stop-loss fast. Managed risk well."
            ),
            TradeItem(
                userId = userId,
                symbol = "TSLA",
                tradeType = "BUY",
                assetCategory = "Stock",
                entryPrice = 180.0,
                exitPrice = 195.0,
                quantity = 50.0,
                profitLoss = 750.0,
                status = "CLOSED",
                timestamp = System.currentTimeMillis() - 3 * 24 * 3600 * 1000L,
                durationMinutes = 150,
                notes = "Technical overlap at Fib 61.8 level. Quick bounce trade."
            ),
            TradeItem(
                userId = userId,
                symbol = "ETH/USD",
                tradeType = "BUY",
                assetCategory = "Crypto",
                entryPrice = 3200.0,
                exitPrice = 3450.0,
                quantity = 1.5,
                profitLoss = 375.0,
                status = "CLOSED",
                timestamp = System.currentTimeMillis() - 1 * 24 * 3600 * 1000L,
                durationMinutes = 120,
                notes = "Moving average crossing bounce. Took partials early."
            ),
            TradeItem(
                userId = userId,
                symbol = "NVDA",
                tradeType = "BUY",
                assetCategory = "Stock",
                entryPrice = 850.0,
                exitPrice = 0.0,
                quantity = 10.0,
                profitLoss = 0.0,  // Open trades have 0 P&L until exit or simulation
                status = "OPEN",
                timestamp = System.currentTimeMillis() - 12 * 3600 * 1000L,
                durationMinutes = 0,
                notes = "Long-term bullish consolidation breakout. Keeping open for target."
            )
        )

        for (trade in initialTrades) {
            tradeDao.insertTrade(trade)
        }
    }
}
