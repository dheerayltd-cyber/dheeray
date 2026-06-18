package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAllProductsAsList(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Int)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()
}

@Dao
interface AdDao {
    @Query("SELECT * FROM advertisements ORDER BY id DESC")
    fun getAllAds(): Flow<List<AdEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: AdEntity)

    @Delete
    suspend fun deleteAd(ad: AdEntity)

    @Query("DELETE FROM advertisements WHERE id = :id")
    suspend fun deleteAdById(id: Int)

    @Query("DELETE FROM advertisements")
    suspend fun deleteAllAds()
}

@Dao
interface RateDao {
    @Query("SELECT * FROM daily_rates ORDER BY date DESC, timeUpdated DESC")
    fun getAllRates(): Flow<List<DailyRateEntity>>

    @Query("SELECT * FROM daily_rates ORDER BY date DESC, timeUpdated DESC")
    suspend fun getAllRatesAsList(): List<DailyRateEntity>

    @Query("SELECT * FROM daily_rates WHERE state = :state AND district = :district AND city = :city AND status = 'Active'")
    suspend fun getTodayRateForLocation(state: String, district: String, city: String): List<DailyRateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRate(rate: DailyRateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<DailyRateEntity>)

    @Update
    suspend fun updateRate(rate: DailyRateEntity)

    @Query("DELETE FROM daily_rates WHERE id = :id")
    suspend fun deleteRateById(id: Int)

    @Query("DELETE FROM daily_rates WHERE date != :today")
    suspend fun deleteRatesNotMatchingDate(today: String)

    @Query("DELETE FROM daily_rates")
    suspend fun deleteAllRates()
}

@Dao
interface LocationDao {
    @Query("SELECT * FROM location_codes ORDER BY state ASC, district ASC, city ASC")
    fun getAllLocationCodes(): Flow<List<LocationCodeEntity>>

    @Query("SELECT DISTINCT state FROM location_codes WHERE isEnabled = 1 ORDER BY state ASC")
    fun getActiveStates(): Flow<List<String>>

    @Query("SELECT DISTINCT district FROM location_codes WHERE state = :state AND isEnabled = 1 ORDER BY district ASC")
    suspend fun getDistrictsForState(state: String): List<String>

    @Query("SELECT DISTINCT city FROM location_codes WHERE state = :state AND district = :district AND isEnabled = 1 ORDER BY city ASC")
    suspend fun getCitiesForDistrict(state: String, district: String): List<String>

    @Query("SELECT * FROM location_codes WHERE state = :state AND district = :district AND city = :city LIMIT 1")
    suspend fun getCodeForLocation(state: String, district: String, city: String): LocationCodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationCode(locationCode: LocationCodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationCodes(list: List<LocationCodeEntity>)

    @Update
    suspend fun updateLocationCode(locationCode: LocationCodeEntity)

    @Query("DELETE FROM location_codes WHERE id = :id")
    suspend fun deleteLocationCodeById(id: Int)

    @Query("DELETE FROM location_codes")
    suspend fun deleteAllLocations()
}

@Dao
interface DealerDao {
    @Query("SELECT * FROM dealer_registrations ORDER BY timestamp DESC")
    fun getAllDealers(): Flow<List<DealerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDealer(dealer: DealerEntity)

    @Update
    suspend fun updateDealer(dealer: DealerEntity)

    @Query("DELETE FROM dealer_registrations WHERE id = :id")
    suspend fun deleteDealerById(id: Int)

    @Query("DELETE FROM dealer_registrations")
    suspend fun deleteAllDealers()
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun getAllNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices ORDER BY id DESC")
    suspend fun getAllNoticesAsList(): List<NoticeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity)

    @Update
    suspend fun updateNotice(notice: NoticeEntity)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNoticeById(id: Int)

    @Query("DELETE FROM notices")
    suspend fun deleteAllNotices()
}

@Dao
interface LogDao {
    @Query("SELECT * FROM admin_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AdminLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AdminLogEntity)

    @Query("DELETE FROM admin_logs")
    suspend fun clearLogs()
}

@Dao
interface ConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 'singleton' LIMIT 1")
    fun getConfigFlow(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 'singleton' LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: AppConfigEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM registered_users ORDER BY id DESC")
    fun getAllUsersFlow(): Flow<List<RegisteredUserEntity>>

    @Query("SELECT * FROM registered_users")
    suspend fun getAllUsers(): List<RegisteredUserEntity>

    @Query("SELECT * FROM registered_users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): RegisteredUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: RegisteredUserEntity)

    @Update
    suspend fun updateUser(user: RegisteredUserEntity)

    @Query("DELETE FROM registered_users WHERE id = :id")
    suspend fun deleteUserById(id: Int)
}
