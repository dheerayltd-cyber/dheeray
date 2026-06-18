package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.AppViewModel
import com.example.ui.RateLookupState
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(isHindi: Boolean, config: AppConfigEntity, onFinished: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalRedPrimary, RoyalRedDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val animAlpha = remember { Animatable(0f) }
        val scale = remember { Animatable(0.7f) }

        LaunchedEffect(Unit) {
            animAlpha.animateTo(1f, animationSpec = tween(1200))
            scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            delay(1500)
            onFinished()
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp).graphicsLayer(scaleX = scale.value, scaleY = scale.value)
        ) {
            // Elegant Gold Premium Custom Brand Logo container
            BrandLogo(
                customLogoUrl = config.customLogoUrl,
                isHindi = isHindi,
                modifier = Modifier
                    .size(170.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Brand Header Text label
            Text(
                text = getTxt("app_title", isHindi),
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                color = GoldSecondary,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(animAlpha.value)
            )

            Text(
                text = getTxt("company_subtitle", isHindi),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp).alpha(animAlpha.value)
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = GoldSecondary,
                strokeWidth = 4.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToTab: (String) -> Unit,
    onNavigateToPage: (String) -> Unit,
    paddingValues: PaddingValues
) {
    val isHindi = viewModel.appConfig.collectAsState().value.currentLang == "hi"
    val config = viewModel.appConfig.collectAsState().value
    val ads by viewModel.allAds.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val notices by viewModel.allNotices.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High-Contrast Ornate Brand Logo Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
                    .border(1.dp, GoldSecondary, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                BrandLogo(
                    customLogoUrl = config.customLogoUrl,
                    isHindi = isHindi,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Advertisement Slider Section
        item {
            RajshahiBannerSlider(
                ads = ads.filter { it.isBannerSlider },
                isHindi = isHindi,
                onVideoClick = { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Cannot open video link", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        // Daily Rate Quick Hot-Banner Check Shortcut Button - Professional Polish Theme
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTab("rate") }
                    .border(width = 2.dp, color = GoldSecondary, shape = RoundedCornerShape(24.dp))
                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(GoldLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CurrencyRupee,
                                contentDescription = "Daily Rate",
                                tint = GoldSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (isHindi) "आज का ताजा भाव" else "Today's Rate",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkGreyText,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isHindi) "आज का ताजा भाव देखें" else "Check today's latest rate",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = "Arrow Go",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 2x2 Services Grid - Professional Polish Layout Patterns
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeGridServiceCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Inventory,
                        title = if (isHindi) "हमारे उत्पाद" else "Our Products",
                        subtitle = if (isHindi) "उत्पाद सूची" else "Product List",
                        iconBgColor = Color(0xFFFEF2F2),
                        iconColor = RoyalRedPrimary,
                        onClick = { onNavigateToTab("products") }
                    )
                    HomeGridServiceCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.PhotoLibrary,
                        title = if (isHindi) "गैलरी" else "Gallery",
                        subtitle = if (isHindi) "वीडियो और फोटो" else "Photos & Videos",
                        iconBgColor = Color(0xFFFFFBEB),
                        iconColor = GoldSecondary,
                        onClick = { onNavigateToPage("image_gallery") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeGridServiceCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.ContactPhone,
                        title = if (isHindi) "संपर्क करें" else "Contact Us",
                        subtitle = if (isHindi) "पता और पूछताछ" else "Address & Call",
                        iconBgColor = Color(0xFFF0FDF4),
                        iconColor = Color(0xFF16A34A),
                        onClick = { onNavigateToPage("contact") }
                    )
                }
            }
        }

        // Featured Flour Products Preview Row
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "मुख्य उत्पाद" else "Our Top Range Products",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGreyText
                    )
                    TextButton(onClick = { onNavigateToTab("products") }) {
                        Text(if (isHindi) "सभी देखें" else "View All", color = RoyalRedPrimary)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    products.take(3).forEach { prod ->
                        Card(
                            modifier = Modifier
                                .width(140.dp)
                                .clickable { onNavigateToTab("products") }
                                .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ProductGraphic(
                                    imageResName = prod.imageResName,
                                    modifier = Modifier.size(75.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isHindi) prod.nameHi else prod.nameEn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreyText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isHindi) "उत्कृष्ट श्रेणी" else "Premium Standard",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest company Bulletin Board News / Notices
        item {
            Column {
                Text(
                    text = if (isHindi) "ताजा खबर एवं ऑफर" else "Latest News & Bulletin",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkGreyText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (notices.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = if (isHindi) "वर्तमान में कोई ताज़ा खबर नहीं।" else "No active notices in bulletin board-",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    notices.take(2).forEach { notice ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notice.type == "Offer") GoldLight else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (notice.type) {
                                                "Offer" -> GoldSecondary.copy(alpha = 0.2f)
                                                "Alert" -> RoyalRedPrimary.copy(alpha = 0.2f)
                                                else -> Color.LightGray.copy(alpha = 0.3f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (notice.type) {
                                            "Offer" -> Icons.Default.Campaign
                                            "Alert" -> Icons.Default.Warning
                                            else -> Icons.Default.Feed
                                        },
                                        contentDescription = "Type",
                                        tint = when (notice.type) {
                                            "Offer" -> Color(0xFFD35400)
                                            "Alert" -> RoyalRedPrimary
                                            else -> DarkGreyText
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isHindi) notice.titleHi else notice.titleEn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreyText
                                    )
                                    Text(
                                        text = if (isHindi) notice.messageHi else notice.messageEn,
                                        fontSize = 11.sp,
                                        color = Color.DarkGray,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickNavButton(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = text, tint = color, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun HomeGridServiceCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconBgColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable(onClick = onClick)
            .border(width = 1.dp, color = CardBorderColor, shape = RoundedCornerShape(24.dp))
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProductsScreen(viewModel: AppViewModel, paddingValues: PaddingValues) {
    val isHindi = viewModel.appConfig.collectAsState().value.currentLang == "hi"
    val products by viewModel.allProducts.collectAsState()
    var selectedProductForDetail by remember { mutableStateOf<ProductEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = getTxt("products", isHindi),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkGreyText
                )
                Text(
                    text = if (isHindi) "धीरज एडिबल प्राइवेट लिमिटेड द्वारा प्रीमियम एवं स्वादिष्ट उत्पाद रेंज" else "Premium quality flour range from Dheeray Edible Private Limited",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        items(products) { prod ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedProductForDetail = prod }
                    .shadow(3.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDFEFE))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ProductGraphic(
                            imageResName = prod.imageResName,
                            modifier = Modifier.size(140.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = if (isHindi) prod.nameHi else prod.nameEn,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGreyText,
                        textAlign = TextAlign.Center
                    )
                    
                    Badge(
                        containerColor = GoldLight,
                        contentColor = RoyalRedPrimary,
                        modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                    ) {
                        Text(text = if (isHindi) "शुद्ध गुणवत्ता" else "Premium Quality", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    
                    Text(
                        text = if (isHindi) prod.descHi else prod.descEn,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    selectedProductForDetail?.let { prod ->
        ProductDetailDialog(prod = prod, isHindi = isHindi, onDismiss = { selectedProductForDetail = null })
    }
}

@Composable
fun ProductDetailDialog(prod: ProductEntity, isHindi: Boolean, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    ProductGraphic(imageResName = prod.imageResName, modifier = Modifier.fillMaxSize())
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isHindi) prod.nameHi else prod.nameEn,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = RoyalRedPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isHindi) "राजशाही प्रीमियम ब्रांड" else "RAJSHAHI Premium Quality",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldSecondary,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorderColor)

                // Quality Status Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = if (isHindi) "उत्पाद स्तर:" else "Product Grade:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGreyText)
                    Text(text = if (isHindi) "सर्वोत्तम चक्की शुद्ध" else "Premium Stone Ground", fontSize = 13.sp, color = RoyalRedPrimary, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quality specs
                Column(modifier = Modifier.fillMaxWidth().background(SoftWhiteBackground).padding(10.dp).clip(RoundedCornerShape(8.dp))) {
                    Text(text = if (isHindi) "गुणवत्ता मापदंड:" else "Quality Features:", fontWeight = FontWeight.Black, fontSize = 12.sp, color = DarkGreyText)
                    Text(text = if (isHindi) prod.qualityHi else prod.qualityEn, fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 4.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isHindi) prod.descHi else prod.descEn,
                    fontSize = 13.sp,
                    color = DarkGreyText,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Justify
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isHindi) "बंद करें" else "Close Screen")
                }
            }
        }
    }
}

@Composable
fun DailyRateScreen(viewModel: AppViewModel, paddingValues: PaddingValues) {
    val config by viewModel.appConfig.collectAsState()
    val isHindi = config.currentLang == "hi"
    val products by viewModel.allProducts.collectAsState()
    val states by viewModel.activeStates.collectAsState()

    val selectedState by viewModel.selectedState.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()
    
    val rates by viewModel.allRates.collectAsState()

    var userPasswordInput by remember { mutableStateOf("") }
    var isUnlocked by remember(selectedState, selectedDistrict) { mutableStateOf(false) }

    val context = LocalContext.current
    val todayStr = viewModel.getCurrentDateString()

    // 1. Initialize Android TextToSpeech (TTS)
    var tts by remember { mutableStateOf<android.speech.tts.TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var ttsInstance: android.speech.tts.TextToSpeech? = null
        ttsInstance = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                ttsInstance?.let { safeTts ->
                    val resultLanguage = safeTts.setLanguage(java.util.Locale("hi", "IN"))
                    if (resultLanguage != android.speech.tts.TextToSpeech.LANG_MISSING_DATA && 
                        resultLanguage != android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                        ttsReady = true
                    } else {
                        safeTts.language = java.util.Locale.getDefault()
                        ttsReady = true
                    }
                }
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance?.stop()
            ttsInstance?.shutdown()
        }
    }

    // Filter Rates based on selected state & district
    val districtRates = rates.filter { 
        !it.isForRate && 
        it.state.trim().equals(selectedState.trim(), ignoreCase = true) && 
        it.district.trim().equals(selectedDistrict.trim(), ignoreCase = true) && 
        it.status == "Active"
    }

    // TTS Speaks dynamic rates list whenever selection changes
    val announceRates: (String, String, List<com.example.data.DailyRateEntity>) -> Unit = { stateName, distName, currentRates ->
        if (ttsReady && tts != null && stateName.isNotEmpty() && distName.isNotEmpty()) {
            val sentence = if (isHindi) {
                val region = if (stateName.trim().equals(distName.trim(), ignoreCase = true)) "$stateName " else "$stateName के $distName "
                val header = "${region} से आज के राजशाही आटा भाव की ताज़ा जानकारी। "
                val body = if (currentRates.isEmpty()) {
                    "इस क्षेत्र के लिए आज का कोई नया भाव अभी घोषित नहीं हुआ है।"
                } else {
                    currentRates.map { r ->
                        val prod = products.find { it.id == r.productId }
                        val prodName = prod?.nameHi ?: "उत्पाद"
                        val diffDesc = when {
                            r.rateDifference.contains("+") -> " जिसमें ${r.rateDifference.replace("+", "")} की बढ़ोतरी हुई है। "
                            r.rateDifference.contains("-") -> " जिसमें ${r.rateDifference.replace("-", "")} की कमी हुई है। "
                            else -> "। "
                        }
                        "${prodName} का आज का भाव ${r.rate.toInt()} रुपये है ${diffDesc}"
                    }.joinToString(" ")
                }
                header + body
            } else {
                val header = "Today's Rajshahi prices for $distName, $stateName. "
                val body = if (currentRates.isEmpty()) {
                    "No custom price sheets have been published for this area today."
                } else {
                    currentRates.map { r ->
                        val prod = products.find { it.id == r.productId }
                        val prodName = prod?.nameEn ?: "Product"
                        val diffDesc = when {
                            r.rateDifference.contains("+") -> " with an increase of ${r.rateDifference.replace("+", "")} rupees. "
                            r.rateDifference.contains("-") -> " with a decrease of ${r.rateDifference.replace("-", "")} rupees. "
                            else -> ". "
                        }
                        "${prodName} is priced at ${r.rate.toInt()} rupees ${diffDesc}"
                    }.joinToString(" ")
                }
                header + body
            }
            tts?.speak(sentence, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "rate_announcement")
        }
    }

    // Automatically speak rates selection is complete
    LaunchedEffect(selectedState, selectedDistrict, ttsReady, isUnlocked) {
        if (selectedState.isNotEmpty() && selectedDistrict.isNotEmpty() && ttsReady) {
            val requiredPassword = districtRates.firstOrNull { it.ratePassword.isNotEmpty() }?.ratePassword ?: ""
            if (requiredPassword.isEmpty() || isUnlocked) {
                announceRates(selectedState, selectedDistrict, districtRates)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = getTxt("daily_rate", isHindi),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkGreyText
                )
                Text(
                    text = if (isHindi) "अपना राज्य और जिला चुनें और आज के राजशाही आटा भाव की तुरंत लाइव आवाज़ सुनें।" else "Select your State & District to instantly view and hear live audio prices.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Selection section card 
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 1. STATE SELECTOR DROPDOWN
                    Text(
                        text = if (isHindi) "राज्य का चयन करें" else "Select State",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalRedPrimary
                    )

                    com.example.ui.components.OrnateDropdownSelector(
                        label = if (isHindi) "राज्य" else "State Name",
                        selectedValue = selectedState,
                        options = com.example.ui.components.IndiaStatesAndDistricts.keys.toList().sorted(),
                        onValueChange = {
                            viewModel.selectState(it)
                        },
                        placeholder = if (isHindi) "अपना राज्य चुनें" else "Select Indian State"
                    )

                    // 2. DISTRICT SELECTOR (if state selected)
                    if (selectedState.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isHindi) "जिले का चयन करें" else "Select District",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalRedPrimary
                        )

                        com.example.ui.components.OrnateDropdownSelector(
                            label = if (isHindi) "जिला" else "District Name",
                            selectedValue = selectedDistrict,
                            options = com.example.ui.components.IndiaStatesAndDistricts[selectedState] ?: emptyList(),
                            onValueChange = {
                                viewModel.selectDistrict(it)
                            },
                            placeholder = if (isHindi) "अपना जिला चुनें" else "Select District"
                        )
                    }
                }
            }
        }

        // AUTO-LOADED RATES RESULTS! (Shown if state & district are selected)
        if (selectedState.isNotEmpty() && selectedDistrict.isNotEmpty()) {
            val globalForRates = rates.filter { 
                it.isForRate && it.status == "Active"
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, GoldSecondary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF27AE60), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "आज का आधिकारिक भाव" else "Official Live Rates",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }

                            // Dynamic Speaker Button to Repeat Speech Announcement
                            IconButton(
                                onClick = { announceRates(selectedState, selectedDistrict, districtRates) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GoldSecondary.copy(alpha = 0.2f))
                                    .size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak Rates",
                                    tint = RoyalRedPrimary
                                )
                            }
                        }

                        Text(
                            text = "$selectedState, $selectedDistrict",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        Text(
                            text = if (isHindi) "आज की दिनांक: $todayStr" else "Date: $todayStr",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )
                    }
                }
            }

            val requiredPassword = districtRates.firstOrNull { it.ratePassword.isNotEmpty() }?.ratePassword ?: ""

            if (requiredPassword.isNotEmpty() && !isUnlocked) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, GoldSecondary)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(RoyalRedPrimary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Passcode Required",
                                    tint = RoyalRedPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isHindi) "दैनिक भाव पासवर्ड सुरक्षित है" else "Daily Rates Password Locked",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = DarkGreyText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isHindi) 
                                        "कृपया $selectedDistrict के आज के ताज़ा रेट देखने के लिए उत्पादक द्वारा दिया गया पासवर्ड दर्ज करें।" 
                                        else "Please enter the daily security password to unlock today's official prices list for $selectedDistrict.",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }

                            OutlinedTextField(
                                value = userPasswordInput,
                                onValueChange = { userPasswordInput = it },
                                label = { Text(if (isHindi) "सुरक्षा पासवर्ड दर्ज करें" else "Enter Security Password") },
                                placeholder = { Text("E.g. UP100") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.VpnKey, contentDescription = "Password", tint = Color.Gray)
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password)
                            )

                            Button(
                                onClick = {
                                    if (userPasswordInput.trim() == requiredPassword.trim()) {
                                        isUnlocked = true
                                        Toast.makeText(context, if (isHindi) "सफलतापूर्वक अनलॉक किया गया!" else "Unlocked successfully!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, if (isHindi) "गलत पासवर्ड! कृपया सही दर्ज करें।" else "Incorrect password! Please try again.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "पासवर्ड दर्ज करें (Unlock)" else "Unlock Today's Rates",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            } else {
                // 1. STATE & DISTRICT SPECIFIC RATES SECTION
                item {
                    Text(
                        text = if (isHindi) "जिला-वार आज के भाव (${selectedDistrict})" else "Regional Rates (${selectedDistrict})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RoyalRedPrimary
                    )
                }

                if (districtRates.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isHindi) "इस जिले के लिए आज कोई विशेष भाव अपडेट नहीं किए गए हैं।" else "No custom rate sheets registered for this district today.",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(districtRates) { rate ->
                        val associatedProduct = products.find { it.id == rate.productId }
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                associatedProduct?.let { prod ->
                                    ProductGraphic(imageResName = prod.imageResName, modifier = Modifier.size(60.dp))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = associatedProduct?.let { if (isHindi) it.nameHi else it.nameEn } ?: "Product",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreyText
                                    )
                                    Text(
                                        text = if (isHindi) "ताजा भाव अपडेट" else "Latest Rate Update",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    if ((isHindi && rate.adminNoteHi.isNotEmpty()) || (!isHindi && rate.adminNoteEn.isNotEmpty())) {
                                        Text(
                                            text = "Note: " + if (isHindi) rate.adminNoteHi else rate.adminNoteEn,
                                            fontSize = 10.sp,
                                            color = RoyalRedPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                // Rate Display Tag
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹${rate.rate}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = RoyalRedPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (rate.priceStatus) {
                                                "Up" -> Icons.Default.TrendingUp
                                                "Down" -> Icons.Default.TrendingDown
                                                else -> Icons.Default.TrendingFlat
                                            },
                                            contentDescription = rate.priceStatus,
                                            tint = when (rate.priceStatus) {
                                                "Up" -> PriceUpGreen
                                                "Down" -> PriceDownRed
                                                else -> Color.Gray
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = rate.rateDifference,
                                            fontSize = 11.sp,
                                            color = when (rate.priceStatus) {
                                                "Up" -> PriceUpGreen
                                                "Down" -> PriceDownRed
                                                else -> Color.Gray
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. GLOBAL FOR CO-OPERATIVE SPECIAL RATES SECTION
                item {
                    Text(
                        text = if (isHindi) "विशेष FOR (Free On Rail/Road) भाव" else "Special FOR Rates (Same for all areas)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF27AE60)
                    )
                }

                if (globalForRates.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isHindi) "आज के लिए कोई FOR भाव निर्धारित नहीं किए गए हैं।" else "No Global FOR flat rate sheets are currently published today.",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(globalForRates) { rate ->
                        val associatedProduct = products.find { it.id == rate.productId }
                        Card(
                            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF27AE60).copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                associatedProduct?.let { prod ->
                                    ProductGraphic(imageResName = prod.imageResName, modifier = Modifier.size(60.dp))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = associatedProduct?.let { if (isHindi) it.nameHi else it.nameEn } ?: "Product",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkGreyText
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFE8F8F5))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("FOR FLAT", fontSize = 8.sp, color = Color(0xFF117A65), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = if (isHindi) "थोक दर अपडेट" else "Bulk Rate Update",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    if ((isHindi && rate.adminNoteHi.isNotEmpty()) || (!isHindi && rate.adminNoteEn.isNotEmpty())) {
                                        Text(
                                            text = "Note: " + if (isHindi) rate.adminNoteHi else rate.adminNoteEn,
                                            fontSize = 10.sp,
                                            color = Color(0xFF117A65),
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                // FOR Rate Display Tag
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "₹${rate.rate}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF27AE60)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (rate.priceStatus) {
                                                "Up" -> Icons.Default.TrendingUp
                                                "Down" -> Icons.Default.TrendingDown
                                                else -> Icons.Default.TrendingFlat
                                            },
                                            contentDescription = rate.priceStatus,
                                            tint = when (rate.priceStatus) {
                                                "Up" -> PriceUpGreen
                                                "Down" -> PriceDownRed
                                                else -> Color.Gray
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = rate.rateDifference,
                                            fontSize = 11.sp,
                                            color = when (rate.priceStatus) {
                                                "Up" -> PriceUpGreen
                                                "Down" -> PriceDownRed
                                                else -> Color.Gray
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            viewModel.clearLookup()
                            viewModel.selectState("")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isHindi) "दूसरा राज्य / जिला चुनें" else "Choose Different Area")
                    }
                }
            }
        }

        // Feature Announcement Card: password system removed and live audio rates enabled
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GoldLight.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isHindi) "अद्यतन सूचना (Feature Update):" else "Feature Updates:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalRedPrimary
                    )
                    Text(
                        text = if (isHindi) "सुरक्षा क्रेडेंशियल (पासवर्ड) सुविधा हटा दी गई है। अब आप बिना पासवर्ड के सीधे अपने क्षेत्र का दैनिक भाव देख सकते हैं और लाइव ऑडियो सुन सकते हैं।" else "Password lock is now removed! You can view and hear live rates instantly for any region without typing credentials.",
                        fontSize = 10.sp,
                        color = DarkGreyText
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(viewModel: AppViewModel, paddingValues: PaddingValues) {
    val isHindi = viewModel.appConfig.collectAsState().value.currentLang == "hi"
    val notices by viewModel.allNotices.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = getTxt("notifications", isHindi),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkGreyText
                )
                Text(
                    text = if (isHindi) "कंपनी द्वारा जारी आधिकारिक घोषणाएं" else "Official company broadcast notices and scheme announcements",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (notices.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.NotificationsOff, contentDescription = "None", modifier = Modifier.size(54.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isHindi) "कोई नया संदेश नहीं" else "No Notifications available",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(notices) { notice ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = when (notice.type) {
                                    "Offer" -> GoldSecondary
                                    "Alert" -> RoyalRedPrimary
                                    else -> Color.DarkGray
                                },
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = notice.type.uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(text = notice.date, fontSize = 10.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isHindi) notice.titleHi else notice.titleEn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreyText
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isHindi) notice.messageHi else notice.messageEn,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoreScreen(
    viewModel: AppViewModel,
    onNavigateToPage: (String) -> Unit,
    onAdminLoginClick: () -> Unit,
    paddingValues: PaddingValues
) {
    val isHindi = viewModel.appConfig.collectAsState().value.currentLang == "hi"
    val config = viewModel.appConfig.collectAsState().value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = getTxt("more", isHindi),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = DarkGreyText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Horizontal Group links
        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    MoreItemRow(Icons.Default.Business, getTxt("about_co", isHindi)) { onNavigateToPage("about") }
                    HorizontalDivider(color = CardBorderColor)
                    MoreItemRow(Icons.Default.ContactPhone, getTxt("contact_us", isHindi)) { onNavigateToPage("contact") }
                    HorizontalDivider(color = CardBorderColor)
                    MoreItemRow(Icons.Default.Download, getTxt("downloads", isHindi)) { onNavigateToPage("downloads") }
                    HorizontalDivider(color = CardBorderColor)
                    MoreItemRow(Icons.Default.VideoLibrary, getTxt("videos", isHindi)) { onNavigateToPage("videos") }
                    HorizontalDivider(color = CardBorderColor)
                    MoreItemRow(Icons.Default.PhotoLibrary, if (isHindi) "चित्र दीर्घा (फोटो गैलरी)" else "Photo Gallery") { onNavigateToPage("image_gallery") }
                }
            }
        }

        // App Preferences settings config
        item {
            Text(
                text = getTxt("settings", isHindi),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalRedPrimary,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    // Language picker direct toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleLanguage() }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = "Lang", tint = RoyalRedPrimary)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = if (isHindi) "भाषा: हिन्दी" else "Language: English", fontSize = 14.sp)
                        }
                        Text(text = if (isHindi) "EN" else "हिन्दी", color = RoyalRedPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    HorizontalDivider(color = CardBorderColor)

                    // Version
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = "Version", tint = Color.Gray)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = if (isHindi) "ऐप संस्करण" else "App Version", fontSize = 14.sp)
                        }
                        Text(text = config.appVersion, color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        }

        // Spacer bottom
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MoreItemRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = RoyalRedPrimary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontSize = 14.sp, color = DarkGreyText, fontWeight = FontWeight.Medium)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Go", tint = Color.LightGray)
    }
}

// Sub Page: Premium Company Info Profiler
@Composable
fun AboutCompanyScreen(isHindi: Boolean, onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("about_co", isHindi), onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant showcase box with logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(RoyalRedPrimary, RoyalRedDark)))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(GoldSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        ProductGraphic(imageResName = "atta", modifier = Modifier.fillMaxSize().padding(8.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("RAJSHAHI FLOURS", color = GoldSecondary, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text("Dheeray Edible Private Limited", color = Color.White.copy(0.85f), fontSize = 11.sp)
                }
            }

            // Company Profile paragraphs
            InfoCommitmentCard(
                title = getTxt("vision", isHindi),
                content = if (isHindi)
                    "हमारा विजन उत्कृष्ट गुणवत्ता वाले आटा, मैदा और सूजी उत्पादों को हर परिवार की रसोई का अभिन्न अंग बनाना है। हम पर्यावरण के अनुकूल विनिर्माण पद्धतियों को अपनाकर देश के अग्रणी खाद्य ब्रांड के रूप में स्वयं स्थापित करना चाहते हैं।"
                else
                    "To establish RAJSHAHI flour mills as the gold standard of purity and quality across India. We strive to bring nutritious, farm-fresh milled goodness to every household, promoting a healthy lifestyle for all."
            )

            InfoCommitmentCard(
                title = getTxt("mission", isHindi),
                content = if (isHindi)
                    "किसानों से सीधे सर्वोत्तम गुणवत्ता वाला गेहूं प्राप्त करना और अत्याधुनिक स्विस मिलिंग तकनीक का उपयोग करके शुद्ध खाद्य सामग्री कम से कम दरों पर थोक डीलरों, वितरकों और खुदरा विक्रेताओं तक पहुँचाना।"
                else
                    "Purchasing finest selected premium whole grains directly from farmers, processing with modern clean multi-screen technology, and fulfilling customer requirements sustainably with swift delivery systems."
            )

            InfoCommitmentCard(
                title = getTxt("quality_commitment", isHindi),
                content = if (isHindi)
                    "हम आईएसओ मानक खाद्य सुरक्षा नियमावली का कड़ाई से पालन करते हैं। सामग्री की शुद्धता सुनिश्चित करने के लिए हमारे पास अत्याधुनिक प्रयोगशाला है जहां हर खेप की कठोर गुणवत्ता जांच की जाती है।"
                else
                    "Adhering to strict food safety practices and standards. Our multi-level quality inspection ensures gluten consistency and moisture levels are perfect on all packages with absolute touchless packing."
            )

            InfoCommitmentCard(
                title = getTxt("infrastructure", isHindi),
                content = if (isHindi)
                    "मऊ (चकबनीभार सालाहाबाद) स्थित हमारी विनिर्माण इकाई में दैनिक उत्पादन क्षमता 200 मीट्रिक टन है। पूरी तरह से स्वचालित स्टील सिपहर्ट्स, कस्टमाइज्ड ग्राइंडिंग चक्र और आधुनिक रोटरी क्लीनर सुसज्जित हैं।"
                else
                    "Our modern milling facility at Chakbabanibhar, Salahabad, Mau leverages fully automated material conveyers, high-speed rotary cleaners, automatic moisture managers, and automated touch-free bagging line producing 200 MT daily."
            )
        }
    }
}

@Composable
fun InfoCommitmentCard(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalRedPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = content, fontSize = 12.sp, color = DarkGreyText, lineHeight = 18.sp, textAlign = TextAlign.Justify)
        }
    }
}

