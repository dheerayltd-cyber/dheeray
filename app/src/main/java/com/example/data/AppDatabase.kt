package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        AdEntity::class,
        DailyRateEntity::class,
        LocationCodeEntity::class,
        DealerEntity::class,
        NoticeEntity::class,
        AdminLogEntity::class,
        AppConfigEntity::class,
        RegisteredUserEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun adDao(): AdDao
    abstract fun rateDao(): RateDao
    abstract fun locationDao(): LocationDao
    abstract fun dealerDao(): DealerDao
    abstract fun noticeDao(): NoticeDao
    abstract fun logDao(): LogDao
    abstract fun configDao(): ConfigDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rajshahi_fmcg_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
