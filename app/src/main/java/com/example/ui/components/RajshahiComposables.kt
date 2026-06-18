package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.geometry.CornerRadius
import com.example.data.AdEntity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.RoyalRedPrimary
import com.example.ui.theme.RoyalRedDark
import com.example.ui.theme.CardBorderColor
import com.example.ui.theme.DarkGreyText
import com.example.ui.theme.GoldLight
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

// Dynamic localization helper
fun getTxt(key: String, isHindi: Boolean): String {
    val dict = mapOf(
        "app_title" to ("RAJSHAHI" to "राजशाही"),
        "company_subtitle" to ("Dheeray Edible Private Limited" to "धीरज एडिबल प्राइवेट लिमिटेड"),
        "home" to ("Home" to "मुख्य पृष्ठ"),
        "products" to ("Products" to "हमारे उत्पाद"),
        "daily_rate" to ("Daily Rate" to "आज का भाव"),
        "notifications" to ("Notifications" to "सूचनाएं"),
        "more" to ("More" to "अन्य"),
        "about_co" to ("About Company" to "कंपनी परिचय"),
        "contact_us" to ("Contact Us" to "संपर्क करें"),
        "dealer_reg" to ("Dealer Registration" to "डीलर पंजीकरण"),
        "videos" to ("Videos" to "वीडियो गैलरी"),
        "gallery" to ("Image Gallery" to "चित्र गैलरी"),
        "downloads" to ("Downloads" to "डाउनलोड्स"),
        "settings" to ("Settings" to "सेटिंग्स"),
        "admin_panel" to ("Admin Panel" to "कंट्रोल डेस्क"),
        "select_state" to ("Select State" to "राज्य का चयन करें"),
        "select_district" to ("Select District" to "जिला का चयन करें"),
        "select_city" to ("Select City (Optional)" to "शहर का चयन करें (वैकल्पिक)"),
        "enter_code" to ("Enter 6-Digit Access Code" to "6-अंकों का एक्सेस कोड दर्ज करें"),
        "dealer_id_opt" to ("Dealer ID (Optional)" to "डीलर आईडी (वैकल्पिक)"),
        "submit" to ("Check Current Rates" to "आज का भाव देखें"),
        "lang_name" to ("English (English)" to "हिंदी (Hindi)"),
        "no_rate_title" to ("No Rate Available Today" to "आज कोई भी भाव उपलब्ध नहीं है"),
        "no_rate_desc" to ("Today's active rates have not been published yet or has expired. Please check back later." to "आज की सक्रिय दरें अभी तक प्रकाशित नहीं हुई हैं या समाप्त हो चुकी हैं।"),
        "invalid_code_title" to ("Invalid Access Code" to "अमान्य एक्सेस कोड"),
        "invalid_code_desc" to ("Please enter a correct access code or contact Dheeray Edible Private Limited for your area's code." to "कृपया सही कोड डालें या अपने क्षेत्र के कोड के लिए कंपनी से संपर्क करें।"),
        "temp_hidden" to ("Rates Temporarily Unavailable" to "भाव अस्थायी रूप से अनुपलब्ध"),
        "temp_hidden_desc" to ("Today's daily rates are temporarily hidden by the administrator. Contact company office." to "व्यवस्थापक द्वारा आज की दरें कुछ समय के लिए रोकी गई हैं। कंपनी से संपर्क करें।"),
        "enter_details" to ("Register as authorized RAJSHAHI dealer" to "अधिकृत राजशाही डीलर पंजीकरण फॉर्म"),
        "dealer_name" to ("Dealer Name" to "डीलर का नाम"),
        "biz_name" to ("Business Name" to "दुकान/फर्म का नाम"),
        "mobile_no" to ("Mobile Number" to "मोबाइल नंबर"),
        "state" to ("State" to "राज्य"),
        "district" to ("District" to "जिला"),
        "city" to ("City / Town" to "शहर / कस्बा"),
        "address" to ("Full Address" to "पूरा पता"),
        "submit_reg" to ("Submit Registration Form" to "पंजीकरण विवरण भेजें"),
        "reg_success" to ("Registration Details Sent!" to "पंजीकरण विवरण भेज दिया गया!"),
        "reg_success_desc" to ("Thank you. Dheeray Edible Pvt Ltd admin will verify your details and activate your dealer ID shortly." to "धन्यवाद। धीरज एडिबल प्रा० लि० प्रशासन जल्द ही आपके विवरण सत्यापित कर डीलर आईडी सक्रिय करेगा।"),
        "vision" to ("Our Vision" to "हमारा विजन"),
        "mission" to ("Our Mission" to "हमारा मिशन"),
        "quality_commitment" to ("Quality & Food Safety" to "गुणवत्ता और खाद्य सुरक्षा"),
        "infrastructure" to ("Infrastructure & Technology" to "बुनियादी ढांचा और तकनीक"),
        "call_now" to ("Call Toll-Free/Direct" to "सीधे कॉल करें"),
        "whatsapp_chat" to ("WhatsApp Inquiry" to "व्हाट्सएप पूछताछ"),
        "email_us" to ("Email Office" to "ईमेल भेजें"),
        "locate_us" to ("Find on Google Maps" to "मैप्स पर दिशा जानें"),
        "brochure" to ("Premium Product Booklet PDF" to "उत्पाद विवरण पुस्तिका PDF"),
        "certificates" to ("Food Safety Authority Certificates" to "गुणवत्ता प्रमाण पत्र"),
        "catalogue" to ("Wholesale Price List Catalog" to "थोक रेट सूची कैटलॉग"),
        "download_btn" to ("Download / View" to "डाउनलोड करें / देखें")
    )
    val pair = dict[key] ?: return key
    return if (isHindi) pair.second else pair.first
}