// Sub Page: Interactive Dealer registration form
@Composable
fun DealerRegistrationScreen(viewModel: AppViewModel, isHindi: Boolean, onBackClick: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var businessNum by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("dealer_reg", isHindi), onBackClick = onBackClick)

        if (isSubmitted) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF27AE60)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "OK", tint = Color.White, modifier = Modifier.size(42.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = getTxt("reg_success", isHindi), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFF27AE60))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = getTxt("reg_success_desc", isHindi),
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onBackClick,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isHindi) "होम पर वापस जाएं" else "Back to Home")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = getTxt("enter_details", isHindi),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(getTxt("dealer_name", isHindi) + " *") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_name_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = businessNum,
                    onValueChange = { businessNum = it },
                    label = { Text(getTxt("biz_name", isHindi) + " *") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_biz_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(getTxt("mobile_no", isHindi) + " *") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_field"),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                com.example.ui.components.OrnateDropdownSelector(
                    label = getTxt("state", isHindi) + " *",
                    selectedValue = state,
                    options = com.example.ui.components.IndiaStatesAndDistricts.keys.toList().sorted(),
                    onValueChange = {
                        state = it
                        district = ""
                        city = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("reg_state_field"),
                    placeholder = if (isHindi) "राज्य चुनें" else "Select State"
                )

                if (state.isNotEmpty()) {
                    com.example.ui.components.OrnateDropdownSelector(
                        label = getTxt("district", isHindi) + " *",
                        selectedValue = district,
                        options = com.example.ui.components.IndiaStatesAndDistricts[state] ?: emptyList(),
                        onValueChange = {
                            district = it
                            city = it
                        },
                        modifier = Modifier.fillMaxWidth().testTag("reg_dist_field"),
                        placeholder = if (isHindi) "जिला चुनें" else "Select District"
                    )
                }

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text(getTxt("city", isHindi) + " *") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_city_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(getTxt("address", isHindi) + " *") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("reg_address_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.submitDealerRegistration(name, businessNum, phone, state, district, city, address) {
                            isSubmitted = true
                        }
                    },
                    enabled = name.isNotBlank() && businessNum.isNotBlank() && phone.isNotBlank() && state.isNotBlank() && district.isNotBlank() && city.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary, disabledContainerColor = Color.LightGray),
                    modifier = Modifier.fillMaxWidth().testTag("reg_submit_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = getTxt("submit_reg", isHindi), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Sub Page: Company Contact Dashboard direct Dialers
@Composable
fun ContactScreen(viewModel: AppViewModel, isHindi: Boolean, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val config = viewModel.appConfig.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("contact_us", isHindi), onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dheeray Edible Private Limited", fontWeight = FontWeight.Black, fontSize = 17.sp, color = RoyalRedPrimary)
                    Text("Brand: RAJSHAHI FLOURS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GoldSecondary, modifier = Modifier.padding(top = 2.dp))
                    Text("Office: Chakbabanibhar, Salahabad, Mau, Uttar Pradesh, India", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
            }

            ContactOptionRow(
                icon = Icons.Default.Phone,
                title = getTxt("call_now", isHindi),
                value = config.companyPhone,
                color = RoyalRedPrimary
            ) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${config.companyPhone}"))
                context.startActivity(intent)
            }

            ContactOptionRow(
                icon = Icons.Default.Chat,
                title = getTxt("whatsapp_chat", isHindi),
                value = config.companyWhatsApp,
                color = Color(0xFF25D366)
            ) {
                // Launch WhatsApp
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=${config.companyWhatsApp}"))
                context.startActivity(intent)
            }

            ContactOptionRow(
                icon = Icons.Default.Email,
                title = getTxt("email_us", isHindi),
                value = config.companyEmail,
                color = Color(0xFFE74C3C)
            ) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${config.companyEmail}"))
                context.startActivity(intent)
            }

            ContactOptionRow(
                icon = Icons.Default.Map,
                title = getTxt("locate_us", isHindi),
                value = "Chakbabanibhar, Salahabad, Mau, UP",
                color = Color(0xFF3498DB)
            ) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(config.companyMaps))
                context.startActivity(intent)
            }
        }
    }
}

