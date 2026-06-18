package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.data.*
import com.example.ui.AppViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AdminMainDashboard(viewModel: AppViewModel, onBackClick: () -> Unit) {
    val configByDb = viewModel.appConfig.collectAsState().value
    val isHindi = configByDb.currentLang == "hi"

    val products by viewModel.allProducts.collectAsState()
    val rates by viewModel.allRates.collectAsState()
    val notices by viewModel.allNotices.collectAsState()
    val logs by viewModel.allLogs.collectAsState()
    val registeredUsers by viewModel.allRegisteredUsers.collectAsState()

    var activeSubScreen by remember { mutableStateOf("menu") }

    val context = LocalContext.current

    // Modal forms active states
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddRateDialog by remember { mutableStateOf(false) }
    var showAddNoticeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWhiteBackground)
    ) {
        // Simple secure admin desk header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2C3E50)) // Dark slate executive color
                .statusBarsPadding()
                .padding(vertical = 14.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (activeSubScreen == "menu") onBackClick() else activeSubScreen = "menu"
                    },
                    modifier = Modifier.testTag("admin_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (activeSubScreen == "menu") "RAJSHAHI Admin Desk" else "Admin: ${activeSubScreen.uppercase()}",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (activeSubScreen == "menu") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = {
                            viewModel.setAdminLoggedIn(false)
                            onBackClick()
                            Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("LOGOUT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Button(
                        onClick = {
                            viewModel.resetToDefaults()
                            Toast.makeText(context, "Database refreshed with default FMCG catalog", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldSecondary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("RESET DB", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        when (activeSubScreen) {
            "rates" -> RatesPanelScreen(viewModel, onAddNewClick = { showAddRateDialog = true })
            "products" -> ProductsPanelScreen(viewModel, onAddNewClick = { showAddProductDialog = true })
            "notices" -> NoticesPanelScreen(viewModel, onAddNewClick = { showAddNoticeDialog = true })
            "logs" -> LogsPanelScreen(viewModel)
            "credentials" -> AdminCredentialsScreen(viewModel, onBack = { activeSubScreen = "menu" })
            "customers" -> AdminCustomersPanelScreen(viewModel)
            "logos" -> AdminLogosPanelScreen(viewModel)
            else -> {
                // Dashboard Menu Hub
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Quick Stats strip
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatCard(modifier = Modifier.weight(1f), title = "Active Products", count = products.size.toString(), color = Color(0xFF2E4053))
                            StatCard(modifier = Modifier.weight(1f), title = "Active Rates", count = rates.filter { it.status == "Active" }.size.toString(), color = Color(0xFF27AE60))
                            StatCard(modifier = Modifier.weight(1f), title = "Customers", count = registeredUsers.size.toString(), color = Color(0xFF2980B9))
                        }
                    }

                    // Emergency Toggle cards
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Emergency Security Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RoyalRedPrimary)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Hide All Today's Rates", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Hides rates instantly for all dealers and locations.", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Switch(
                                        checked = configByDb.hideAllRatesEmergency,
                                        onCheckedChange = { viewModel.setEmergencyHideRates(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = RoyalRedPrimary, checkedTrackColor = RoyalRedPrimary.copy(alpha = 0.5f))
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorderColor)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Application Maintenance Mode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Blocks all customer tabs with a maintenance card.", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Switch(
                                        checked = configByDb.isMaintenanceMode,
                                        onCheckedChange = { viewModel.setMaintenanceMode(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFE67E22), checkedTrackColor = Color(0xFFE67E22).copy(alpha = 0.5f))
                                    )
                                }
                            }
                        }
                    }

                    // Large easy layout admin sub-screen launchers
                    item {
                        Text("Administrative Sub-panels", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminHubLauncherRow(Icons.Default.CurrencyRupee, "Manage Today's Rates", "Add, edit, publish daily rate sheets", Color(0xFF27AE60)) { activeSubScreen = "rates" }
                            AdminHubLauncherRow(Icons.Default.People, "Manage Logged-in Customers", "View, filter and block/unblock customers", Color(0xFF2980B9)) { activeSubScreen = "customers" }
                            AdminHubLauncherRow(Icons.Default.Palette, "Manage Logos & Brand Assets", "Modify application icon, product graphics and branding", Color(0xFFD35400)) { activeSubScreen = "logos" }
                            AdminHubLauncherRow(Icons.Default.Inventory2, "Manage Product Catalog", "Control Atta, Maida, Suji, Rava products details", Color(0xFFC62828)) { activeSubScreen = "products" }
                            AdminHubLauncherRow(Icons.Default.ContactMail, "Sent Broadcast Notices", "Send notifications and scheme reminders", Color(0xFF8E44AD)) { activeSubScreen = "notices" }
                            AdminHubLauncherRow(Icons.Default.Assignment, "Activity Logs & Operations History", "Check secure chronological audit data", Color(0xFF7F8C8D)) { activeSubScreen = "logs" }
                            AdminHubLauncherRow(Icons.Default.AdminPanelSettings, "Change Admin Credentials", "Update secure Admin ID and login passcode", Color(0xFFE67E22)) { activeSubScreen = "credentials" }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog insertions
    if (showAddProductDialog) {
        AdminAddProductDialog(viewModel, onDismiss = { showAddProductDialog = false })
    }
    if (showAddRateDialog) {
        AdminAddRateDialog(viewModel, onDismiss = { showAddRateDialog = false })
    }
    if (showAddNoticeDialog) {
        AdminAddNoticeDialog(viewModel, onDismiss = { showAddNoticeDialog = false })
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, count: String, color: Color) {
    Card(
        modifier = modifier.shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Text(text = count, fontSize = 21.sp, fontWeight = FontWeight.Black, color = color, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun AdminHubLauncherRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    iconColor: Color,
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
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconColor)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGreyText)
                Text(text = desc, fontSize = 11.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Go", tint = Color.LightGray)
        }
    }
}

// Sub screen 1: Today's Daily Rates
@Composable
fun RatesPanelScreen(viewModel: AppViewModel, onAddNewClick: () -> Unit) {
    val rates by viewModel.allRates.collectAsState()
    val products by viewModel.allProducts.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Published Rates Catalog", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(
                onClick = onAddNewClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD TODAY'S RATE", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (rates.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No rates registered yet. Click top button to create one.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rates) { rate ->
                    val product = products.find { it.id == rate.productId }
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = product?.nameEn ?: "Product ID: ${rate.productId}", fontWeight = FontWeight.Black, fontSize = 13.sp)
                                if (rate.isForRate) {
                                    Text(text = "GLOBAL FOR RATE (All States & Districts)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RoyalRedPrimary)
                                } else {
                                    Text(text = "${rate.state} -> ${rate.district}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(text = "Pack: ${rate.packingSize} | Date: ${rate.date}", fontSize = 11.sp, color = Color.DarkGray)
                                Text(text = "Status: ${rate.status.uppercase()}", color = if (rate.status == "Active") Color(0xFF27AE60) else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "₹${rate.rate}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = RoyalRedPrimary)
                                IconButton(onClick = { viewModel.deleteRate(rate.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Sub Screen 2: Products Catalogue editor
@Composable
fun ProductsPanelScreen(viewModel: AppViewModel, onAddNewClick: () -> Unit) {
    val products by viewModel.allProducts.collectAsState()
    var editingProduct by remember { mutableStateOf<com.example.data.ProductEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Flour Products Editor", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(
                onClick = onAddNewClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD NEW PRODUCT", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(products) { prod ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingProduct = prod }
                        .shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProductGraphic(imageResName = prod.imageResName, modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = prod.nameEn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Sizes: ${prod.packingSizes}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Tap to Edit Product Details / Image", fontSize = 10.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
                        }
                        IconButton(onClick = { viewModel.deleteProduct(prod.id, prod.nameEn) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }

    editingProduct?.let { prod ->
        AdminEditProductDialog(product = prod, viewModel = viewModel, onDismiss = { editingProduct = null })
    }
}

// Sub Screen 3: Dealers verify / approvals
@Composable
fun DealersPanelScreen(viewModel: AppViewModel) {
    val dealers by viewModel.allDealers.collectAsState()
    var selectedDealerDetail by remember { mutableStateOf<DealerEntity?>(null) }
    var query by remember { mutableStateOf("") }

    val filteredDealers = dealers.filter {
        it.name.contains(query, ignoreCase = true) || it.businessName.contains(query, ignoreCase = true) || it.city.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Authorized Dealers List", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search dealers by name / shop name") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(8.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") }
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredDealers) { d ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedDealerDetail = d }
                        .shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = d.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = d.businessName, fontSize = 12.sp, color = Color.DarkGray)
                            Text(text = "${d.city}, ${d.state}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Badge(
                            containerColor = when (d.status) {
                                "Approved" -> Color(0xFFD4EFDF)
                                "Rejected" -> Color(0xFFFADBD8)
                                else -> Color(0xFFFCF3CF)
                            },
                            contentColor = when (d.status) {
                                "Approved" -> Color(0xFF27AE60)
                                "Rejected" -> Color(0xFFC0392B)
                                else -> Color(0xFFD4AC0D)
                            }
                        ) {
                            Text(text = d.status.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
            }
        }
    }

    selectedDealerDetail?.let { d ->
        Dialog(onDismissRequest = { selectedDealerDetail = null }) {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dealer Registration Details", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    DealerLabelRow("Dealer Name", d.name)
                    DealerLabelRow("Business Name", d.businessName)
                    DealerLabelRow("Phone Number", d.mobileNumber)
                    DealerLabelRow("City / State", "${d.city}, ${d.state}")
                    DealerLabelRow("Full Address", d.address)
                    DealerLabelRow("Status", d.status)

                    Spacer(modifier = Modifier.height(20.dp))

                    if (d.status == "Pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    viewModel.approveDealer(d)
                                    selectedDealerDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("APPROVE", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    viewModel.rejectDealer(d)
                                    selectedDealerDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("REJECT", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                viewModel.deleteDealer(d.id, d.name)
                                selectedDealerDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("DELETE")
                        }
                        Button(
                            onClick = { selectedDealerDetail = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("CLOSE")
                        }
                    }

                }
            }
        }
    }
}

@Composable
fun DealerLabelRow(label: String, valStr: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
        Text(text = valStr, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = DarkGreyText)
    }
}

// Sub Screen 4: Codes management
@Composable
fun CodePanelScreen(viewModel: AppViewModel, onAddNewClick: () -> Unit) {
    val codes by viewModel.allLocationCodes.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Authorization Codes Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(
                onClick = onAddNewClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("GENERATE CODE", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(codes) { code ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "District Code: ${code.district}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "State: ${code.state}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Access Code: ${code.accessCode}", fontWeight = FontWeight.Black, color = RoyalRedPrimary, fontSize = 14.sp)
                        }
                        IconButton(onClick = { viewModel.deleteCode(code.id, code.district) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// Sub Screen 5: Notices Management
@Composable
fun NoticesPanelScreen(viewModel: AppViewModel, onAddNewClick: () -> Unit) {
    val notices by viewModel.allNotices.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("In-app Announcement Board", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Button(
                onClick = onAddNewClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = "Push", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SEND NOTIFICATION", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notices) { notice ->
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = notice.titleEn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Type: ${notice.type} | Date: ${notice.date}", fontSize = 11.sp, color = Color.Gray)
                        }
                        IconButton(onClick = { viewModel.deleteNotice(notice.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// Sub Screen 6: Operation logs auditing
@Composable
fun LogsPanelScreen(viewModel: AppViewModel) {
    val logs by viewModel.allLogs.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Chronological Operation Logs", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            TextButton(onClick = { viewModel.clearAllLogs() }) {
                Text("CLEAR HISTORY", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            items(logs) { log ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(text = "• ${log.actionEn}", fontSize = 11.sp, color = DarkGreyText)
                    Text(
                        text = java.text.SimpleDateFormat("hh:mm:ss a, dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp)),
                        fontSize = 9.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                    )
                    HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f), modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

// Helper to copy selected Uri to app-internal persistent file storage
fun copyUriToLocalFile(context: android.content.Context, uri: android.net.Uri, fileName: String): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val targetDir = java.io.File(context.filesDir, "product_images").apply {
            if (!exists()) mkdirs()
        }
        val file = java.io.File(targetDir, fileName)
        file.outputStream().use { outputStream ->
            inputStream.use { it.copyTo(outputStream) }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// Modal Dialog 1: Add product form
@Composable
fun AdminAddProductDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var nameEn by remember { mutableStateOf("") }
    var nameHi by remember { mutableStateOf("") }
    var descEn by remember { mutableStateOf("") }
    var descHi by remember { mutableStateOf("") }
    var sizes by remember { mutableStateOf("बोरी") }
    var qualEn by remember { mutableStateOf("") }
    var qualHi by remember { mutableStateOf("") }
    var imgKey by remember { mutableStateOf("atta") }
    var customImageUrl by remember { mutableStateOf("") }

    val context = LocalContext.current
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val extension = context.contentResolver.getType(uri)?.split("/")?.lastOrNull() ?: "jpg"
            val fileName = "prod_${System.currentTimeMillis()}.$extension"
            val localPath = copyUriToLocalFile(context, uri, fileName)
            if (localPath != null) {
                customImageUrl = localPath
                Toast.makeText(context, "Image selected successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to load image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Add New Brand Product", fontWeight = FontWeight.Black, fontSize = 16.sp, color = RoyalRedPrimary)

                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Product name (EN)") })
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("उत्पाद नाम (HI)") })
                OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (EN)") })
                OutlinedTextField(value = descHi, onValueChange = { descHi = it }, label = { Text("विवरण (HI)") })
                OutlinedTextField(value = sizes, onValueChange = { sizes = it }, label = { Text("Packing details (e.g. बोरी)") })
                OutlinedTextField(value = qualEn, onValueChange = { qualEn = it }, label = { Text("Quality info (EN)") })
                OutlinedTextField(value = qualHi, onValueChange = { qualHi = it }, label = { Text("गुणवत्ता विवरण (HI)") })
                
                Spacer(modifier = Modifier.height(4.dp))
                Text("Product Custom Image (गैलरी से उत्पाद का फोटो)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DarkGreyText)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    colors = CardDefaults.cardColors(containerColor = SoftWhiteBackground),
                    border = BorderStroke(1.dp, CardBorderColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (customImageUrl.trim().isNotEmpty()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductGraphic(imageResName = customImageUrl, modifier = Modifier.size(75.dp))
                                Column {
                                    Text("Image Selected!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PriceUpGreen)
                                    Text("Click here to change photos", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Add Icon", tint = RoyalRedPrimary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("SELECT IMAGE FROM GALLERY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalRedPrimary)
                                Text("गैलरी या फ़ाइल से फोटो सिलेक्ट करें (4K)", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Text("Or Select template icon preset type if no photo is chosen:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("atta", "maida", "suji", "rava", "choker").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (imgKey == tag && customImageUrl.isEmpty()) GoldSecondary else SoftWhiteBackground)
                                .clickable { 
                                    imgKey = tag
                                    customImageUrl = "" // Reset custom image if preset selected
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tag, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val finalImg = if (customImageUrl.trim().isNotEmpty()) customImageUrl.trim() else imgKey
                        viewModel.addProduct(nameEn, nameHi, descEn, descHi, sizes, qualEn, qualHi, finalImg)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary)
                ) {
                    Text("SAVE PRODUCT")
                }
            }
        }
    }
}

@Composable
fun AdminEditProductDialog(product: com.example.data.ProductEntity, viewModel: AppViewModel, onDismiss: () -> Unit) {
    var nameEn by remember { mutableStateOf(product.nameEn) }
    var nameHi by remember { mutableStateOf(product.nameHi) }
    var descEn by remember { mutableStateOf(product.descEn) }
    var descHi by remember { mutableStateOf(product.descHi) }
    var sizes by remember { mutableStateOf(product.packingSizes) }
    var qualEn by remember { mutableStateOf(product.qualityEn) }
    var qualHi by remember { mutableStateOf(product.qualityHi) }
    var imgKey by remember { mutableStateOf(product.imageResName) }

    val context = LocalContext.current
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            val extension = context.contentResolver.getType(uri)?.split("/")?.lastOrNull() ?: "jpg"
            val fileName = "prod_${System.currentTimeMillis()}.$extension"
            val localPath = copyUriToLocalFile(context, uri, fileName)
            if (localPath != null) {
                imgKey = localPath
                Toast.makeText(context, "Image selected successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to load image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Edit Brand Product Details", fontWeight = FontWeight.Black, fontSize = 16.sp, color = RoyalRedPrimary)

                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Product name (EN)") })
                OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("उत्पाद नाम (HI)") })
                OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (EN)") })
                OutlinedTextField(value = descHi, onValueChange = { descHi = it }, label = { Text("विवरण (HI)") })
                OutlinedTextField(value = sizes, onValueChange = { sizes = it }, label = { Text("Packing details (e.g. बोरी)") })
                OutlinedTextField(value = qualEn, onValueChange = { qualEn = it }, label = { Text("Quality info (EN)") })
                OutlinedTextField(value = qualHi, onValueChange = { qualHi = it }, label = { Text("गुणवत्ता विवरण (HI)") })
                
                Spacer(modifier = Modifier.height(4.dp))
                Text("Product Custom Image (गैलरी से उत्पाद का फोटो)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DarkGreyText)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    colors = CardDefaults.cardColors(containerColor = SoftWhiteBackground),
                    border = BorderStroke(1.dp, CardBorderColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val isCustomSelected = imgKey.startsWith("/") || imgKey.contains("://")
                        if (isCustomSelected) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductGraphic(imageResName = imgKey, modifier = Modifier.size(75.dp))
                                Column {
                                    Text("Image Selected!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PriceUpGreen)
                                    Text("Click here to change photos", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Add Icon", tint = RoyalRedPrimary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("SELECT IMAGE FROM GALLERY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalRedPrimary)
                                Text("गैलरी या फ़ाइल से फोटो सिलेक्ट करें (4K)", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Text("Or Select template preset key design:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("atta", "maida", "suji", "rava", "choker").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (imgKey == tag) GoldSecondary else SoftWhiteBackground)
                                .clickable { imgKey = tag }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tag, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.updateProduct(
                            product.copy(
                                nameEn = nameEn,
                                nameHi = nameHi,
                                descEn = descEn,
                                descHi = descHi,
                                packingSizes = sizes,
                                qualityEn = qualEn,
                                qualityHi = qualHi,
                                imageResName = imgKey.trim()
                            )
                        )
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary)
                ) {
                    Text("UPDATE PRODUCT")
                }
            }
        }
    }
}
@Composable
fun AdminAddRateDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    val products by viewModel.allProducts.collectAsState()
    val rates by viewModel.allRates.collectAsState()

    var stateInput by remember { mutableStateOf("Uttar Pradesh") }
    var districtInput by remember { mutableStateOf("Varanasi") }
    var isGlobalFor by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }

    // Map to hold rate values for each product
    var rateMap by remember { mutableStateOf(mapOf<Int, String>()) }

    // Fetch and pre-populate rates whenever State, District, isGlobalFor, or rates list updates!
    LaunchedEffect(stateInput, districtInput, isGlobalFor, rates) {
        val targetState = if (isGlobalFor) "FOR" else stateInput
        val targetDistrict = if (isGlobalFor) "FOR" else districtInput

        val filteredRates = rates.filter {
            it.state.trim().equals(targetState.trim(), ignoreCase = true) &&
            it.district.trim().equals(targetDistrict.trim(), ignoreCase = true)
        }
        val newMap = products.associate { p ->
            val lastRate = filteredRates.filter { it.productId == p.id }.maxByOrNull { it.id }
            p.id to (lastRate?.rate?.toInt()?.toString() ?: "")
        }
        rateMap = newMap
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Publish All Rates (एक साथ भाव लोड करें)",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = RoyalRedPrimary
                )

                if (products.isEmpty()) {
                    Text("Please configure products first.", color = Color.Red, fontSize = 12.sp)
                } else {
                    // Type selector
                    Text("Select Style (शैली चुनें)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DarkGreyText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("District Wise", "Global FOR").forEach { style ->
                            val selected = if (style == "Global FOR") isGlobalFor else !isGlobalFor
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) GoldSecondary else SoftWhiteBackground)
                                    .clickable { isGlobalFor = (style == "Global FOR") }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(style, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (!isGlobalFor) {
                        // 1. STATE SELECTOR
                        com.example.ui.components.OrnateDropdownSelector(
                            label = "राज्य (State)",
                            selectedValue = stateInput,
                            options = com.example.ui.components.IndiaStatesAndDistricts.keys.toList().sorted(),
                            onValueChange = {
                                stateInput = it
                                districtInput = ""
                            },
                            placeholder = "Select State"
                        )

                        // 2. DISTRICT SELECTOR
                        if (stateInput.isNotEmpty()) {
                            com.example.ui.components.OrnateDropdownSelector(
                                label = "जिला (District)",
                                selectedValue = districtInput,
                                options = com.example.ui.components.IndiaStatesAndDistricts[stateInput] ?: emptyList(),
                                onValueChange = { districtInput = it },
                                placeholder = "Select District"
                            )
                        }
                    }

                    if (isGlobalFor || (stateInput.isNotEmpty() && districtInput.isNotEmpty())) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "WhatsApp Style Pricing Sheet (सभी भाव एक साथ लिखें):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        products.forEach { p ->
                            val previousRateEntity = rates.filter {
                                val targetState = if (isGlobalFor) "FOR" else stateInput
                                val targetDistrict = if (isGlobalFor) "FOR" else districtInput
                                it.state.trim().equals(targetState.trim(), ignoreCase = true) &&
                                it.district.trim().equals(targetDistrict.trim(), ignoreCase = true) &&
                                it.productId == p.id
                            }.maxByOrNull { it.id }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SoftWhiteBackground, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    ProductGraphic(imageResName = p.imageResName, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(p.nameHi, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGreyText)
                                        Text(p.nameEn, fontSize = 11.sp, color = Color.Gray)
                                        if (previousRateEntity != null) {
                                            Text(
                                                text = "Last Price: ₹${previousRateEntity.rate.toInt()}",
                                                fontSize = 11.sp,
                                                color = RoyalRedPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = rateMap[p.id] ?: "",
                                    onValueChange = { newValue ->
                                        rateMap = rateMap + (p.id to newValue)
                                    },
                                    placeholder = { Text("₹ भाव") },
                                    label = { Text("भाव") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.width(96.dp).height(50.dp),
                                    textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    singleLine = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Daily Password / आज का पासवर्ड (Optional)") },
                            placeholder = { Text("E.g. UP100") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 14.sp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val targetState = if (isGlobalFor) "FOR" else stateInput
                                val targetDistrict = if (isGlobalFor) "FOR" else districtInput

                                products.forEach { p ->
                                    val rateVal = rateMap[p.id]?.toDoubleOrNull()
                                    if (rateVal != null && rateVal > 0) {
                                        // Auto-calculate difference compared to last rate
                                        val prevRateEntity = rates.filter {
                                            it.state.trim().equals(targetState.trim(), ignoreCase = true) &&
                                            it.district.trim().equals(targetDistrict.trim(), ignoreCase = true) &&
                                            it.productId == p.id
                                        }.maxByOrNull { it.id }

                                        val prevVal = prevRateEntity?.rate ?: 0.0
                                        val diffVal = rateVal - prevVal
                                        val diffStr = if (prevRateEntity == null) "0" else {
                                            if (diffVal > 0) "+₹${diffVal.toInt()}" else if (diffVal < 0) "-₹${kotlin.math.abs(diffVal).toInt()}" else "0"
                                        }

                                        viewModel.addRate(
                                            productId = p.id,
                                            state = targetState,
                                            district = targetDistrict,
                                            city = targetDistrict, // Simple city equal to district name
                                            rate = rateVal,
                                            size = p.packingSizes.split(",").firstOrNull()?.trim() ?: "बोरी",
                                            noteEn = "",
                                            noteHi = "",
                                            status = "Active",
                                            diff = diffStr,
                                            isForRate = isGlobalFor,
                                            ratePassword = passwordInput
                                        )
                                    }
                                }
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("PUBLISH ALL PRICING (एक साथ भाव लोड करें)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Modal Dialog 3: Generate access codes
@Composable
fun AdminAddCodeDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var state by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Generate Area Access Code", fontWeight = FontWeight.Black, fontSize = 16.sp, color = RoyalRedPrimary)

                com.example.ui.components.OrnateDropdownSelector(
                    label = "State Name",
                    selectedValue = state,
                    options = com.example.ui.components.IndiaStatesAndDistricts.keys.toList().sorted(),
                    onValueChange = {
                        state = it
                        district = ""
                        city = ""
                    },
                    placeholder = "Select Indian State"
                )

                if (state.isNotEmpty()) {
                    com.example.ui.components.OrnateDropdownSelector(
                        label = "District Name",
                        selectedValue = district,
                        options = com.example.ui.components.IndiaStatesAndDistricts[state] ?: emptyList(),
                        onValueChange = {
                            district = it
                            city = it // default city name to district name for user convenience
                        },
                        placeholder = "Select District"
                    )
                }


                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { if (it.length <= 6) code = it },
                        label = { Text("6-Digit Code") },
                        modifier = Modifier.weight(1.2f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            code = (100000..999999).random().toString()
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldSecondary),
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text("AUTO-GEN", fontSize = 11.sp, color = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.addCode(state, district, city, code)
                        onDismiss()
                    },
                    enabled = state.isNotEmpty() && district.isNotEmpty() && city.isNotEmpty() && code.length == 6,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary)
                ) {
                    Text("ACTIVATE LOC CODE")
                }
            }
        }
    }
}

// Modal Dialog 4: Post announcement notice
@Composable
fun AdminAddNoticeDialog(viewModel: AppViewModel, onDismiss: () -> Unit) {
    var titleEn by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var textEn by remember { mutableStateOf("") }
    var textHi by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("News") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Post Broadcast Notification", fontWeight = FontWeight.Black, fontSize = 16.sp, color = RoyalRedPrimary)

                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") })
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("शीर्षक (HI)") })
                OutlinedTextField(value = textEn, onValueChange = { textEn = it }, label = { Text("Message Body (EN)") })
                OutlinedTextField(value = textHi, onValueChange = { textHi = it }, label = { Text("संदेश विवरण (HI)") })

                Text("Notice Urgency Category", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("News", "Offer", "Alert").forEach { t ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (type == t) GoldSecondary else SoftWhiteBackground)
                                .clickable { type = t }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(t, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.addNotice(titleEn, titleHi, textEn, textHi, type)
                        onDismiss()
                    },
                    enabled = titleEn.isNotEmpty() && textEn.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary)
                ) {
                    Text("PUBLISH BROADCAST")
                }
            }
        }
    }
}

@Composable
fun AdminCredentialsScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val config by viewModel.appConfig.collectAsState()
    val isHindi = config.currentLang == "hi"

    var currentUsername by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }

    var newUsername by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newShopkeeperPassword by remember { mutableStateOf("") }
    var newLogoUrl by remember { mutableStateOf("") }

    LaunchedEffect(config.shopkeeperPassword) {
        newShopkeeperPassword = config.shopkeeperPassword
    }

    LaunchedEffect(config.customLogoUrl) {
        newLogoUrl = config.customLogoUrl
    }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isHindi) "क्रेडेंशियल और गोपनीयता बदलें" else "Change Admin & Shopkeeper Credentials",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkGreyText
            )
            Text(
                text = if (isHindi) "व्यवस्थापक या दुकानदार दरों का पासवर्ड अपडेट करने के लिए अपना विवरण दर्ज करें।" else "Provide current Admin login info, then adjust admin metadata or shopkeeper rate credentials.",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isHindi) "चरण 1: वर्तमान व्यवस्थापक विवरण सत्यापित करें" else "Step 1: Authenticate Admin Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = RoyalRedPrimary
                    )

                    OutlinedTextField(
                        value = currentUsername,
                        onValueChange = { currentUsername = it },
                        label = { Text(if (isHindi) "वर्तमान यूज़रनेम" else "Current Username") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text(if (isHindi) "वर्तमान पासवर्ड" else "Current Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isHindi) "चरण 2: नया व्यवस्थापक क्रेडेंशियल (वैकल्पिक)" else "Step 2: New Admin Credentials",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF27AE60)
                    )

                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text(if (isHindi) "नया यूज़रनेम" else "New Username") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text(if (isHindi) "नया पासवर्ड" else "New Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isHindi) "चरण 3: दुकानदार दरों का पासवर्ड कस्टमाइज़ करें" else "Step 3: Shopkeeper Rates Password",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFFE67E22)
                    )
                    Text(
                        text = if (isHindi) "यह पासवर्ड दुकानदारों को दर स्क्रीन में प्रवेश करने पर भाव देखने की अनुमति देता है।" else "Used by shopkeepers when entering state/district to unlock published price sheets.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = newShopkeeperPassword,
                        onValueChange = { newShopkeeperPassword = it },
                        label = { Text(if (isHindi) "नया दुकानदार पासवर्ड" else "Shopkeeper Rates Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isHindi) "चरण 4: ब्रांड लोगो बदलें (वैकल्पिक)" else "Step 4: Custom Brand Logo (Optional)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF9B59B6)
                    )
                    Text(
                        text = if (isHindi) "ऐप आइकन (सजावटी) और मुख्य पृष्ठ का लोगो बदलने के लिए एक नया छवि लिंक दर्ज करें। खाली रखने पर हमारा शाही डिफ़ॉल्ट लोगो दिखाया जाएगा।" else "Provide an image web URL to dynamically override the brand logo on the home and splash screen, or clear it to use the default ornate Rajshahi logo.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = newLogoUrl,
                        onValueChange = { newLogoUrl = it },
                        label = { Text(if (isHindi) "कस्टम ब्रांड लोगो URL" else "Custom Brand Logo URL") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                        placeholder = { Text("https://example.com/logo.png") }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isHindi) "रद्द करें" else "Cancel", color = DarkGreyText)
                }

                Button(
                    onClick = {
                        val currentExpectedUser = config.adminUsername.trim()
                        val currentExpectedPass = config.adminPassword.trim()

                        if (currentUsername.trim() != currentExpectedUser || currentPassword.trim() != currentExpectedPass) {
                            Toast.makeText(context, if (isHindi) "वर्तमान क्रेडेंशियल गलत हैं!" else "Current credentials do not match!", Toast.LENGTH_LONG).show()
                        } else {
                            val finalUser = if (newUsername.trim().isNotEmpty()) newUsername.trim() else currentExpectedUser
                            val finalPass = if (newPassword.trim().isNotEmpty()) newPassword.trim() else currentExpectedPass
                            
                            viewModel.updateAdminCredentials(finalUser, finalPass)
                            
                            if (newShopkeeperPassword.trim().isNotEmpty()) {
                                viewModel.updateShopkeeperPassword(newShopkeeperPassword.trim())
                            }
                            
                            viewModel.updateCustomLogoUrl(newLogoUrl.trim())
                            
                            Toast.makeText(context, if (isHindi) "विवरण सफलतापूर्वक अपडेट किए गए!" else "Credentials and custom logo successfully changed!", Toast.LENGTH_LONG).show()
                            onBack()
                        }
                    },
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isHindi) "सहेजें" else "Save Changes")
                }
            }
        }
    }
}

@Composable
fun AdminCustomersPanelScreen(viewModel: AppViewModel) {
    val users by viewModel.allRegisteredUsers.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Registered Customers", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGreyText)
                Text("${users.size} total customer devices active", fontSize = 11.sp, color = Color.Gray)
            }
        }

        if (users.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No customer logins registered yet.", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(users.size) { idx ->
                    val user = users[idx]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(1.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGreyText)
                                    Row(
                                        modifier = Modifier.padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = "phone", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                        Text(text = user.phone, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }

                                // Status indicator chip
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (user.isBlocked) Color(0xFFFEE2E2) else Color(0xFFD1FAE5))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (user.isBlocked) "Blocked" else "Active",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (user.isBlocked) Color(0xFFDC2626) else Color(0xFF059669)
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = CardBorderColor.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Storefront, contentDescription = "store", tint = RoyalRedPrimary, modifier = Modifier.size(13.dp))
                                        Text(text = "Shop: ${user.shopType}", fontSize = 12.sp, color = DarkGreyText, fontWeight = FontWeight.Medium)
                                    }
                                    Text(text = "Lang: ${user.preferredLang.uppercase()} | Active: ${user.loginTime}", fontSize = 10.sp, color = Color.Gray)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.toggleUserBlock(user)
                                            val msg = if (user.isBlocked) "User unblocked successfully!" else "User blocked successfully!"
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (user.isBlocked) Color(0xFF10B981) else Color(0xFFEF4444)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = if (user.isBlocked) "Unblock" else "Block Device",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.deleteUser(user)
                                            Toast.makeText(context, "User deleted from active panel records", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "delete", tint = Color.Gray, modifier = Modifier.size(17.dp))
                                    }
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
fun AdminLogosPanelScreen(viewModel: AppViewModel) {
    val configByDb = viewModel.appConfig.collectAsState().value
    val context = LocalContext.current

    var appLogoInput by remember { mutableStateOf(configByDb.appLogoUrl) }
    var productLogoInput by remember { mutableStateOf(configByDb.productDefaultLogoUrl) }
    var companyLogoInput by remember { mutableStateOf(configByDb.companyLogoUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Personalized Media Hub", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGreyText)
        Text("Manage all graphical elements and corporate preset logos globally from this consolidated hub control.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))

        // Previews row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Active Media Previews", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalRedPrimary)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = appLogoInput,
                            contentDescription = "App Logo preview",
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("App Icon", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = productLogoInput,
                            contentDescription = "Product Logo preview",
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("Product Default", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = companyLogoInput,
                            contentDescription = "Company Logo preview",
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("Company Info", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        // Card edits
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                
                // Form 1: App logo
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("1. App Icon / Onboarding Logo URL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGreyText)
                    OutlinedTextField(
                        value = appLogoInput,
                        onValueChange = { appLogoInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("config_app_logo_url"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Text("Enter URL of app logo appearing in Onboarding/Login screen", fontSize = 10.sp, color = Color.Gray)
                }

                HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))

                // Form 2: Product default
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("2. Products Pack Image Preset URL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGreyText)
                    OutlinedTextField(
                        value = productLogoInput,
                        onValueChange = { productLogoInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("config_prod_logo_url"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Text("Enter image URL to act as package generic representation if detail lacks image resource path.", fontSize = 10.sp, color = Color.Gray)
                }

                HorizontalDivider(color = CardBorderColor.copy(alpha = 0.5f))

                // Form 3: Company logo
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("3. Corporate Contact Logo Graphic URL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGreyText)
                    OutlinedTextField(
                        value = companyLogoInput,
                        onValueChange = { companyLogoInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("config_comp_logo_url"),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Text("Corporate identity stamp used on about facilities cards & map panels.", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                viewModel.updateLogoUrls(
                    appLogoInput.trim(),
                    productLogoInput.trim(),
                    companyLogoInput.trim()
                )
                Toast.makeText(context, "Dynamic asset configuration updated successfully!", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_logos_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalRedPrimary),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Publish Custom Assets Branding Config", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
