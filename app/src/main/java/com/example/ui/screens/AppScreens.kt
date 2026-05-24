package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserAccount
import com.example.data.model.TradeItem
import com.example.data.model.TradeNotification
import com.example.data.model.EquitySnapshot
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.TradeViewModel

// ==========================================
// 1. AUTHENTICATION MODULE
// ==========================================

@Composable
fun LoginScreen(viewModel: TradeViewModel) {
    val email by viewModel.formEmail.collectAsState()
    val password by viewModel.formPassword.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandDarkBackground, Color(0xFF070B14))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            // Icon / Brand Label
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(BrandDeepPrimary.copy(alpha = 0.12f), CircleShape)
                    .border(2.dp, BrandDeepPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = "TradeFlow Logo",
                    tint = BrandDeepPrimary,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "TRADEFLOW PRO",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = BrandWhiteAccent,
                letterSpacing = 1.5.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                "Synchronized Trading Terminal & Analytics",
                fontSize = 12.sp,
                color = BrandMutedGray,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Glassmorphic Login Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, BrandCardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Sign In",
                        color = BrandWhiteAccent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    TradeTextField(
                        value = email,
                        onValueChange = { viewModel.formEmail.value = it },
                        label = "E-mail Address",
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = BrandMutedGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TradeTextField(
                        value = password,
                        onValueChange = { viewModel.formPassword.value = it },
                        label = "Password",
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = BrandMutedGray) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle visibility",
                                    tint = BrandMutedGray
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    TradeButton(
                        text = "Sign In",
                        onClick = { viewModel.handleLogin() },
                        isLoading = isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("New to TradeFlow?", color = BrandMutedGray, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Create Account",
                    color = BrandDeepPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        viewModel.navigateTo(AppScreen.SIGNUP)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Forgot Password?",
                color = BrandSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    viewModel.navigateTo(AppScreen.FORGOT_PASSWORD)
                }
            )
        }
    }
}

@Composable
fun SignupScreen(viewModel: TradeViewModel) {
    val name by viewModel.formName.collectAsState()
    val email by viewModel.formEmail.collectAsState()
    val phone by viewModel.formPhone.collectAsState()
    val password by viewModel.formPassword.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandDarkBackground, Color(0xFF070B14))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Text(
                "JOIN TRADEFLOW",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = BrandWhiteAccent,
                letterSpacing = 1.sp
            )
            Text(
                "Get real-time feedback on your metrics",
                fontSize = 12.sp,
                color = BrandMutedGray,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.dp, BrandCardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Registration Form",
                        color = BrandWhiteAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    TradeTextField(
                        value = name,
                        onValueChange = { viewModel.formName.value = it },
                        label = "Full Name",
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = BrandMutedGray) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TradeTextField(
                        value = email,
                        onValueChange = { viewModel.formEmail.value = it },
                        label = "E-mail Address",
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = BrandMutedGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TradeTextField(
                        value = phone,
                        onValueChange = { viewModel.formPhone.value = it },
                        label = "Phone Number (Optional)",
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone", tint = BrandMutedGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TradeTextField(
                        value = password,
                        onValueChange = { viewModel.formPassword.value = it },
                        label = "Create Password",
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = BrandMutedGray) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle validation Visibility",
                                    tint = BrandMutedGray
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    TradeButton(
                        text = "Sign Up",
                        onClick = { viewModel.handleSignup() },
                        isLoading = isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already registered?", color = BrandMutedGray, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Sign In",
                    color = BrandDeepPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        viewModel.navigateTo(AppScreen.LOGIN)
                    }
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(viewModel: TradeViewModel) {
    val email by viewModel.formEmail.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandDarkBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = "Security Keys",
            tint = BrandGold,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "RESET PASSKEY",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = BrandWhiteAccent
        )
        Text(
            "We will generate a verification code to access your terminal.",
            fontSize = 12.sp,
            color = BrandMutedGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp, start = 12.dp, end = 12.dp)
        )

        TradeTextField(
            value = email,
            onValueChange = { viewModel.formEmail.value = it },
            label = "Account Email",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = BrandMutedGray) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(24.dp))

        TradeButton(
            text = "Generate Reset Token",
            onClick = { viewModel.handleForgotPassword() },
            containerColor = BrandGold,
            contentColor = Color(0xFF0C101B),
            isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Go Back",
            color = BrandWhiteAccent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LOGIN) }
        )
    }
}

