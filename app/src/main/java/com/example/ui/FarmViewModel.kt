package com.example.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChickenBatch
import com.example.data.ChickenItem
import com.example.data.OrderEntity
import com.example.network.OrderRequest
import com.example.network.RetrofitClient
import com.example.repository.FarmRepository
import com.example.network.CloudSyncClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed class StoreScreenState {
    object ProductList : StoreScreenState()
    object CartView : StoreScreenState()
    data class CheckoutView(val totalAmount: Double) : StoreScreenState()
    data class OrderSuccessView(val orderId: String) : StoreScreenState()
}

class FarmViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = FarmRepository(database.farmDao())

    // Language setting
    private val _currentLanguage = MutableStateFlow(Language.ENGLISH)
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    // Navigation tabs: 0 = Store, 1 = Farm Monitor, 2 = Admin
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Store navigation screen state (internal inside Store tab)
    private val _storeScreenState = MutableStateFlow<StoreScreenState>(StoreScreenState.ProductList)
    val storeScreenState: StateFlow<StoreScreenState> = _storeScreenState.asStateFlow()

    // Database flows
    val catalogItems: StateFlow<List<ChickenItem>> = repository.allCatalogItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBatches: StateFlow<List<ChickenBatch>> = repository.allBatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart: Map of Item ID -> Quantity
    private val _cart = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cart: StateFlow<Map<String, Int>> = _cart.asStateFlow()

    // Order Submission states
    private val _isOrderSubmitting = MutableStateFlow(false)
    val isOrderSubmitting: StateFlow<Boolean> = _isOrderSubmitting.asStateFlow()

    private val _orderSubmitError = MutableStateFlow<String?>(null)
    val orderSubmitError: StateFlow<String?> = _orderSubmitError.asStateFlow()

    fun clearOrderSubmitError() {
        _orderSubmitError.value = null
    }

    fun isInternetAvailable(): Boolean {
        val connectivityManager = getApplication<Application>().getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    // System Settings (SharedPreferences Backed)
    private val prefs = application.getSharedPreferences("system_settings", android.content.Context.MODE_PRIVATE)

    private val _customBannerPath = MutableStateFlow<String?>(
        if (java.io.File(application.filesDir, "custom_banner.jpg").exists()) {
            java.io.File(application.filesDir, "custom_banner.jpg").absolutePath
        } else {
            null
        }
    )
    val customBannerPath: StateFlow<String?> = _customBannerPath.asStateFlow()

    fun updateCustomBanner(inputStream: java.io.InputStream) {
        try {
            val file = java.io.File(getApplication<Application>().filesDir, "custom_banner.jpg")
            file.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            _customBannerPath.value = file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun removeCustomBanner() {
        try {
            val file = java.io.File(getApplication<Application>().filesDir, "custom_banner.jpg")
            if (file.exists()) {
                file.delete()
            }
            _customBannerPath.value = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val _isBannerRemoved = MutableStateFlow(prefs.getBoolean("is_banner_removed", false))
    val isBannerRemoved: StateFlow<Boolean> = _isBannerRemoved.asStateFlow()

    fun setBannerRemoved(removed: Boolean) {
        _isBannerRemoved.value = removed
        prefs.edit().putBoolean("is_banner_removed", removed).apply()
    }

    private val _customProductImages = MutableStateFlow<Map<String, String>>(emptyMap())
    val customProductImages: StateFlow<Map<String, String>> = _customProductImages.asStateFlow()

    private val _customProductNames = MutableStateFlow<Map<String, String>>(emptyMap())
    val customProductNames: StateFlow<Map<String, String>> = _customProductNames.asStateFlow()

    fun updateCustomProductName(productId: String, name: String) {
        val currentMap = _customProductNames.value.toMutableMap()
        currentMap[productId] = name
        _customProductNames.value = currentMap
        prefs.edit().putString("product_name_${productId}", name).apply()
    }

    private val _removedProductImages = MutableStateFlow<Set<String>>(emptySet())
    val removedProductImages: StateFlow<Set<String>> = _removedProductImages.asStateFlow()

    fun updateCustomProductImage(productId: String, inputStream: java.io.InputStream) {
        try {
            val file = java.io.File(getApplication<Application>().filesDir, "product_${productId}.jpg")
            file.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            val currentMap = _customProductImages.value.toMutableMap()
            currentMap[productId] = file.absolutePath
            _customProductImages.value = currentMap

            val currentRemoved = _removedProductImages.value.toMutableSet()
            currentRemoved.remove(productId)
            _removedProductImages.value = currentRemoved
            prefs.edit().putBoolean("product_${productId}_removed", false).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun removeCustomProductImage(productId: String) {
        try {
            val file = java.io.File(getApplication<Application>().filesDir, "product_${productId}.jpg")
            if (file.exists()) {
                file.delete()
            }
            val currentMap = _customProductImages.value.toMutableMap()
            currentMap.remove(productId)
            _customProductImages.value = currentMap

            val currentRemoved = _removedProductImages.value.toMutableSet()
            currentRemoved.add(productId)
            _removedProductImages.value = currentRemoved
            prefs.edit().putBoolean("product_${productId}_removed", true).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private val _systemPasscode = MutableStateFlow(
        prefs.getString("admin_passcode", "5112")?.let {
            if (it == "admin123") {
                prefs.edit().putString("admin_passcode", "5112").apply()
                "5112"
            } else {
                it
            }
        } ?: "5112"
    )
    val systemPasscode: StateFlow<String> = _systemPasscode.asStateFlow()

    private val _currency = MutableStateFlow(prefs.getString("currency", "Birr") ?: "Birr")
    val currency: StateFlow<String> = _currency.asStateFlow()

    private val _deliveryFee = MutableStateFlow(prefs.getFloat("delivery_fee", 50.0f).toDouble())
    val deliveryFee: StateFlow<Double> = _deliveryFee.asStateFlow()

    private val _mortalityThreshold = MutableStateFlow(prefs.getInt("mortality_threshold", 10))
    val mortalityThreshold: StateFlow<Int> = _mortalityThreshold.asStateFlow()

    private val _autoApprovePayments = MutableStateFlow(prefs.getBoolean("auto_approve_payments", false))
    val autoApprovePayments: StateFlow<Boolean> = _autoApprovePayments.asStateFlow()

    private val _telebirrMerchantId = MutableStateFlow(prefs.getString("telebirr_merchant_id", "987654") ?: "987654")
    val telebirrMerchantId: StateFlow<String> = _telebirrMerchantId.asStateFlow()

    private val _cbeAccountNumber = MutableStateFlow(prefs.getString("cbe_account_number", "1000123456789") ?: "1000123456789")
    val cbeAccountNumber: StateFlow<String> = _cbeAccountNumber.asStateFlow()

    // Admin state
    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _adminPassword1 = MutableStateFlow("")
    val adminPassword1: StateFlow<String> = _adminPassword1.asStateFlow()

    private val _adminPassword2 = MutableStateFlow("")
    val adminPassword2: StateFlow<String> = _adminPassword2.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    // Settings lock state
    private val _isSettingsUnlocked = MutableStateFlow(false)
    val isSettingsUnlocked: StateFlow<Boolean> = _isSettingsUnlocked.asStateFlow()

    private val _settingsPassword1 = MutableStateFlow("")
    val settingsPassword1: StateFlow<String> = _settingsPassword1.asStateFlow()

    private val _settingsPassword2 = MutableStateFlow("")
    val settingsPassword2: StateFlow<String> = _settingsPassword2.asStateFlow()

    private val _settingsError = MutableStateFlow<String?>(null)
    val settingsError: StateFlow<String?> = _settingsError.asStateFlow()

    // Cloud Sync & Remote Control settings
    private val _isCloudSyncEnabled = MutableStateFlow(prefs.getBoolean("cloud_sync_enabled", false))
    val isCloudSyncEnabled: StateFlow<Boolean> = _isCloudSyncEnabled.asStateFlow()

    private val _cloudSyncRole = MutableStateFlow(prefs.getString("cloud_sync_role", "customer") ?: "customer")
    val cloudSyncRole: StateFlow<String> = _cloudSyncRole.asStateFlow()

    private val _cloudSyncRoomId = MutableStateFlow(prefs.getString("cloud_sync_room_id", "armon_default") ?: "armon_default")
    val cloudSyncRoomId: StateFlow<String> = _cloudSyncRoomId.asStateFlow()

    private val _cloudSyncUrl = MutableStateFlow(prefs.getString("cloud_sync_url", "https://jxyqsmoicvagjfkyqnbs.supabase.co/rest/v1/") ?: "https://jxyqsmoicvagjfkyqnbs.supabase.co/rest/v1/")
    val cloudSyncUrl: StateFlow<String> = _cloudSyncUrl.asStateFlow()

    private val _cloudSyncApiKey = MutableStateFlow(prefs.getString("cloud_sync_api_key", "sb_publishable_8Nm42oal1yLvKXb7K7bLyg_ISCEeLzX") ?: "sb_publishable_8Nm42oal1yLvKXb7K7bLyg_ISCEeLzX")
    val cloudSyncApiKey: StateFlow<String> = _cloudSyncApiKey.asStateFlow()

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _isCustomerOnlyMode = MutableStateFlow(prefs.getBoolean("customer_only_mode", false))
    val isCustomerOnlyMode: StateFlow<Boolean> = _isCustomerOnlyMode.asStateFlow()

    fun setCloudSyncEnabled(enabled: Boolean) {
        _isCloudSyncEnabled.value = enabled
        prefs.edit().putBoolean("cloud_sync_enabled", enabled).apply()
    }

    fun setCloudSyncRole(role: String) {
        _cloudSyncRole.value = role
        prefs.edit().putString("cloud_sync_role", role).apply()
    }

    fun setCloudSyncRoomId(roomId: String) {
        _cloudSyncRoomId.value = roomId
        prefs.edit().putString("cloud_sync_room_id", roomId).apply()
    }

    fun setCloudSyncUrl(url: String) {
        _cloudSyncUrl.value = url
        CloudSyncClient.customBaseUrl = url
        prefs.edit().putString("cloud_sync_url", url).apply()
    }

    fun setCloudSyncApiKey(apiKey: String) {
        _cloudSyncApiKey.value = apiKey
        CloudSyncClient.apiKey = apiKey
        prefs.edit().putString("cloud_sync_api_key", apiKey).apply()
    }

    fun setCustomerOnlyMode(enabled: Boolean) {
        _isCustomerOnlyMode.value = enabled
        prefs.edit().putBoolean("customer_only_mode", enabled).apply()
    }

    init {
        CloudSyncClient.customBaseUrl = _cloudSyncUrl.value
        CloudSyncClient.apiKey = _cloudSyncApiKey.value
        viewModelScope.launch {
            // Clean up any non-egg products
            repository.cleanOldCatalogItems()

            repository.allCatalogItems.first().let { items ->
                if (items.isEmpty()) {
                    populateDefaultCatalog()
                } else {
                    val requiredIds = listOf("fresh_eggs", "brown_eggs", "white_eggs", "hatching_eggs", "broiler_chicken", "day_old_chicks")
                    val existingIds = items.map { it.id }
                    val missingIds = requiredIds.filter { it !in existingIds }
                    if (missingIds.isNotEmpty()) {
                        if ("fresh_eggs" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("fresh_eggs", "breed_eggs", "breed_eggs_desc", 280.00, 150, 0, 1.8))
                        }
                        if ("brown_eggs" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("brown_eggs", "breed_brown_eggs", "breed_brown_eggs_desc", 150.00, 200, 0, 0.9))
                        }
                        if ("white_eggs" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("white_eggs", "breed_white_eggs", "breed_white_eggs_desc", 140.00, 250, 0, 0.9))
                        }
                        if ("hatching_eggs" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("hatching_eggs", "breed_hatching_eggs", "breed_hatching_eggs_desc", 300.00, 80, 0, 0.75))
                        }
                        if ("broiler_chicken" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("broiler_chicken", "breed_broiler", "breed_broiler_desc", 650.00, 120, 0, 2.2))
                        }
                        if ("day_old_chicks" in missingIds) {
                            repository.insertCatalogItem(ChickenItem("day_old_chicks", "breed_chicks", "breed_chicks_desc", 85.00, 300, 0, 0.05))
                        }
                    }
                }
            }
            // Prepopulate batches if empty
            repository.allBatches.first().let { batches ->
                if (batches.isEmpty()) {
                    populateDefaultBatches()
                }
            }

            // Load custom product images and removed product images
            val customMap = mutableMapOf<String, String>()
            val removedSet = mutableSetOf<String>()
            val requiredIds = listOf("fresh_eggs", "brown_eggs", "white_eggs", "hatching_eggs", "broiler_chicken", "day_old_chicks")
            requiredIds.forEach { id ->
                val file = java.io.File(getApplication<Application>().filesDir, "product_${id}.jpg")
                if (file.exists()) {
                    customMap[id] = file.absolutePath
                }
                if (prefs.getBoolean("product_${id}_removed", false)) {
                    removedSet.add(id)
                }
            }
            _customProductImages.value = customMap
            _removedProductImages.value = removedSet

            // Load custom product names
            val customNameMap = mutableMapOf<String, String>()
            requiredIds.forEach { id ->
                val savedName = prefs.getString("product_name_${id}", null)
                if (savedName != null) {
                    customNameMap[id] = savedName
                }
            }
            _customProductNames.value = customNameMap
        }
    }

    // Set Language
    fun setLanguage(language: Language) {
        _currentLanguage.value = language
    }

    // Set Tab
    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
        // Reset sub-screen if changing tabs
        if (tabIndex != 0) {
            _storeScreenState.value = StoreScreenState.ProductList
        }
    }

    // Set Store Screen
    fun setStoreScreen(state: StoreScreenState) {
        _storeScreenState.value = state
    }

    // Cart operations
    fun addToCart(itemId: String) {
        val currentCart = _cart.value.toMutableMap()
        currentCart[itemId] = (currentCart[itemId] ?: 0) + 1
        _cart.value = currentCart
    }

    fun removeFromCart(itemId: String) {
        val currentCart = _cart.value.toMutableMap()
        currentCart.remove(itemId)
        _cart.value = currentCart
    }

    fun updateCartQuantity(itemId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(itemId)
            return
        }
        val currentCart = _cart.value.toMutableMap()
        currentCart[itemId] = quantity
        _cart.value = currentCart
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    // Checkout & Order submission
    fun submitOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        paymentMethod: String,
        transactionId: String,
        totalAmount: Double
    ) {
        viewModelScope.launch {
            if (!isInternetAvailable()) {
                _orderSubmitError.value = "error_no_internet"
                return@launch
            }

            _isOrderSubmitting.value = true
            _orderSubmitError.value = null

            val itemsList = _cart.value.mapNotNull { (itemId, qty) ->
                val item = catalogItems.value.find { it.id == itemId }
                if (item != null) {
                    val breedName = _customProductNames.value[item.id] ?: Localization.getText(item.breedKey, Language.ENGLISH)
                    "$breedName (x$qty)"
                } else null
            }
            val itemsDesc = itemsList.joinToString(", ")
            val orderId = "ORD-" + UUID.randomUUID().toString().take(6).uppercase()

            val orderRequest = OrderRequest(
                id = orderId,
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                itemsDescription = itemsDesc,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                transactionId = transactionId.ifEmpty { "N/A" },
                paymentStatus = "pending"
            )

            try {
                val response = RetrofitClient.orderApiService.postOrder(orderRequest)
                if (response.isSuccessful) {
                    val newOrder = OrderEntity(
                        id = orderId,
                        customerName = customerName,
                        customerPhone = customerPhone,
                        deliveryAddress = deliveryAddress,
                        itemsDescription = itemsDesc,
                        totalAmount = totalAmount,
                        paymentMethod = paymentMethod,
                        transactionId = transactionId.ifEmpty { "N/A" },
                        paymentStatus = "pending"
                    )

                    // Deduct stock
                    _cart.value.forEach { (itemId, qty) ->
                        val item = catalogItems.value.find { it.id == itemId }
                        if (item != null) {
                            val remainingStock = (item.stockQuantity - qty).coerceAtLeast(0)
                            repository.updateStock(itemId, remainingStock)
                        }
                    }

                    // Save order
                    repository.insertOrder(newOrder)

                    // Cloud Sync order if enabled
                    if (_isCloudSyncEnabled.value && _cloudSyncRole.value == "customer") {
                        syncCustomerOrder(newOrder)
                    }

                    // Send local notification
                    sendOrderNotification(
                        "New Order Submitted",
                        "Order $orderId ($totalAmount ${currency.value}) is waiting for Admin verification."
                    )

                    // Clear cart & switch screen
                    clearCart()
                    _storeScreenState.value = StoreScreenState.OrderSuccessView(orderId)
                } else {
                    _orderSubmitError.value = "error_api_failure"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _orderSubmitError.value = "error_api_failure"
            } finally {
                _isOrderSubmitting.value = false
            }
        }
    }

    // System Settings Save
    fun saveSettings(
        passcode: String,
        curr: String,
        fee: Double,
        threshold: Int,
        autoApprove: Boolean,
        merchantId: String,
        cbeAcc: String
    ) {
        _systemPasscode.value = passcode
        _currency.value = curr
        _deliveryFee.value = fee
        _mortalityThreshold.value = threshold
        _autoApprovePayments.value = autoApprove
        _telebirrMerchantId.value = merchantId
        _cbeAccountNumber.value = cbeAcc

        prefs.edit().apply {
            putString("admin_passcode", passcode)
            putString("currency", curr)
            putFloat("delivery_fee", fee.toFloat())
            putInt("mortality_threshold", threshold)
            putBoolean("auto_approve_payments", autoApprove)
            putString("telebirr_merchant_id", merchantId)
            putString("cbe_account_number", cbeAcc)
            apply()
        }
    }

    fun resetSystemDatabase() {
        viewModelScope.launch {
            repository.clearAllData()
            populateDefaultCatalog()
            populateDefaultBatches()
        }
    }

    // Admin login
    fun setAdminPassword1(password: String) {
        _adminPassword1.value = password
        _adminError.value = null
    }

    fun setAdminPassword2(password: String) {
        _adminPassword2.value = password
        _adminError.value = null
    }

    fun unlockAdminDirectly(pass1: String, pass2: String): Boolean {
        if (pass1 == "41041" && (pass2 == "5112" || pass2 == _systemPasscode.value)) {
            _isAdminUnlocked.value = true
            _adminError.value = null
            return true
        }
        return false
    }

    fun tryUnlockAdmin() {
        if (_adminPassword1.value == "41041" && (_adminPassword2.value == "5112" || _adminPassword2.value == _systemPasscode.value)) {
            _isAdminUnlocked.value = true
            _adminError.value = null
        } else {
            _adminError.value = "invalid_password"
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _adminPassword1.value = ""
        _adminPassword2.value = ""
    }

    // Settings login/unlock
    fun setSettingsPassword1(password: String) {
        _settingsPassword1.value = password
        _settingsError.value = null
    }

    fun setSettingsPassword2(password: String) {
        _settingsPassword2.value = password
        _settingsError.value = null
    }

    fun tryUnlockSettings() {
        if (_settingsPassword1.value == "41041" && (_settingsPassword2.value == "5112" || _settingsPassword2.value == _systemPasscode.value)) {
            _isSettingsUnlocked.value = true
            _settingsError.value = null
        } else {
            _settingsError.value = "invalid_password"
        }
    }

    fun lockSettings() {
        _isSettingsUnlocked.value = false
        _settingsPassword1.value = ""
        _settingsPassword2.value = ""
    }

    // Admin actions: Catalog price & stock updates
    fun updateCatalogItem(id: String, price: Double, stock: Int) {
        viewModelScope.launch {
            val item = catalogItems.value.find { it.id == id }
            if (item != null) {
                val updated = item.copy(price = price, stockQuantity = stock)
                repository.updateCatalogItem(updated)
            }
        }
    }

    // Admin actions: Order verification
    fun approveOrderPayment(orderId: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, "approved")
            sendOrderNotification("Order Approved", "Order $orderId has been approved by Admin.")
            if (_isCloudSyncEnabled.value && _cloudSyncRole.value == "admin") {
                pushOrdersToCloud()
            }
        }
    }

    fun rejectOrderPayment(orderId: String) {
        viewModelScope.launch {
            // Put stock back only if not already rejected
            val order = orders.value.find { it.id == orderId }
            if (order != null && order.paymentStatus != "rejected") {
                // Find and parse description to recover stock
                catalogItems.value.forEach { item ->
                    val breedName = _customProductNames.value[item.id] ?: Localization.getText(item.breedKey, Language.ENGLISH)
                    val escapedName = Regex.escape(breedName)
                    val pattern = Regex("$escapedName \\(x(\\d+)\\)")
                    val match = pattern.find(order.itemsDescription)
                    if (match != null) {
                        val qty = match.groupValues[1].toInt()
                        repository.updateStock(item.id, item.stockQuantity + qty)
                    }
                }
            }
            repository.updateOrderStatus(orderId, "rejected")
            sendOrderNotification("Order Rejected", "Order $orderId has been rejected by Admin.")
            if (_isCloudSyncEnabled.value && _cloudSyncRole.value == "admin") {
                pushOrdersToCloud()
            }
        }
    }

    fun removeOrder(orderId: String) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            sendOrderNotification("Order Removed", "Order $orderId has been completely removed.")
            if (_isCloudSyncEnabled.value && _cloudSyncRole.value == "admin") {
                pushOrdersToCloud()
            }
        }
    }

    // Monitor actions: Batches
    fun addNewBatch(breed: String, count: Int, ageWeeks: Int, dailyFeedKg: Double, healthStatus: String, vaccinationDate: String) {
        viewModelScope.launch {
            val newBatch = ChickenBatch(
                breed = breed,
                count = count,
                ageWeeks = ageWeeks,
                dailyFeedKg = dailyFeedKg,
                healthStatus = healthStatus,
                vaccinationDate = vaccinationDate
            )
            repository.insertBatch(newBatch)
        }
    }

    fun logMortality(batchId: Int, count: Int) {
        viewModelScope.launch {
            repository.recordMortality(batchId, count)
        }
    }

    fun removeBatch(batchId: Int) {
        viewModelScope.launch {
            repository.deleteBatch(batchId)
        }
    }

    fun updateBatch(batchId: Int, breed: String, count: Int, ageWeeks: Int, dailyFeedKg: Double, healthStatus: String, vaccinationDate: String, totalMortality: Int) {
        viewModelScope.launch {
            val updatedBatch = ChickenBatch(
                id = batchId,
                breed = breed,
                count = count,
                ageWeeks = ageWeeks,
                dailyFeedKg = dailyFeedKg,
                healthStatus = healthStatus,
                vaccinationDate = vaccinationDate,
                totalMortality = totalMortality
            )
            repository.updateBatch(updatedBatch)
        }
    }

    // Prepopulation helpers
    private suspend fun populateDefaultCatalog() {
        val defaultItems = listOf(
            ChickenItem(
                id = "fresh_eggs",
                breedKey = "breed_eggs",
                descKey = "breed_eggs_desc",
                price = 280.00,
                stockQuantity = 150,
                ageWeeks = 0,
                weightKg = 1.8
            ),
            ChickenItem(
                id = "brown_eggs",
                breedKey = "breed_brown_eggs",
                descKey = "breed_brown_eggs_desc",
                price = 150.00,
                stockQuantity = 200,
                ageWeeks = 0,
                weightKg = 0.9
            ),
            ChickenItem(
                id = "white_eggs",
                breedKey = "breed_white_eggs",
                descKey = "breed_white_eggs_desc",
                price = 140.00,
                stockQuantity = 250,
                ageWeeks = 0,
                weightKg = 0.9
            ),
            ChickenItem(
                id = "hatching_eggs",
                breedKey = "breed_hatching_eggs",
                descKey = "breed_hatching_eggs_desc",
                price = 300.00,
                stockQuantity = 80,
                ageWeeks = 0,
                weightKg = 0.75
            ),
            ChickenItem(
                id = "broiler_chicken",
                breedKey = "breed_broiler",
                descKey = "breed_broiler_desc",
                price = 650.00,
                stockQuantity = 120,
                ageWeeks = 0,
                weightKg = 2.2
            ),
            ChickenItem(
                id = "day_old_chicks",
                breedKey = "breed_chicks",
                descKey = "breed_chicks_desc",
                price = 85.00,
                stockQuantity = 300,
                ageWeeks = 0,
                weightKg = 0.05
            )
        )
        for (item in defaultItems) {
            repository.insertCatalogItem(item)
        }
    }

    private suspend fun populateDefaultBatches() {
        val defaultBatches = listOf(
            ChickenBatch(
                breed = "breed_broiler",
                count = 500,
                ageWeeks = 4,
                dailyFeedKg = 45.0,
                healthStatus = "health_good",
                vaccinationDate = "2026-07-15",
                totalMortality = 3
            ),
            ChickenBatch(
                breed = "breed_sasso",
                count = 300,
                ageWeeks = 9,
                dailyFeedKg = 32.5,
                healthStatus = "health_good",
                vaccinationDate = "2026-07-22",
                totalMortality = 1
            )
        )
        for (batch in defaultBatches) {
            repository.insertBatch(batch)
        }
    }

    private fun sendOrderNotification(title: String, message: String) {
        val context = getApplication<Application>().applicationContext
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "order_notifications_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Order Status Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications about new and updated orders"
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            
        try {
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Export Farm State to Backup JSON and Share
    fun exportBackupData(context: Context) {
        viewModelScope.launch {
            try {
                val batchesList = repository.allBatches.first()
                val ordersList = repository.allOrders.first()
                val catalogItemsList = repository.allCatalogItems.first()

                val backup = FarmBackup(
                    passcode = _systemPasscode.value,
                    currency = _currency.value,
                    deliveryFee = _deliveryFee.value,
                    mortalityThreshold = _mortalityThreshold.value,
                    autoApprovePayments = _autoApprovePayments.value,
                    telebirrMerchantId = _telebirrMerchantId.value,
                    cbeAccountNumber = _cbeAccountNumber.value,
                    customProductNames = _customProductNames.value,
                    batches = batchesList,
                    orders = ordersList,
                    catalogItems = catalogItemsList
                )

                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                val adapter = moshi.adapter(FarmBackup::class.java)
                val json = adapter.toJson(backup)

                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, json)
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Share Armon Farm Backup")
                shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(shareIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Import Farm State from Backup JSON
    fun importBackupData(jsonString: String, onSuccess: () -> Unit, onFailure: () -> Unit) {
        viewModelScope.launch {
            try {
                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                val adapter = moshi.adapter(FarmBackup::class.java)
                val backup = adapter.fromJson(jsonString)
                if (backup != null) {
                    // Update states
                    _systemPasscode.value = backup.passcode
                    prefs.edit().putString("admin_passcode", backup.passcode).apply()

                    _currency.value = backup.currency
                    prefs.edit().putString("currency", backup.currency).apply()

                    _deliveryFee.value = backup.deliveryFee
                    prefs.edit().putFloat("delivery_fee", backup.deliveryFee.toFloat()).apply()

                    _mortalityThreshold.value = backup.mortalityThreshold
                    prefs.edit().putInt("mortality_threshold", backup.mortalityThreshold).apply()

                    _autoApprovePayments.value = backup.autoApprovePayments
                    prefs.edit().putBoolean("auto_approve_payments", backup.autoApprovePayments).apply()

                    _telebirrMerchantId.value = backup.telebirrMerchantId
                    prefs.edit().putString("telebirr_merchant_id", backup.telebirrMerchantId).apply()

                    _cbeAccountNumber.value = backup.cbeAccountNumber
                    prefs.edit().putString("cbe_account_number", backup.cbeAccountNumber).apply()

                    _customProductNames.value = backup.customProductNames
                    backup.customProductNames.forEach { (id, name) ->
                        prefs.edit().putString("product_name_${id}", name).apply()
                    }

                    // Restore database
                    repository.clearAllData()

                    backup.catalogItems.forEach { repository.insertCatalogItem(it) }
                    backup.batches.forEach { repository.insertBatch(it) }
                    backup.orders.forEach { repository.insertOrder(it) }

                    onSuccess()
                } else {
                    onFailure()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onFailure()
            }
        }
    }

    // Sync newly placed customer order to the cloud
    fun syncCustomerOrder(order: OrderEntity) {
        viewModelScope.launch {
            if (!_isCloudSyncEnabled.value) return@launch
            try {
                val key = "orders_${_cloudSyncRoomId.value}"
                val currentJson = CloudSyncClient.readKey(key)
                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                val listType = com.squareup.moshi.Types.newParameterizedType(List::class.java, OrderEntity::class.java)
                val adapter: JsonAdapter<List<OrderEntity>> = moshi.adapter(listType)
                
                val currentOrders = if (currentJson != null) {
                    try {
                        adapter.fromJson(currentJson) ?: emptyList()
                    } catch (e: Exception) {
                        emptyList()
                    }
                } else {
                    emptyList()
                }
                
                val updatedOrders = currentOrders.toMutableList()
                updatedOrders.removeAll { it.id == order.id }
                updatedOrders.add(order)
                
                val newJson = adapter.toJson(updatedOrders)
                CloudSyncClient.writeKey(key, newJson)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Push local orders to cloud (called after Admin action)
    fun pushOrdersToCloud() {
        viewModelScope.launch {
            if (!_isCloudSyncEnabled.value) return@launch
            try {
                val key = "orders_${_cloudSyncRoomId.value}"
                val currentOrders = repository.allOrders.first()
                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                val listType = com.squareup.moshi.Types.newParameterizedType(List::class.java, OrderEntity::class.java)
                val adapter: JsonAdapter<List<OrderEntity>> = moshi.adapter(listType)
                val json = adapter.toJson(currentOrders)
                CloudSyncClient.writeKey(key, json)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Push admin configs to cloud
    fun pushConfigToCloud(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val batchesList = repository.allBatches.first()
                val ordersList = repository.allOrders.first()
                val catalogItemsList = repository.allCatalogItems.first()

                val backup = FarmBackup(
                    passcode = _systemPasscode.value,
                    currency = _currency.value,
                    deliveryFee = _deliveryFee.value,
                    mortalityThreshold = _mortalityThreshold.value,
                    autoApprovePayments = _autoApprovePayments.value,
                    telebirrMerchantId = _telebirrMerchantId.value,
                    cbeAccountNumber = _cbeAccountNumber.value,
                    customProductNames = _customProductNames.value,
                    batches = batchesList,
                    orders = ordersList,
                    catalogItems = catalogItemsList
                )

                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()
                val adapter: JsonAdapter<FarmBackup> = moshi.adapter(FarmBackup::class.java)
                val json = adapter.toJson(backup)

                val key = "config_${_cloudSyncRoomId.value}"
                val success = CloudSyncClient.writeKey(key, json)
                _isCloudSyncing.value = false
                onComplete(success)
            } catch (e: Exception) {
                e.printStackTrace()
                _isCloudSyncing.value = false
                onComplete(false)
            }
        }
    }

    // Pull Admin configuration from cloud (called by customer app)
    fun pullConfigFromCloud(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val key = "config_${_cloudSyncRoomId.value}"
                val jsonString = CloudSyncClient.readKey(key)
                if (jsonString != null) {
                    val moshi = Moshi.Builder()
                        .add(KotlinJsonAdapterFactory())
                        .build()
                    val adapter: JsonAdapter<FarmBackup> = moshi.adapter(FarmBackup::class.java)
                    val backup = adapter.fromJson(jsonString)
                    if (backup != null) {
                        _systemPasscode.value = backup.passcode
                        prefs.edit().putString("admin_passcode", backup.passcode).apply()

                        _currency.value = backup.currency
                        prefs.edit().putString("currency", backup.currency).apply()

                        _deliveryFee.value = backup.deliveryFee
                        prefs.edit().putFloat("delivery_fee", backup.deliveryFee.toFloat()).apply()

                        _mortalityThreshold.value = backup.mortalityThreshold
                        prefs.edit().putInt("mortality_threshold", backup.mortalityThreshold).apply()

                        _autoApprovePayments.value = backup.autoApprovePayments
                        prefs.edit().putBoolean("auto_approve_payments", backup.autoApprovePayments).apply()

                        _telebirrMerchantId.value = backup.telebirrMerchantId
                        prefs.edit().putString("telebirr_merchant_id", backup.telebirrMerchantId).apply()

                        _cbeAccountNumber.value = backup.cbeAccountNumber
                        prefs.edit().putString("cbe_account_number", backup.cbeAccountNumber).apply()

                        _customProductNames.value = backup.customProductNames
                        backup.customProductNames.forEach { (id, name) ->
                            prefs.edit().putString("product_name_${id}", name).apply()
                        }

                        // Restore database
                        repository.clearAllData()
                        backup.catalogItems.forEach { repository.insertCatalogItem(it) }
                        backup.batches.forEach { repository.insertBatch(it) }
                        backup.orders.forEach { repository.insertOrder(it) }

                        _isCloudSyncing.value = false
                        onComplete(true)
                    } else {
                        _isCloudSyncing.value = false
                        onComplete(false)
                    }
                } else {
                    _isCloudSyncing.value = false
                    onComplete(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _isCloudSyncing.value = false
                onComplete(false)
            }
        }
    }

    // Pull customer orders from cloud (called by Admin app)
    fun pullRemoteOrders(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            try {
                val key = "orders_${_cloudSyncRoomId.value}"
                val jsonString = CloudSyncClient.readKey(key)
                if (jsonString != null) {
                    val moshi = Moshi.Builder()
                        .add(KotlinJsonAdapterFactory())
                        .build()
                    val listType = com.squareup.moshi.Types.newParameterizedType(List::class.java, OrderEntity::class.java)
                    val adapter: JsonAdapter<List<OrderEntity>> = moshi.adapter(listType)
                    val remoteOrders = adapter.fromJson(jsonString)
                    if (remoteOrders != null) {
                        remoteOrders.forEach { order ->
                            val existing = repository.allOrders.first().find { it.id == order.id }
                            if (existing == null) {
                                repository.insertOrder(order)
                            } else if (existing.paymentStatus != order.paymentStatus) {
                                repository.updateOrderStatus(order.id, order.paymentStatus)
                            }
                        }
                        _isCloudSyncing.value = false
                        onComplete(true)
                    } else {
                        _isCloudSyncing.value = false
                        onComplete(false)
                    }
                } else {
                    _isCloudSyncing.value = false
                    onComplete(true) // Empty is okay
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _isCloudSyncing.value = false
                onComplete(false)
            }
        }
    }
}

// Data class model for full system backup
data class FarmBackup(
    val passcode: String,
    val currency: String,
    val deliveryFee: Double,
    val mortalityThreshold: Int,
    val autoApprovePayments: Boolean,
    val telebirrMerchantId: String,
    val cbeAccountNumber: String,
    val customProductNames: Map<String, String>,
    val batches: List<com.example.data.ChickenBatch>,
    val orders: List<com.example.data.OrderEntity>,
    val catalogItems: List<com.example.data.ChickenItem>
)
