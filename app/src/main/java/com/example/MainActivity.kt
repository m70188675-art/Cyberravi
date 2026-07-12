package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.StockMasterViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab(val title: String) {
    DASHBOARD("डैशबोर्ड"),
    PRODUCTS("उत्पाद प्रबंधन"),
    SALES("बिक्री और बिलिंग"),
    KHATA("उधारी खाता"),
    REPORTS("रिपोर्ट्स व इतिहास"),
    SETTINGS("सेटिंग्स व डेमो")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContent()
            }
        }
    }
}

@Composable
fun MainContent() {
    val viewModel: StockMasterViewModel = viewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val storeName by viewModel.storeName.collectAsState()
    val storeAddress by viewModel.storeAddress.collectAsState()
    val storeMobile by viewModel.storeMobile.collectAsState()

    val productsList by viewModel.products.collectAsState()
    val khataAccountsList by viewModel.khataAccounts.collectAsState()
    val transactionsList by viewModel.transactions.collectAsState()
    val cartList by viewModel.cart.collectAsState()

    // Screen Tabs
    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }

    // Dialog Visibilities & States
    var showAddProductDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }

    var showAddKhataDialog by remember { mutableStateOf(false) }

    var showPayUdhaarDialog by remember { mutableStateOf(false) }
    var selectedKhataForPayment by remember { mutableStateOf<KhataEntity?>(null) }

    var showInvoiceDialog by remember { mutableStateOf(false) }
    var activeInvoiceTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    // Setup global Toast Collector
    LaunchedEffect(key1 = viewModel.toastMessage) {
        viewModel.toastMessage.collect { (msg, _) ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    if (!isLoggedIn) {
        // LOGIN SCREEN
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(EmeraldGreen, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Stock Master Logo",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = "Stock Master लॉगिन",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "अपनी दुकान का स्मार्ट मैनेजमेंट शुरू करने के लिए लॉगिन करें",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    var username by remember { mutableStateOf("") }
                    var password by remember { mutableStateOf("") }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("यूजरनेम (Username)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("पासवर्ड (Password)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.login(username, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenHover)
                    ) {
                        Text("प्रवेश करें (Login)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "डिफ़ॉल्ट क्रेडेंशियल्स: admin / admin123",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    } else {
        // MAIN APPLICATION UI SHELL
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = storeName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(EmeraldGreen, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "स्मार्ट दुकान मैनेजर • सक्रिय",
                                fontSize = 11.sp,
                                color = EmeraldGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.logout() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = AlertRed.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Logout",
                                tint = AlertRed
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    tonalElevation = 8.dp
                ) {
                    AppTab.values().forEach { tab ->
                        val selected = currentTab == tab
                        val icon = when (tab) {
                            AppTab.DASHBOARD -> Icons.Default.Home
                            AppTab.PRODUCTS -> Icons.Default.List
                            AppTab.SALES -> Icons.Default.ShoppingCart
                            AppTab.KHATA -> Icons.Default.AccountCircle
                            AppTab.REPORTS -> Icons.Default.Assessment
                            AppTab.SETTINGS -> Icons.Default.Settings
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 9.sp, maxLines = 1) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
            ) {
                // RENDER TABS
                when (currentTab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        products = productsList,
                        khataAccounts = khataAccountsList,
                        transactions = transactionsList,
                        onSwitchTab = { currentTab = it },
                        onAddProduct = {
                            productToEdit = null
                            showAddProductDialog = true
                        },
                        onAddCustomer = {
                            showAddKhataDialog = true
                        }
                    )

                    AppTab.PRODUCTS -> ProductsScreen(
                        viewModel = viewModel,
                        products = productsList,
                        onAddProduct = {
                            productToEdit = null
                            showAddProductDialog = true
                        },
                        onEditProduct = {
                            productToEdit = it
                            showAddProductDialog = true
                        }
                    )

                    AppTab.SALES -> SalesScreen(
                        viewModel = viewModel,
                        products = productsList,
                        khataAccounts = khataAccountsList,
                        cart = cartList,
                        onCheckoutCompleted = {
                            activeInvoiceTransaction = it
                            showInvoiceDialog = true
                        }
                    )

                    AppTab.KHATA -> KhataScreen(
                        viewModel = viewModel,
                        accounts = khataAccountsList,
                        onAddCustomer = { showAddKhataDialog = true },
                        onReceivePayment = { account ->
                            selectedKhataForPayment = account
                            showPayUdhaarDialog = true
                        }
                    )

                    AppTab.REPORTS -> ReportsScreen(
                        viewModel = viewModel,
                        transactions = transactionsList,
                        onShowReceipt = {
                            activeInvoiceTransaction = it
                            showInvoiceDialog = true
                        }
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        storeName = storeName,
                        storeAddress = storeAddress,
                        storeMobile = storeMobile
                    )
                }
            }
        }
    }

    // ==========================================
    // ALL DIALOG MODAL LAYERS
    // ==========================================

    // Dialog 1: Add/Edit Product
    if (showAddProductDialog) {
        Dialog(onDismissRequest = { showAddProductDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (productToEdit == null) "नया उत्पाद जोड़ें" else "उत्पाद एडिट करें",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    var name by remember { mutableStateOf(productToEdit?.name ?: "") }
                    var unit by remember { mutableStateOf(productToEdit?.unit ?: "Pcs") }
                    var category by remember { mutableStateOf(productToEdit?.category ?: "") }
                    var costPrice by remember { mutableStateOf(productToEdit?.costPrice?.toString() ?: "") }
                    var sellingPrice by remember { mutableStateOf(productToEdit?.sellingPrice?.toString() ?: "") }
                    var stock by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "") }
                    var alertLimit by remember { mutableStateOf(productToEdit?.alertLimit?.toString() ?: "5") }
                    var expiryDate by remember { mutableStateOf(productToEdit?.expiryDate ?: "") }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("उत्पाद का नाम *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        var expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = { },
                                readOnly = true,
                                label = { Text("मापन इकाई (Unit) *") },
                                trailingIcon = {
                                    IconButton(onClick = { expanded = true }) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Units")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("Pcs", "Kg", "Ltr", "Gram", "Packet", "Box").forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u) },
                                        onClick = {
                                            unit = u
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("उत्पाद श्रेणी (Category)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = costPrice,
                            onValueChange = { costPrice = it },
                            label = { Text("खरीद दर (Cost ₹) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sellingPrice,
                            onValueChange = { sellingPrice = it },
                            label = { Text("बिक्री दर (Sell ₹) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = stock,
                            onValueChange = { stock = it },
                            label = { Text("स्टॉक मात्रा (Stock) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = alertLimit,
                            onValueChange = { alertLimit = it },
                            label = { Text("न्यूनतम अलर्ट सीमा *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("एक्सपायरी डेट (YYYY-MM-DD)") },
                        placeholder = { Text("उदा: 2026-08-15") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showAddProductDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("रद्द करें")
                        }

                        Button(
                            onClick = {
                                if (name.trim().isEmpty() || costPrice.toDoubleOrNull() == null || sellingPrice.toDoubleOrNull() == null || stock.toDoubleOrNull() == null || alertLimit.toDoubleOrNull() == null) {
                                    viewModel.showToast("कृपया सभी आवश्यक फ़ील्ड सही दर्ज करें!", "error")
                                    return@Button
                                }
                                viewModel.saveProduct(
                                    id = productToEdit?.id,
                                    name = name,
                                    unit = unit,
                                    costPrice = costPrice.toDouble(),
                                    sellingPrice = sellingPrice.toDouble(),
                                    stock = stock.toDouble(),
                                    alertLimit = alertLimit.toDouble(),
                                    category = category,
                                    expiryDate = expiryDate
                                )
                                showAddProductDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("सुरक्षित करें")
                        }
                    }
                }
            }
        }
    }

    // Dialog 2: Add Khata Customer Account
    if (showAddKhataDialog) {
        Dialog(onDismissRequest = { showAddKhataDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "नया उधारी खाता खोलें",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    var name by remember { mutableStateOf("") }
                    var phone by remember { mutableStateOf("") }
                    var balance by remember { mutableStateOf("0") }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("ग्राहक का पूरा नाम *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("मोबाइल नंबर *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = balance,
                        onValueChange = { balance = it },
                        label = { Text("प्रारंभिक शेष उधारी (Opening Udhaar) (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddKhataDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("रद्द करें")
                        }

                        Button(
                            onClick = {
                                if (name.trim().isEmpty() || phone.trim().isEmpty()) {
                                    viewModel.showToast("नाम और मोबाइल नंबर आवश्यक है!", "error")
                                    return@Button
                                }
                                val bal = balance.toDoubleOrNull() ?: 0.0
                                viewModel.saveKhataAccount(name, phone, bal)
                                showAddKhataDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("खाता खोलें")
                        }
                    }
                }
            }
        }
    }

    // Dialog 3: Pay Udhaar (Collect Credit Payment)
    if (showPayUdhaarDialog && selectedKhataForPayment != null) {
        val account = selectedKhataForPayment!!
        Dialog(onDismissRequest = { showPayUdhaarDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "उधारी भुगतान प्राप्त करें",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AlertRed
                    )

                    OutlinedTextField(
                        value = account.name,
                        onValueChange = {},
                        label = { Text("ग्राहक का नाम") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = "₹${account.balance}",
                        onValueChange = {},
                        label = { Text("वर्तमान कुल उधारी (Outstanding)") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AlertRed,
                            unfocusedTextColor = AlertRed
                        )
                    )

                    var payAmount by remember { mutableStateOf("") }

                    OutlinedTextField(
                        value = payAmount,
                        onValueChange = { payAmount = it },
                        label = { Text("प्राप्त की जा रही राशि (Amount received) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPayUdhaarDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("रद्द करें")
                        }

                        Button(
                            onClick = {
                                val amt = payAmount.toDoubleOrNull()
                                if (amt == null || amt <= 0.0) {
                                    viewModel.showToast("कृपया वैध भुगतान राशि दर्ज करें!", "error")
                                    return@Button
                                }
                                viewModel.receiveKhataPayment(account.id, amt) { pTxn ->
                                    activeInvoiceTransaction = pTxn
                                    showInvoiceDialog = true
                                }
                                showPayUdhaarDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("भुगतान जमा करें")
                        }
                    }
                }
            }
        }
    }

    // Dialog 4: Invoice Bill Printable Preview
    if (showInvoiceDialog && activeInvoiceTransaction != null) {
        val record = activeInvoiceTransaction!!
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(record.timestamp))

        // Build plain text formatted Courier-style invoice
        val receiptText = buildString {
            appendLine("====================================")
            appendLine(storeName.uppercase(Locale.getDefault()).padStart(20 + storeName.length / 2))
            appendLine(storeAddress.padStart(20 + storeAddress.length / 2))
            appendLine("मो: $storeMobile".padStart(20 + 7))
            appendLine("====================================")
            appendLine("बिल नं: ${record.id}")
            appendLine("दिनांक: $dateStr")
            appendLine("भुगतान प्रकार: ${record.paymentType}")
            appendLine("ग्राहक: ${record.customerName}")
            appendLine("------------------------------------")
            appendLine("आईटम सूची:")
            record.items.forEach { item ->
                appendLine("- ${item.name} (${item.qty} ${item.unit})")
                appendLine("  दर: ₹${item.price} | कुल: ₹${(item.price * item.qty)}")
            }
            appendLine("------------------------------------")
            appendLine("सब-टोटल: ₹${record.subtotal}")
            appendLine("छूट: -₹${record.discount}")
            appendLine("कुल देय राशि: ₹${record.totalPayable}")
            if (record.cashReceived > 0) {
                appendLine("प्राप्त नगद: ₹${record.cashReceived}")
                appendLine("वापस किए: ₹${record.changeReturned}")
            }
            appendLine("====================================")
            appendLine("     खरीदारी के लिए धन्यवाद!       ")
            appendLine("====================================")
        }

        Dialog(onDismissRequest = { showInvoiceDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)), // Cream receipt look
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "रसीद / Invoice Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                        IconButton(onClick = { showInvoiceDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }

                    // Monospace Courier-styled printed block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = receiptText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.Black,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                // Simulate Print by copying to clipboard and showing toast
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("Store Invoice", receiptText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "रसीद क्लिपबोर्ड पर कॉपी की गई! (प्रिंट रेडी)", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = InfoBlue),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("प्रिंट", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                // WhatsApp Intent Share
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, receiptText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "रसीद शेयर करें")
                                context.startActivity(shareIntent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp शेयर", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: DASHBOARD TAB
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: StockMasterViewModel,
    products: List<ProductEntity>,
    khataAccounts: List<KhataEntity>,
    transactions: List<TransactionEntity>,
    onSwitchTab: (AppTab) -> Unit,
    onAddProduct: () -> Unit,
    onAddCustomer: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // Calculations
    val totalProducts = products.size
    val totalStock = products.sumOf { it.stock }
    val totalSalesSum = transactions.sumOf { it.totalPayable }
    val lowStockCount = products.count { it.stock <= it.alertLimit }

    var expiredCount = 0
    var expiringSoonCount = 0
    products.forEach { p ->
        if (p.expiryDate.isNotEmpty()) {
            val days = getDaysToExpiry(p.expiryDate)
            if (days != null) {
                if (days < 0) expiredCount++ else if (days <= 30) expiringSoonCount++
            }
        }
    }

    val totalUdhaar = khataAccounts.sumOf { it.balance }

    // Net Profit Calculations
    var totalProfit = 0.0
    transactions.forEach { txn ->
        txn.items.forEach { item ->
            totalProfit += (item.price - item.costPrice) * item.qty
        }
        totalProfit -= txn.discount
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Low Stock / Expiry Warning Banners
        if (lowStockCount > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertAmber.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Alert", tint = AlertAmber)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("कम स्टॉक चेतावनी (Low Stock Warning!)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("आपके स्टोर में $lowStockCount उत्पादों का स्टॉक काफी कम है।", fontSize = 12.sp, color = Color.Gray)
                    }
                    TextButton(onClick = { onSwitchTab(AppTab.PRODUCTS) }) {
                        Text("देखें", color = AlertAmber, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (expiredCount > 0 || expiringSoonCount > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Alert", tint = AlertRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("एक्सपायरी चेतावनी (Expiry Alerts!)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("$expiredCount सामान एक्सपायर हो चुके हैं, और $expiringSoonCount जल्द होने वाले हैं।", fontSize = 12.sp, color = Color.Gray)
                    }
                    TextButton(onClick = { onSwitchTab(AppTab.PRODUCTS) }) {
                        Text("देखें", color = AlertRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Horizontal scrolling summary cards
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            item {
                StatCard("कुल उत्पाद", "$totalProducts", "Items", EmeraldGreen)
            }
            item {
                StatCard("कुल स्टॉक मात्रा", String.format(Locale.getDefault(), "%.1f", totalStock), "Units", InfoBlue)
            }
            item {
                StatCard("कुल बिक्री", "₹${totalSalesSum.toInt()}", "${transactions.size} बिल", EmeraldGreenHover)
            }
            item {
                StatCard("कुल शुद्ध लाभ", "₹${totalProfit.toInt()}", "Net Gain", EmeraldGreen)
            }
            item {
                StatCard("कम स्टॉक", "$lowStockCount", "रीस्टॉक करें", AlertAmber)
            }
            item {
                StatCard("एक्सपायरी अलर्ट", "${expiredCount + expiringSoonCount}", "चेतावनी सामान", AlertRed)
            }
            item {
                StatCard("बाकी उधारी", "₹${totalUdhaar.toInt()}", "${khataAccounts.size} ग्राहक", AlertRed)
            }
        }

        // Quick Actions Grid
        Text("त्वरित कार्रवाई (Quick Actions)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                title = "नया उत्पाद\nजोड़ें",
                icon = Icons.Default.Add,
                color = EmeraldGreen,
                onClick = onAddProduct,
                modifier = Modifier.weight(1f)
            )

            QuickActionButton(
                title = "बिक्री दर्ज\nकरें",
                icon = Icons.Default.ShoppingCart,
                color = EmeraldGreenHover,
                onClick = { onSwitchTab(AppTab.SALES) },
                modifier = Modifier.weight(1f)
            )

            QuickActionButton(
                title = "उधारी खाता\nखोलें",
                icon = Icons.Default.Person,
                color = AlertRed,
                onClick = onAddCustomer,
                modifier = Modifier.weight(1f)
            )
        }

        // Recent Sales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("हाल ही की बिक्री (Recent Sales)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            TextButton(onClick = { onSwitchTab(AppTab.REPORTS) }) {
                Text("सभी देखें", color = EmeraldGreenHover)
            }
        }

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("कोई हालिया बिक्री नहीं मिली।", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    transactions.take(5).forEach { record ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.items.joinToString { it.name },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${record.items.size} उत्पाद • ${record.paymentType}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "₹${record.totalPayable}",
                                fontWeight = FontWeight.Black,
                                color = EmeraldGreenHover,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, subtext: String, color: Color) {
    Card(
        modifier = Modifier
            .size(width = 120.dp, height = 110.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = color)
            Box(
                modifier = Modifier
                    .background(color.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(subtext, fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QuickActionButton(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 14.sp)
        }
    }
}

// ==========================================
// SCREEN 2: PRODUCT MANAGEMENT TAB
// ==========================================
@Composable
fun ProductsScreen(
    viewModel: StockMasterViewModel,
    products: List<ProductEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }

    val categories = products.map { it.category }.distinct().filter { it.isNotEmpty() }

    val filteredList = products.filter {
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory.isEmpty() || it.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Category Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("उत्पाद खोजें...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Dynamic category filter list
            var catExpanded by remember { mutableStateOf(false) }
            Box {
                Button(
                    onClick = { catExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Text(if (selectedCategory.isEmpty()) "सभी श्रेणियां" else selectedCategory, fontSize = 12.sp)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Categories")
                }
                DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    DropdownMenuItem(text = { Text("सभी श्रेणियां") }, onClick = {
                        selectedCategory = ""
                        catExpanded = false
                    })
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = {
                            selectedCategory = cat
                            catExpanded = false
                        })
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("कुल उत्पाद: ${filteredList.size}", fontWeight = FontWeight.Bold)
            Button(
                onClick = onAddProduct,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("नया उत्पाद")
            }
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("कोई उत्पाद नहीं मिला।", color = Color.Gray)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { prod ->
                    val isLow = prod.stock <= prod.alertLimit
                    val expInfo = getExpiryStatus(prod.expiryDate)

                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(
                            1.dp,
                            if (isLow || expInfo.status == "expired") AlertRed else if (expInfo.status == "soon") AlertAmber else Color.LightGray.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(prod.category.ifEmpty { "अन्य" }.uppercase(Locale.getDefault()), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }

                                Row {
                                    IconButton(onClick = { onEditProduct(prod) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = InfoBlue, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { viewModel.deleteProductById(prod.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }

                            Divider(modifier = Modifier.fillMaxWidth(), color = Color.LightGray.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("खरीद दर", fontSize = 10.sp, color = Color.Gray)
                                    Text("₹${prod.costPrice}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("बिक्री दर", fontSize = 10.sp, color = Color.Gray)
                                    Text("₹${prod.sellingPrice}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldGreenHover)
                                }
                                Column {
                                    Text("मुनाफ़ा", fontSize = 10.sp, color = Color.Gray)
                                    Text("₹${(prod.sellingPrice - prod.costPrice)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldGreen)
                                }
                            }

                            // Expiry Warning Badge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        when (expInfo.status) {
                                            "expired" -> AlertRed.copy(alpha = 0.1f)
                                            "soon" -> AlertAmber.copy(alpha = 0.1f)
                                            "safe" -> EmeraldGreen.copy(alpha = 0.1f)
                                            else -> Color.LightGray.copy(alpha = 0.1f)
                                        },
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("एक्सपायरी डेट:", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = if (prod.expiryDate.isEmpty()) "लागू नहीं" else "${prod.expiryDate} (${expInfo.label})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (expInfo.status) {
                                        "expired" -> AlertRed
                                        "soon" -> AlertAmber
                                        "safe" -> EmeraldGreen
                                        else -> Color.Black
                                    }
                                )
                            }

                            Divider(modifier = Modifier.fillMaxWidth(), color = Color.LightGray.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("उपलब्ध स्टॉक", fontSize = 10.sp, color = Color.Gray)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${prod.stock} ${prod.unit}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = if (isLow) AlertAmber else Color.Black
                                        )
                                        if (isLow) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(AlertRed.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("कम है", color = AlertRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Quick Stock Refill Add Actions
                                var quickRefillAmount by remember { mutableStateOf("") }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedTextField(
                                        value = quickRefillAmount,
                                        onValueChange = { quickRefillAmount = it },
                                        placeholder = { Text("+ स्टॉक") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.width(70.dp),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
                                    )
                                    IconButton(
                                        onClick = {
                                            val amt = quickRefillAmount.toDoubleOrNull()
                                            if (amt != null && amt > 0.0) {
                                                viewModel.quickAddStock(prod.id, amt)
                                                quickRefillAmount = ""
                                            } else {
                                                viewModel.showToast("वैध मात्रा दर्ज करें", "error")
                                            }
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = EmeraldGreen, contentColor = Color.White),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add")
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

// ==========================================
// SCREEN 3: BILLING SALES TAB
// ==========================================
@Composable
fun SalesScreen(
    viewModel: StockMasterViewModel,
    products: List<ProductEntity>,
    khataAccounts: List<KhataEntity>,
    cart: List<CartItem>,
    onCheckoutCompleted: (TransactionEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var sellQty by remember { mutableStateOf("1") }

    var discount by remember { mutableStateOf("") }
    var paymentType by remember { mutableStateOf("नकद") }
    var selectedCustomerId by remember { mutableStateOf("") }
    var cashReceived by remember { mutableStateOf("") }

    val subtotal = cart.sumOf { it.price * it.qty }
    val discAmt = discount.toDoubleOrNull() ?: 0.0
    val totalPayable = maxOf(0.0, subtotal - discAmt)

    val cashReceivedAmt = cashReceived.toDoubleOrNull() ?: 0.0
    val changeToReturn = if (cashReceivedAmt > 0.0 && cashReceivedAmt >= totalPayable) cashReceivedAmt - totalPayable else 0.0

    // Filter autocomplete matches
    val autocompleteMatches = if (searchQuery.isNotEmpty()) {
        products.filter { it.name.contains(searchQuery, ignoreCase = true) }
    } else emptyList()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // COLUMN 1: RECORD SALE CONTROL
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("नई बिक्री दर्ज करें (New Sale)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmeraldGreen)

            // Autocomplete Custom selector
            Box(modifier = Modifier.fillMaxWidth()) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (it.isEmpty()) selectedProduct = null
                        },
                        label = { Text("उत्पाद खोजें या चुनें *") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    selectedProduct = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (autocompleteMatches.isNotEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            LazyColumn {
                                items(autocompleteMatches) { p ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedProduct = p
                                                searchQuery = p.name
                                            }
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("स्टॉक: ${p.stock} ${p.unit} | ${p.category}", fontSize = 10.sp, color = Color.Gray)
                                        }
                                        Text("₹${p.sellingPrice}", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                    }
                                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                                }
                            }
                        }
                    }
                }
            }

            selectedProduct?.let { prod ->
                val isWeightCompatible = prod.unit == "Kg" || prod.unit == "Ltr" || prod.unit == "Gram"
                val expInfo = getExpiryStatus(prod.expiryDate)

                // Expiry warnings
                if (expInfo.status == "expired") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "❌ यह उत्पाद एक्सपायर हो चुका है! इसे बेचा नहीं जा सकता।",
                            color = AlertRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (expInfo.status == "soon") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AlertAmber.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "⚠️ सावधान! यह उत्पाद बहुत जल्द एक्सपायर होने वाला है। (${expInfo.label})",
                            color = AlertAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = "₹${prod.sellingPrice}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("दर (Rate)") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = sellQty,
                        onValueChange = { sellQty = it },
                        label = { Text("मात्रा (Quantity)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Weight Pricing Quick helpers
                if (isWeightCompatible) {
                    Text("वजन व कीमत कैलकुलेटर (Helpers)", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0.1 to "100g", 0.25 to "250g", 0.5 to "500g", 1.0 to "1 Kg").forEach { (wt, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                    .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { sellQty = wt.toString() }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("₹${(prod.sellingPrice * wt).toInt()}", fontSize = 9.sp, color = EmeraldGreenHover)
                                }
                            }
                        }
                    }
                }

                Text("उपलब्ध स्टॉक: ${prod.stock} ${prod.unit}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)

                Button(
                    onClick = {
                        val qty = sellQty.toDoubleOrNull()
                        if (qty == null || qty <= 0.0) {
                            viewModel.showToast("कृपया वैध मात्रा डालें!", "error")
                            return@Button
                        }
                        viewModel.addToCart(prod, qty)
                        searchQuery = ""
                        selectedProduct = null
                        sellQty = "1"
                    },
                    enabled = expInfo.status != "expired",
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("कार्ट में जोड़ें")
                }
            }
        }

        // COLUMN 2: CART SUMMARY & CHECKOUT
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("शॉपिंग कार्ट (${cart.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TextButton(onClick = { viewModel.clearCart() }) {
                    Text("साफ़ करें", color = AlertRed)
                }
            }

            // Cart Items Scroll
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
            ) {
                if (cart.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("कार्ट खाली है।", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(cart) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                    .border(1.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${item.qty} ${item.unit} • ₹${item.price}/${item.unit}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("₹${(item.price * item.qty)}", fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { viewModel.removeFromCart(item) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Checkout controls
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = discount,
                            onValueChange = { discount = it },
                            label = { Text("छूट (Discount ₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )

                        var pExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = paymentType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("पेमेंट प्रकार") },
                                trailingIcon = {
                                    IconButton(onClick = { pExpanded = true }) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "payment")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = pExpanded, onDismissRequest = { pExpanded = false }) {
                                listOf("नकद", "UPI", "उधारी").forEach { t ->
                                    DropdownMenuItem(text = { Text(t) }, onClick = {
                                        paymentType = t
                                        pExpanded = false
                                    })
                                }
                            }
                        }
                    }

                    if (paymentType == "उधारी") {
                        var cExpanded by remember { mutableStateOf(false) }
                        val activeCustomer = khataAccounts.find { it.id == selectedCustomerId }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = activeCustomer?.let { "${it.name} (${it.phone})" } ?: "ग्राहक चुनें...",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("खाता धारक ग्राहक *") },
                                trailingIcon = {
                                    IconButton(onClick = { cExpanded = true }) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "customers")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            DropdownMenu(expanded = cExpanded, onDismissRequest = { cExpanded = false }) {
                                khataAccounts.forEach { cust ->
                                    DropdownMenuItem(
                                        text = { Text("${cust.name} (${cust.phone})") },
                                        onClick = {
                                            selectedCustomerId = cust.id
                                            cExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = cashReceived,
                            onValueChange = { cashReceived = it },
                            label = { Text("प्राप्त नगद (Cash Received ₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .background(InfoBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .border(1.dp, InfoBlue, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text("वापस करें", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("₹${String.format(Locale.getDefault(), "%.2f", changeToReturn)}", fontWeight = FontWeight.Black, color = InfoBlue, fontSize = 14.sp)
                            }
                        }
                    }

                    // Total showcase
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("कुल देय राशि", fontSize = 11.sp, color = Color.Gray)
                            Text("₹$totalPayable", fontSize = 20.sp, fontWeight = FontWeight.Black, color = EmeraldGreenHover)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("सब-टोटल: ₹$subtotal", fontSize = 11.sp, color = Color.Gray)
                            Text("छूट: -₹$discAmt", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.checkoutCart(
                                discount = discAmt,
                                paymentType = paymentType,
                                selectedCustomerId = selectedCustomerId,
                                cashReceived = cashReceivedAmt,
                                changeReturned = changeToReturn,
                                onCompleted = onCheckoutCompleted
                            )
                            // Clear inputs
                            discount = ""
                            cashReceived = ""
                            selectedCustomerId = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Complete")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("बिल जेनरेट करें और बेचें", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: UDHAAR KHATA MANAGEMENT TAB
// ==========================================
@Composable
fun KhataScreen(
    viewModel: StockMasterViewModel,
    accounts: List<KhataEntity>,
    onAddCustomer: () -> Unit,
    onReceivePayment: (KhataEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = accounts.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.phone.contains(searchQuery)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ग्राहक का नाम / फ़ोन खोजें...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = onAddCustomer,
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("नया खाता", fontSize = 12.sp)
            }
        }

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("कोई उधारी खाता नहीं मिला।", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { acc ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(AlertRed.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = acc.name.take(1),
                                        fontWeight = FontWeight.Bold,
                                        color = AlertRed,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(acc.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("फ़ोन: ${acc.phone}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("कुल बाकी उधारी", fontSize = 10.sp, color = Color.Gray)
                                Text("₹${acc.balance}", fontWeight = FontWeight.Black, color = AlertRed, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onReceivePayment(acc) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("भुगतान प्राप्त करें", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: REPORTS & HISTORY TAB
// ==========================================
@Composable
fun ReportsScreen(
    viewModel: StockMasterViewModel,
    transactions: List<TransactionEntity>,
    onShowReceipt: (TransactionEntity) -> Unit
) {
    val totalRevenue = transactions.sumOf { it.totalPayable }
    val avgOrderVal = if (transactions.isNotEmpty()) totalRevenue / transactions.size else 0.0
    val savedDiscounts = transactions.sumOf { it.discount }

    // Segmented payments breakdown
    val cashTxns = transactions.filter { it.paymentType.contains("नकद") }
    val upiTxns = transactions.filter { it.paymentType == "UPI" }
    val udhaarTxns = transactions.filter { it.paymentType == "उधारी" }

    val cashSum = cashTxns.sumOf { it.totalPayable }
    val upiSum = upiTxns.sumOf { it.totalPayable }
    val udhaarSum = udhaarTxns.sumOf { it.totalPayable }

    val sumAll = cashSum + upiSum + udhaarSum
    val cashPct = if (sumAll > 0) (cashSum / sumAll * 100).toInt() else 0
    val upiPct = if (sumAll > 0) (upiSum / sumAll * 100).toInt() else 0
    val udhaarPct = if (sumAll > 0) (udhaarSum / sumAll * 100).toInt() else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics statistics cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("औसत रसीद (AOV)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("₹${String.format(Locale.getDefault(), "%.1f", avgOrderVal)}", fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("प्रति आर्डर खर्च", fontSize = 9.sp, color = Color.Gray)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("कुल डिस्काउंट बचत", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("₹${savedDiscounts.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = InfoBlue)
                        Text("ग्राहकों को राहत", fontSize = 9.sp, color = InfoBlue)
                    }
                }
            }
        }

        // Horizontal Segmented chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("पेमेंट प्रकार विश्लेषण", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    // Color block bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(9.dp))
                    ) {
                        if (cashPct > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(cashPct.toFloat())
                                    .background(EmeraldGreen, RoundedCornerShape(topStart = 9.dp, bottomStart = 9.dp))
                            )
                        }
                        if (upiPct > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(upiPct.toFloat())
                                    .background(InfoBlue)
                            )
                        }
                        if (udhaarPct > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(udhaarPct.toFloat())
                                    .background(AlertRed, RoundedCornerShape(topEnd = 9.dp, bottomEnd = 9.dp))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(EmeraldGreen, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("नकद: $cashPct%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(InfoBlue, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("UPI: $upiPct%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(AlertRed, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("उधारी: $udhaarPct%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Transactions History Logs Table
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ट्रांजेक्शन बुक (Transaction Logs)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TextButton(onClick = { viewModel.clearAllTransactions() }) {
                    Text("इतिहास हटाएँ", color = AlertRed, fontSize = 12.sp)
                }
            }
        }

        if (transactions.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Text("कोई ट्रांजेक्शन बुक रिकॉर्ड नहीं मिला।", color = Color.Gray)
                }
            }
        } else {
            items(transactions) { s ->
                val dateStr = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(s.timestamp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onShowReceipt(s) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.items.joinToString { it.name },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "दिनांक: $dateStr • ${s.items.size} आईटम्स",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${s.totalPayable}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = EmeraldGreenHover)
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (s.paymentType == "उधारी") AlertRed.copy(alpha = 0.1f) else EmeraldGreen.copy(alpha = 0.1f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = s.paymentType,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (s.paymentType == "उधारी") AlertRed else EmeraldGreenHover
                                    )
                                }
                            }

                            IconButton(onClick = { viewModel.deleteTransactionById(s.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: STORE SETTINGS TAB
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: StockMasterViewModel,
    storeName: String,
    storeAddress: String,
    storeMobile: String
) {
    var editStoreName by remember { mutableStateOf(storeName) }
    var editStoreAddress by remember { mutableStateOf(storeAddress) }
    var editStoreMobile by remember { mutableStateOf(storeMobile) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("स्टोर सेटिंग्स (Store Configuration)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EmeraldGreen)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = editStoreName,
                    onValueChange = { editStoreName = it },
                    label = { Text("दुकान / स्टोर का नाम") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editStoreAddress,
                    onValueChange = { editStoreAddress = it },
                    label = { Text("पता / एड्रेस") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editStoreMobile,
                    onValueChange = { editStoreMobile = it },
                    label = { Text("मोबाइल नंबर (रसीद बिल के लिए)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        if (editStoreName.trim().isEmpty() || editStoreAddress.trim().isEmpty() || editStoreMobile.trim().isEmpty()) {
                            viewModel.showToast("सभी फील्ड भरना अनिवार्य है!", "error")
                            return@Button
                        }
                        viewModel.saveStoreSettings(editStoreName, editStoreAddress, editStoreMobile)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("स्टोर सेटिंग्स सुरक्षित करें (Save Details)", fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("सिस्टम कंट्रोल व डेमो डेटा (Data Actions)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AlertRed)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "अपने स्टोर को तेजी से टेस्ट करने के लिए डेमो डेटा लोड करें या पूरी तरह से फ्रेश स्टार्ट करने के लिए रीसेट करें।",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Button(
                    onClick = { viewModel.loadDemoData() },
                    colors = ButtonDefaults.buttonColors(containerColor = InfoBlue),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Demo")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("डेमो डेटा लोड करें (Load Demo Data)")
                }

                Button(
                    onClick = { viewModel.resetAllData() },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed.copy(alpha = 0.1f), contentColor = AlertRed),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Reset")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("पूरा डेटा हटाएँ और रीसेट करें (App Reset)")
                }
            }
        }
    }
}

// ==========================================
// EXPIRY AND STOCK ALERTS HELPERS
// ==========================================
data class ExpiryStatus(
    val label: String,
    val status: String, // "expired", "soon", "safe", "none"
    val days: Int?
)

fun getDaysToExpiry(expiryDateStr: String): Int? {
    if (expiryDateStr.isEmpty()) return null
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val expiry = sdf.parse(expiryDateStr) ?: return null
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        val diffTime = expiry.time - today.time
        Math.ceil(diffTime.toDouble() / (1000 * 60 * 60 * 24)).toInt()
    } catch (e: Exception) {
        null
    }
}

fun getExpiryStatus(expiryDateStr: String): ExpiryStatus {
    if (expiryDateStr.isEmpty()) {
        return ExpiryStatus("लागू नहीं", "none", null)
    }
    val days = getDaysToExpiry(expiryDateStr) ?: return ExpiryStatus("लागू नहीं", "none", null)
    return when {
        days < 0 -> ExpiryStatus("एक्सपायर हो चुका है! (${Math.abs(days)} दिन पहले)", "expired", days)
        days <= 30 -> ExpiryStatus("${days} दिनों में एक्सपायर हो जाएगा!", "soon", days)
        else -> ExpiryStatus("${days} दिन बचे हैं", "safe", days)
    }
}

@Composable
fun Greeting(name: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    Text("नमस्ते, $name!", modifier = modifier)
}
