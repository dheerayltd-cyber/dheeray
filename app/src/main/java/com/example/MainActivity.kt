package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AppViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppEntry()
            }
        }
    }
}

@Composable
fun MainAppEntry() {
    val viewModel: AppViewModel = viewModel()
    val config by viewModel.appConfig.collectAsState()
    val isHindi = config.currentLang == "hi"
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsState()

    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val context = LocalContext.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

    // Password Admin login dialog trigger
    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }

    val registeredUsers by viewModel.allRegisteredUsers.collectAsState()
    LaunchedEffect(config.clientPhone, config.isClientLoggedIn, registeredUsers) {
        if (config.isClientLoggedIn) {
            val dbUser = registeredUsers.find { it.phone == config.clientPhone }
            if (dbUser != null && dbUser.isBlocked) {
                viewModel.logoutClient()
                Toast.makeText(context, if (isHindi) "आपका नंबर ब्लॉक कर दिया गया है। कृपया एडमिन से संपर्क करें।" else "Your account has been blocked. Please contact admin.", Toast.LENGTH_LONG).show()
                navController.navigate("login_onboarding") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    // Maintenance blocking check
    if (config.isMaintenanceMode && !currentRoute.startsWith("admin")) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(RoyalRedPrimary, RoyalRedDark)))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = "Maintenance",
                    tint = GoldSecondary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = if (isHindi) "सिस्टम रखरखाव कार्य" else "Application Maintenance Mode",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isHindi) 
                        "राजशाही ऐप वर्तमान में तकनीकी सुधार के अधीन है। कृपया कुछ समय बाद पुनः प्रयास करें।" 
                    else 
                        "The application is family-centric under maintenance for system upgrades. Please try again in some minutes.",
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Secret path login to let admin login and disable maintenance
                Text(
                    text = if (isHindi) "धीरज एडिबल प्राइवेट लिमिटेड" else "Dheeray Edible Private Limited",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier
                        .clickable { showAdminLoginDialog = true }
                        .padding(8.dp)
                )
            }
        }
    } else {
        // Main Navigation layout structure with sliding drawer and dynamic dynamic theme support
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute != "splash" && !currentRoute.startsWith("admin"),
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Color.White,
                    modifier = Modifier.width(300.dp)
                ) {
                    // Drawer Header Banner Design
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(RoyalRedPrimary, RoyalRedDark)))
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandLogo(
                                customLogoUrl = config.customLogoUrl,
                                isHindi = isHindi,
                                modifier = Modifier.size(54.dp)
                            )
                            Column {
                                Text(
                                    text = "RAJSHAHI FLOURS",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GoldSecondary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = if (isHindi) "धीराय एडिबल प्रा० लि०" else "Dheeray Edible Pvt Ltd",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Drawer lists entries
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        item {
                            DrawerItemRow(Icons.Default.Home, getTxt("home", isHindi), currentRoute == "home") {
                                scope.launch { drawerState.close() }
                                navController.navigate("home") { popUpTo("home") { inclusive = true } }
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.Inventory2, getTxt("products", isHindi), currentRoute == "products") {
                                scope.launch { drawerState.close() }
                                navController.navigate("products")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.CurrencyRupee, getTxt("daily_rate", isHindi), currentRoute == "rate") {
                                scope.launch { drawerState.close() }
                                navController.navigate("rate")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.Campaign, getTxt("notifications", isHindi), currentRoute == "notifications") {
                                scope.launch { drawerState.close() }
                                navController.navigate("notifications")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.PhotoLibrary, if (isHindi) "चित्र गैलरी" else "Image Gallery", currentRoute == "image_gallery") {
                                scope.launch { drawerState.close() }
                                navController.navigate("image_gallery")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.VideoLibrary, if (isHindi) "वीडियो और विज्ञापन" else "Videos & Promo", currentRoute == "videos") {
                                scope.launch { drawerState.close() }
                                navController.navigate("videos")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.Download, getTxt("downloads", isHindi), currentRoute == "downloads") {
                                scope.launch { drawerState.close() }
                                navController.navigate("downloads")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.Business, getTxt("about_co", isHindi), currentRoute == "about") {
                                scope.launch { drawerState.close() }
                                navController.navigate("about")
                            }
                            HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))
                        }
                        item {
                            DrawerItemRow(Icons.Default.ContactMail, getTxt("contact_us", isHindi), currentRoute == "contact") {
                                scope.launch { drawerState.close() }
                                navController.navigate("contact")
                            }
                        }
                    }

                    // Bottom info in drawer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Version " + config.appVersion,
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    if (currentRoute != "splash" && currentRoute != "login_onboarding" && !currentRoute.startsWith("admin")) {
                        RajshahiTopBar(
                            isHindi = isHindi,
                            customLogoUrl = config.customLogoUrl,
                            onLanguageToggle = { viewModel.toggleLanguage() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    }
                },
                bottomBar = {
                    if (currentRoute != "splash" && currentRoute != "login_onboarding" && !currentRoute.startsWith("admin")) {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == "home",
                                onClick = { navController.navigate("home") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text(getTxt("home", isHindi), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalRedPrimary, selectedTextColor = RoyalRedPrimary, indicatorColor = GoldLight)
                            )
                            NavigationBarItem(
                                selected = currentRoute == "products",
                                onClick = { navController.navigate("products") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(Icons.Default.Inventory, contentDescription = "Products") },
                                label = { Text(getTxt("products", isHindi), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalRedPrimary, selectedTextColor = RoyalRedPrimary, indicatorColor = GoldLight)
                            )
                            NavigationBarItem(
                                selected = currentRoute == "rate",
                                onClick = { navController.navigate("rate") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(Icons.Default.CurrencyRupee, contentDescription = "Rates") },
                                label = { Text(getTxt("daily_rate", isHindi), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalRedPrimary, selectedTextColor = RoyalRedPrimary, indicatorColor = GoldLight)
                            )
                            NavigationBarItem(
                                selected = currentRoute == "notifications",
                                onClick = { navController.navigate("notifications") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                                label = { Text(getTxt("notifications", isHindi), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalRedPrimary, selectedTextColor = RoyalRedPrimary, indicatorColor = GoldLight)
                            )
                            NavigationBarItem(
                                selected = currentRoute == "more" || currentRoute == "about" || currentRoute == "contact" || currentRoute == "downloads" || currentRoute == "image_gallery" || currentRoute == "videos",
                                onClick = { navController.navigate("more") { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                icon = { Icon(Icons.Default.MoreHoriz, contentDescription = "More") },
                                label = { Text(getTxt("more", isHindi), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalRedPrimary, selectedTextColor = RoyalRedPrimary, indicatorColor = GoldLight)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("splash") {
                        SplashScreen(isHindi, config) {
                            if (config.isClientLoggedIn) {
                                navController.navigate("home") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            } else {
                                navController.navigate("login_onboarding") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        }
                    }
                    composable("login_onboarding") {
                        LoginOnboardingScreen(
                            viewModel = viewModel,
                            onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo("login_onboarding") { inclusive = true }
                                }
                            },
                            onAdminLoginSuccess = {
                                navController.navigate("admin_dashboard") {
                                    popUpTo("login_onboarding") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToTab = { r -> navController.navigate(r) },
                            onNavigateToPage = { path -> navController.navigate(path) },
                            paddingValues = innerPadding
                        )
                    }
                    composable("products") {
                        ProductsScreen(viewModel = viewModel, paddingValues = innerPadding)
                    }
                    composable("rate") {
                        DailyRateScreen(viewModel = viewModel, paddingValues = innerPadding)
                    }
                    composable("notifications") {
                        NotificationsScreen(viewModel = viewModel, paddingValues = innerPadding)
                    }
                    composable("more") {
                        MoreScreen(
                            viewModel = viewModel,
                            onNavigateToPage = { path -> navController.navigate(path) },
                            onAdminLoginClick = { showAdminLoginDialog = true },
                            paddingValues = innerPadding
                        )
                    }

                    // Client secondary page additions
                    composable("about") {
                        AboutCompanyScreen(isHindi) { navController.popBackStack() }
                    }
                    composable("contact") {
                        ContactScreen(viewModel, isHindi) { navController.popBackStack() }
                    }
                    composable("downloads") {
                        DownloadsScreen(isHindi) { navController.popBackStack() }
                    }
                    composable("image_gallery") {
                        GalleryScreen(isHindi) { navController.popBackStack() }
                    }
                    composable("videos") {
                        VideoGalleryScreen(isHindi) { navController.popBackStack() }
                    }

                    // Secure operations dashboard screen
                    composable("admin_dashboard") {
                        AdminMainDashboard(viewModel) {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Admin Login dialog secure credentials flow
    if (showAdminLoginDialog) {
        Dialog(onDismissRequest = { showAdminLoginDialog = false }) {
            Card(
                modifier = Modifier
                    .fillPaddingAndWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = "Shield Lock",
                        tint = RoyalRedPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isHindi) "व्यवस्थापक कस्टमाइज़ लॉगिन" else "Operation Shield Login",
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = DarkGreyText
                    )
                    Text(
                        text = if (isHindi) "केवल अधिकृत कर्मियों के लिए" else "Enter Admin credentials to unlock control tools",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text(if (isHindi) "यूज़रनेम दर्ज करें" else "Admin Username") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_username_field"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text(if (isHindi) "प्रवेश कोड दर्ज करें" else "Admin Passcode") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_password_field"),
                        shape = RoundedCornerShape(8.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val expectedUser = config.adminUsername.trim()
                                val expectedPass = config.adminPassword.trim()
                                if (usernameInput.trim() == expectedUser && passwordInput.trim() == expectedPass) {
                                    viewModel.setAdminLoggedIn(true)
                                    showAdminLoginDialog = false
                                    usernameInput = ""
                                    passwordInput = ""
                                    navController.navigate("admin_dashboard") {
                                        launchSingleTop = true
                                    }
                                } else {
                                    Toast.makeText(context, "Incorrect Credentials. Please try again.", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("admin_submit_login_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isHindi) "प्रवेश करें" else "Unlock Panel")
                        }

                        Button(
                            onClick = {
                                showAdminLoginDialog = false
                                usernameInput = ""
                                passwordInput = ""
                            },
                            modifier = Modifier.weight(0.8f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancel", color = DarkGreyText)
                        }
                    }
                    
                    Text(
                        text = "Authorized Access Only",
                        fontSize = 9.sp,
                        color = Color.Silver,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DrawerItemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (isSelected) GoldLight else Color.Transparent)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = title,
            tint = if (isSelected) RoyalRedPrimary else Color.DarkGray,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isSelected) RoyalRedPrimary else DarkGreyText
        )
    }
}

@Composable
fun Modifier.fillPaddingAndWidth() = this
    .fillMaxWidth()
    .widthIn(max = 500.dp)
    .padding(horizontal = 8.dp)

val Color.Companion.Silver get() = Color(0xFFBDC3C7)
