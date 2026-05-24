package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.TradeFlowDatabase
import com.example.data.model.UserAccount
import com.example.data.model.TradeItem
import com.example.data.model.TradeNotification
import com.example.data.model.EquitySnapshot
import com.example.data.repository.TradeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    LOGIN,
    SIGNUP,
    FORGOT_PASSWORD,
    RESET_PASSWORD,
    MAIN,                 // Main bottom tabs
    ADMIN_SCREEN,         // Admin user & report audit logs
    TRADE_DETAILS         // Sub-view for viewing single trade execution details
}

enum class MainTab {
    DASHBOARD,
    TRADES,
    ANALYTICS,
    NOTIFICATIONS,
    PROFILE
}

class TradeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = TradeFlowDatabase.getDatabase(application)
    val repository = TradeRepository(
        db.userDao(),
        db.tradeDao(),
        db.notificationDao(),
        db.equitySnapshotDao()
    )

    // UI state streams
    private val _currentScreen = MutableStateFlow(AppScreen.LOGIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.DASHBOARD)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Screen states tracking
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // For trade filters
    val searchQuery = MutableStateFlow("")
    val activeAssetFilter = MutableStateFlow("All") // "All", "Crypto", "Stock", "Forex"
    val activeStatusFilter = MutableStateFlow("All") // "All", "OPEN", "CLOSED"

    // Active trade selected for view details
    private val _selectedTrade = MutableStateFlow<TradeItem?>(null)
    val selectedTrade: StateFlow<TradeItem?> = _selectedTrade.asStateFlow()

    // Auth Form temp states
    val formEmail = MutableStateFlow("")
    val formPassword = MutableStateFlow("")
    val formName = MutableStateFlow("")
    val formPhone = MutableStateFlow("")
    val formResetToken = MutableStateFlow("") // For reset password flow

    // Flows driven by current user
    val userTrades: StateFlow<List<TradeItem>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.getTradesForUser(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<TradeNotification>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) 
            else repository.getNotificationsForUser(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userEquityHistory: StateFlow<List<EquitySnapshot>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.getEquityHistoryForUser(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Specific Streams
    val systemUsers: StateFlow<List<UserAccount>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val systemAllTrades: StateFlow<List<TradeItem>> = repository.allGeneralTrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Live price fluctuations simulation for OPEN positions
    private val _simulatedPriceOffsets = MutableStateFlow<Map<String, Double>>(emptyMap())
    val simulatedPriceOffsets: StateFlow<Map<String, Double>> = _simulatedPriceOffsets.asStateFlow()

    init {
        // Initialize Admin account, and start stock pricing simulation loop
        viewModelScope.launch {
            // Seed a default admin account so they don't have to signup
            repository.registerUser(
                name = "TradeFlow Admin",
                email = "admin@tradeflow.com",
                passwordHash = "admin123",
                phone = "0123456789"
            )
            // Seed a regular user too
            repository.registerUser(
                name = "Abhishek Kumar",
                email = "user@tradeflow.com",
                passwordHash = "user123",
                phone = "9876543210"
            )

            // Start live prices loop
            while (true) {
                delay(4000)
                updateLivePriceSimulation()
            }
        }
    }

    private fun updateLivePriceSimulation() {
        val currentOffsets = _simulatedPriceOffsets.value.toMutableMap()
        // Fluctuating offsets for seeded tickers
        currentOffsets["NVDA"] = (currentOffsets["NVDA"] ?: 0.0) + Random.nextDouble(-5.0, 6.0)
        currentOffsets["BTC/USD"] = (currentOffsets["BTC/USD"] ?: 0.0) + Random.nextDouble(-120.0, 150.0)
        currentOffsets["EUR/USD"] = (currentOffsets["EUR/USD"] ?: 0.0) + Random.nextDouble(-0.0008, 0.0010)
        _simulatedPriceOffsets.value = currentOffsets
    }

    // Auth actions
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun navigateTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setSelectedTrade(trade: TradeItem?) {
        _selectedTrade.value = trade
        if (trade != null) {
            _currentScreen.value = AppScreen.TRADE_DETAILS
        }
    }

    fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.value = msg
            delay(2500)
            _toastMessage.value = null
        }
    }

    fun handleLogin() {
        if (formEmail.value.isBlank() || formPassword.value.isBlank()) {
            showToast("Please enter email and password.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            delay(800) // Simular lag de Servidor real (API simulation)
            val user = repository.authenticate(formEmail.value.trim(), formPassword.value)
            _isLoading.value = false
            if (user != null) {
                _currentUser.value = user
                showToast("Signed in successfully as ${user.name}!")
                _currentScreen.value = AppScreen.MAIN
                _currentTab.value = MainTab.DASHBOARD
                // Cleanup credentials
                formEmail.value = ""
                formPassword.value = ""
            } else {
                showToast("Invalid credentials or user does not exist.")
            }
        }
    }

    fun handleSignup() {
        if (formName.value.isBlank() || formEmail.value.isBlank() || formPassword.value.isBlank()) {
            showToast("Required fields are empty.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            delay(1000)
            val user = repository.registerUser(
                name = formName.value.trim(),
                email = formEmail.value.trim().lowercase(),
                passwordHash = formPassword.value,
                phone = formPhone.value.trim()
            )
            _isLoading.value = false
            if (user != null) {
                _currentUser.value = user
                showToast("Account established successfully!")
                _currentScreen.value = AppScreen.MAIN
                _currentTab.value = MainTab.DASHBOARD
                // Reset form
                formName.value = ""
                formEmail.value = ""
                formPassword.value = ""
                formPhone.value = ""
            } else {
                showToast("Registration failed. Email is already in use.")
            }
        }
    }

    fun handleForgotPassword() {
        if (formEmail.value.isBlank()) {
            showToast("Please input your registered email address.")
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            delay(800)
            _isLoading.value = false
            // Simular envio de token JWT / Reset
            showToast("Verification code generated has been emailed.")
            _currentScreen.value = AppScreen.RESET_PASSWORD
        }
    }

    fun handleResetPassword() {
        if (formEmail.value.isBlank() || formResetToken.value.isBlank() || formPassword.value.isBlank()) {
            showToast("Fields are missing.")
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            delay(800)
            val success = repository.resetPassword(formEmail.value.trim().lowercase(), formPassword.value)
            _isLoading.value = false
            if (success) {
                showToast("Password updated successfully. Go ahead and sign in.")
                _currentScreen.value = AppScreen.LOGIN
                formResetToken.value = ""
                formPassword.value = ""
            } else {
                showToast("Account not found with specified email.")
            }
        }
    }

    fun handleLogOut() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.LOGIN
        _selectedTrade.value = null
        showToast("Signed out successfully.")
    }

    // Trade CRUD operations
    fun addManualTrade(
        symbol: String,
        type: String,
        category: String,
        entryPrice: Double,
        exitPrice: Double,
        quantity: Double,
        notes: String,
        isCustomClosed: Boolean
    ) {
        val user = _currentUser.value ?: return
        if (symbol.isBlank() || entryPrice <= 0.0 || quantity <= 0.0) {
            showToast("All fields must contain valid positive integers/floats.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val statusStr = if (isCustomClosed) "CLOSED" else "OPEN"
            val calculatedPl = if (statusStr == "CLOSED") {
                if (type == "BUY") (exitPrice - entryPrice) * quantity
                else (entryPrice - exitPrice) * quantity
            } else 0.0

            val trade = TradeItem(
                userId = user.id,
                symbol = symbol.trim().uppercase(),
                tradeType = type,
                assetCategory = category,
                entryPrice = entryPrice,
                exitPrice = if (statusStr == "CLOSED") exitPrice else 0.0,
                quantity = quantity,
                profitLoss = calculatedPl,
                status = statusStr,
                notes = notes,
                timestamp = System.currentTimeMillis()
            )

            repository.createTrade(trade)

            // Adjust balance if closed
            if (statusStr == "CLOSED" && calculatedPl != 0.0) {
                val updatedAccount = user.copy(
                    availableBalance = user.availableBalance + calculatedPl
                )
                repository.updateUserProfile(updatedAccount)
                _currentUser.value = updatedAccount

                // If massive profit, dispatch nice notification!
                if (calculatedPl > 200) {
                    repository.createNotification(
                        userId = user.id,
                        title = "Take Profits Spark!",
                        message = "You locked in standard profits of +$${String.format("%.2f", calculatedPl)} on $symbol!",
                        type = "PROFIT"
                    )
                }
            } else {
                // If opening a buying trade, send generic system confirmation
                repository.createNotification(
                    userId = user.id,
                    title = "Position Entered",
                    message = "Opened new $type entry for $quantity $symbol at $entryPrice.",
                    type = "INFO"
                )
            }

            // Record a local equity snapshot to curve
            val currentProfitSum = repository.getTradesForUser(user.id).first()
                .filter { it.status == "CLOSED" }
                .sumOf { it.profitLoss }
            
            repository.addEquitySnapshot(
                userId = user.id,
                totalEquity = user.initialBalance + currentProfitSum,
                label = "Trade Log"
            )

            _isLoading.value = false
            showToast("New transaction logged successfully.")
        }
    }

    fun modifyTrade(trade: TradeItem) {
        viewModelScope.launch {
            repository.updateTrade(trade)
            showToast("Trade log modified successfully.")
        }
    }

    fun removeTrade(trade: TradeItem) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            repository.deleteTrade(trade)
            
            // Re-sync balance if it was a closed transaction
            if (trade.status == "CLOSED") {
                val updatedAccount = user.copy(
                    availableBalance = user.availableBalance - trade.profitLoss
                )
                repository.updateUserProfile(updatedAccount)
                _currentUser.value = updatedAccount
            }
            
            showToast("Entry deleted from audit-log.")
            if (_selectedTrade.value?.id == trade.id) {
                _currentScreen.value = AppScreen.MAIN
            }
        }
    }

    // Profile Settings updates
    fun updateProfileInfo(name: String, phone: String, newBalance: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(
                name = name.trim(),
                phone = phone.trim(),
                availableBalance = newBalance
            )
            repository.updateUserProfile(updated)
            _currentUser.value = updated
            showToast("Profile details updated.")
        }
    }

    fun updateSecurityPassword(old: String, ne: String) {
        val user = _currentUser.value ?: return
        if (ne.length < 4) {
            showToast("Password must has at least 4 characters.")
            return
        }
        viewModelScope.launch {
            if (user.passwordHash == old) {
                val updated = user.copy(passwordHash = ne)
                repository.updateUserProfile(updated)
                _currentUser.value = updated
                showToast("Security password updated successfully.")
            } else {
                showToast("Current password input is incorrect.")
            }
        }
    }

    // Admin Panel Actions
    fun createSystemReport(title: String, body: String) {
        showToast("System bulletin report issued: $title")
    }

    fun removeUserByAdmin(account: UserAccount) {
        viewModelScope.launch {
            repository.deleteUser(account)
            showToast("Account corresponding to ${account.email} permanently removed.")
        }
    }

    fun forceResetBalanceAdmin(account: UserAccount, targetAmt: Double) {
        viewModelScope.launch {
            val updated = account.copy(availableBalance = targetAmt)
            repository.updateUserProfile(updated)
            showToast("Balance synchronized successfully for ${account.name}.")
        }
    }

    // Read Notification
    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }
}
