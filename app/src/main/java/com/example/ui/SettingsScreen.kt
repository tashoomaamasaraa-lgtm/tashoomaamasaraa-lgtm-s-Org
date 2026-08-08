package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.currentLanguage.collectAsState()
    val isUnlocked by viewModel.isSettingsUnlocked.collectAsState()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsState()

    if (!isUnlocked && !isAdminUnlocked) {
        SettingsLockScreen(viewModel = viewModel, language = language, modifier = modifier)
    } else {
        SettingsContent(viewModel = viewModel, language = language, modifier = modifier)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsLockScreen(
    viewModel: FarmViewModel,
    language: Language,
    modifier: Modifier = Modifier
) {
    val password1 by viewModel.settingsPassword1.collectAsState()
    val password2 by viewModel.settingsPassword2.collectAsState()
    val errorKey by viewModel.settingsError.collectAsState()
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
                .testTag("settings_lock_card"),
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
                    text = Localization.getText("settings_login_title", language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = Localization.getText("settings_login_desc", language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = password1,
                    onValueChange = { viewModel.setSettingsPassword1(it) },
                    label = { Text(Localization.getText("admin_password_1_label", language)) },
                    visualTransformation = if (passwordVisible1) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val image = if (passwordVisible1)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff

                        val description = if (passwordVisible1) "Hide password" else "Show password"

                        IconButton(onClick = { passwordVisible1 = !passwordVisible1 }) {
                            Icon(imageVector = image, contentDescription = description)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_password_input_1")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password2,
                    onValueChange = { viewModel.setSettingsPassword2(it) },
                    label = { Text(Localization.getText("admin_password_2_label", language)) },
                    visualTransformation = if (passwordVisible2) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    trailingIcon = {
                        val image = if (passwordVisible2)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff

                        val description = if (passwordVisible2) "Hide password" else "Show password"

                        IconButton(onClick = { passwordVisible2 = !passwordVisible2 }) {
                            Icon(imageVector = image, contentDescription = description)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_password_input_2")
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
                    onClick = { viewModel.tryUnlockSettings() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_unlock_button"),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    viewModel: FarmViewModel,
    language: Language,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Load initial values from view model
    val systemPasscodeState by viewModel.systemPasscode.collectAsState()
    val currencyState by viewModel.currency.collectAsState()
    val deliveryFeeState by viewModel.deliveryFee.collectAsState()
    val mortalityThresholdState by viewModel.mortalityThreshold.collectAsState()
    val autoApprovePaymentsState by viewModel.autoApprovePayments.collectAsState()
    val telebirrMerchantIdState by viewModel.telebirrMerchantId.collectAsState()
    val cbeAccountNumberState by viewModel.cbeAccountNumber.collectAsState()

    // Local screen states for edits
    var passcode by remember(systemPasscodeState) { mutableStateOf(systemPasscodeState) }
    var passcodeVisible by remember { mutableStateOf(false) }
    var currency by remember(currencyState) { mutableStateOf(currencyState) }
    var deliveryFeeStr by remember(deliveryFeeState) { mutableStateOf(deliveryFeeState.toString()) }
    var mortalityThreshold by remember(mortalityThresholdState) { mutableStateOf(mortalityThresholdState.toFloat()) }
    var autoApprove by remember(autoApprovePaymentsState) { mutableStateOf(autoApprovePaymentsState) }
    var telebirrId by remember(telebirrMerchantIdState) { mutableStateOf(telebirrMerchantIdState) }
    var cbeAcc by remember(cbeAccountNumberState) { mutableStateOf(cbeAccountNumberState) }

    var showResetDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var backupText by remember { mutableStateOf("") }

    // Cloud Sync States
    val isSyncEnabledState by viewModel.isCloudSyncEnabled.collectAsState()
    val syncRoleState by viewModel.cloudSyncRole.collectAsState()
    val syncRoomIdState by viewModel.cloudSyncRoomId.collectAsState()
    val syncUrlState by viewModel.cloudSyncUrl.collectAsState()
    val syncApiKeyState by viewModel.cloudSyncApiKey.collectAsState()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsState()

    var isSyncEnabled by remember(isSyncEnabledState) { mutableStateOf(isSyncEnabledState) }
    var syncRole by remember(syncRoleState) { mutableStateOf(syncRoleState) }
    var syncRoomId by remember(syncRoomIdState) { mutableStateOf(syncRoomIdState) }
    var syncUrl by remember(syncUrlState) { mutableStateOf(syncUrlState) }
    var syncApiKey by remember(syncApiKeyState) { mutableStateOf(syncApiKeyState) }

    val isCustomerOnlyState by viewModel.isCustomerOnlyMode.collectAsState()
    var isCustomerOnly by remember(isCustomerOnlyState) { mutableStateOf(isCustomerOnlyState) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = Localization.getText("setting_title", language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // Logout / Lock Button
            IconButton(
                onClick = { viewModel.lockSettings() },
                modifier = Modifier.testTag("lock_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock settings",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        // Section 1: Marketplace & Currency settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Marketplace Configuration",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Currency Symbol Input
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it },
                    label = { Text(Localization.getText("setting_currency", language)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("setting_currency_input"),
                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) }
                )

                // Delivery Fee Input
                OutlinedTextField(
                    value = deliveryFeeStr,
                    onValueChange = { deliveryFeeStr = it },
                    label = { Text(Localization.getText("setting_delivery", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("setting_delivery_input"),
                    leadingIcon = { Icon(Icons.Default.LocalShipping, contentDescription = null) }
                )
            }
        }

        // Section 3: Farm Parameters & Security
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Farm & Security Controls",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Mortality Threshold Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = Localization.getText("setting_threshold", language),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${mortalityThreshold.toInt()}%",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp
                        )
                    }
                    Slider(
                        value = mortalityThreshold,
                        onValueChange = { mortalityThreshold = it },
                        valueRange = 1f..30f,
                        steps = 29,
                        modifier = Modifier.testTag("setting_threshold_slider")
                    )
                }

                // Admin passcode
                OutlinedTextField(
                    value = passcode,
                    onValueChange = { passcode = it },
                    label = { Text(Localization.getText("setting_passcode", language)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passcodeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        val image = if (passcodeVisible)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff

                        val description = if (passcodeVisible) "Hide passcode" else "Show passcode"

                        IconButton(onClick = { passcodeVisible = !passcodeVisible }) {
                            Icon(imageVector = image, contentDescription = description)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("setting_passcode_input"),
                    leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section 4: Data Backup & Sharing
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Localization.getText("backup_restore_title", language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Export your entire egg farm database (orders, batches, settings) to share with another phone, or import a shared backup text to restore all data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Export Backup
                    Button(
                        onClick = {
                            viewModel.exportBackupData(context)
                        },
                        modifier = Modifier.weight(1f).height(45.dp).testTag("export_backup_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = Localization.getText("backup_data", language), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    // Import Backup
                    Button(
                        onClick = {
                            showImportDialog = true
                        },
                        modifier = Modifier.weight(1f).height(45.dp).testTag("import_backup_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = Localization.getText("restore_data", language), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                // Share App Link Button
                Button(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Download Armon Egg Farm App! Manage batches, track orders, and monitor your poultry farm on any phone.")
                            type = "text/plain"
                        }
                        val chooser = Intent.createChooser(shareIntent, "Share Armon Egg Farm App")
                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(chooser)
                    },
                    modifier = Modifier.fillMaxWidth().height(45.dp).testTag("share_app_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = Localization.getText("share_app", language), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section 5: Remote Admin & Cloud Sync
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Localization.getText("cloud_sync_title", language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = Localization.getText("cloud_sync_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = isSyncEnabled,
                        onCheckedChange = {
                            isSyncEnabled = it
                            viewModel.setCloudSyncEnabled(it)
                        },
                        modifier = Modifier.testTag("cloud_sync_switch")
                    )
                }

                if (isSyncEnabled) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                    // Sync Room Name/ID
                    Text(
                        text = Localization.getText("room_id", language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = syncRoomId,
                        onValueChange = {
                            syncRoomId = it
                            viewModel.setCloudSyncRoomId(it)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("sync_room_id_input"),
                        placeholder = { Text("e.g. armon_main_branch") },
                        supportingText = { Text(Localization.getText("room_id_desc", language)) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Cloud Sync Base URL / Supabase REST URL
                    Text(
                        text = "Cloud Sync Endpoint URL",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = syncUrl,
                        onValueChange = {
                            syncUrl = it
                            viewModel.setCloudSyncUrl(it)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("sync_url_input"),
                        placeholder = { Text("https://jxyqsmoicvagjfkyqnbs.supabase.co/rest/v1/") },
                        supportingText = { Text("Supabase REST API or key-value endpoint for cross-device sync.") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Cloud Sync API Key / Supabase Anon Key
                    Text(
                        text = "Supabase API Key (Optional)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = syncApiKey,
                        onValueChange = {
                            syncApiKey = it
                            viewModel.setCloudSyncApiKey(it)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("sync_api_key_input"),
                        placeholder = { Text("Enter Supabase anon / service key if required") },
                        supportingText = { Text("Passes apikey and Authorization Bearer header to your backend.") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Role selection (Admin or Customer)
                    Text(
                        text = Localization.getText("sync_role", language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Admin Role Button
                        FilterChip(
                            selected = syncRole == "admin",
                            onClick = {
                                syncRole = "admin"
                                viewModel.setCloudSyncRole("admin")
                            },
                            label = { Text(Localization.getText("role_admin", language)) },
                            modifier = Modifier.weight(1f).testTag("role_admin_chip")
                        )

                        // Customer Role Button
                        FilterChip(
                            selected = syncRole == "customer",
                            onClick = {
                                syncRole = "customer"
                                viewModel.setCloudSyncRole("customer")
                            },
                            label = { Text(Localization.getText("role_customer", language)) },
                            modifier = Modifier.weight(1f).testTag("role_customer_chip")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                    // Operational Actions based on role
                    if (syncRole == "admin") {
                        // Admin actions: Push prices, pull orders
                        Text(
                            text = "Admin Control Actions",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Action 1: Push configurations
                        Button(
                            onClick = {
                                viewModel.pushConfigToCloud { success ->
                                    val msg = if (success) "sync_success" else "sync_failed"
                                    Toast.makeText(context, Localization.getText(msg, language), Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !isCloudSyncing,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("push_config_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            if (isCloudSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(Localization.getText("push_config", language), fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = Localization.getText("push_config_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Action 2: Fetch Orders
                        Button(
                            onClick = {
                                viewModel.pullRemoteOrders { success ->
                                    val msg = if (success) "sync_success" else "sync_failed"
                                    Toast.makeText(context, Localization.getText(msg, language), Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !isCloudSyncing,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("fetch_orders_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            if (isCloudSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onSecondary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(Localization.getText("fetch_orders", language), fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = Localization.getText("fetch_orders_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    } else {
                        // Customer action: Pull config
                        Text(
                            text = "Customer Settings Sync",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Button(
                            onClick = {
                                viewModel.pullConfigFromCloud { success ->
                                    val msg = if (success) "sync_success" else "sync_failed"
                                    Toast.makeText(context, Localization.getText(msg, language), Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !isCloudSyncing,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pull_config_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            if (isCloudSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onSecondary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(Localization.getText("pull_config", language), fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = Localization.getText("pull_config_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Section 6: App Distribution Role / Pure Customer Mode
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Localization.getText("distribution_mode_title", language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = Localization.getText("distribution_mode_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                    Switch(
                        checked = isCustomerOnly,
                        onCheckedChange = {
                            isCustomerOnly = it
                        },
                        modifier = Modifier.testTag("customer_only_mode_switch")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Localization.getText("hidden_backdoor_hint", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Actions Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Save settings Button
            Button(
                onClick = {
                    val fee = deliveryFeeStr.toDoubleOrNull() ?: 50.0
                    viewModel.saveSettings(
                        passcode = passcode,
                        curr = currency,
                        fee = fee,
                        threshold = mortalityThreshold.toInt(),
                        autoApprove = autoApprove,
                        merchantId = telebirrId,
                        cbeAcc = cbeAcc
                    )
                    viewModel.setCustomerOnlyMode(isCustomerOnly)
                    Toast.makeText(context, Localization.getText("settings_saved", language), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("save_settings_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = Localization.getText("save_settings", language), fontWeight = FontWeight.Bold)
            }

            // Database Reset Button
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("reset_db_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Reset DB", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Confirmation Dialog for Reset DB
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = "Reset All System Data?") },
            text = { Text(text = "This action will clean and populate the default organic eggs catalog, original active monitor batches, and clear all previous customers orders. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetSystemDatabase()
                        showResetDialog = false
                        Toast.makeText(context, Localization.getText("reset_success", language), Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.testTag("confirm_reset_btn")
                ) {
                    Text(text = "Yes, Reset", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_btn")
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Import Backup Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { 
                showImportDialog = false
                backupText = ""
            },
            title = { Text(text = Localization.getText("restore_data", language)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste your backup text below to restore all batches, orders, and configurations:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = backupText,
                        onValueChange = { backupText = it },
                        modifier = Modifier.fillMaxWidth().height(150.dp).testTag("import_backup_text_input"),
                        placeholder = { Text("Paste JSON backup data here...") },
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (backupText.isNotEmpty()) {
                            viewModel.importBackupData(
                                jsonString = backupText,
                                onSuccess = {
                                    showImportDialog = false
                                    backupText = ""
                                    Toast.makeText(context, Localization.getText("restore_success", language), Toast.LENGTH_LONG).show()
                                },
                                onFailure = {
                                    Toast.makeText(context, Localization.getText("restore_failed", language), Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    },
                    modifier = Modifier.testTag("confirm_import_btn")
                ) {
                    Text(text = "Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showImportDialog = false
                        backupText = ""
                    },
                    modifier = Modifier.testTag("cancel_import_btn")
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
