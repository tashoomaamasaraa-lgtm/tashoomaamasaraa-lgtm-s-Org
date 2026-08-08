package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChickenItem
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage

@Composable
fun StoreScreen(
    viewModel: FarmViewModel,
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val screenState by viewModel.storeScreenState.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        when (val state = screenState) {
            is StoreScreenState.ProductList -> {
                ProductListContent(viewModel = viewModel, language = language, isAdmin = isAdmin, modifier = modifier)
            }
            is StoreScreenState.CartView -> {
                CartViewContent(viewModel = viewModel, language = language, modifier = modifier)
            }
            is StoreScreenState.CheckoutView -> {
                CheckoutScreen(
                    viewModel = viewModel,
                    totalAmount = state.totalAmount,
                    language = language,
                    modifier = modifier
                )
            }
            is StoreScreenState.OrderSuccessView -> {
                OrderSuccessScreen(
                    viewModel = viewModel,
                    orderId = state.orderId,
                    language = language,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
fun ProductListContent(
    viewModel: FarmViewModel,
    language: Language,
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val catalogItems by viewModel.catalogItems.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val totalCartItems = cart.values.sum()
    val currency by viewModel.currency.collectAsState()
    val customBannerPath by viewModel.customBannerPath.collectAsState()
    val isBannerRemoved by viewModel.isBannerRemoved.collectAsState()
    val customProductImages by viewModel.customProductImages.collectAsState()
    val removedProductImages by viewModel.removedProductImages.collectAsState()
    val customProductNames by viewModel.customProductNames.collectAsState()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    viewModel.updateCustomBanner(inputStream)
                    viewModel.setBannerRemoved(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var activeProductImageEditId by remember { mutableStateOf<String?>(null) }

    val productImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        val productId = activeProductImageEditId
        if (uri != null && productId != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    viewModel.updateCustomProductImage(productId, inputStream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        activeProductImageEditId = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Hero Banner Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    if (isBannerRemoved) {
                        // Background gradient if banner image is removed
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.primary
                                        )
                                    )
                                )
                        )
                    } else {
                        // Banner image (custom or default)
                        val path = customBannerPath
                        if (path != null) {
                            AsyncImage(
                                model = java.io.File(path),
                                contentDescription = "Custom Farm Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.chicken_banner),
                                contentDescription = "Farm Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Dark scrim for readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                                    )
                                )
                        )
                    }

                    // Content
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = Localization.getText("app_title", language),
                            color = if (isBannerRemoved) MaterialTheme.colorScheme.onPrimaryContainer else Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = Localization.getText("app_subtitle", language),
                            color = if (isBannerRemoved) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp
                        )
                    }

                    // Buttons to change/remove picture in top right
                    if (isAdmin) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isBannerRemoved) {
                                // Add button
                                Button(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "Add Banner",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = Localization.getText("add_picture", language),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                // Edit / Change button
                                IconButton(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Change Banner",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                // Delete / Remove button
                                IconButton(
                                    onClick = { viewModel.setBannerRemoved(true) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Banner",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Localization.getText("tab_store", language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Cart button with Badge
                    IconButton(
                        onClick = { viewModel.setStoreScreen(StoreScreenState.CartView) },
                        modifier = Modifier
                            .testTag("cart_button")
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        BadgedBox(
                            badge = {
                                if (totalCartItems > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text(text = totalCartItems.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Products Grid-Like Layout in a Column
            items(catalogItems) { item ->
                val customImagePath = customProductImages[item.id]
                val isImageRemoved = removedProductImages.contains(item.id)
                val customName = customProductNames[item.id]
                ProductCard(
                    item = item,
                    language = language,
                    currency = currency,
                    customImagePath = customImagePath,
                    isImageRemoved = isImageRemoved,
                    customName = customName,
                    isAdmin = isAdmin,
                    onChangeImage = {
                        activeProductImageEditId = item.id
                        productImagePickerLauncher.launch("image/*")
                    },
                    onRemoveImage = {
                        viewModel.removeCustomProductImage(item.id)
                    },
                    onAddToCart = { viewModel.addToCart(item.id) }
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    item: ChickenItem,
    language: Language,
    currency: String,
    customImagePath: String?,
    isImageRemoved: Boolean,
    customName: String? = null,
    isAdmin: Boolean = false,
    onChangeImage: () -> Unit,
    onRemoveImage: () -> Unit,
    onAddToCart: () -> Unit
) {
    val imageRes = when (item.id) {
        "fresh_eggs" -> R.drawable.img_fresh_eggs
        "brown_eggs" -> R.drawable.img_brown_eggs
        "white_eggs" -> R.drawable.img_white_eggs
        "hatching_eggs" -> R.drawable.img_hatching_eggs
        "broiler_chicken" -> R.drawable.img_broiler_chicken
        "day_old_chicks" -> R.drawable.img_day_old_chicks
        else -> R.drawable.img_fresh_eggs
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Product Thumbnail Image
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    if (isImageRemoved) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "No Image",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else if (customImagePath != null) {
                        AsyncImage(
                            model = java.io.File(customImagePath),
                            contentDescription = customName ?: Localization.getText(item.breedKey, language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = customName ?: Localization.getText(item.breedKey, language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Floating action overlays to change/delete image
                    if (isAdmin) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Edit icon
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Change Image",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onChangeImage() }
                            )

                            if (!isImageRemoved) {
                                // Delete icon
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Image",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onRemoveImage() }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customName ?: Localization.getText(item.breedKey, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Localization.getText(item.descKey, language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Specs details
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val gradeText = when (item.id) {
                        "fresh_eggs" -> "Premium A"
                        "brown_eggs" -> "Grade A Brown"
                        "white_eggs" -> "Grade A White"
                        "hatching_eggs" -> "Hatching Fertile"
                        else -> "Organic"
                    }
                    Column {
                        Text(
                            text = "Grade",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            text = gradeText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (item.weightKg > 0.1) {
                        Column {
                            Text(
                                text = "Weight",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${item.weightKg} kg",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column {
                        Text(
                            text = Localization.getText("units_available", language),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${item.stockQuantity}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.stockQuantity > 20) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Price & Add Button
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${item.price} $currency",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onAddToCart,
                        enabled = item.stockQuantity > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("add_to_cart_${item.id}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = Localization.getText("add_to_cart", language),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartViewContent(
    viewModel: FarmViewModel,
    language: Language,
    modifier: Modifier = Modifier
) {
    val cart by viewModel.cart.collectAsState()
    val catalogItems by viewModel.catalogItems.collectAsState()
    val currency by viewModel.currency.collectAsState()

    val cartItems = cart.mapNotNull { (itemId, qty) ->
        val item = catalogItems.find { it.id == itemId }
        if (item != null) item to qty else null
    }

    val totalPrice = cartItems.sumOf { (item, qty) -> item.price * qty }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Button & Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.setStoreScreen(StoreScreenState.ProductList) },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = Localization.getText("cart_title", language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = Localization.getText("cart_empty", language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val customProductNames by viewModel.customProductNames.collectAsState()
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { (item, qty) ->
                    CartItemRow(
                        item = item,
                        quantity = qty,
                        language = language,
                        currency = currency,
                        customName = customProductNames[item.id],
                        onQtyChange = { newQty -> viewModel.updateCartQuantity(item.id, newQty) },
                        onRemove = { viewModel.removeFromCart(item.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cart Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = Localization.getText("total", language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$totalPrice $currency",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.setStoreScreen(StoreScreenState.CheckoutView(totalPrice)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("checkout_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = Localization.getText("checkout", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: ChickenItem,
    quantity: Int,
    language: Language,
    currency: String,
    customName: String? = null,
    onQtyChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customName ?: Localization.getText(item.breedKey, language),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.price} x $quantity",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "${item.price * quantity} $currency",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Quantity Editor
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { onQtyChange(quantity - 1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                }

                Text(
                    text = quantity.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.widthIn(min = 20.dp),
                    textAlign = TextAlign.Center
                )

                IconButton(
                    onClick = { onQtyChange(quantity + 1) },
                    enabled = quantity < item.stockQuantity,
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
