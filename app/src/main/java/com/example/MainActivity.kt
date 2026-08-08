package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: FarmViewModel = viewModel()
                val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsState()

                if (isAdminUnlocked) {
                    AdminAppScreen(viewModel = viewModel)
                } else {
                    MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: FarmViewModel = viewModel()) {
    val language by viewModel.currentLanguage.collectAsState()
    val systemPasscode by viewModel.systemPasscode.collectAsState()
    val isCustomerOnlyMode by viewModel.isCustomerOnlyMode.collectAsState()
    val context = LocalContext.current

    var showLanguageMenu by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var enteredPasscode1 by remember { mutableStateOf("") }
    var enteredPasscode2 by remember { mutableStateOf("") }
    var passcodeVisible by remember { mutableStateOf(false) }
    var isPasscodeError by remember { mutableStateOf(false) }
    var titleTapCount by remember { mutableStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = Localization.getText("app_title", language),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            titleTapCount++
                            if (titleTapCount >= 5) {
                                showAdminDialog = true
                                titleTapCount = 0
                            }
                        }
                    )
                },
                actions = {
                    // Admin Panel Unlock Action Button (Hidden if isCustomerOnlyMode is true)
                    if (!isCustomerOnlyMode) {
                        IconButton(
                            onClick = { showAdminDialog = true },
                            modifier = Modifier.testTag("admin_login_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Admin Login",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Language Switcher Action Button
                    IconButton(
                        onClick = { showLanguageMenu = true },
                        modifier = Modifier.testTag("language_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Switch Language",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Language Dropdown Menu
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        Language.values().forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.displayName) },
                                onClick = {
                                    viewModel.setLanguage(lang)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (language == lang) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("lang_option_${lang.code}")
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            StoreScreen(viewModel = viewModel)
        }

        // Admin Unlock Password Dialog
        if (showAdminDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAdminDialog = false
                    enteredPasscode1 = ""
                    enteredPasscode2 = ""
                    isPasscodeError = false
                },
                title = { Text(Localization.getText("admin_login_title", language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = Localization.getText("admin_login_desc", language),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = enteredPasscode1,
                            onValueChange = {
                                enteredPasscode1 = it
                                isPasscodeError = false
                            },
                            label = { Text(Localization.getText("admin_password_1_label", language)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            isError = isPasscodeError,
                            modifier = Modifier.fillMaxWidth().testTag("admin_login_dialog_passcode_input")
                        )
                        OutlinedTextField(
                            value = enteredPasscode2,
                            onValueChange = {
                                enteredPasscode2 = it
                                isPasscodeError = false
                            },
                            label = { Text(Localization.getText("admin_password_2_label", language)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            isError = isPasscodeError,
                            modifier = Modifier.fillMaxWidth().testTag("admin_login_dialog_passcode_input_2")
                        )
                        if (isPasscodeError) {
                            Text(
                                text = Localization.getText("invalid_password", language),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (viewModel.unlockAdminDirectly(enteredPasscode1, enteredPasscode2)) {
                                showAdminDialog = false
                                enteredPasscode1 = ""
                                enteredPasscode2 = ""
                                isPasscodeError = false
                            } else {
                                isPasscodeError = true
                            }
                        },
                        modifier = Modifier.testTag("admin_login_dialog_confirm_button")
                    ) {
                        Text(Localization.getText("admin_login_btn", language))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showAdminDialog = false
                            enteredPasscode1 = ""
                            enteredPasscode2 = ""
                            isPasscodeError = false
                        }
                    ) {
                        Text(Localization.getText("cancel_btn", language))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAppScreen(viewModel: FarmViewModel) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Admin Panel, 1 = Farm Monitor, 2 = Store Editor, 3 = Marketplace, 4 = Settings
    val language by viewModel.currentLanguage.collectAsState()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsState()

    var showLanguageMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (!isAdminUnlocked) {
                            Localization.getText("admin_login_title", language)
                        } else {
                            when (selectedTab) {
                                0 -> Localization.getText("tab_admin", language)
                                1 -> Localization.getText("tab_management", language)
                                2 -> Localization.getText("tab_store_editor", language)
                                3 -> Localization.getText("tab_store", language)
                                else -> Localization.getText("setting_title", language)
                            }
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showLanguageMenu = true },
                        modifier = Modifier.testTag("admin_language_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Switch Language",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        Language.values().forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.displayName) },
                                onClick = {
                                    viewModel.setLanguage(lang)
                                    showLanguageMenu = false
                                },
                                leadingIcon = {
                                    if (language == lang) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("admin_lang_option_${lang.code}")
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            if (isAdminUnlocked) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("admin_bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Lock, contentDescription = "Admin Panel") },
                        label = { Text(Localization.getText("tab_admin", language)) },
                        modifier = Modifier.testTag("admin_tab_panel")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.MonitorHeart, contentDescription = "Farm Monitor") },
                        label = { Text(Localization.getText("tab_management", language)) },
                        modifier = Modifier.testTag("admin_tab_monitor")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Storefront, contentDescription = "Store Editor") },
                        label = { Text(Localization.getText("tab_store_editor", language)) },
                        modifier = Modifier.testTag("admin_tab_store")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Marketplace") },
                        label = { Text(Localization.getText("tab_store", language)) },
                        modifier = Modifier.testTag("admin_tab_marketplace")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text(Localization.getText("tab_settings", language)) },
                        modifier = Modifier.testTag("admin_tab_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isAdminUnlocked) {
                AdminScreen(viewModel = viewModel)
            } else {
                when (selectedTab) {
                    0 -> AdminScreen(viewModel = viewModel)
                    1 -> ManagementScreen(viewModel = viewModel, isAdmin = true)
                    2 -> StoreScreen(viewModel = viewModel, isAdmin = true)
                    3 -> StoreScreen(viewModel = viewModel, isAdmin = false)
                    4 -> SettingsScreen(viewModel = viewModel)
                    else -> AdminScreen(viewModel = viewModel)
                }
            }
        }
    }
}