@Composable
fun ResetPasswordScreen(viewModel: TradeViewModel) {
    val email by viewModel.formEmail.collectAsState()
    val token by viewModel.formResetToken.collectAsState()
    val newPassword by viewModel.formPassword.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandDarkBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "SET NEW PASSWORD",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = BrandWhiteAccent
        )
        Text(
            "Complete fields to reconfigure your password.",
            fontSize = 12.sp,
            color = BrandMutedGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        TradeTextField(
            value = email,
            onValueChange = { viewModel.formEmail.value = it },
            label = "E-mail Address",
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = BrandMutedGray) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(12.dp))

        TradeTextField(
            value = token,
            onValueChange = { viewModel.formResetToken.value = it },
            label = "Verification Code (Emailed)",
            leadingIcon = { Icon(Icons.Default.Check, contentDescription = "Token", tint = BrandMutedGray) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        TradeTextField(
            value = newPassword,
            onValueChange = { viewModel.formPassword.value = it },
            label = "New Master Password",
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock", tint = BrandMutedGray) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(24.dp))

        TradeButton(
            text = "Reset Password & Connect",
            onClick = { viewModel.handleResetPassword() },
            isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Cancel Reset",
            color = BrandMutedGray,
            fontSize = 13.sp,
            modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LOGIN) }
        )
    }
}


// ==========================================
// 2. MAIN SYSTEM DASHBOARD
// ==========================================

