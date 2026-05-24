package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.UserAccount
import com.example.data.model.TradeItem
import com.example.data.model.TradeNotification
import com.example.data.model.EquitySnapshot

@Database(
    entities = [
        UserAccount::class,
        TradeItem::class,
        TradeNotification::class,
        EquitySnapshot::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TradeFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tradeDao(): TradeDao
    abstract fun notificationDao(): NotificationDao
    abstract fun equitySnapshotDao(): EquitySnapshotDao

    companion object {
        @Volatile
        private var INSTANCE: TradeFlowDatabase? = null

        fun getDatabase(context: Context): TradeFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TradeFlowDatabase::class.java,
                    "tradeflow_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
