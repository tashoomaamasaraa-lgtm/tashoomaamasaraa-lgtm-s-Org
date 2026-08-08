package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChickenItem
import com.example.data.OrderEntity

@Composable
fun AdminScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()

    if (!isAdminUnlocked) {
        AdminLockScreen(viewModel = viewModel, language = language, modifier = modifier)
    } else {
        AdminPortalContent(viewModel = viewModel, language = language, modifier = modifier)
    }
}

@Composable
fun AdminLockScreen(
    viewModel: FarmViewModel,
    language: Language,
    modifier: Modifier = Modifier
) {
    val password1 by viewModel.adminPassword1.collectAsState()
    val password2 by viewModel.adminPassword2.collectAsState()
    val errorKey by viewModel.adminError.collectAsState()
    var passwordVisible1 by remember { mutableStateOf(false) }
    var passwordVisible2 by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_lock_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = Localization.getText("admin_login_title", language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = Localization.getText("admin_login_desc", language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = password1,
                    onValueChange = { viewModel.setAdminPassword1(it) },
                    label = { Text(Localization.getText("admin_password_1_label", language)) },
                    visualTransformation = if (passwordVisible1) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val icon = if (passwordVisible1) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        val description = if (passwordVisible1) "Hide password" else "Show password"
                        IconButton(onClick = { passwordVisible1 = !passwordVisible1 }) {
                            Icon(imageVector = icon, contentDescription = description)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input_1")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password2,
                    onValueChange = { viewModel.setAdminPassword2(it) },
                    label = { Text(Localization.getText("admin_password_2_label", language)) },
                    visualTransformation = if (passwordVisible2) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val icon = if (passwordVisible2) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        val description = if (passwordVisible2) "Hide password" else "Show password"
                        IconButton(onClick = { passwordVisible2 = !passwordVisible2 }) {
                            Icon(imageVector = icon, contentDescription = description)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input_2")
                )

                if (errorKey != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = Localization.getText(errorKey!!, language),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.tryUnlockAdmin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_unlock_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Localization.getText("admin_login_btn", language),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminPortalContent(
    viewModel: FarmViewModel,
    language: Language,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val catalogItems by viewModel.catalogItems.collectAsState()
    val batches by viewModel.activeBatches.collectAsState()
    val currency by viewModel.currency.collectAsState()

    // Calculate admin statistics
    val approvedOrders = orders.filter { it.paymentStatus == "approved" }
    val totalRevenue = approvedOrders.sumOf { it.totalAmount }
    val pendingCount = orders.count { it.paymentStatus == "pending" }
    val activeBirdsCount = batches.sumOf { it.count - it.totalMortality }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Admin Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = Localization.getText("admin_dashboard", language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Control Center (Unlocked)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = { viewModel.lockAdmin() },
                modifier = Modifier
                    .testTag("admin_lock_button_panel")
                    .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock Panel",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // KPI statistics grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = Localization.getText("admin_total_revenue", language),
                value = "$totalRevenue $currency",
                color = Color(0xFF2E7D32),
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Live Flock",
                value = "$activeBirdsCount",
                color = Color(0xFF0288D1),
                icon = Icons.Default.Pets,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = Localization.getText("admin_pending_orders", language),
                value = "$pendingCount",
                color = if (pendingCount > 0) Color(0xFFEF6C00) else Color(0xFF757575),
                icon = Icons.Default.NotificationsActive,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Toggle sections in Admin Portal (using tabs inside)
        var selectedAdminSubTab by remember { mutableStateOf(0) } // 0 = Orders, 1 = Pricing, 2 = Web Console
        TabRow(
            selectedTabIndex = selectedAdminSubTab,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)),
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Tab(
                selected = selectedAdminSubTab == 0,
                onClick = { selectedAdminSubTab = 0 },
                modifier = Modifier.testTag("admin_sub_tab_orders")
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = Localization.getText("order_list_title", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Tab(
                selected = selectedAdminSubTab == 1,
                onClick = { selectedAdminSubTab = 1 },
                modifier = Modifier.testTag("admin_sub_tab_pricing")
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = Localization.getText("inventory_title", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Tab(
                selected = selectedAdminSubTab == 2,
                onClick = { selectedAdminSubTab = 2 },
                modifier = Modifier.testTag("admin_sub_tab_web_console")
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = Localization.getText("admin_tab_web", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedAdminSubTab) {
            0 -> {
                // Orders section
                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No orders received yet.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orders) { order ->
                            AdminOrderCard(
                                order = order,
                                language = language,
                                currency = currency,
                                onApprove = { viewModel.approveOrderPayment(order.id) },
                                onReject = { viewModel.rejectOrderPayment(order.id) },
                                onDelete = { viewModel.removeOrder(order.id) }
                            )
                        }
                    }
                }
            }
            1 -> {
                val customProductNames by viewModel.customProductNames.collectAsState()
                // Inventory Pricing section
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(catalogItems) { item ->
                        AdminInventoryCard(
                            item = item,
                            language = language,
                            currency = currency,
                            customProductNames = customProductNames,
                            onUpdate = { newName, newPrice, newStock ->
                                viewModel.updateCatalogItem(item.id, newPrice, newStock)
                                viewModel.updateCustomProductName(item.id, newName)
                            }
                        )
                    }
                }
            }
            2 -> {
                // Remote Admin Web Console section
                val context = androidx.compose.ui.platform.LocalContext.current
                val cloudSyncRoomId by viewModel.cloudSyncRoomId.collectAsState()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = Localization.getText("web_console_title", language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = Localization.getText("web_console_desc", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Room ID Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Your Room ID",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = cloudSyncRoomId,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Button(
                                onClick = {
                                    val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clipData = android.content.ClipData.newPlainText("Room ID", cloudSyncRoomId)
                                    clipboardManager.setPrimaryClip(clipData)
                                    android.widget.Toast.makeText(context, Localization.getText("web_console_copied", language), android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy ID",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Instructions
                    Text(
                        text = Localization.getText("web_console_instructions", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = { shareAdminPortalHtml(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Web Console File"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.getText("web_console_share_btn", language),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

fun shareAdminPortalHtml(context: android.content.Context) {
    try {
        val assetManager = context.assets
        val inputStream = assetManager.open("admin_portal.html")
        val cacheFile = java.io.File(context.cacheDir, "admin_portal.html")
        val outputStream = java.io.FileOutputStream(cacheFile)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }

        val fileUri: android.net.Uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "com.example.fileprovider",
            cacheFile
        )

        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(android.content.Intent.EXTRA_STREAM, fileUri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Admin Web Console File"))
    } catch (e: Exception) {
        e.printStackTrace()
        android.widget.Toast.makeText(context, "Error sharing portal file: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}

@Composable
fun AdminOrderCard(
    order: OrderEntity,
    language: Language,
    currency: String,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_card_${order.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Title & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID: ${order.id}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                val (badgeColor, textColor, statusText) = when (order.paymentStatus) {
                    "approved" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Localization.getText("status_approved", language))
                    "rejected" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), Localization.getText("status_rejected", language))
                    else -> Triple(Color(0xFFFFF3E0), Color(0xFFEF6C00), Localization.getText("status_pending", language))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(badgeColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusText,
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("admin_delete_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove Order",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Customer details
            Text(
                text = "${order.customerName} (${order.customerPhone})",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = "Address: ${order.deliveryAddress}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(4.dp))

            // Order items
            Text(
                text = order.itemsDescription,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Payment method & TXN
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val payMethodLabel = when (order.paymentMethod) {
                        "telebirr" -> "Telebirr"
                        "cbe_birr" -> "CBE Birr"
                        else -> "Cash on Delivery"
                    }
                    Text(
                        text = "Method: $payMethodLabel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (order.paymentMethod != "cash_on_delivery") {
                        Text(
                            text = "TXN ID: ${order.transactionId}",
                            fontSize = 11.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Text(
                    text = "${order.totalAmount} $currency",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Pending Actions
            if (order.paymentStatus == "pending") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("admin_approve_${order.id}"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = Localization.getText("approve_payment", language), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onReject,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("admin_reject_${order.id}"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = Localization.getText("reject_payment", language), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInventoryCard(
    item: ChickenItem,
    language: Language,
    currency: String,
    customProductNames: Map<String, String>,
    onUpdate: (String, Double, Int) -> Unit
) {
    val initialName = customProductNames[item.id] ?: Localization.getText(item.breedKey, language)
    var nameStr by remember(item.id, initialName) { mutableStateOf(initialName) }
    var priceStr by remember(item.price) { mutableStateOf(item.price.toString()) }
    var stockStr by remember(item.stockQuantity) { mutableStateOf(item.stockQuantity.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            OutlinedTextField(
                value = nameStr,
                onValueChange = { nameStr = it },
                label = { Text("Product Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input_${item.id}"),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price input
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("price_input_${item.id}"),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
                )

                // Stock input
                OutlinedTextField(
                    value = stockStr,
                    onValueChange = { stockStr = it },
                    label = { Text("Stock Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("stock_input_${item.id}"),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp)
                )

                // Update icon button
                IconButton(
                    onClick = {
                        val p = priceStr.toDoubleOrNull() ?: item.price
                        val s = stockStr.toIntOrNull() ?: item.stockQuantity
                        onUpdate(nameStr, p, s)
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .size(48.dp)
                        .testTag("save_inventory_${item.id}")
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save", tint = Color.White)
                }
            }
        }
    }
}
