package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChickenBatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen(
    viewModel: FarmViewModel,
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val batches by viewModel.activeBatches.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()

    var showAddBatchDialog by remember { mutableStateOf(false) }
    var showMortalityDialogForBatch by remember { mutableStateOf<ChickenBatch?>(null) }
    var showEditBatchDialogForBatch by remember { mutableStateOf<ChickenBatch?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Localization.getText("management_title", language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Active flock growth tracker",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                if (isAdmin) {
                    Button(
                        onClick = { showAddBatchDialog = true },
                        modifier = Modifier.testTag("add_batch_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Localization.getText("add_batch_btn", language),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Summary Bar
            if (batches.isNotEmpty()) {
                val totalOriginalCount = batches.sumOf { it.count }
                val totalMortalities = batches.sumOf { it.totalMortality }
                val totalActiveBirds = (totalOriginalCount - totalMortalities).coerceAtLeast(0)
                val totalDailyFeed = batches.sumOf { it.dailyFeedKg }
                val averageSurvivalRate = if (totalOriginalCount > 0) {
                    ((totalActiveBirds.toDouble() / totalOriginalCount) * 100)
                } else {
                    100.0
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Total Birds Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Active Birds",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "$totalActiveBirds",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Daily Feed Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Daily Feed",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${String.format("%.1f", totalDailyFeed)} kg",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // Survival Rate Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = if (averageSurvivalRate >= 95.0) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                            } else {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (averageSurvivalRate >= 95.0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (averageSurvivalRate >= 95.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Survival Rate",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (averageSurvivalRate >= 95.0) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${String.format("%.1f", averageSurvivalRate)}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (averageSurvivalRate >= 95.0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (batches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddHome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No active batches monitored.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(batches) { batch ->
                        BatchCard(
                            batch = batch,
                            language = language,
                            isAdmin = isAdmin,
                            onLogMortalityClick = { showMortalityDialogForBatch = batch },
                            onEditClick = { showEditBatchDialogForBatch = batch },
                            onDeleteClick = { viewModel.removeBatch(batch.id) }
                        )
                    }
                }
            }
        }

        // Add Batch Dialog
        if (showAddBatchDialog) {
            AddBatchDialog(
                language = language,
                onDismiss = { showAddBatchDialog = false },
                onSave = { breed, count, age, feed, health, vaccDate ->
                    viewModel.addNewBatch(breed, count, age, feed, health, vaccDate)
                    showAddBatchDialog = false
                }
            )
        }

        // Record Mortality Dialog
        if (showMortalityDialogForBatch != null) {
            val batch = showMortalityDialogForBatch!!
            RecordMortalityDialog(
                batch = batch,
                language = language,
                onDismiss = { showMortalityDialogForBatch = null },
                onRecord = { count ->
                    viewModel.logMortality(batch.id, count)
                    showMortalityDialogForBatch = null
                }
            )
        }

        // Edit Batch Dialog
        if (showEditBatchDialogForBatch != null) {
            val batch = showEditBatchDialogForBatch!!
            EditBatchDialog(
                batch = batch,
                language = language,
                onDismiss = { showEditBatchDialogForBatch = null },
                onSave = { breed, count, age, feed, health, vaccDate, mortality ->
                    viewModel.updateBatch(batch.id, breed, count, age, feed, health, vaccDate, mortality)
                    showEditBatchDialogForBatch = null
                }
            )
        }
    }
}

@Composable
fun BatchCard(
    batch: ChickenBatch,
    language: Language,
    isAdmin: Boolean = false,
    onLogMortalityClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val activeCount = (batch.count - batch.totalMortality).coerceAtLeast(0)
    val mortalityPercent = if (batch.count > 0) (batch.totalMortality.toDouble() / batch.count * 100) else 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("batch_card_${batch.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Breed image thumbnail
                val breedImage = when (batch.breed) {
                    "breed_broiler", "breed_sasso", "breed_kuroiler" -> R.drawable.img_broiler_chicken
                    "breed_chicks" -> R.drawable.img_day_old_chicks
                    else -> R.drawable.chicken_icon
                }

                Image(
                    painter = painterResource(id = breedImage),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    color = when (batch.healthStatus) {
                                        "health_good" -> Color(0xFF2E7D32)
                                        "health_monitoring" -> Color(0xFFEF6C00)
                                        else -> Color(0xFFC62828)
                                    },
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = Localization.getText(batch.breed, language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = when (batch.healthStatus) {
                            "health_good" -> Localization.getText("health_good", language)
                            "health_monitoring" -> Localization.getText("health_monitoring", language)
                            else -> Localization.getText("health_critical", language)
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                if (isAdmin) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp).testTag("edit_batch_${batch.id}")) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Batch",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = onDeleteClick, modifier = Modifier.size(28.dp).testTag("delete_batch_${batch.id}")) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Specs Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = Localization.getText("batch_age", language),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${batch.ageWeeks} ${Localization.getText("weeks", language)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column {
                    Text(
                        text = "Active Count",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$activeCount / ${batch.count}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column {
                    Text(
                        text = Localization.getText("batch_feed", language),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${batch.dailyFeedKg} kg",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

            Spacer(modifier = Modifier.height(12.dp))

            // Vaccine and Mortality log details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalPharmacy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Localization.getText("vaccination_date", language),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    Text(
                        text = batch.vaccinationDate,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${Localization.getText("mortality_log", language)}: ${batch.totalMortality} (${String.format("%.1f", mortalityPercent)}%)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onLogMortalityClick,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("log_mortality_${batch.id}")
                        ) {
                            Text(
                                text = Localization.getText("record_mortality", language),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBatchDialog(
    language: Language,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Double, String, String) -> Unit
) {
    var selectedBreed by remember { mutableStateOf("breed_broiler") } // breed_broiler, breed_kuroiler, breed_sasso, breed_chicks
    var countStr by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var feedStr by remember { mutableStateOf("") }
    var healthStatus by remember { mutableStateOf("health_good") }
    var vaccDate by remember { mutableStateOf("2026-07-20") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Localization.getText("add_batch_title", language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Breed Selector (Dropdown Mock in buttons)
                Text(
                    text = Localization.getText("batch_breed_label", language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val breeds = listOf("breed_broiler", "breed_sasso", "breed_kuroiler")
                    breeds.forEach { breed ->
                        val isSel = selectedBreed == breed
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedBreed = breed }
                                .padding(8.dp)
                                .testTag("select_dialog_breed_$breed"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (breed) {
                                    "breed_broiler" -> "Broiler"
                                    "breed_sasso" -> "Sasso"
                                    else -> "Kuroiler"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = countStr,
                    onValueChange = { countStr = it },
                    label = { Text("Flock Bird Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_count_input")
                )

                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text(Localization.getText("batch_age_weeks", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_age_input")
                )

                OutlinedTextField(
                    value = feedStr,
                    onValueChange = { feedStr = it },
                    label = { Text("Daily Feed (Kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_feed_input")
                )

                OutlinedTextField(
                    value = vaccDate,
                    onValueChange = { vaccDate = it },
                    label = { Text("Next Vaccination (YYYY-MM-DD)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_vaccine_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = countStr.toIntOrNull() ?: 0
                    val age = ageStr.toIntOrNull() ?: 0
                    val feed = feedStr.toDoubleOrNull() ?: 0.0
                    if (count > 0 && age >= 0 && feed >= 0) {
                        onSave(selectedBreed, count, age, feed, healthStatus, vaccDate)
                    }
                },
                modifier = Modifier.testTag("dialog_save_button")
            ) {
                Text(Localization.getText("save", language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getText("cancel", language))
            }
        }
    )
}

@Composable
fun RecordMortalityDialog(
    batch: ChickenBatch,
    language: Language,
    onDismiss: () -> Unit,
    onRecord: (Int) -> Unit
) {
    var mortalityStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Localization.getText("record_mortality", language)) },
        text = {
            Column {
                Text(
                    text = "Enter deceased birds to subtract from active count for batch ${Localization.getText(batch.breed, language)}.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = mortalityStr,
                    onValueChange = { mortalityStr = it },
                    label = { Text("Dead Birds Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_mortality_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = mortalityStr.toIntOrNull() ?: 0
                    if (count > 0) {
                        onRecord(count)
                    }
                },
                modifier = Modifier.testTag("dialog_mortality_confirm_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Log Deaths")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getText("cancel", language))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBatchDialog(
    batch: ChickenBatch,
    language: Language,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Double, String, String, Int) -> Unit
) {
    var breedStr by remember { mutableStateOf(batch.breed) }
    var countStr by remember { mutableStateOf(batch.count.toString()) }
    var ageStr by remember { mutableStateOf(batch.ageWeeks.toString()) }
    var feedStr by remember { mutableStateOf(batch.dailyFeedKg.toString()) }
    var healthStatus by remember { mutableStateOf(batch.healthStatus) }
    var vaccDate by remember { mutableStateOf(batch.vaccinationDate) }
    var mortalityStr by remember { mutableStateOf(batch.totalMortality.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Production Batch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = breedStr,
                    onValueChange = { breedStr = it },
                    label = { Text("Breed / Production Name") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_breed_input")
                )

                OutlinedTextField(
                    value = countStr,
                    onValueChange = { countStr = it },
                    label = { Text("Total Initial Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_count_input")
                )

                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text("Age (Weeks)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_age_input")
                )

                OutlinedTextField(
                    value = feedStr,
                    onValueChange = { feedStr = it },
                    label = { Text("Daily Feed (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_feed_input")
                )

                OutlinedTextField(
                    value = mortalityStr,
                    onValueChange = { mortalityStr = it },
                    label = { Text("Total Mortality Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_mortality_input")
                )

                OutlinedTextField(
                    value = vaccDate,
                    onValueChange = { vaccDate = it },
                    label = { Text("Vaccination Date") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_batch_vacc_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = countStr.toIntOrNull() ?: batch.count
                    val age = ageStr.toIntOrNull() ?: batch.ageWeeks
                    val feed = feedStr.toDoubleOrNull() ?: batch.dailyFeedKg
                    val mortality = mortalityStr.toIntOrNull() ?: batch.totalMortality
                    onSave(breedStr, count, age, feed, healthStatus, vaccDate, mortality)
                },
                modifier = Modifier.testTag("edit_batch_save_button")
            ) {
                Text(Localization.getText("save_btn", language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.getText("cancel_btn", language))
            }
        }
    )
}