// Gorgeous FMCG Adaptive Brand Header TopBar - Professional Polish Theme
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajshahiTopBar(
    isHindi: Boolean,
    customLogoUrl: String,
    onLanguageToggle: () -> Unit,
    onMenuClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    TopAppBar(
        modifier = Modifier.border(width = (0.5).dp, color = CardBorderColor),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = RoyalRedPrimary,
            navigationIconContentColor = DarkGreyText,
            actionIconContentColor = DarkGreyText
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Branded Dynamic Mini Logo Icon
                BrandLogo(
                    customLogoUrl = customLogoUrl,
                    isHindi = isHindi,
                    modifier = Modifier.size(38.dp)
                )
                Column {
                    Text(
                        text = getTxt("app_title", isHindi),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        color = RoyalRedPrimary,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = getTxt("company_subtitle", isHindi),
                        fontSize = 8.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 8.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("drawer_menu_button")
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = DarkGreyText)
            }
        },
        actions = {
            IconButton(
                onClick = onLanguageToggle,
                modifier = Modifier.testTag("lang_toggle_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(GoldLight)
                        .border(1.dp, GoldSecondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHindi) "EN" else "हि",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldSecondary
                    )
                }
            }
            IconButton(
                onClick = onAdminClick,
                modifier = Modifier.testTag("admin_header_button")
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Area", tint = RoyalRedPrimary)
            }
        }
    )
}