@Composable
fun ContactOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 11.sp, color = Color.Gray)
                Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
            }
        }
    }
}

// Sub Page: Premium PDF catalogue downloads links simulation
@Composable
fun DownloadsScreen(isHindi: Boolean, onBackClick: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("downloads", isHindi), onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DownloadCard(
                title = getTxt("brochure", isHindi),
                desc = "Dheeray Edibles Pvt Ltd Corporate Brochure. Learn about our state of art mills and food parameters.",
                size = "4.2 MB",
                isHindi = isHindi
            ) {
                Toast.makeText(context, "Brochure Catalogue Download Triggered", Toast.LENGTH_SHORT).show()
            }

            DownloadCard(
                title = getTxt("catalogue", isHindi),
                desc = "FMCG Wholesale merchant price list booklet for distributors and retail traders.",
                size = "1.8 MB",
                isHindi = isHindi
            ) {
                Toast.makeText(context, "FMCG Price Catalogue Downloaded", Toast.LENGTH_SHORT).show()
            }

            DownloadCard(
                title = getTxt("certificates", isHindi),
                desc = "FSSAI, ISO 9001 and food hygiene certification sheets.",
                size = "2.5 MB",
                isHindi = isHindi
            ) {
                Toast.makeText(context, "Quality Certification Document open", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
fun DownloadCard(title: String, desc: String, size: String, isHindi: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
            Text(text = desc, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Size: $size", fontSize = 10.sp, color = RoyalRedPrimary, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(getTxt("download_btn", isHindi), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Sub Page: Photo Gallery grid zoom support
@Composable
fun GalleryScreen(isHindi: Boolean, onBackClick: () -> Unit) {
    val items = listOf("atta", "maida", "suji", "rava", "choker", "adv_1", "adv_2", "adv_3")
    var zoomedImage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("gallery", isHindi), onBackClick = onBackClick)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(12.dp),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { itemStr ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clickable { zoomedImage = itemStr }
                        .shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ProductGraphic(imageResName = itemStr, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }

    zoomedImage?.let { img ->
        Dialog(onDismissRequest = { zoomedImage = null }) {
            Card(
                modifier = Modifier.size(320.dp).shadow(12.dp, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ProductGraphic(imageResName = img, modifier = Modifier.fillMaxSize())
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { zoomedImage = null },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isHindi) "वापस जाएं" else "Close Screen")
                    }
                }
            }
        }
    }
}

// Sub Page: Professional auto playback Video Player simulation support
@Composable
fun VideoGalleryScreen(isHindi: Boolean, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val videos = listOf(
        "Rajshahi Flour Mills Factory Introduction" to "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        "Happy Diwali Promotional Flyer Rajshahi Atta" to "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        "How Sharbati Organic flour is milled in Varanasi" to "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        TopSubPageHeader(title = getTxt("videos", isHindi), onBackClick = onBackClick)

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(videos) { (name, link) ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        // Drawing simulated player widget
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(Color.Black)
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                                    context.startActivity(intent)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "Play", tint = GoldSecondary, modifier = Modifier.size(54.dp))
                                Text("TAP TO STREAM", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                            Text(text = "Official Rajshahi YouTube channel", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopSubPageHeader(title: String, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoyalRedPrimary)
            .statusBarsPadding()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LoginOnboardingScreen(
    viewModel: AppViewModel,
    onLoginSuccess: () -> Unit,
    onAdminLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val config = viewModel.appConfig.collectAsState().value
    
    var activeTab by remember { mutableStateOf(0) } // 0 = Customer, 1 = Admin
    var selectedLang by remember { mutableStateOf(config.currentLang) } // "en" / "hi"
    val isFormHi = selectedLang == "hi"

    // Customer Form States
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientShopType by remember { mutableStateOf("") }

    // Admin Form States
    var adminUser by remember { mutableStateOf("") }
    var adminPass by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Branding Logo and Name Header
            Spacer(modifier = Modifier.height(20.dp))
            BrandLogo(
                customLogoUrl = config.appLogoUrl,
                isHindi = isFormHi,
                modifier = Modifier
                    .size(110.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp))
            )
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isFormHi) "राजशाही फ्लॉवर्स" else "RAJSHAHI FLOURS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = RoyalRedPrimary
                )
                Text(
                    text = if (isFormHi) "चुनें शुद्धता, चुनें उत्तम स्वाद" else "Premium Freshness & Purity Assured",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Segmented Double Tab selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeTab == 0) RoyalRedPrimary else Color.Transparent)
                        .clickable { activeTab = 0 }
                        .testTag("customer_tab_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFormHi) "ग्राहक लॉग इन" else "Customer Login",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (activeTab == 0) Color.White else Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeTab == 1) RoyalRedPrimary else Color.Transparent)
                        .clickable { activeTab = 1 }
                        .testTag("admin_tab_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFormHi) "व्यवस्थापक लॉग इन" else "Admin Login",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (activeTab == 1) Color.White else Color.Gray
                    )
                }
            }

            if (activeTab == 0) {
                // Customer Login Form Screen
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorderColor.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Language Selection Option right in the form
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isFormHi) "भाषा चुनें / Select Language" else "Select Language / भाषा चुनें",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF3F4F6))
                                    .padding(2.dp)
                            ) {
                                Text(
                                    text = "EN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedLang == "en") Color.White else Color.Gray,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedLang == "en") GoldSecondary else Color.Transparent)
                                        .clickable { selectedLang = "en" }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                                Text(
                                    text = "हिन्दी",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedLang == "hi") Color.White else Color.Gray,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedLang == "hi") GoldSecondary else Color.Transparent)
                                        .clickable { selectedLang = "hi" }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))

                        // Column 1: Customer Full Name
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isFormHi) "१. आपका नाम (Your Full Name) *" else "1. Your Full Name *",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalRedPrimary
                            )
                            OutlinedTextField(
                                value = clientName,
                                onValueChange = { clientName = it },
                                placeholder = { Text(if (isFormHi) "अपना पूरा नाम लिखें (जैसे: मोहन सिंह)" else "E.g. Mohan Singh") },
                                modifier = Modifier.fillMaxWidth().testTag("cust_name_input"),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = "Name", tint = Color.Gray)
                                },
                                singleLine = true
                            )
                            Text(
                                text = if (isFormHi) "निर्देश: कृपया अपना वास्तविक नाम दर्ज़ करें ताकि एडमिन पहचान सके।" else "Guide: Enter your real/business name for verification.",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        // Column 2: Mobile Number
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isFormHi) "२. मोबाइल नंबर (10-Digit Mobile) *" else "2. Active Mobile *",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalRedPrimary
                            )
                            OutlinedTextField(
                                value = clientPhone,
                                onValueChange = { if (it.length <= 10) clientPhone = it },
                                placeholder = { Text("E.g. 9876543210") },
                                modifier = Modifier.fillMaxWidth().testTag("cust_phone_input"),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(Icons.Default.Phone, contentDescription = "Phone", tint = Color.Gray)
                                },
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                singleLine = true
                            )
                            Text(
                                text = if (isFormHi) "निर्देश: अपना १० अंकों का सक्रिय मोबाइल नंबर दर्ज़ करें।" else "Guide: Provide your active 10-digit primary phone number.",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        // Column 3: Shop Category / किस चीज़ का दुकान है
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isFormHi) "३. दुकान किस चीज़ की है? (Shop Type) *" else "3. Shop Category / Business Type *",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalRedPrimary
                            )
                            OutlinedTextField(
                                value = clientShopType,
                                onValueChange = { clientShopType = it },
                                placeholder = { Text(if (isFormHi) "जैसे: किराना दुकान, जनरल स्टोर, होटल, हलवाई" else "E.g. Kirana Shop, Wholesaler, Bakery") },
                                modifier = Modifier.fillMaxWidth().testTag("cust_shop_input"),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(Icons.Default.Storefront, contentDescription = "Shop Type", tint = Color.Gray)
                                },
                                singleLine = true
                            )
                            Text(
                                text = if (isFormHi) "निर्देश: आप किस उपयोग के लिए सामान ले रहे हैं, दर्ज़ करें।" else "Guide: Mention what category of goods your shop sells.",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val isFormValid = clientName.trim().isNotEmpty() && clientPhone.trim().length == 10 && clientShopType.trim().isNotEmpty()

                        Button(
                            onClick = {
                                if (isFormValid) {
                                    viewModel.registerAndLoginClient(
                                        name = clientName.trim(),
                                        phone = clientPhone.trim(),
                                        shopType = clientShopType.trim(),
                                        preferredLang = selectedLang,
                                        onSuccess = {
                                            viewModel.setLanguage(selectedLang)
                                            onLoginSuccess()
                                        },
                                        onError = { err ->
                                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                } else {
                                    Toast.makeText(context, if (isFormHi) "कृपया सभी फील्ड सही ढंग से भरें!" else "Please fill all details correctly!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cust_submit_login_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFormValid) RoyalRedPrimary else Color.Gray.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isFormHi) "आगे बढ़ें (Pradesh Entry)" else "Enter Today's Bazaar",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Admin login tab form screen
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorderColor.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isFormHi) "व्यवस्थापक पैनल सुरक्षा लॉगिन" else "Operations Shield Verification",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = DarkGreyText
                        )
                        HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isFormHi) "व्यवस्थापक यूज़रनेम (Admin ID) *" else "Admin Username *",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalRedPrimary
                            )
                            OutlinedTextField(
                                value = adminUser,
                                onValueChange = { adminUser = it },
                                placeholder = { Text("E.g. Admin100") },
                                modifier = Modifier.fillMaxWidth().testTag("admin_user_field"),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = "ID", tint = Color.Gray)
                                },
                                singleLine = true
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isFormHi) "सुरक्षा प्रवेश कोड (Passcode) *" else "Security Passcode *",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalRedPrimary
                            )
                            OutlinedTextField(
                                value = adminPass,
                                onValueChange = { adminPass = it },
                                placeholder = { Text("Passcode") },
                                modifier = Modifier.fillMaxWidth().testTag("admin_pass_field"),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = "Lock", tint = Color.Gray)
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val expectedUser = config.adminUsername.trim()
                                val expectedPass = config.adminPassword.trim()
                                if (adminUser.trim() == expectedUser && adminPass.trim() == expectedPass) {
                                    viewModel.setAdminLoggedIn(true)
                                    onAdminLoginSuccess()
                                } else {
                                    Toast.makeText(context, if (isFormHi) "गलत यूज़रनेम या पासवर्ड!" else "Incorrect Admin credentials! Try again.", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_submit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isFormHi) "सुरक्षित रूप से खोलें" else "Unlock Operations",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
