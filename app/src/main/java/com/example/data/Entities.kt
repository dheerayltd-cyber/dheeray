package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameEn: String,
    val nameHi: String,
    val descEn: String,
    val descHi: String,
    val packingSizes: String, // Comma separated, e.g., "5 kg, 10 kg, 26 kg, 50 kg"
    val qualityEn: String,
    val qualityHi: String,
    val imageResName: String, // e.g. "atta", "maida", "suji", "rava", "choker"
    val available: Boolean = true
)

@Entity(tableName = "advertisements")
data class AdEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl: String,
    val videoUrl: String = "", // YouTube url or mock Firebase Storage link
    val titleEn: String,
    val titleHi: String,
    val isBannerSlider: Boolean = true,
    val isFestivalPoster: Boolean = false,
    val isOfferPoster: Boolean = false,
    val startDate: String = "", // For scheduled ads
    val endDate: String = ""
)

@Entity(tableName = "daily_rates")
data class DailyRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val state: String,
    val district: String,
    val city: String,
    val rate: Double,
    val packingSize: String, // size this rate applies to
    val date: String, // "YYYY-MM-DD"
    val timeUpdated: String, // "HH:MM am/pm"
    val adminNoteEn: String = "",
    val adminNoteHi: String = "",
    val priceStatus: String = "Stable", // "Up", "Down", "Stable"
    val rateDifference: String = "0", // e.g., "+₹10" or "-₹5"
    val status: String = "Active", // "Active", "Draft", "Hidden", "Scheduled", "Expired"
    val scheduledForDate: String = "", // "YYYY-MM-DD" if scheduled in advance
    val isForRate: Boolean = false,
    val ratePassword: String = ""
)

@Entity(tableName = "location_codes")
data class LocationCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val state: String,
    val district: String,
    val city: String,
    val accessCode: String,
    val isEnabled: Boolean = true
)

@Entity(tableName = "dealer_registrations")
data class DealerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val businessName: String,
    val mobileNumber: String,
    val state: String,
    val district: String,
    val city: String,
    val address: String,
    val status: String = "Pending", // "Pending", "Approved", "Rejected"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleEn: String,
    val titleHi: String,
    val messageEn: String,
    val messageHi: String,
    val date: String,
    val type: String = "News", // "News", "Offer", "Alert", "Festival"
    val isRead: Boolean = false
)

@Entity(tableName = "admin_logs")
data class AdminLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actionEn: String,
    val actionHi: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: String = "singleton",
    val currentLang: String = "en", // "en" or "hi"
    val isDarkMode: Boolean = false,
    val isMaintenanceMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val hideAllRatesEmergency: Boolean = false,
    val customLogoUrl: String = "",
    // Company profile details can be edited by admin too!
    val companyPhone: String = "9415250687",
    val companyWhatsApp: String = "7068326488",
    val companyEmail: String = "dheeray.ltd@gmail.com",
    val companyFb: String = "https://facebook.com/rajshahiflour",
    val companyInsta: String = "https://instagram.com/rajshahiflour",
    val companyMaps: String = "https://share.google/ND4BRcDBdmsbDLO2z",
    val appVersion: String = "1.0.0",
    val adminUsername: String = "Dheeray@edit",
    val adminPassword: String = "dheeray@1000",
    val shopkeeperPassword: String = "shop123",
    // Client login session state
    val clientName: String = "",
    val clientPhone: String = "",
    val clientShopType: String = "",
    val isClientLoggedIn: Boolean = false,
    // Logo URLs configurable by admin
    val appLogoUrl: String = "https://cdn-icons-png.flaticon.com/512/3256/3256114.png", // App icon
    val productDefaultLogoUrl: String = "https://cdn-icons-png.flaticon.com/512/2821/2821803.png", // Product pack icon
    val companyLogoUrl: String = "https://cdn-icons-png.flaticon.com/512/6122/6122394.png" // Factory/Company logo
)

@Entity(tableName = "registered_users")
data class RegisteredUserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val shopType: String,
    val loginTime: String,
    val isBlocked: Boolean = false,
    val preferredLang: String = "en"
)
