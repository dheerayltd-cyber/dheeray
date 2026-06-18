package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.Calendar

sealed interface RateLookupState {
    object Idle : RateLookupState
    object Loading : RateLookupState
    data class Success(val rates: List<DailyRateEntity>) : RateLookupState
    data class Error(val errorType: String) : RateLookupState // "INVALID_CODE", "TEMPORARILY_UNAVAILABLE", "NO_RATES"
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FmcgRepository

    private val prefs = application.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)

    private val _isAdminLoggedIn = MutableStateFlow(prefs.getBoolean("is_admin_logged_in", false))
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    fun setAdminLoggedIn(loggedIn: Boolean) {
        _isAdminLoggedIn.value = loggedIn
        prefs.edit().putBoolean("is_admin_logged_in", loggedIn).apply()
    }

    // Initialized states
    val allProducts: StateFlow<List<ProductEntity>>
    val allAds: StateFlow<List<AdEntity>>
    val allRates: StateFlow<List<DailyRateEntity>>
    val allLocationCodes: StateFlow<List<LocationCodeEntity>>
    val activeStates: StateFlow<List<String>>
    val allDealers: StateFlow<List<DealerEntity>>
    val allNotices: StateFlow<List<NoticeEntity>>
    val allLogs: StateFlow<List<AdminLogEntity>>
    val allRegisteredUsers: StateFlow<List<RegisteredUserEntity>>

    private val _appConfig = MutableStateFlow(AppConfigEntity())
    val appConfig: StateFlow<AppConfigEntity> = _appConfig.asStateFlow()

    private val _rateLookup = MutableStateFlow<RateLookupState>(RateLookupState.Idle)
    val rateLookup: StateFlow<RateLookupState> = _rateLookup.asStateFlow()

    // Interactive Selection helpers for user Today's Rate flow
    private val _selectedState = MutableStateFlow("Uttar Pradesh")
    val selectedState = _selectedState.asStateFlow()

    private val _selectedDistrict = MutableStateFlow("Varanasi")
    val selectedDistrict = _selectedDistrict.asStateFlow()

    private val _selectedCity = MutableStateFlow("")
    val selectedCity = _selectedCity.asStateFlow()

    private val _districtsList = MutableStateFlow<List<String>>(emptyList())
    val districtsList = _districtsList.asStateFlow()

    private val _citiesList = MutableStateFlow<List<String>>(emptyList())
    val citiesList = _citiesList.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = FmcgRepository(db)

        allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allAds = repository.allAds.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allRates = repository.allRates.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allLocationCodes = repository.allLocationCodes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        activeStates = repository.activeStates.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allDealers = repository.allDealers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allNotices = repository.allNotices.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allLogs = repository.allLogs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allRegisteredUsers = repository.allRegisteredUsers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        // Collect config changes
        viewModelScope.launch {
            repository.appConfig.collect { config ->
                if (config != null) {
                    _appConfig.value = config
                } else {
                    // Initialize first config row
                    val defaultVal = AppConfigEntity()
                    repository.updateConfig(defaultVal)
                    _appConfig.value = defaultVal
                }
            }
        }

        // Auto pre-populate if database is totally empty for smooth out-of-the-box presentation
        viewModelScope.launch {
            repository.deleteOldRates()
            val emptyCheck = repository.allProducts.firstOrNull()
            if (emptyCheck.isNullOrEmpty()) {
                repository.resetToDefaultData()
                repository.addLog("Auto seed database completed.", "ऑटो-सीड डेटाबेस पूर्ण हुआ।")
            }
        }

        // Continuous network synchronization polling
        viewModelScope.launch {
            while (true) {
                try {
                    repository.syncAllOnline()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(8000)
            }
        }
    }

    // App Preferences modifiers
    fun toggleLanguage() {
        viewModelScope.launch {
            val current = _appConfig.value
            val nextLang = if (current.currentLang == "en") "hi" else "en"
            repository.updateConfig(current.copy(currentLang = nextLang))
            repository.addLog("Changed language to ${nextLang.uppercase()}", "भाषा को बदलकर ${nextLang.uppercase()} किया।")
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(isDarkMode = enabled))
        }
    }

    fun setMaintenanceMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(isMaintenanceMode = enabled))
            val enAct = if (enabled) "Enabled Maintenance Mode" else "Disabled Maintenance Mode"
            val hiAct = if (enabled) "मेंटेनेंस मोड सक्रिय किया" else "मेंटेनेंस मोड निष्क्रिय किया"
            repository.addLog(enAct, hiAct)
        }
    }

    fun setEmergencyHideRates(enabled: Boolean) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(hideAllRatesEmergency = enabled))
            val enAct = if (enabled) "Activated Emergency Rates Hide" else "Deactivated Emergency Rates Hide"
            val hiAct = if (enabled) "आपातकालीन दरों को छुपाना सक्रिय किया" else "आपातकालीन दरों को छुपाना निष्क्रिय किया"
            repository.addLog(enAct, hiAct)
            
            // If active rate lookup is visible, reset it
            if (enabled) {
                _rateLookup.value = RateLookupState.Idle
            }
        }
    }

    fun updateCompanyDetails(phone: String, whatsapp: String, email: String) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(
                companyPhone = phone,
                companyWhatsApp = whatsapp,
                companyEmail = email
            ))
            repository.addLog("Updated company contact details", "कंपनी संपर्क विवरण अपडेट किया गया")
        }
    }

    fun updateAdminCredentials(newUsername: String, newPassword: String) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(
                adminUsername = newUsername,
                adminPassword = newPassword
            ))
            repository.addLog("Admin updated login credentials", "एडमिन ने लॉगिन क्रेडेंशियल अपडेट किए")
        }
    }

    fun updateShopkeeperPassword(newPass: String) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(
                shopkeeperPassword = newPass
            ))
            repository.addLog("Admin updated shopkeeper password", "एडमिन ने दुकानदार पासवर्ड अपडेट किया")
        }
    }

    fun updateCustomLogoUrl(url: String) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(
                customLogoUrl = url
            ))
            repository.addLog("Admin updated Brand Logo URL", "एडमिन ने ब्रांड लोगो / छवि लिंक बदल दिया")
        }
    }

    // Interactive Lookup Selectors
    fun selectState(state: String) {
        _selectedState.value = state
        _selectedDistrict.value = ""
        _selectedCity.value = ""
        _districtsList.value = emptyList()
        _citiesList.value = emptyList()
        _rateLookup.value = RateLookupState.Idle

        viewModelScope.launch {
            _districtsList.value = repository.getDistrictsForState(state)
        }
    }

    fun selectDistrict(district: String) {
        _selectedDistrict.value = district
        _selectedCity.value = ""
        _citiesList.value = emptyList()
        _rateLookup.value = RateLookupState.Idle

        viewModelScope.launch {
            _citiesList.value = repository.getCitiesForDistrict(_selectedState.value, district)
        }
    }

    fun selectCity(city: String) {
        _selectedCity.value = city
        _rateLookup.value = RateLookupState.Idle
    }

    fun checkoutRates(accessCode: String, dealerId: String) {
        viewModelScope.launch {
            _rateLookup.value = RateLookupState.Loading
            
            val result = repository.getActiveRatesForUser(
                state = _selectedState.value,
                district = _selectedDistrict.value,
                city = _selectedCity.value,
                accessCode = accessCode
            )

            result.fold(
                onSuccess = { ratesList ->
                    _rateLookup.value = RateLookupState.Success(ratesList)
                    repository.addLog(
                        "Rates looked up successfully for city ${_selectedCity.value} (Dealer ID: $dealerId)",
                        "शहर ${_selectedCity.value} के लिए सफ़ल दरें जाँची गईं (डीलर आईडी: $dealerId)"
                    )
                },
                onFailure = { throwable ->
                    val errCode = when (throwable.message) {
                        "TEMPORARILY_UNAVAILABLE" -> "TEMPORARILY_UNAVAILABLE"
                        "INVALID_ACCESS_CODE" -> "INVALID_CODE"
                        else -> "NO_RATES"
                    }
                    _rateLookup.value = RateLookupState.Error(errCode)
                }
            )
        }
    }

    fun clearLookup() {
        _selectedState.value = ""
        _selectedDistrict.value = ""
        _selectedCity.value = ""
        _districtsList.value = emptyList()
        _citiesList.value = emptyList()
        _rateLookup.value = RateLookupState.Idle
    }

    // Admin Panel Database Modifiers (CRUD)
    fun addProduct(nameEn: String, nameHi: String, descEn: String, descHi: String, sizes: String, qualEn: String, qualHi: String, img: String) {
        viewModelScope.launch {
            val prod = ProductEntity(
                nameEn = nameEn,
                nameHi = nameHi,
                descEn = descEn,
                descHi = descHi,
                packingSizes = sizes,
                qualityEn = qualEn,
                qualityHi = qualHi,
                imageResName = img
            )
            repository.addProduct(prod)
            repository.addLog("Created new product: $nameEn", "नया उत्पाद बनाया गया: $nameHi")
        }
    }

    fun updateProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product)
            repository.addLog("Updated product: ${product.nameEn}", "उत्पाद अपडेट किया गया: ${product.nameHi}")
        }
    }

    fun deleteProduct(id: Int, nameEn: String) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            repository.addLog("Deleted product ID: $id ($nameEn)", "उत्पाद हटाया गया ID: $id ($nameEn)")
        }
    }

    fun addAd(titleEn: String, titleHi: String, type: String) {
        viewModelScope.launch {
            val ad = AdEntity(
                imageUrl = "adv_${Calendar.getInstance().timeInMillis % 3 + 1}", // Cycle visual assets
                titleEn = titleEn,
                titleHi = titleHi,
                isFestivalPoster = (type == "Festival"),
                isOfferPoster = (type == "Offer")
            )
            repository.addAd(ad)
            repository.addLog("Uploaded banner/ad spot: $titleEn", "नया विज्ञापन बैनर अपलोड किया गया: $titleHi")
        }
    }

    fun deleteAd(id: Int, titleEn: String) {
        viewModelScope.launch {
            repository.deleteAd(id)
            repository.addLog("Deleted ad banner ID: $id ($titleEn)", "विज्ञापन बैनर हटाया गया ID: $id")
        }
    }

    fun addRate(productId: Int, state: String, district: String, city: String, rate: Double, size: String, noteEn: String, noteHi: String, status: String, diff: String, isForRate: Boolean = false, ratePassword: String = "") {
        viewModelScope.launch {
            val r = DailyRateEntity(
                productId = productId,
                state = state,
                district = district,
                city = city,
                rate = rate,
                packingSize = size,
                date = repository.getCurrentDateString(),
                timeUpdated = repository.getCurrentTimeString(),
                adminNoteEn = noteEn,
                adminNoteHi = noteHi,
                priceStatus = if (diff.startsWith("+")) "Up" else if (diff.startsWith("-")) "Down" else "Stable",
                rateDifference = diff,
                status = status,
                isForRate = isForRate,
                ratePassword = ratePassword
            )
            repository.addRate(r)
            repository.addLog("Added product daily rate to $city", "शहर $city के लिए नया उत्पाद मूल्य जोड़ा गया")
        }
    }

    fun deleteRate(id: Int) {
        viewModelScope.launch {
            repository.deleteRate(id)
            repository.addLog("Deleted today's rate ID: $id", "दैनिक मूल्य आईडी हटाया गया: $id")
        }
    }

    fun addCode(state: String, district: String, city: String, accessCode: String) {
        viewModelScope.launch {
            val code = LocationCodeEntity(
                state = state,
                district = district,
                city = city,
                accessCode = accessCode
            )
            repository.addLocationCode(code)
            repository.addLog("Created location access code $accessCode for $city", "शहर $city के लिए नया एक्सेस कोड $accessCode बनाया गया")
        }
    }

    fun updateCode(code: LocationCodeEntity) {
        viewModelScope.launch {
            repository.updateLocationCode(code)
            repository.addLog("Modified code status for ${code.city}", "शहर ${code.city} के लिए कोड की स्थिति बदली गई")
        }
    }

    fun deleteCode(id: Int, city: String) {
        viewModelScope.launch {
            repository.deleteLocationCode(id)
            repository.addLog("Deleted code for $city", "शहर $city के लिए एक्सेस कोड हटाया गया")
        }
    }

    fun approveDealer(dealer: DealerEntity) {
        viewModelScope.launch {
            repository.updateDealerStatus(dealer.copy(status = "Approved"))
            repository.addLog("Approved dealer registration: ${dealer.name}", "डीलर पंजीकरण स्वीकृत किया गया: ${dealer.name}")
        }
    }

    fun rejectDealer(dealer: DealerEntity) {
        viewModelScope.launch {
            repository.updateDealerStatus(dealer.copy(status = "Rejected"))
            repository.addLog("Rejected dealer registration: ${dealer.name}", "डीलर पंजीकरण अस्वीकृत किया गया: ${dealer.name}")
        }
    }

    fun deleteDealer(id: Int, name: String) {
        viewModelScope.launch {
            repository.deleteDealer(id)
            repository.addLog("Deleted historical dealer record: $name", "डीलर पंजीकरण रिकॉर्ड हटाया गया: $name")
        }
    }

    fun addNotice(titleEn: String, titleHi: String, textEn: String, textHi: String, type: String) {
        viewModelScope.launch {
            val notice = NoticeEntity(
                titleEn = titleEn,
                titleHi = titleHi,
                messageEn = textEn,
                messageHi = textHi,
                date = repository.getCurrentDateString(),
                type = type
            )
            repository.addNotice(notice)
            repository.addLog("Sent push notification: $titleEn", "धकेल अधिसूचना संदेश भेजा गया: $titleHi")
        }
    }

    fun getCurrentDateString(): String {
        return repository.getCurrentDateString()
    }

    fun deleteNotice(id: Int) {
        viewModelScope.launch {
            repository.deleteNotice(id)
            repository.addLog("Removed announcement ID: $id", "घोषणा पत्र हटाया गया ID: $id")
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            repository.addLog("Cleared all administrator activity logs.", "सभी एडमिन गतिविधि इतिहास को सुधारा गया।")
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            repository.resetToDefaultData()
            clearLookup()
        }
    }

    fun submitDealerRegistration(name: String, businessName: String, phone: String, state: String, dist: String, city: String, addr: String, onFinished: () -> Unit) {
        viewModelScope.launch {
            val reg = DealerEntity(
                name = name,
                businessName = businessName,
                mobileNumber = phone,
                state = state,
                district = dist,
                city = city,
                address = addr,
                status = "Approved"
            )
            repository.registerDealer(reg)
            onFinished()
        }
    }

    // New Client Authentication, Session Management, User Control & Custom Branding Panel APIs
    fun registerAndLoginClient(name: String, phone: String, shopType: String, preferredLang: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getUserByPhone(phone)
            if (existing != null && existing.isBlocked) {
                onError(if (preferredLang == "hi") "आपका नंबर ब्लॉक कर दिया गया है। कृपया एडमिन से संपर्क करें।" else "Your phone number has been blocked. Please contact admin support.")
                return@launch
            }

            val newUser = RegisteredUserEntity(
                id = existing?.id ?: 0,
                name = name,
                phone = phone,
                shopType = shopType,
                loginTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
                isBlocked = existing?.isBlocked ?: false,
                preferredLang = preferredLang
            )
            repository.insertOrUpdateUser(newUser)

            // Save in current session we write to local config database row
            val config = repository.getCurrentConfig()
            repository.updateConfig(config.copy(
                clientName = name,
                clientPhone = phone,
                clientShopType = shopType,
                isClientLoggedIn = true,
                currentLang = preferredLang
            ))

            onSuccess()
        }
    }

    fun logoutClient() {
        viewModelScope.launch {
            val config = repository.getCurrentConfig()
            repository.updateConfig(config.copy(
                clientName = "",
                clientPhone = "",
                clientShopType = "",
                isClientLoggedIn = false
            ))
        }
    }

    fun toggleUserBlock(user: RegisteredUserEntity) {
        viewModelScope.launch {
            val updated = user.copy(isBlocked = !user.isBlocked)
            repository.insertOrUpdateUser(updated)
            
            repository.addLog(
                actionEn = "Toggled block status of user ${user.name} to ${updated.isBlocked}",
                actionHi = "उपयोगकर्ता ${user.name} का ब्लॉक स्टेटस बदलकर ${updated.isBlocked} किया गया"
            )

            // If it's the currently logged-in user on this client, clear their active state
            val config = repository.getCurrentConfig()
            if (config.clientPhone == user.phone && updated.isBlocked) {
                repository.updateConfig(config.copy(
                    isClientLoggedIn = false,
                    clientName = "",
                    clientPhone = "",
                    clientShopType = ""
                ))
            }
        }
    }

    fun deleteUser(user: RegisteredUserEntity) {
        viewModelScope.launch {
            repository.deleteUserById(user.id)
            repository.addLog(
                actionEn = "Deleted registration record of ${user.name}",
                actionHi = "${user.name} का लॉगिन रिकॉर्ड हटाया गया"
            )
        }
    }

    fun updateLogoUrls(appLogo: String, productLogo: String, companyLogo: String) {
        viewModelScope.launch {
            val config = repository.getCurrentConfig()
            repository.updateConfig(config.copy(
                appLogoUrl = appLogo,
                productDefaultLogoUrl = productLogo,
                companyLogoUrl = companyLogo,
                customLogoUrl = companyLogo
            ))
            repository.addLog(
                actionEn = "Branding and logo configurations updated",
                actionHi = "ब्रांडिंग और लोगो विवरण अपडेट किया गया"
            )
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            val current = _appConfig.value
            repository.updateConfig(current.copy(currentLang = lang))
        }
    }
}