// Programmatic High-Contrast FMCG Icon Drawing Composable to avoid missing image file bugs
@Composable
fun ProductGraphic(imageResName: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFFDEBD0))
                )
            )
            .border(2.dp, GoldSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        val infiniteTransition = rememberInfiniteTransition()
        val bounce by infiniteTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .graphicsLayer(scaleX = bounce, scaleY = bounce)
        ) {
            val width = size.width
            val height = size.height

            when (imageResName) {
                "atta" -> {
                    // Wheat sheaf / bag drawing
                    drawRoundRect(
                        color = RoyalRedPrimary,
                        topLeft = Offset(width * 0.25f, height * 0.3f),
                        size = Size(width * 0.5f, height * 0.55f),
                        cornerRadius = CornerRadius(16f, 16f),
                        style = Stroke(width = 6f)
                    )
                    // Decorative inner wheat rays
                    drawLine(
                        color = GoldSecondary,
                        start = Offset(width * 0.5f, height * 0.15f),
                        end = Offset(width * 0.5f, height * 0.75f),
                        strokeWidth = 6f
                    )
                    drawLine(
                        color = GoldSecondary,
                        start = Offset(width * 0.5f, height * 0.4f),
                        end = Offset(width * 0.35f, height * 0.3f),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = GoldSecondary,
                        start = Offset(width * 0.5f, height * 0.5f),
                        end = Offset(width * 0.65f, height * 0.4f),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = GoldSecondary,
                        start = Offset(width * 0.5f, height * 0.6f),
                        end = Offset(width * 0.35f, height * 0.5f),
                        strokeWidth = 5f
                    )
                    // Grain seed shapes
                    drawCircle(color = GoldSecondary, radius = 8f, center = Offset(width * 0.5f, height * 0.25f))
                }
                "maida" -> {
                    // Beautiful pure white cooking mixing bowl and sieve cloud
                    drawArc(
                        color = Color(0xFF34495E),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(width * 0.25f, height * 0.45f),
                        size = Size(width * 0.5f, height * 0.35f)
                    )
                    // Fluffy white maida mountain
                    drawArc(
                        color = Color.White,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(width * 0.3f, height * 0.32f),
                        size = Size(width * 0.4f, height * 0.3f),
                        style = Stroke(width = 8f)
                    )
                    drawCircle(color = Color.White, radius = 10f, center = Offset(width * 0.45f, height * 0.42f))
                    drawCircle(color = Color.White, radius = 12f, center = Offset(width * 0.55f, height * 0.38f))
                }
                "suji" -> {
                    // Semolina grains inside gold standard medal shape
                    drawCircle(
                        color = GoldSecondary,
                        radius = width * 0.32f,
                        center = Offset(width * 0.5f, height * 0.5f),
                        style = Stroke(width = 5f)
                    )
                    // Draw mini dots representing suji granules
                    val dots = listOf(
                        Offset(width * 0.4f, height * 0.4f),
                        Offset(width * 0.6f, height * 0.42f),
                        Offset(width * 0.5f, height * 0.52f),
                        Offset(width * 0.42f, height * 0.6f),
                        Offset(width * 0.58f, height * 0.58f),
                        Offset(width * 0.52f, height * 0.35f),
                        Offset(width * 0.48f, height * 0.45f),
                        Offset(width * 0.45f, height * 0.5f)
                    )
                    dots.forEach { centerPoint ->
                        drawCircle(color = Color(0xFFE59866), radius = 6f, center = centerPoint)
                    }
                }
                "rava" -> {
                    // Cereal grain bundle layout
                    drawOval(
                        color = RoyalRedPrimary,
                        topLeft = Offset(width * 0.32f, height * 0.22f),
                        size = Size(width * 0.36f, height * 0.56f),
                        style = Stroke(width = 4f)
                    )
                    drawLine(
                        color = GoldSecondary,
                        start = Offset(width * 0.5f, height * 0.2f),
                        end = Offset(width * 0.5f, height * 0.8f),
                        strokeWidth = 4f
                    )
                    for (i in 1..4) {
                        val yOffset = height * (0.28f + i * 0.1f)
                        drawLine(color = GoldSecondary, start = Offset(width * 0.5f, yOffset), end = Offset(width * 0.36f, yOffset - 15f), strokeWidth = 4f)
                        drawLine(color = GoldSecondary, start = Offset(width * 0.5f, yOffset), end = Offset(width * 0.64f, yOffset - 15f), strokeWidth = 4f)
                    }
                }
                "choker" -> {
                    // Field green leaf healthy cattle feed brand look
                    drawRoundRect(
                        color = Color(0xFF27AE60),
                        topLeft = Offset(width * 0.28f, height * 0.28f),
                        size = Size(width * 0.44f, height * 0.48f),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = Stroke(width = 5f)
                    )
                    // Leaves inside
                    val path = Path().apply {
                        moveTo(width * 0.5f, height * 0.68f)
                        quadraticTo(width * 0.34f, height * 0.5f, width * 0.5f, height * 0.36f)
                        quadraticTo(width * 0.66f, height * 0.5f, width * 0.5f, height * 0.68f)
                    }
                    drawPath(path = path, color = Color(0xFF2E7D32))
                }
                else -> {
                    // Dynamic Ad banner layout visual
                    val grad = Brush.sweepGradient(
                        colors = listOf(RoyalRedPrimary, GoldSecondary, RoyalRedPrimary)
                    )
                    drawCircle(
                        brush = grad,
                        radius = width * 0.35f,
                        center = Offset(width * 0.5f, height * 0.5f),
                        style = Stroke(width = 8f)
                    )
                    drawCircle(color = RoyalRedPrimary, radius = 12f, center = Offset(width * 0.5f, height * 0.5f))
                }
            }
        }
    }
}