@Composable
fun DashboardScreen(viewModel: TradeViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val trades by viewModel.userTrades.collectAsState()
    val simulatedPrices by viewModel.simulatedPriceOffsets.collectAsState()

    // Dynamically calculate profit sums
    val closedTrades = trades.filter { it.status == "CLOSED" }
    val openTrades = trades.filter { it.status == "OPEN" }

    // Aggregate values
    val baseBalance = user?.availableBalance ?: 50000.0
    val closedPnL = closedTrades.sumOf { it.profitLoss }

    // Live fluctuate calculation of positions based on offsets
    val simulatedPnL = openTrades.sumOf { ot ->
        val tickerOffset = simulatedPrices[ot.symbol] ?: 0.0
        if (ot.tradeType == "BUY") tickerOffset * ot.quantity
        else -tickerOffset * ot.quantity
    }

    val totalNetWorth = baseBalance + simulatedPnL
    val totalTrades = trades.size
    val winCount = closedTrades.count { it.profitLoss > 0.0 }
    val lossCount = closedTrades.count { it.profitLoss <= 0.0 }
    val winRate = if (totalTrades > 0) (winCount.toFloat() / totalTrades) * 100f else 0f

    val totalPnl = closedPnL + simulatedPnL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Ticker top dynamic alerts
        IndicesLiveTicker(simulatedPriceOffsets = simulatedPrices)

        Spacer(modifier = Modifier.height(12.dp))

        // Large Premium Portfolio Card (Refactored to Clean Minimalism style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(BrandDarkSurface, RoundedCornerShape(24.dp))
                .border(1.dp, BrandCardBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Total Equity",
                    color = BrandMutedGray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$${String.format("%,.2f", totalNetWorth)}",
                    color = BrandWhiteAccent,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Live Net Return", fontSize = 10.sp, color = BrandMutedGray, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (totalPnl >= 0.0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                contentDescription = "Trend direction",
                                tint = if (totalPnl >= 0.0) BrandDeepPrimary else BrandLossRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = (if (totalPnl >= 0.0) "+$" else "-$") + String.format("%.2f", Math.abs(totalPnl)),
                                color = if (totalPnl >= 0.0) BrandDeepPrimary else BrandLossRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("User Level Check", fontSize = 10.sp, color = BrandMutedGray, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = (user?.role ?: "User").uppercase(),
                            color = BrandDeepPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(BrandDeepPrimary.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Stats metrics cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatItemCard(
                title = "WIN RATE",
                value = String.format("%.1f%%", winRate),
                colorValue = if (winRate >= 50f) BrandDeepPrimary else BrandGold,
                modifier = Modifier.weight(1f)
            )
            StatItemCard(
                title = "LOG ENTRIES",
                value = "$totalTrades",
                colorValue = BrandWhiteAccent,
                modifier = Modifier.weight(1f)
            )
            StatItemCard(
                title = "LIVE CHECKS",
                value = "$${String.format("%.1f", simulatedPnL)}",
                colorValue = if (simulatedPnL >= 0.0) BrandDeepPrimary else BrandLossRed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Markets overview & alerts indicator
        Text(
            "HOT SEEDED CONTRACT FEED (LIVE DATA)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = BrandMutedGray,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        LazyColumn(
            modifier = Modifier
                .height(150.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            items(listOf("BTC/USD", "AAPL", "EUR/USD", "TSLA", "ETH/USD")) { ticker ->
                val offset = simulatedPrices[ticker] ?: 0.0
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                    border = BorderStroke(0.6.dp, BrandCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (offset >= 0.0) BrandDeepPrimary else BrandLossRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(ticker, color = BrandWhiteAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Fluctuation: " + (if (offset >= 0.0) "+$" else "-$") + String.format("%.2f", Math.abs(offset)),
                                fontSize = 11.sp,
                                color = if (offset >= 0.0) BrandDeepPrimary else BrandLossRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Recent Trades Log Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "RECENT RECORDED TRADES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = BrandMutedGray
            )

            Text(
                "Filter All List",
                color = BrandDeepPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { viewModel.navigateTab(MainTab.TRADES) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (trades.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Press '+' floating icon on TRADES view to seed items.", color = BrandMutedGray, fontSize = 12.sp)
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                for (trade in trades.take(3)) {
                    TradeItemRow(trade = trade, onClick = { viewModel.setSelectedTrade(trade) })
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun StatItemCard(
    title: String,
    value: String,
    colorValue: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
        border = BorderStroke(1.dp, BrandCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                color = BrandMutedGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = colorValue,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp
            )
        }
    }
}


// ==========================================
// 3. TRADES MODULE & ADD DIALOGS
// ==========================================

@Composable
fun TradesScreen(viewModel: TradeViewModel) {
    val trades by viewModel.userTrades.collectAsState()
    val search by viewModel.searchQuery.collectAsState()
    val assetFilter by viewModel.activeAssetFilter.collectAsState()
    val statusFilter by viewModel.activeStatusFilter.collectAsState()

    var showAddModal by remember { mutableStateOf(false) }

    // Floating UI filters and search execution
    val filteredTrades = trades.filter {
        val matchesSearch = it.symbol.contains(search, ignoreCase = true)
        val matchesAsset = assetFilter == "All" || it.assetCategory == assetFilter
        val matchesStatus = statusFilter == "All" || it.status == statusFilter
        matchesSearch && matchesAsset && matchesStatus
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar Top block
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TradeTextField(
                    value = search,
                    onValueChange = { viewModel.searchQuery.value = it },
                    label = "Search symbol (e.g. BTC/USD, AAPL)",
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = BrandMutedGray) }
                )
            }

            // Category filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Crypto", "Stock", "Forex").forEach { cat ->
                    val selected = assetFilter == cat
                    Card(
                        modifier = Modifier.clickable { viewModel.activeAssetFilter.value = cat },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BrandDeepPrimary else BrandDarkSurface
                        ),
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(0.6.dp, if (selected) BrandDeepPrimary else BrandCardBorder)
                    ) {
                        Text(
                            text = cat.uppercase(),
                            color = if (selected) Color(0xFF0C101B) else BrandWhiteAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Status filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "OPEN", "CLOSED").forEach { stat ->
                    val selected = statusFilter == stat
                    Card(
                        modifier = Modifier.clickable { viewModel.activeStatusFilter.value = stat },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BrandSecondary else BrandDarkSurface
                        ),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.6.dp, if (selected) BrandSecondary else BrandCardBorder)
                    ) {
                        Text(
                            text = stat,
                            color = if (selected) Color(0xFF0C101B) else BrandWhiteAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Divider(color = BrandCardBorder, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))

            // Trade items list
            if (filteredTrades.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty trades info",
                            tint = BrandMutedGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No recorded trade entries match filter.",
                            color = BrandMutedGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 70.dp)
                ) {
                    items(filteredTrades) { trade ->
                        TradeItemRow(trade = trade, onClick = { viewModel.setSelectedTrade(trade) })
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddModal = true },
            containerColor = BrandDeepPrimary,
            contentColor = Color(0xFF0C101B),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Trade Execution")
        }

        if (showAddModal) {
            AddTradeDialog(
                onDismiss = { showAddModal = false },
                onAdd = { symbol, type, cat, entry, exit, qty, notes, closed ->
                    viewModel.addManualTrade(symbol, type, cat, entry, exit, qty, notes, closed)
                }
            )
        }
    }
}

@Composable
fun TradeItemRow(trade: TradeItem, onClick: () -> Unit) {
    val pl = trade.profitLoss
    val directionText = if (trade.status == "OPEN") "OPEN" else if (pl >= 0.0) "PROFIT" else "LOSS"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
        border = BorderStroke(1.dp, BrandCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        trade.symbol,
                        color = BrandWhiteAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = trade.assetCategory,
                        color = BrandMutedGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .background(BrandDarkSurfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = trade.tradeType,
                        color = if (trade.tradeType == "BUY") BrandDeepPrimary else BrandGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Qty: ${trade.quantity}",
                        color = BrandMutedGray,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Entry: $${trade.entryPrice}",
                        color = BrandMutedGray,
                        fontSize = 11.sp
                    )
                }
            }

            // Profit / Status indicators on RHS
            Column(horizontalAlignment = Alignment.End) {
                if (trade.status == "OPEN") {
                    Text(
                        "OPEN POSITION",
                        color = BrandSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .background(BrandSecondary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                } else {
                    Text(
                        text = (if (pl >= 0.0) "+$" else "-$") + String.format("%.2f", Math.abs(pl)),
                        color = if (pl >= 0) BrandDeepPrimary else BrandLossRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = directionText,
                        color = if (pl >= 0) BrandDeepPrimary.copy(alpha = 0.8f) else BrandLossRed.copy(alpha = 0.8f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Dialog screen component to Add Custom Trade Item
@Composable
fun AddTradeDialog(
    onDismiss: () -> Unit,
    onAdd: (symbol: String, type: String, cat: String, entry: Double, exit: Double, qty: Double, notes: String, closed: Boolean) -> Unit
) {
    var symbol by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("BUY") }
    var assetCategory by remember { mutableStateOf("Crypto") }
    var entryPrice by remember { mutableStateOf("") }
    var exitPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isClosed by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.2.dp, BrandDeepPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "LOG TRANSACTION",
                    color = BrandWhiteAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Quick selector for Trade Direction Type
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("BUY", "SELL").forEach { dir ->
                        val selected = selectedType == dir
                        Button(
                            onClick = { selectedType = dir },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) BrandDeepPrimary else BrandDarkSurfaceVariant,
                                contentColor = if (selected) Color(0xFF0C101B) else BrandWhiteAccent
                            )
                        ) {
                            Text(dir, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector for Category
                Text("ASSET CLASS", color = BrandMutedGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Crypto", "Stock", "Forex").forEach { cat ->
                        val selected = assetCategory == cat
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { assetCategory = cat },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) BrandSecondary else BrandDarkSurfaceVariant
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                cat,
                                color = if (selected) Color(0xFF0C101B) else BrandWhiteAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TradeTextField(value = symbol, onValueChange = { symbol = it }, label = "Instrument Symbol (e.g. BTC/USD, AAPL)")

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TradeTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = "Size/Qty",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    TradeTextField(
                        value = entryPrice,
                        onValueChange = { entryPrice = it },
                        label = "Entry Price",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Toggle for Position Status (OPEN or CLOSED)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isClosed,
                        onCheckedChange = { isClosed = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BrandDeepPrimary,
                            checkedTrackColor = BrandDeepPrimary.copy(alpha = 0.4f)
                        )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        if (isClosed) "CLOSED OUT TRANSACTION" else "KEEP AS OPEN POSITION",
                        color = BrandWhiteAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isClosed) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TradeTextField(
                        value = exitPrice,
                        onValueChange = { exitPrice = it },
                        label = "Exit/Price Limit Close",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                TradeTextField(value = notes, onValueChange = { notes = it }, label = "Trade Rationale Notes (Optional)")

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandWhiteAccent)
                    ) {
                        Text("CANCEL")
                    }

                    TradeButton(
                        text = "SAVE ENTRY",
                        onClick = {
                            val entD = entryPrice.toDoubleOrNull() ?: 0.0
                            val extD = exitPrice.toDoubleOrNull() ?: 0.0
                            val qtyD = quantity.toDoubleOrNull() ?: 0.0
                            onAdd(symbol, selectedType, assetCategory, entD, extD, qtyD, notes, isClosed)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


// ==========================================
// 4. ANALYTICS MANAGEMENT MODULE
// ==========================================

@Composable
fun AnalyticsScreen(viewModel: TradeViewModel) {
    val trades by viewModel.userTrades.collectAsState()
    val snapshots by viewModel.userEquityHistory.collectAsState()

    val closedTrades = trades.filter { it.status == "CLOSED" }

    // Chart preparations
    val dataPoints = snapshots.map { it.totalEquity }
    val labels = snapshots.map { it.dateString }

    val wins = closedTrades.count { it.profitLoss > 0.0 }
    val losses = closedTrades.count { it.profitLoss <= 0.0 }

    // Rationale calculations
    val totalPL = closedTrades.sumOf { it.profitLoss }
    val averagePL = if (closedTrades.isNotEmpty()) totalPL / closedTrades.size else 0.0

    val maxProfit = closedTrades.maxOfOrNull { it.profitLoss } ?: 0.0
    val maxLoss = closedTrades.minOfOrNull { it.profitLoss } ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Core Curve Graph
        Text(
            "EQUITY RETROSPECTIVE CURVE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = BrandMutedGray,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        EquityLineChart(
            dataPoints = dataPoints,
            labels = labels,
            modifier = Modifier.height(250.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Ratio distributions widget
        WinLossGauge(winCount = wins, lossCount = losses)

        Spacer(modifier = Modifier.height(24.dp))

        // Strategy Breakdown Metrics
        Text(
            "METRIC RATIO CALCULATOR",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = BrandMutedGray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.dp, BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                MetricSummaryRow("Average Execution Profit", "$${String.format("%,.2f", averagePL)}")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                MetricSummaryRow("Lush Single Return Max", "$${String.format("%,.2f", maxProfit)}", valueColor = BrandDeepPrimary)
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                MetricSummaryRow("Critical Drawdown Stop", "$${String.format("%,.2f", maxLoss)}", valueColor = BrandLossRed)
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                MetricSummaryRow("Sharpe Trading Index", if (wins > losses) "1.84 (High Yield)" else "1.10 (Moderate Value)", valueColor = BrandGold)
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                MetricSummaryRow("Profit Risk Factor", if (totalPL >= 0) "Optimal Accumulator" else "Risk Outbound", valueColor = BrandSecondary)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MetricSummaryRow(label: String, value: String, valueColor: Color = BrandWhiteAccent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = BrandMutedGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}


// ==========================================
// 5. NOTIFICATIONS ALERT SCREEN
// ==========================================

@Composable
fun NotificationsScreen(viewModel: TradeViewModel) {
    val alerts by viewModel.userNotifications.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                "Clear Out History",
                color = BrandMutedGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    // Fast purge logs
                    alerts.forEach { viewModel.deleteNotification(it.id) }
                    viewModel.showToast("All security logs cleared.")
                }
            )
        }

        Divider(color = BrandCardBorder)

        if (alerts.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = "No notifications",
                        tint = BrandMutedGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your notification tray is clean.", color = BrandMutedGray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 70.dp, top = 8.dp)
            ) {
                items(alerts) { nt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { viewModel.markNotificationRead(nt.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (nt.isRead) BrandDarkSurface.copy(alpha = 0.5f) else BrandDarkSurface
                        ),
                        border = BorderStroke(if (nt.isRead) 0.5.dp else 1.dp, if (nt.isRead) BrandCardBorder else BrandDeepPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        when (nt.type) {
                                            "PROFIT" -> BrandDeepPrimary.copy(alpha = 0.12f)
                                            "ALERT" -> BrandLossRed.copy(alpha = 0.12f)
                                            "SYSTEM" -> BrandGold.copy(alpha = 0.12f)
                                            else -> BrandSecondary.copy(alpha = 0.12f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (nt.type) {
                                        "PROFIT" -> Icons.Default.TrendingUp
                                        "ALERT" -> Icons.Default.Warning
                                        "SYSTEM" -> Icons.Default.Security
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = "Alert type",
                                    tint = when (nt.type) {
                                        "PROFIT" -> BrandDeepPrimary
                                        "ALERT" -> BrandLossRed
                                        "SYSTEM" -> BrandGold
                                        else -> BrandSecondary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = nt.title,
                                        color = if (nt.isRead) BrandMutedGray else BrandWhiteAccent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!nt.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(BrandDeepPrimary, CircleShape)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = nt.message,
                                    color = BrandMutedGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }

                            IconButton(
                                onClick = { viewModel.deleteNotification(nt.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete notification",
                                    tint = BrandLossRed.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 6. PROFILE / MASTER SETTINGS MENU
// ==========================================

@Composable
fun ProfileScreen(viewModel: TradeViewModel) {
    val user by viewModel.currentUser.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large Avatar Badge
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(BrandDeepPrimary.copy(alpha = 0.15f), CircleShape)
                .border(2.dp, BrandDeepPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (user?.name?.take(2) ?: "P").uppercase(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = BrandDeepPrimary,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = user?.name ?: "Anonymous Trader",
            color = BrandWhiteAccent,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = user?.email ?: "account@tradeflow.com",
            color = BrandMutedGray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Balance adjustment widget & Details Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.dp, BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "ACCOUNT ATTRIBUTES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = BrandMutedGray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ProfilePropertyRow("Phone Identifier", user?.phone?.ifBlank { "Not provided" } ?: "Not provided")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Client Clearance Level", user?.role ?: "User")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Base Initial Funding", "$${String.format("%,.2f", user?.initialBalance ?: 50000.0)}")

                Spacer(modifier = Modifier.height(18.dp))

                TradeButton(
                    text = "EDIT PROFILE ATTRIBUTES",
                    onClick = { showEditProfileDialog = true },
                    containerColor = BrandSecondary,
                    contentColor = Color(0xFF0C101B)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Master Passwords configuration Block
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.dp, BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "SECURITY MASTER RESET",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = BrandMutedGray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                TradeTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = "Old Master Password",
                    visualTransformation = PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(10.dp))

                TradeTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = "Create New Master Pass",
                    visualTransformation = PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.updateSecurityPassword(oldPassword, newPassword)
                        oldPassword = ""
                        newPassword = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandDarkSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("SYNCHRONIZE SECURITY CODES", color = BrandGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Administrative Access Portal Trigger
        if (user?.role == "Admin") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.2.dp, BrandGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.ADMIN_SCREEN) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Area", tint = BrandGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("ADMIN AUDIT PORTAL", color = BrandGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Click to govern users and broadcast bulletin reports.", color = BrandMutedGray, fontSize = 11.sp)
                        }
                    }
                    Icon(Icons.Default.ArrowForward, contentDescription = "Enter portal", tint = BrandGold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Logout exit button
        TradeButton(
            text = "LOGOUT SYSTEM CONFIGURATION",
            onClick = { viewModel.handleLogOut() },
            containerColor = BrandLossRed,
            contentColor = Color.White
        )

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Modal dialog to update profile attributes
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(user?.name ?: "") }
        var tempPhone by remember { mutableStateOf(user?.phone ?: "") }
        var tempBalance by remember { mutableStateOf(user?.availableBalance?.toString() ?: "50000.0") }

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.2.dp, BrandSecondary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("MODIFY PROFILE DETAILS", color = BrandWhiteAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    TradeTextField(value = tempName, onValueChange = { tempName = it }, label = "Full Name Holder")
                    Spacer(modifier = Modifier.height(10.dp))
                    TradeTextField(value = tempPhone, onValueChange = { tempPhone = it }, label = "Secure Phone Call Identifier")
                    Spacer(modifier = Modifier.height(10.dp))
                    TradeTextField(value = tempBalance, onValueChange = { tempBalance = it }, label = "Adjust Margin Balance ($)")

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showEditProfileDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("CANCEL", color = BrandWhiteAccent)
                        }
                        TradeButton(
                            text = "APPLY CHANGELOG",
                            onClick = {
                                viewModel.updateProfileInfo(tempName, tempPhone, tempBalance.toDoubleOrNull() ?: 50000.0)
                                showEditProfileDialog = false
                            },
                            containerColor = BrandSecondary,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePropertyRow(label: String, valItem: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = BrandMutedGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(valItem, color = BrandWhiteAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}


// ==========================================
// 7. ADMINISTRATIVE ACCESS PORTAL
// ==========================================

@Composable
fun AdminPortalScreen(viewModel: TradeViewModel) {
    val users by viewModel.systemUsers.collectAsState()
    val trades by viewModel.systemAllTrades.collectAsState()

    var reportTitle by remember { mutableStateOf("") }
    var reportBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Platform overview stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.2.dp, BrandGold)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL USERS REGISTERED", fontSize = 9.sp, fontWeight = FontWeight.Black, color = BrandMutedGray)
                    Text("${users.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandGold)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.dp, BrandCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL GLOBAL TRADES LOGGED", fontSize = 9.sp, fontWeight = FontWeight.Black, color = BrandMutedGray)
                    Text("${trades.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Newsletter bullet emitter
        Text(
            "ISSUE BULLETIN GLOBAL MASS NEWSLETTER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = BrandMutedGray,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.dp, BrandCardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                TradeTextField(value = reportTitle, onValueChange = { reportTitle = it }, label = "Newsletter Heading Title")
                Spacer(modifier = Modifier.height(10.dp))
                TradeTextField(value = reportBody, onValueChange = { reportBody = it }, label = "Newsletter message content block", singleLine = false)
                Spacer(modifier = Modifier.height(14.dp))
                TradeButton(
                    text = "EMIT NEWSLETTER BROADCAST",
                    onClick = {
                        viewModel.createSystemReport(reportTitle, reportBody)
                        reportTitle = ""
                        reportBody = ""
                    },
                    containerColor = BrandGold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Governed Database User list
        Text(
            "UNDERLYING USERS REGISTRY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = BrandMutedGray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            users.forEach { ur ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                    border = BorderStroke(0.6.dp, BrandCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(ur.name, color = BrandWhiteAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = ur.role.uppercase(),
                                    color = if (ur.role == "Admin") BrandGold else BrandMutedGray,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(ur.email, color = BrandMutedGray, fontSize = 11.sp)
                            Text("Liquidity Account: $${String.format("%.2f", ur.availableBalance)}", color = BrandSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Remove database user
                        if (ur.email != "admin@tradeflow.com") {
                            IconButton(onClick = { viewModel.removeUserByAdmin(ur) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Purge Account", tint = BrandLossRed)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}


// ==========================================
// 8. RECORD DETAILS VIEW
// ==========================================

@Composable
fun TradeDetailsScreen(viewModel: TradeViewModel) {
    val trade by viewModel.selectedTrade.collectAsState()

    if (trade == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No trade selected.", color = BrandWhiteAccent)
        }
        return
    }

    val tr = trade!!
    val pl = tr.profitLoss

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandDarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Top Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppScreen.MAIN) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = BrandWhiteAccent)
            }
            Text("CONTRACT DETAILS", color = BrandMutedGray, fontSize = 12.sp, fontWeight = FontWeight.Black)
            Box(modifier = Modifier.size(48.dp)) // Equalizer
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large Symbol Card Header
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.5.dp, if (pl >= 0 && tr.status != "OPEN") BrandDeepPrimary else BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    tr.symbol,
                    color = BrandWhiteAccent,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = tr.assetCategory.uppercase(),
                    color = BrandSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (tr.status == "OPEN") {
                    Text(
                        "OPEN CONTRACT",
                        color = Color(0xFF0C101B),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .background(BrandSecondary, RoundedCornerShape(30.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                } else {
                    val colorSet = if (pl >= 0.0) BrandDeepPrimary else BrandLossRed
                    Text(
                        text = (if (pl >= 0.0) "+$" else "-$") + String.format("%.2f", Math.abs(pl)),
                        color = colorSet,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "CLOSED MARGIN RETURN P&L",
                        color = BrandMutedGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Metrics Table
        Text("AUDIT PROPERTIES", fontSize = 11.sp, fontWeight = FontWeight.Black, color = BrandMutedGray, modifier = Modifier.padding(bottom = 8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
            border = BorderStroke(1.dp, BrandCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfilePropertyRow("Buy / Sell Direction", tr.tradeType)
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Contract Price Entry", "$${tr.entryPrice}")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Contract Price Close", if (tr.status == "OPEN") "Currently Fluctuating" else "$${tr.exitPrice}")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Accumulated Volume Size", "${tr.quantity}")
                Divider(color = BrandCardBorder, modifier = Modifier.padding(vertical = 10.dp))
                ProfilePropertyRow("Time execution initiated", java.text.SimpleDateFormat("MMM dd, yyyy HH:mm").format(java.util.Date(tr.timestamp)))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Notes description block
        if (tr.notes.isNotBlank()) {
            Text("TRANSACTION NOTES", fontSize = 11.sp, fontWeight = FontWeight.Black, color = BrandMutedGray, modifier = Modifier.padding(bottom = 8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandDarkSurface),
                border = BorderStroke(1.dp, BrandCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tr.notes,
                    color = BrandWhiteAccent,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Deletion access controller button
        TradeButton(
            text = "DELETE ARCHIVE FROM BLACKBOOK",
            onClick = { viewModel.removeTrade(tr) },
            containerColor = BrandLossRed,
            contentColor = Color.White
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}
