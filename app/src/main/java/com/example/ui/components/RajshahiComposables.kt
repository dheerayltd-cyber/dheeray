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
    onMenuClick: () -> Unit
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
        }
    )
}

// Programmatic High-Contrast FMCG Icon Drawing Composable to avoid missing image file bugs
@Composable
fun ProductGraphic(imageResName: String, modifier: Modifier = Modifier) {
    val trimmed = imageResName.trim()
    val isUrl = trimmed.startsWith("http://") || 
                trimmed.startsWith("https://") || 
                trimmed.startsWith("content://") || 
                trimmed.startsWith("file://") || 
                trimmed.contains("/") || 
                trimmed.contains(".")

    if (isUrl) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, GoldSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = trimmed,
                contentDescription = "Product Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White, Color(0xFFFAF9F6))
                    )
                )
                .border(2.dp, GoldSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            val infiniteTransition = rememberInfiniteTransition()
            val bounce by infiniteTransition.animateFloat(
                initialValue = 0.97f,
                targetValue = 1.03f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .graphicsLayer(scaleX = bounce, scaleY = bounce)
            ) {
                val width = size.width
                val height = size.height

                // 1. Determine background sack colors & text based on type
                val baseColor1: Color
                val baseColor2: Color
                val labelColor: Color
                val brandingText: String
                val brandingTextHindi: String

                when (trimmed) {
                    "atta" -> {
                        baseColor1 = Color(0xFFF5E4C3) // Warm golden wheat bagging color
                        baseColor2 = Color(0xFFE5C493)
                        labelColor = RoyalRedPrimary
                        brandingText = "ATTA"
                        brandingTextHindi = "राजशाही आटा"
                    }
                    "maida" -> {
                        baseColor1 = Color(0xFFF9F9FB) // Pristine bleached white paper bag
                        baseColor2 = Color(0xFFEDEFF2)
                        labelColor = Color(0xFF1B4F72)
                        brandingText = "MAIDA"
                        brandingTextHindi = "राजशाही मैदा"
                    }
                    "suji" -> {
                        baseColor1 = Color(0xFFFEF9E7) // Semolina bright cream yellow bag
                        baseColor2 = Color(0xFFFAD7A0)
                        labelColor = Color(0xFF1E8449)
                        brandingText = "SUJI"
                        brandingTextHindi = "राजशाही सूजी"
                    }
                    "rava" -> {
                        baseColor1 = Color(0xFFFCF3CF) // Light golden-tan standard sack
                        baseColor2 = Color(0xFFF4D03F)
                        labelColor = Color(0xFF78281F)
                        brandingText = "RAVA"
                        brandingTextHindi = "राजशाही रवा"
                    }
                    "choker" -> {
                        baseColor1 = Color(0xFFE5E7E9) // Bio cattle feed coarse jute/rough look
                        baseColor2 = Color(0xFFBDC3C7)
                        labelColor = Color(0xFF5D4037)
                        brandingText = "CHOKER"
                        brandingTextHindi = "राजशाही चोकर"
                    }
                    else -> {
                        baseColor1 = Color(0xFFF5CBA7)
                        baseColor2 = Color(0xFFD35400)
                        labelColor = RoyalRedPrimary
                        brandingText = "FLOUR"
                        brandingTextHindi = "राजशाही उत्पाद"
                    }
                }

                // 2. Draw the exact custom 3D Bori (Flour Sack) silhouette path
                val boriPath = Path().apply {
                    // Top-left tied corner (ear 1)
                    moveTo(width * 0.28f, height * 0.16f)
                    quadraticTo(width * 0.23f, height * 0.10f, width * 0.16f, height * 0.08f)
                    quadraticTo(width * 0.19f, height * 0.17f, width * 0.26f, height * 0.19f)
                    
                    // Left neck constriction
                    quadraticTo(width * 0.34f, height * 0.21f, width * 0.34f, height * 0.24f)
                    
                    // Left body bulb expanding outwards
                    quadraticTo(width * 0.16f, height * 0.50f, width * 0.22f, height * 0.85f)
                    
                    // Saggy bottom curved base
                    quadraticTo(width * 0.50f, height * 0.90f, width * 0.78f, height * 0.85f)
                    
                    // Right body bulb expanding outwards
                    quadraticTo(width * 0.84f, height * 0.50f, width * 0.66f, height * 0.24f)
                    
                    // Right constriction & top-right tied corner (ear 2)
                    quadraticTo(width * 0.66f, height * 0.21f, width * 0.74f, height * 0.19f)
                    quadraticTo(width * 0.81f, height * 0.17f, width * 0.84f, height * 0.08f)
                    quadraticTo(width * 0.77f, height * 0.10f, width * 0.72f, height * 0.16f)
                    
                    // Concave top collar dipping slightly
                    quadraticTo(width * 0.50f, height * 0.20f, width * 0.28f, height * 0.16f)
                }

                // Fill the bori sack structure with soft 3D shading
                drawPath(
                    path = boriPath,
                    brush = Brush.linearGradient(
                        colors = listOf(baseColor1, baseColor2),
                        start = Offset(0f, 0f),
                        end = Offset(width, height)
                    )
                )

                // Give the bori a subtle 3D border outline
                drawPath(
                    path = boriPath,
                    color = Color.Black.copy(alpha = 0.15f),
                    style = Stroke(width = 3f)
                )

                // 3. Draw premium tied neck ropes/burlap thread wraps
                drawArc(
                    color = Color(0xFF78281F),
                    startAngle = 170f,
                    sweepAngle = 200f,
                    useCenter = false,
                    topLeft = Offset(width * 0.33f, height * 0.21f),
                    size = Size(width * 0.34f, height * 0.04f),
                    style = Stroke(width = 5f)
                )

                // 4. Draw inside premium product brand certificate sticker
                val stickerTop = height * 0.32f
                val stickerHeight = height * 0.44f
                val stickerWidth = width * 0.44f
                val stickerLeft = width * 0.28f

                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(stickerLeft, stickerTop),
                    size = Size(stickerWidth, stickerHeight),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = labelColor,
                    topLeft = Offset(stickerLeft + 4f, stickerTop + 4f),
                    size = Size(stickerWidth - 8f, stickerHeight - 8f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 3f)
                )

                // 5. Draw decorative Wheat/FMCG motifs inside sticker based on type
                when (trimmed) {
                    "atta", "rava" -> {
                        // Golden wheat stalk curve
                        drawLine(
                            color = labelColor,
                            start = Offset(width * 0.5f, height * 0.65f),
                            end = Offset(width * 0.5f, height * 0.72f),
                            strokeWidth = 3f
                        )
                        drawCircle(color = GoldSecondary, radius = 5f, center = Offset(width * 0.46f, height * 0.67f))
                        drawCircle(color = GoldSecondary, radius = 5f, center = Offset(width * 0.54f, height * 0.67f))
                        drawCircle(color = GoldSecondary, radius = 5f, center = Offset(width * 0.44f, height * 0.63f))
                        drawCircle(color = GoldSecondary, radius = 5f, center = Offset(width * 0.56f, height * 0.63f))
                    }
                    "maida" -> {
                        // Pure refined flour cloud inside
                        drawCircle(color = Color(0xFFE5E7E9), radius = 10f, center = Offset(width * 0.5f, height * 0.66f))
                        drawCircle(color = Color(0xFFE5E7E9), radius = 7f, center = Offset(width * 0.45f, height * 0.67f))
                        drawCircle(color = Color(0xFFE5E7E9), radius = 7f, center = Offset(width * 0.55f, height * 0.67f))
                    }
                    "suji" -> {
                        // Semolina granules
                        drawCircle(color = GoldSecondary, radius = 4f, center = Offset(width * 0.46f, height * 0.65f))
                        drawCircle(color = GoldSecondary, radius = 4f, center = Offset(width * 0.54f, height * 0.66f))
                        drawCircle(color = GoldSecondary, radius = 3f, center = Offset(width * 0.50f, height * 0.68f))
                        drawCircle(color = GoldSecondary, radius = 4f, center = Offset(width * 0.51f, height * 0.63f))
                    }
                    "choker" -> {
                        // Organic Leaf shapes
                        val pathLeaf = Path().apply {
                            moveTo(width * 0.5f, height * 0.70f)
                            quadraticTo(width * 0.42f, height * 0.65f, width * 0.5f, height * 0.60f)
                            quadraticTo(width * 0.58f, height * 0.65f, width * 0.5f, height * 0.70f)
                        }
                        drawPath(path = pathLeaf, color = labelColor)
                    }
                }

                // 6. Draw branding textual indicators "RAJSHAHI" and the bag item
                // Draw decorative red/brand banner inside bag
                drawRect(
                    color = labelColor,
                    topLeft = Offset(width * 0.32f, height * 0.38f),
                    size = Size(width * 0.36f, height * 0.18f)
                )

                // Gold star icons for the Premium certification
                drawCircle(color = GoldSecondary, radius = 3f, center = Offset(width * 0.5f, height * 0.35f))
                drawCircle(color = GoldSecondary, radius = 3f, center = Offset(width * 0.45f, height * 0.35f))
                drawCircle(color = GoldSecondary, radius = 3f, center = Offset(width * 0.55f, height * 0.35f))
            }

            // Overlay English name on sticker
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.42f)
                    .padding(top = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val textColor = when (trimmed) {
                    "atta" -> RoyalRedPrimary
                    "maida" -> Color(0xFF1B4F72)
                    "suji" -> Color(0xFF1E8449)
                    "rava" -> Color(0xFF78281F)
                    "choker" -> Color(0xFF5D4037)
                    else -> RoyalRedPrimary
                }

                Text(
                    text = "RAJSHAHI",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 17.dp)
                )

                val displaySub = when (trimmed) {
                    "atta" -> "ATTA"
                    "maida" -> "MAIDA"
                    "suji" -> "SUJI"
                    "rava" -> "RAVA"
                    "choker" -> "CHOKER"
                    else -> "FLOUR"
                }

                Text(
                    text = displaySub,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                val displayHi = when (trimmed) {
                    "atta" -> "आटा"
                    "maida" -> "मैदा"
                    "suji" -> "सूजी"
                    "rava" -> "रवा"
                    "choker" -> "चोकर"
                    else -> "उत्पाद"
                }

                Text(
                    text = displayHi,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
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

// Global predefined list of 28 states of India and their major districts/cities for automatic UI selection.
val IndiaStatesAndDistricts: Map<String, List<String>> = mapOf(
    "Andhra Pradesh" to listOf(
        "Alluri Sitharama Raju", "Anakapalli", "Ananthapuramu", "Annamayya", "Bapatla", 
        "Chittoor", "East Godavari", "Eluru", "Guntur", "Kakinada", 
        "Krishna", "Kurnool", "NTR", "Nandyal", "Nellore", 
        "Palnadu", "Parvathipuram Manyam", "Prakasam", "Srikakulam", "Sri Satya Sai", 
        "Tirupati", "Visakhapatnam", "Vizianagaram", "West Godavari", "Amberdkar Konaseema", "Kadapa"
    ),
    "Arunachal Pradesh" to listOf(
        "Anjaw", "Changlang", "Dibang Valley", "East Kameng", "East Siang", 
        "Itanagar Capital Complex", "Kamle", "Keyi Panyor", "Kra Daadi", "Kurung Kumey", 
        "Lepa Rada", "Longding", "Lower Dibang Valley", "Lower Siang", "Lower Subansiri", 
        "Namsai", "Pakke Kessang", "Papum Pare", "Shi Yomi", "Siang", 
        "Tawang", "Tirap", "Upper Siang", "Upper Subansiri", "West Kameng", "West Siang"
    ),
    "Assam" to listOf(
        "Bajali", "Baksa", "Barpeta", "Biswanath", "Bongaigaon", 
        "Cachar", "Charaideo", "Chirang", "Darrang", "Dhemaji", 
        "Dhubri", "Dibrugarh", "Dima Hasao", "Goalpara", "Golaghat", 
        "Hailakandi", "Hojai", "Jorhat", "Kamrup", "Kamrup Metropolitan", 
        "Karbi Anglong", "Karimganj", "Kokrajhar", "Lakhimpur", "Majuli", 
        "Morigaon", "Nagaon", "Nalbari", "Sivasagar", "Sonitpur", 
        "South Salmara-Mankachar", "Tamulpur", "Tinsukia", "Udalguri", "West Karbi Anglong"
    ),
    "Bihar" to listOf(
        "Araria", "Arwal", "Aurangabad", "Banka", "Begusarai", 
        "Bhagalpur", "Bhojpur", "Buxar", "Darbhanga", "East Champaran", 
        "Gaya", "Gopalganj", "Jamui", "Jehanabad", "Kaimur", 
        "Katihar", "Khagaria", "Kishanganj", "Lakhisarai", "Madhepura", 
        "Madhubani", "Munger", "Muzaffarpur", "Nalanda", "Nawada", 
        "Patna", "Purnia", "Rohtas", "Saharsa", "Samastipur", 
        "Saran", "Sheikhpura", "Sheohar", "Sitamarhi", "Siwan", 
        "Supaul", "Vaishali", "West Champaran"
    ),
    "Chhattisgarh" to listOf(
        "Balod", "Balodabazar-Bhatapara", "Balrampur", "Bastar", "Bemetara", 
        "Bijapur", "Bilaspur", "Dantewada", "Dhamtari", "Durg", 
        "Gariaband", "Gaurela-Pendra-Marwahi", "Janjgir-Champa", "Jashpur", "Kanker", 
        "Kawardha", "Khairagarh-Chhuikhadan-Gandai", "Kondagaon", "Korba", "Koriya", 
        "Mahasamund", "Manendragarh-Chirmiri-Bharatpur", "Mohla-Manpur-Ambagarh Chowki", "Mungeli", "Narayanpur", 
        "Raigarh", "Raipur", "Rajnandgaon", "Sarangarh-Bilaigarh", "Shakti", 
        "Sukma", "Surajpur", "Surguja"
    ),
    "Goa" to listOf("North Goa", "South Goa"),
    "Gujarat" to listOf(
        "Ahmedabad", "Amreli", "Anand", "Aravalli", "Banaskantha", 
        "Bharuch", "Bhavnagar", "Botad", "Chhota Udepur", "Dahod", 
        "Dang", "Devbhumi Dwarka", "Gandhinagar", "Gir Somnath", "Jamnagar", 
        "Junagadh", "Kheda", "Kutch", "Mahisagar", "Mehsana", 
        "Morbi", "Narmada", "Navsari", "Panchmahal", "Patan", 
        "Porbandar", "Rajkot", "Sabarkantha", "Surat", "Surendranagar", 
        "Tapi", "Vadodara", "Valsad"
    ),
    "Haryana" to listOf(
        "Ambala", "Bhiwani", "Charkhi Dadri", "Faridabad", "Fatehabad", 
        "Gurugram", "Hisar", "Jhajjar", "Jind", "Kaithal", 
        "Karnal", "Kurukshetra", "Mahendragarh", "Nuh", "Palwal", 
        "Panchkula", "Panipat", "Rewari", "Rohtak", "Sirsa", 
        "Sonipat", "Yamunanagar"
    ),
    "Himachal Pradesh" to listOf(
        "Bilaspur", "Chamba", "Hamirpur", "Kangra", "Kinnaur", 
        "Kullu", "Lahaul and Spiti", "Mandi", "Shimla", "Sirmaur", 
        "Solan", "Una"
    ),
    "Jharkhand" to listOf(
        "Bokaro", "Chatra", "Deoghar", "Dhanbad", "Dumka", 
        "East Singhbhum", "Garhwa", "Giridih", "Godda", "Gumla", 
        "Hazaribagh", "Jamtara", "Khunti", "Koderma", "Latehar", 
        "Lohardaga", "Pakur", "Palamu", "Ramgarh", "Ranchi", 
        "Sahibganj", "Seraikela Kharsawan", "Simdega", "West Singhbhum"
    ),
    "Karnataka" to listOf(
        "Bagalkot", "Ballari", "Belagavi", "Bengaluru Rural", "Bengaluru Urban", 
        "Bidar", "Chamarajanagar", "Chikkaballapur", "Chikkamagaluru", "Chitradurga", 
        "Dakshina Kannada", "Davanagere", "Dharwad", "Gadag", "Hassan", 
        "Haveri", "Kalaburagi", "Kodagu", "Kolar", "Koppal", 
        "Mandya", "Mysuru", "Raichur", "Ramanagara", "Shivamogga", 
        "Tumakuru", "Udupi", "Uttara Kannada", "Vijayanagara", "Vijayapura", 
        "Yadgir"
    ),
    "Kerala" to listOf(
        "Alappuzha", "Ernakulam", "Idukki", "Kannur", "Kasaragod", 
        "Kollam", "Kottayam", "Kozhikode", "Malappuram", "Palakkad", 
        "Pathanamthitta", "Thiruvananthapuram", "Thrissur", "Wayanad"
    ),
    "Madhya Pradesh" to listOf(
        "Agar Malwa", "Alirajpur", "Anuppur", "Ashoknagar", "Balaghat", 
        "Barwani", "Betul", "Bhind", "Bhopal", "Burhanpur", 
        "Chhatarpur", "Chhindwara", "Damoh", "Datia", "Dewas", 
        "Dhar", "Dindori", "Guna", "Gwalior", "Harda", 
        "Narmadapuram", "Indore", "Jabalpur", "Jhabua", "Katni", "Khandwa", 
        "Khargone", "Maihar", "Mandla", "Mandsaur", "Mauganj", 
        "Morena", "Narsinghpur", "Neemuch", "Niwari", 
        "Pandhurna", "Panna", "Raisen", "Rajgarh", "Ratlam", 
        "Rewa", "Sagar", "Satna", "Sehore", "Seoni", 
        "Shahdol", "Shajapur", "Sheopur", "Shivpuri", "Sidhi", 
        "Singrauli", "Tikamgarh", "Ujjain", "Umaria", "Vidisha"
    ),
    "Maharashtra" to listOf(
        "Ahmednagar (Ahilyanagar)", "Akola", "Amravati", "Beed", "Bhandara", 
        "Buldhana", "Chandrapur", "Chhatrapati Sambhajinagar", "Dhule", "Gadchiroli", 
        "Gondia", "Hingoli", "Jalgaon", "Jalna", "Kolhapur", 
        "Latur", "Mumbai City", "Mumbai Suburban", "Nagpur", "Nanded", 
        "Nandurbar", "Nashik", "Osmanabad (Dharashiv)", "Palghar", "Parbhani", 
        "Pune", "Raigad", "Ratnagiri", "Sangli", "Satara", 
        "Sindhudurg", "Solapur", "Thane", "Wardha", "Washim", 
        "Yavatmal"
    ),
    "Manipur" to listOf(
        "Bishnupur", "Chandel", "Churachandpur", "Imphal East", "Imphal West", 
        "Jiribam", "Kakching", "Kamjong", "Kangpokpi", "Noney", 
        "Pherzawl", "Senapati", "Tamenglong", "Tengnoupal", "Thoubal", 
        "Ukhrul"
    ),
    "Meghalaya" to listOf(
        "East Garo Hills", "East Jaintia Hills", "East Khasi Hills", "Eastern West Khasi Hills", "North Garo Hills", 
        "Ri Bhoi", "South Garo Hills", "South West Garo Hills", "South West Khasi Hills", "West Garo Hills", 
        "West Jaintia Hills", "West Khasi Hills"
    ),
    "Mizoram" to listOf(
        "Aizawl", "Champhai", "Hnahthial", "Khawzawl", "Kolasib", 
        "Lawngtlai", "Lunglei", "Mamit", "Saiha", "Saitual", 
        "Serchhip"
    ),
    "Nagaland" to listOf(
        "Chümoukedima", "Dimapur", "Kiphire", "Kohima", "Longleng", 
        "Mokokchung", "Mon", "Niuland", "Noklak", "Peren", 
        "Phek", "Shamator", "Tseminyu", "Tuensang", "Wokha", 
        "Zunheboto"
    ),
    "Odisha" to listOf(
        "Angul", "Balangir", "Balasore", "Bargarh", "Bhadrak", 
        "Boudh", "Cuttack", "Deogarh", "Dhenkanal", "Gajapati", 
        "Ganjam", "Jagatsinghpur", "Jajpur", "Jharsuguda", "Kalahandi", 
        "Kandhamal", "Kendrapara", "Kendujhar", "Khordha", "Koraput", 
        "Malkangiri", "Mayurbhanj", "Nabarangpur", "Nayagarh", "Nuapada", 
        "Puri", "Rayagada", "Sambalpur", "Subarnapur", "Sundargarh"
    ),
    "Punjab" to listOf(
        "Amritsar", "Barnala", "Bathinda", "Faridkot", "Fatehgarh Sahib", 
        "Fazilka", "Ferozepur", "Gurdaspur", "Hoshiarpur", "Jalandhar", 
        "Kapurthala", "Ludhiana", "Malerkotla", "Mansa", "Moga", 
        "Pathankot", "Patiala", "Rupnagar", "Sahibzada Ajit Singh Nagar (Mohali)", "Sangrur", 
        "Shahid Bhagat Singh Nagar (Nawanshahr)", "Sri Muktsar Sahib", "Tarn Taran"
    ),
    "Rajasthan" to listOf(
        "Ajmer", "Alwar", "Anupgarh", "Balotra", "Banswara", 
        "Baran", "Barmer", "Beawar", "Bharatpur", "Bhilwara", 
        "Bikaner", "Bundi", "Chittorgarh", "Churu", "Dausa", 
        "Deeg", "Dholpur", "Didwana-Kuchaman", "Dudu", "Dungarpur", 
        "Gangapur City", "Hanumangarh", "Jaipur", "Jaipur Rural", "Jaisalmer", 
        "Jalore", "Jhalawar", "Jhunjhunu", "Jodhpur", "Jodhpur Rural", 
        "Karauli", "Kekri", "Khairthal-Tijara", "Kota", "Kotputli-Behror", 
        "Nagaur", "Neem Ka Thana", "Pali", "Phalodi", "Pratapgarh", 
        "Rajsamand", "Salumbar", "Sanchore", "Sawai Madhopur", "Shahpura", 
        "Sikar", "Sirohi", "Sri Ganganagar", "Tonk", "Udaipur"
    ),
    "Sikkim" to listOf(
        "Gangtok", "Gyalshing", "Mangan", "Namchi", "Pakyong", 
        "Soreng"
    ),
    "Tamil Nadu" to listOf(
        "Ariyalur", "Chengalpattu", "Chennai", "Coimbatore", "Cuddalore", 
        "Dharmapuri", "Dindigul", "Erode", "Kallakurichi", "Kancheepuram", 
        "Karur", "Krishnagiri", "Madurai", "Mayiladuthurai", "Nagapattinam", 
        "Namakkal", "Nilgiris", "Perambalur", "Pudukkottai", "Ramanathapuram", 
        "Ranipet", "Salem", "Sivaganga", "Tenkasi", "Thanjavur", 
        "Theni", "Thoothukudi", "Tiruchirappalli", "Tirunelveli", "Tirupathur", 
        "Tiruppur", "Tiruvallur", "Tiruvannamalai", "Tiruvarur", "Vellore", 
        "Viluppuram", "Virudhunagar"
    ),
    "Telangana" to listOf(
        "Adilabad", "Bhadradri Kothagudem", "Hanamkonda", "Hyderabad", "Jagtial", 
        "Jangaon", "Jayashankar Bhupalpally", "Jogulamba Gadwal", "Kamareddy", "Karimnagar", 
        "Khammam", "Kumuram Bheem Asifabad", "Mahabubabad", "Mahabubnagar", "Mancherial", 
        "Medak", "Medchal-Malkajgiri", "Mulugu", "Nagarkurnool", "Nalgonda", 
        "Narayanpet", "Nirmal", "Nizamabad", "Peddapalli", "Rajanna Sircilla", 
        "Rangareddy", "Sangareddy", "Siddipet", "Suryapet", "Vikarabad", 
        "Wanaparthy", "Warangal", "Yadadri Bhuvanagiri"
    ),
    "Tripura" to listOf(
        "Dhalai", "Gomati", "Khowai", "North Tripura", "Sepahijala", 
        "South Tripura", "Unakoti", "West Tripura"
    ),
    "Uttar Pradesh" to listOf(
        "Agra", "Aligarh", "Ambedkar Nagar", "Amethi", "Amroha", 
        "Auraiya", "Ayodhya", "Azamgarh", "Baghpat", "Bahraich", 
        "Ballia", "Balrampur", "Banda", "Barabanki", "Bareilly", 
        "Basti", "Bhadohi", "Bijnor", "Budaun", "Bulandshahr", 
        "Chandauli", "Chitrakoot", "Deoria", "Etah", "Etawah", 
        "Farrukhabad", "Fatehpur", "Firozabad", "Gautam Buddha Nagar", "Ghaziabad", 
        "Ghazipur", "Gonda", "Gorakhpur", "Hamirpur", "Hapur", 
        "Hardoi", "Hathras", "Jalaun", "Jaunpur", "Jhansi", 
        "Kannauj", "Kanpur Dehat", "Kanpur Nagar", "Kasganj", "Kaushambi", 
        "Kheri", "Kushinagar", "Lalitpur", "Lucknow", "Maharajganj", 
        "Mahoba", "Mainpuri", "Mathura", "Mau", "Meerut", 
        "Mirzapur", "Moradabad", "Muzaffarnagar", "Pilibhit", "Pratapgarh", 
        "Prayagraj", "Raebareli", "Rampur", "Saharanpur", "Sambhal", 
        "Sant Kabir Nagar", "Shahjahanpur", "Shamli", "Shravasti", "Siddharthnagar", 
        "Sitapur", "Sonbhadra", "Sultanpur", "Unnao", "Varanasi"
    ),
    "Uttarakhand" to listOf(
        "Almora", "Bageshwar", "Chamoli", "Champawat", "Dehradun", 
        "Haridwar", "Nainital", "Pauri Garhwal", "Pithoragarh", "Rudraprayag", 
        "Tehri Garhwal", "Udham Singh Nagar", "Uttarkashi"
    ),
    "West Bengal" to listOf(
        "Alipurduar", "Bankura", "Birbhum", "Cooch Behar", "Dakshin Dinajpur", 
        "Darjeeling", "Hooghly", "Howrah", "Jalpaiguri", "Jhargram", 
        "Kalimpong", "Kolkata", "Malda", "Murshidabad", "Nadia", 
        "North 24 Parganas", "Paschim Bardhaman", "Paschim Medinipur", "Purba Bardhaman", "Purba Medinipur", 
        "Purulia", "South 24 Parganas", "Uttar Dinajpur"
    ),
    "Andaman and Nicobar Islands" to listOf("Nicobar", "North and Middle Andaman", "South Andaman"),
    "Chandigarh" to listOf("Chandigarh"),
    "Dadra and Nagar Haveli and Daman and Diu" to listOf("Dadra and Nagar Haveli", "Daman", "Diu"),
    "Delhi" to listOf("Central Delhi", "East Delhi", "New Delhi", "North Delhi", "North East Delhi", "North West Delhi", "Shahdara", "South Delhi", "South East Delhi", "South West Delhi", "West Delhi"),
    "Jammu and Kashmir" to listOf("Anantnag", "Bandipora", "Baramulla", "Budgam", "Doda", "Ganderbal", "Jammu", "Kathua", "Kishtwar", "Kulgam", "Kupwara", "Poonch", "Pulwama", "Ramban", "Reasi", "Samba", "Shopian", "Srinagar", "Udhampur"),
    "Ladakh" to listOf("Kargil", "Leh"),
    "Lakshadweep" to listOf("Lakshadweep"),
    "Puducherry" to listOf("Karaikal", "Mahé", "Puducherry", "Yanam")
)

@Composable
fun OrnateDropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select option"
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            readOnly = true,
            value = selectedValue,
            onValueChange = {},
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown indicator",
                    modifier = Modifier.clickable { expanded = !expanded }
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalRedPrimary,
                unfocusedBorderColor = CardBorderColor,
                focusedLabelColor = RoyalRedPrimary
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Overlay transparent click detector to handle dropdown trigger efficiently
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = !expanded }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(Color.White)
                .heightIn(max = 280.dp)
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(text = selectionOption, fontSize = 14.sp, color = DarkGreyText) },
                    onClick = {
                        onValueChange(selectionOption)
                        expanded = false
                    },
                    modifier = Modifier.background(Color.White)
                )
            }
        }
    }
}