// Automatic Premium Advertisement Banner Slider Composable
@Composable
fun RajshahiBannerSlider(ads: List<AdEntity>, isHindi: Boolean, onVideoClick: (String) -> Unit) {
    if (ads.isEmpty()) return

    var currentIdx by remember { mutableStateOf(0) }

    LaunchedEffect(ads) {
        while (true) {
            delay(5000)
            if (ads.isNotEmpty()) {
                currentIdx = (currentIdx + 1) % ads.size
            }
        }
    }

    val ad = ads.getOrNull(currentIdx) ?: return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = RoyalRedDark)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Creative visual background gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(RoyalRedPrimary, RoyalRedDark),
                            center = Offset(300f, 150f),
                            radius = 600f
                        )
                    )
            )

            // Inner graphic frame
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(end = 6.dp)
                ) {
                    // Badge
                    Surface(
                        color = GoldSecondary,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = if (ad.isFestivalPoster) "FESTIVAL SPECIAL" else if (ad.isOfferPoster) "BEST DEAL" else "PRODUCT SPOTLIGHT",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = if (isHindi) ad.titleHi else ad.titleEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 3,
                        lineHeight = 18.sp,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (ad.videoUrl.isNotEmpty()) {
                        Button(
                            onClick = { onVideoClick(ad.videoUrl) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldSecondary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PlayCircleFilled, contentDescription = "Watch video", modifier = Modifier.size(16.dp), tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WATCH AD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }

                // Visual side graphic representation of wheat sheaf of Rajshahi brand
                Box(
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    ProductGraphic(
                        imageResName = ad.imageUrl,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
            }
        }
    }
}

// Responsive Brand Logo with local vector drawings mimicking the custom requested image or loading admin's customized override image.
@Composable
fun BrandLogo(
    customLogoUrl: String,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    if (customLogoUrl.isNotEmpty()) {
        AsyncImage(
            model = customLogoUrl,
            contentDescription = "Rajshahi Corporate Logo",
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, GoldSecondary, RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        BoxWithConstraints(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .border(2.dp, GoldSecondary, RoundedCornerShape(16.dp))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            val width = maxWidth
            
            // Derive responsive scaling ratios
            val mainTextSize = (width.value * 0.16f).coerceIn(12f, 48f).sp
            val subTextSize = (width.value * 0.055f).coerceIn(6f, 15f).sp
            val badgePaddingHorizontal = (width.value * 0.08f).dp
            val badgePaddingVertical = (width.value * 0.03f).dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Ornate red medallion/badge frame mirroring the royal rajshahi emblem
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFE74C3C), Color(0xFF900C3F))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFFF39C12), Color(0xFFF1C40F), Color(0xFFF39C12))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = badgePaddingHorizontal, vertical = badgePaddingVertical),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "राजशाही",
                        fontSize = mainTextSize,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(1.5f, 1.5f),
                                blurRadius = 3f
                            )
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isHindi) "धीराय एडिबल प्राइवेट लिमिटेड" else "Dheeray Edible Private Limited",
                    fontSize = subTextSize,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

