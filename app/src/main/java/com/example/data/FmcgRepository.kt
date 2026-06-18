package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class FmcgRepository(private val db: AppDatabase) {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()


    val allProducts: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val allAds: Flow<List<AdEntity>> = db.adDao().getAllAds()
    val allRates: Flow<List<DailyRateEntity>> = db.rateDao().getAllRates()
    val allLocationCodes: Flow<List<LocationCodeEntity>> = db.locationDao().getAllLocationCodes()
    val activeStates: Flow<List<String>> = db.locationDao().getActiveStates()
    val allDealers: Flow<List<DealerEntity>> = db.dealerDao().getAllDealers()
    val allNotices: Flow<List<NoticeEntity>> = db.noticeDao().getAllNotices()
    val allLogs: Flow<List<AdminLogEntity>> = db.logDao().getAllLogs()
    val appConfig: Flow<AppConfigEntity?> = db.configDao().getConfigFlow()
    val allRegisteredUsers: Flow<List<RegisteredUserEntity>> = db.userDao().getAllUsersFlow()

    // Registered user database operations
    suspend fun getUserByPhone(phone: String): RegisteredUserEntity? {
        return db.userDao().getUserByPhone(phone)
    }

    suspend fun insertOrUpdateUser(user: RegisteredUserEntity) {
        db.userDao().insertUser(user)
        pushUsersToCloud()
    }

    suspend fun deleteUserById(id: Int) {
        db.userDao().deleteUserById(id)
        pushUsersToCloud()
    }

    // Location lists helpers
    suspend fun getDistrictsForState(state: String): List<String> =
        db.locationDao().getDistrictsForState(state)

    suspend fun getCitiesForDistrict(state: String, district: String): List<String> =
        db.locationDao().getCitiesForDistrict(state, district)

    suspend fun getCodeForLocation(state: String, district: String, city: String): LocationCodeEntity? =
        db.locationDao().getCodeForLocation(state, district, city)

    // Config helpers
    suspend fun getCurrentConfig(): AppConfigEntity {
        return db.configDao().getConfig() ?: AppConfigEntity().also {
            db.configDao().insertConfig(it)
        }
    }

    suspend fun updateConfig(config: AppConfigEntity) {
        db.configDao().insertConfig(config)
        pushConfigToCloud()
    }

    // Rate details checking with validation & expiry
    suspend fun getActiveRatesForUser(
        state: String,
        district: String,
        city: String,
        accessCode: String
    ): Result<List<DailyRateEntity>> {
        val config = getCurrentConfig()
        if (config.hideAllRatesEmergency) {
            return Result.failure(Exception("TEMPORARILY_UNAVAILABLE"))
        }

        // Validate access code
        val locCode = db.locationDao().getCodeForLocation(state, district, city)
        if (locCode == null || !locCode.isEnabled || locCode.accessCode != accessCode) {
            return Result.failure(Exception("INVALID_ACCESS_CODE"))
        }

        // Retrieve active rates
        val todayStr = getCurrentDateString()
        val allDailyRates = db.rateDao().getTodayRateForLocation(state, district, city)
        
        // Filter those active today (and not scheduled for future / not expired)
        val filtered = allDailyRates.filter { rate ->
            rate.status == "Active" && rate.date == todayStr
        }

        if (filtered.isEmpty()) {
            return Result.failure(Exception("NO_RATES_FOR_TODAY"))
        }

        return Result.success(filtered)
    }

    // Insert actions
    suspend fun addProduct(product: ProductEntity) {
        db.productDao().insertProduct(product)
        pushProductsToCloud()
    }

    suspend fun updateProduct(product: ProductEntity) {
        db.productDao().updateProduct(product)
        pushProductsToCloud()
    }

    suspend fun deleteProduct(id: Int) {
        db.productDao().deleteProductById(id)
        pushProductsToCloud()
    }

    suspend fun addAd(ad: AdEntity) {
        db.adDao().insertAd(ad)
    }

    suspend fun deleteAd(id: Int) {
        db.adDao().deleteAdById(id)
    }

    suspend fun addRate(rate: DailyRateEntity) {
        db.rateDao().insertRate(rate)
        pushRatesToCloud()
    }

    suspend fun deleteRate(id: Int) {
        db.rateDao().deleteRateById(id)
        pushRatesToCloud()
    }

    suspend fun deleteOldRates() {
        val todayStr = getCurrentDateString()
        db.rateDao().deleteRatesNotMatchingDate(todayStr)
        pushRatesToCloud()
    }

    suspend fun addLocationCode(code: LocationCodeEntity) = db.locationDao().insertLocationCode(code)
    suspend fun updateLocationCode(code: LocationCodeEntity) = db.locationDao().updateLocationCode(code)
    suspend fun deleteLocationCode(id: Int) = db.locationDao().deleteLocationCodeById(id)

    suspend fun registerDealer(dealer: DealerEntity) = db.dealerDao().insertDealer(dealer)
    suspend fun updateDealerStatus(dealer: DealerEntity) = db.dealerDao().updateDealer(dealer)
    suspend fun deleteDealer(id: Int) = db.dealerDao().deleteDealerById(id)

    suspend fun addNotice(notice: NoticeEntity) {
        db.noticeDao().insertNotice(notice)
        pushNoticesToCloud()
    }

    suspend fun deleteNotice(id: Int) {
        db.noticeDao().deleteNoticeById(id)
        pushNoticesToCloud()
    }

    suspend fun markNoticeRead(notice: NoticeEntity) {
        db.noticeDao().updateNotice(notice.copy(isRead = true))
        pushNoticesToCloud()
    }

    suspend fun addLog(actionEn: String, actionHi: String) {
        db.logDao().insertLog(AdminLogEntity(actionEn = actionEn, actionHi = actionHi))
    }
    suspend fun clearLogs() = db.logDao().clearLogs()

    fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
    }

    fun getCurrentTimeString(): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Calendar.getInstance().time)
    }

    // Populate standard Initial FMCG details with correct current date
    suspend fun resetToDefaultData() {
        // 1. Clear database completely
        db.productDao().deleteAllProducts()
        db.adDao().deleteAllAds()
        db.rateDao().deleteAllRates()
        db.locationDao().deleteAllLocations()
        db.dealerDao().deleteAllDealers()
        db.noticeDao().deleteAllNotices()
        db.logDao().clearLogs()

        // 2. Prepopulate Products
        val products = listOf(
            ProductEntity(
                id = 1,
                nameEn = "Chakki Fresh Atta",
                nameHi = "चक्की फ्रेश आटा",
                descEn = "Premium hand-picked Lokwan & Sharbati wheat, stone-ground to perfection to keep the rotis soft, fluffy and fiber-rich.",
                descHi = "चयनित लोकवान और शरबती गेहूं से निर्मित, ठंडी पिसाई द्वारा तैयार आटा जो रोटियों को बेहद नरम, फूली हुई और पौष्टिक बनाए रखता है।",
                packingSizes = "बोरी, हाफ बोरी",
                qualityEn = "No artificial preservatives. High fiber and natural bran core. 100% whole wheat.",
                qualityHi = "कोई कृत्रिम तत्व नहीं। प्रचुर मात्रा में फाइबर और प्राकृतिक चोकर। 100% शुद्ध गेहूं।",
                imageResName = "atta"
            ),
            ProductEntity(
                id = 2,
                nameEn = "Superfine Maida",
                nameHi = "सुपरफाइन मैदा",
                descEn = "Perfect finely-sieved wheat flour ideal for crispy samosas, baking pizzas, cakes, naans and premium bakery goods.",
                descHi = "बारीकी से छना हुआ मैदा जो समोसे, पिज्जा बेस, केक, नान और सभी बेकरी व्यंजनों के लिए सर्वोत्तम है।",
                packingSizes = "बोरी, कट्टा",
                qualityEn = "Free flowing, consistent gluten strength, ultra white fine texture.",
                qualityHi = "उत्कृष्ट ग्लूटेन क्षमता, सुसंगत महीन बनावट और चमकीला सफेद रूप।",
                imageResName = "maida"
            ),
            ProductEntity(
                id = 3,
                nameEn = "Premium Suji",
                nameHi = "प्रीमियम सूजी",
                descEn = "Crispy granulated semolina, perfect for delicious sweet halwas, rava upma, instant idlis, and snacks.",
                descHi = "दानेदार सूजी जो हलवा, उपमा, इडली और स्वादिष्ट व्यंजनों में विशेष कुरकुरापन लाती है।",
                packingSizes = "बोरी",
                qualityEn = "Dust-free granules, rich sweet flavor, uniform golden size.",
                qualityHi = "धूल रहित दाने, प्राकृतिक मधुर स्वाद और एक समान सुनहरा आकार।",
                imageResName = "suji"
            ),
            ProductEntity(
                id = 4,
                nameEn = "Fine Rava",
                nameHi = "बारीक रवा",
                descEn = "Super fine premium rava designed for fast breakfast prep, crispy ravadosa, muthia, dhokla and sweets.",
                descHi = "हल्का और पौष्टिक बारीक रवा जो झटपट डोसा, ढोकला और सुबह के नाश्ते के लिए अत्यंत उपयोगी है।",
                packingSizes = "बोरी",
                qualityEn = "Double cleaned, low moisture levels, uniform milling.",
                qualityHi = "डबल क्लीनिंग तकनीक द्वारा साफ, कम नमी और समान पिसाई।",
                imageResName = "rava"
            ),
            ProductEntity(
                id = 5,
                nameEn = "Healthy Choker (Wheat Bran)",
                nameHi = "स्वस्थ चोकर",
                descEn = "High-fiber nutrition wheat bran designed primarily for high-grade dairy livestock to enhance digestion and milk output.",
                descHi = "उच्च फाइबर युक्त चोकर जो पशुओं के पाचन और स्वास्थ्य को बेहतर बनाकर दूध उत्पादन बढ़ाने में सहायक है।",
                packingSizes = "बोरी",
                qualityEn = "Rich in dietary protein and phosphorus. All-natural multi-screen processed.",
                qualityHi = "प्राकृतिक प्रोटीन और फास्फोरस से भरपूर। बहुस्तरीय छना हुआ शुद्ध चोकर।",
                imageResName = "choker"
            )
        )
        products.forEach { db.productDao().insertProduct(it) }

        // 3. Prepopulate Default Location Codes
        val locationCodes = listOf(
            LocationCodeEntity(state = "Uttar Pradesh", district = "Varanasi", city = "Varanasi", accessCode = "784512"),
            LocationCodeEntity(state = "Uttar Pradesh", district = "Lucknow", city = "Lucknow", accessCode = "125478"),
            LocationCodeEntity(state = "Uttar Pradesh", district = "Kanpur", city = "Kanpur", accessCode = "369258"),
            LocationCodeEntity(state = "Bihar", district = "Patna", city = "Patna", accessCode = "456123"),
            LocationCodeEntity(state = "Bihar", district = "Gaya", city = "Gaya", accessCode = "987654"),
            LocationCodeEntity(state = "Madhya Pradesh", district = "Jabalpur", city = "Jabalpur", accessCode = "159357")
        )
        db.locationDao().insertLocationCodes(locationCodes)

        // 4. Prepopulate Today's Rates (Dynamically styled on today's current date!)
        val todayStr = getCurrentDateString()
        val timeStr = getCurrentTimeString()
        val initialRates = listOf(
            DailyRateEntity(
                productId = 1,
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                rate = 345.0,
                packingSize = "बोरी",
                date = todayStr,
                timeUpdated = timeStr,
                adminNoteEn = "Market rates stable. Special loader discount active for today.",
                adminNoteHi = "बाजार दरें स्थिर हैं। आज के लिए विशेष लोडर डिस्काउंट उपलब्ध है।",
                priceStatus = "Stable",
                rateDifference = "0",
                status = "Active"
            ),
            DailyRateEntity(
                productId = 2,
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                rate = 1450.0,
                packingSize = "बोरी",
                date = todayStr,
                timeUpdated = timeStr,
                adminNoteEn = "Maida rates rose slightly due to increase in flour mill orders.",
                adminNoteHi = "आटा मिलों के ऑर्डर्स बढ़ने के कारण मैदे के दामों में मामूली बढ़त देखी गई।",
                priceStatus = "Up",
                rateDifference = "+₹15",
                status = "Active"
            ),
            DailyRateEntity(
                productId = 3,
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                rate = 1520.0,
                packingSize = "बोरी",
                date = todayStr,
                timeUpdated = timeStr,
                adminNoteEn = "Premium Suji rates remain stable and steady.",
                adminNoteHi = "प्रीमियम सूजी के भाव आज बिना किसी बदलाव के स्थिर हैं।",
                priceStatus = "Stable",
                rateDifference = "0",
                status = "Active"
            ),
            DailyRateEntity(
                productId = 4,
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                rate = 1540.0,
                packingSize = "बोरी",
                date = todayStr,
                timeUpdated = timeStr,
                adminNoteEn = "Rava rates corrected down a bit. Buy now!",
                adminNoteHi = "बारीक रवे के भाव आज कम हुए हैं। खरीदारी के लिए उत्तम समय!",
                priceStatus = "Down",
                rateDifference = "-₹20",
                status = "Active"
            ),
            DailyRateEntity(
                productId = 5,
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                rate = 680.0,
                packingSize = "बोरी",
                date = todayStr,
                timeUpdated = timeStr,
                adminNoteEn = "Choker rates stable with high availability.",
                adminNoteHi = "चोकर की मांग और आपूर्ति संतुलित है। भाव स्थिर।",
                priceStatus = "Stable",
                rateDifference = "0",
                status = "Active"
            )
        )
        db.rateDao().insertRates(initialRates)

        // 5. Prepopulate Ads
        val ads = listOf(
            AdEntity(
                imageUrl = "adv_1",
                videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ", // Template video link
                titleEn = "Rajshahi Premium Sharbati Atta - Traditional Wheat Grandeur",
                titleHi = "राजशाही प्रीमियम शरबती आटा - शुद्ध प्राकृतिक गेंहू की सोंधी खुशबू",
                isBannerSlider = true
            ),
            AdEntity(
                imageUrl = "adv_2",
                videoUrl = "",
                titleEn = "Happy Festival Special Offers - Heavy Discounts on Wholesale Orders!",
                titleHi = "त्योहारों की विशेष शुभकामनाएं - थोक ऑर्डर पर भारी बचत ऑफर्स!",
                isBannerSlider = true,
                isFestivalPoster = true
            ),
            AdEntity(
                imageUrl = "adv_3",
                videoUrl = "",
                titleEn = "Rajshahi Maida & Suji - Choice of Top Bakeries Across UP & Bihar",
                titleHi = "राजशाही मैदा और सूजी - उत्तर प्रदेश और बिहार के प्रमुख हलवाइयों और बेकर्स की पहली पसंद",
                isBannerSlider = true,
                isOfferPoster = true
            )
        )
        ads.forEach { db.adDao().insertAd(it) }

        // 6. Prepopulate Notices
        val notices = listOf(
            NoticeEntity(
                titleEn = "Today's Wheat Rate Updated!",
                titleHi = "आज के गेहूं और आटा भाव अपडेट कर दिए गए हैं!",
                messageEn = "All rates for Uttar Pradesh and Bihar locations have been published. Enter your access code on the 'Daily Rate' tab to view.",
                messageHi = "उत्तर प्रदेश और बिहार के सभी मुख्य डिपो के मूल्य जारी कर दिये गए हैं। अपने क्षेत्र का एक्सेस कोड डालकर भाव देखें।",
                date = todayStr,
                type = "Alert"
            ),
            NoticeEntity(
                titleEn = "Grand Exhibition at Varanasi Food Expo",
                titleHi = "वाराणसी फ़ूड एक्सपो में राजशाही स्टॉल!",
                messageEn = "Dheeray Edible Pvt Ltd is proud to showcase our whole range of grains, suji, rava and premium chakra wheat floor at stall B-12. Visit us!",
                messageHi = "धीरज एडिबल प्रा० लि० को फूड एक्सपो के स्टॉल बी-12 पर अपने सभी प्रीमियम उत्पादों को प्रदर्शित करने की घोषणा करते हुए खुशी हो रही है। पधारें!",
                date = todayStr,
                type = "News"
            ),
            NoticeEntity(
                titleEn = "Special Monsoon Scheme for Distributors!",
                titleHi = "वितरकों के लिए विशेष मानसून बचत योजना!",
                messageEn = "Order 10 metric tons of Maida/Suji together and get additional 1.5% instant discount. Offer valid till end of this month.",
                messageHi = "एक साथ मैदे और सूजी का 10 मीट्रिक टन का संयुक्त आर्डर बुक करने वाले थोक वितरकों को मिलेगी अतिरिक्त 1.5% की तुरंत छूट।",
                date = todayStr,
                type = "Offer"
            )
        )
        notices.forEach { db.noticeDao().insertNotice(it) }

        // 7. Add an initial dealer list for view presentation
        val dealers = listOf(
            DealerEntity(
                name = "Amit Kumar Jaiswal",
                businessName = "Jaiswal Wholesale Traders",
                mobileNumber = "9876543210",
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                address = "D-58/12, Luxa Road, Varanasi",
                status = "Approved"
            ),
            DealerEntity(
                name = "Rakesh Pandey",
                businessName = "Pandey Kirana & General Stores",
                mobileNumber = "8899003312",
                state = "Uttar Pradesh",
                district = "Varanasi",
                city = "Varanasi",
                address = "Shop no 4, Shivpur Chowk, Varanasi",
                status = "Pending"
            )
        )
        dealers.forEach { db.dealerDao().insertDealer(it) }

        // 8. Add initial activity logs
        addLog(
            actionEn = "System Initialized with default Rajshahi Brand FMCG Catalogue data.",
            actionHi = "सिस्टम डिफ़ॉल्ट राजशाही ब्रांड एफएमसीजी सूची डेटा के साथ प्रारंभ हुआ।"
        )

        pushProductsToCloud()
        pushRatesToCloud()
        pushNoticesToCloud()
        pushConfigToCloud()
        pushUsersToCloud()
    }

    // --- CLOUD SYNC SYSTEM ---
    private val bucketId = "VUEiRdiJHkkmGeYB4Zqwye"

    private suspend fun pushToCloud(key: String, json: String): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val url = java.net.URL("https://kvdb.io/$bucketId/$key")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.outputStream.use { os ->
                os.write(json.toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            conn.disconnect()
            code == 200 || code == 201
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun fetchFromCloud(key: String): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val url = java.net.URL("https://kvdb.io/$bucketId/$key")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "GET"
            val code = conn.responseCode
            if (code == 200) {
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                response
            } else {
                conn.disconnect()
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Specific Pushers
    suspend fun pushRatesToCloud() {
        try {
            val rates = db.rateDao().getAllRatesAsList()
            val listType = Types.newParameterizedType(List::class.java, DailyRateEntity::class.java)
            val adapter = moshi.adapter<List<DailyRateEntity>>(listType)
            val json = adapter.toJson(rates)
            pushToCloud("rates", json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun pushNoticesToCloud() {
        try {
            val notices = db.noticeDao().getAllNoticesAsList()
            val listType = Types.newParameterizedType(List::class.java, NoticeEntity::class.java)
            val adapter = moshi.adapter<List<NoticeEntity>>(listType)
            val json = adapter.toJson(notices)
            pushToCloud("notices", json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun pushConfigToCloud() {
        try {
            val config = getCurrentConfig()
            val adapter = moshi.adapter(AppConfigEntity::class.java)
            val json = adapter.toJson(config)
            pushToCloud("config", json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun pushUsersToCloud() {
        try {
            val users = db.userDao().getAllUsers()
            val listType = Types.newParameterizedType(List::class.java, RegisteredUserEntity::class.java)
            val adapter = moshi.adapter<List<RegisteredUserEntity>>(listType)
            val json = adapter.toJson(users)
            pushToCloud("users", json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun pushProductsToCloud() {
        try {
            val products = db.productDao().getAllProductsAsList()
            val listType = Types.newParameterizedType(List::class.java, ProductEntity::class.java)
            val adapter = moshi.adapter<List<ProductEntity>>(listType)
            val json = adapter.toJson(products)
            pushToCloud("products", json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Specific Pullers
    suspend fun pullRatesFromCloud(): Boolean {
        val json = fetchFromCloud("rates") ?: return false
        return try {
            val listType = Types.newParameterizedType(List::class.java, DailyRateEntity::class.java)
            val adapter = moshi.adapter<List<DailyRateEntity>>(listType)
            val remote = adapter.fromJson(json) ?: return false
            val local = db.rateDao().getAllRatesAsList()
            if (remote != local) {
                db.rateDao().deleteAllRates()
                db.rateDao().insertRates(remote)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun pullNoticesFromCloud(): Boolean {
        val json = fetchFromCloud("notices") ?: return false
        return try {
            val listType = Types.newParameterizedType(List::class.java, NoticeEntity::class.java)
            val adapter = moshi.adapter<List<NoticeEntity>>(listType)
            val remote = adapter.fromJson(json) ?: return false
            val local = db.noticeDao().getAllNoticesAsList()
            if (remote != local) {
                db.noticeDao().deleteAllNotices()
                remote.forEach { db.noticeDao().insertNotice(it) }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun pullConfigFromCloud(): Boolean {
        val json = fetchFromCloud("config") ?: return false
        return try {
            val adapter = moshi.adapter(AppConfigEntity::class.java)
            val remote = adapter.fromJson(json) ?: return false
            val local = getCurrentConfig()
            if (remote != local) {
                db.configDao().insertConfig(remote)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun pullUsersFromCloud(): Boolean {
        val json = fetchFromCloud("users") ?: return false
        return try {
            val listType = Types.newParameterizedType(List::class.java, RegisteredUserEntity::class.java)
            val adapter = moshi.adapter<List<RegisteredUserEntity>>(listType)
            val remote = adapter.fromJson(json) ?: return false
            val local = db.userDao().getAllUsers()
            if (remote != local) {
                remote.forEach { db.userDao().insertUser(it) }
                val remoteIds = remote.map { it.id }.toSet()
                local.forEach {
                    if (!remoteIds.contains(it.id)) {
                        db.userDao().deleteUserById(it.id)
                    }
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun pullProductsFromCloud(): Boolean {
        val json = fetchFromCloud("products") ?: return false
        return try {
            val listType = Types.newParameterizedType(List::class.java, ProductEntity::class.java)
            val adapter = moshi.adapter<List<ProductEntity>>(listType)
            val remote = adapter.fromJson(json) ?: return false
            val local = db.productDao().getAllProductsAsList()
            if (remote != local) {
                db.productDao().deleteAllProducts()
                remote.forEach { db.productDao().insertProduct(it) }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // Bidirectional/Push and pull master sync
    suspend fun syncAllOnline() {
        pullProductsFromCloud()
        pullRatesFromCloud()
        pullNoticesFromCloud()
        pullConfigFromCloud()
        pullUsersFromCloud()
    }
}
