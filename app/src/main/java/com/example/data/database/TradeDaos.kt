package com.example.data.database

import androidx.room.*
import com.example.data.model.UserAccount
import com.example.data.model.TradeItem
import com.example.data.model.TradeNotification
import com.example.data.model.EquitySnapshot
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserAccount?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount): Long

    @Update
    suspend fun updateUser(user: UserAccount)

    @Delete
    suspend fun deleteUser(user: UserAccount)
}

@Dao
interface TradeDao {
    @Query("SELECT * FROM trades WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTradesForUser(userId: Long): Flow<List<TradeItem>>

    @Query("SELECT * FROM trades ORDER BY timestamp DESC")
    fun getAllTradesFlow(): Flow<List<TradeItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: TradeItem): Long

    @Update
    suspend fun updateTrade(trade: TradeItem)

    @Delete
    suspend fun deleteTrade(trade: TradeItem)

    @Query("DELETE FROM trades WHERE id = :tradeId")
    suspend fun deleteTradeById(tradeId: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestamp DESC")
    fun getNotificationsForUser(userId: Long): Flow<List<TradeNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: TradeNotification): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: Long)
}

@Dao
interface EquitySnapshotDao {
    @Query("SELECT * FROM equity_history WHERE userId = :userId ORDER BY timestamp ASC")
    fun getEquityHistoryForUser(userId: Long): Flow<List<EquitySnapshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: EquitySnapshot): Long
}
