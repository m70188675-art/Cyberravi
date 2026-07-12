package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StockMasterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = StockMasterRepository(
        database.productDao(),
        database.khataDao(),
        database.transactionDao()
    )

    private val sharedPrefs = application.getSharedPreferences("stock_master_prefs", Context.MODE_PRIVATE)

    // Auth State
    private val _isLoggedIn = MutableStateFlow(sharedPrefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Store Details
    private val _storeName = MutableStateFlow(sharedPrefs.getString("store_name", "Stock Master Store") ?: "Stock Master Store")
    val storeName: StateFlow<String> = _storeName.asStateFlow()

    private val _storeAddress = MutableStateFlow(sharedPrefs.getString("store_address", "Main Street, India") ?: "Main Street, India")
    val storeAddress: StateFlow<String> = _storeAddress.asStateFlow()

    private val _storeMobile = MutableStateFlow(sharedPrefs.getString("store_mobile", "+91 XXXXXXXXXX") ?: "+91 XXXXXXXXXX")
    val storeMobile: StateFlow<String> = _storeMobile.asStateFlow()

    // Local DB Flows
    val products = repository.allProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val khataAccounts = repository.allKhataAccounts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val transactions = repository.allTransactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active Billing Cart State
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    // Toast and Alerts
    private val _toastMessage = MutableSharedFlow<Pair<String, String>>() // Message to Type (success, error, warning)
    val toastMessage = _toastMessage.asSharedFlow()

    fun showToast(message: String, type: String = "success") {
        viewModelScope.launch {
            _toastMessage.emit(Pair(message, type))
        }
    }

    // Auth Actions
    fun login(u: String, p: String): Boolean {
        return if (u == "admin" && p == "admin123") {
            sharedPrefs.edit().putBoolean("is_logged_in", true).apply()
            _isLoggedIn.value = true
            showToast("सफलतापूर्वक लॉगिन किया गया!")
            true
        } else {
            showToast("गलत यूजरनेम या पासवर्ड!", "error")
            false
        }
    }

    fun logout() {
        sharedPrefs.edit().putBoolean("is_logged_in", false).apply()
        _isLoggedIn.value = false
        showToast("सफलतापूर्वक लॉग आउट किया गया।")
    }

    // Save Settings
    fun saveStoreSettings(name: String, address: String, mobile: String) {
        sharedPrefs.edit()
            .putString("store_name", name)
            .putString("store_address", address)
            .putString("store_mobile", mobile)
            .apply()
        _storeName.value = name
        _storeAddress.value = address
        _storeMobile.value = mobile
        showToast("स्टोर सेटिंग्स सुरक्षित की गई!")
    }

    // Product CRUD Operations
    fun saveProduct(
        id: String?,
        name: String,
        unit: String,
        costPrice: Double,
        sellingPrice: Double,
        stock: Double,
        alertLimit: Double,
        category: String,
        expiryDate: String
    ) {
        viewModelScope.launch {
            val prodId = id ?: "prod_${System.currentTimeMillis()}"
            val product = ProductEntity(
                id = prodId,
                name = name,
                unit = unit,
                category = category.ifEmpty { "अन्य" },
                costPrice = costPrice,
                sellingPrice = sellingPrice,
                stock = stock,
                alertLimit = alertLimit,
                expiryDate = expiryDate
            )
            repository.insertProduct(product)
            if (id == null) {
                showToast("नया उत्पाद जोड़ दिया गया है!")
            } else {
                showToast("उत्पाद सफलतापूर्वक अपडेट किया गया!")
            }
        }
    }

    fun deleteProductById(id: String) {
        viewModelScope.launch {
            repository.deleteProductById(id)
            showToast("उत्पाद सफलतापूर्वक हटाया गया।")
        }
    }

    fun quickAddStock(productId: String, amount: Double) {
        viewModelScope.launch {
            val list = products.value
            val prod = list.find { it.id == productId }
            if (prod != null) {
                val updatedProduct = prod.copy(stock = prod.stock + amount)
                repository.insertProduct(updatedProduct)
                showToast("स्टॉक अपडेट हुआ! वर्तमान स्टॉक: ${updatedProduct.stock} ${updatedProduct.unit}")
            }
        }
    }

    // Cart Management
    fun addToCart(product: ProductEntity, qty: Double) {
        val currentList = _cart.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == product.id }

        // Check if the item already has a higher quantity in cart than available stock
        val alreadyInCartQty = if (index != -1) currentList[index].qty else 0.0
        val targetQty = alreadyInCartQty + qty

        if (targetQty > product.stock) {
            showToast("स्टॉक अपर्याप्त है! केवल ${product.stock} ${product.unit} उपलब्ध हैं।", "error")
            return
        }

        if (index != -1) {
            currentList[index] = currentList[index].copy(qty = targetQty)
        } else {
            currentList.add(
                CartItem(
                    id = product.id,
                    name = product.name,
                    price = product.sellingPrice,
                    costPrice = product.costPrice,
                    qty = qty,
                    unit = product.unit
                )
            )
        }
        _cart.value = currentList
        showToast("उत्पाद कार्ट में जोड़ दिया गया!")
    }

    fun removeFromCart(item: CartItem) {
        val currentList = _cart.value.toMutableList()
        currentList.removeAll { it.id == item.id }
        _cart.value = currentList
        showToast("उत्पाद कार्ट से हटाया गया।")
    }

    fun clearCart() {
        _cart.value = emptyList()
        showToast("शॉपिंग कार्ट साफ़ की गयी।")
    }

    // Billing Checkout
    fun checkoutCart(
        discount: Double,
        paymentType: String,
        selectedCustomerId: String,
        cashReceived: Double,
        changeReturned: Double,
        onCompleted: (TransactionEntity) -> Unit
    ) {
        val cartList = _cart.value
        if (cartList.isEmpty()) {
            showToast("कार्ट खाली है, कृपया पहले उत्पाद जोड़ें!", "warning")
            return
        }

        viewModelScope.launch {
            val subtotal = cartList.sumOf { it.price * it.qty }
            val totalPayable = maxOf(0.0, subtotal - discount)

            var custName = "Casual Customer"
            if (paymentType == "उधारी") {
                if (selectedCustomerId.isEmpty()) {
                    showToast("उधारी खाते के लिए ग्राहक चुनना अनिवार्य है!", "error")
                    return@launch
                }
                val cust = khataAccounts.value.find { it.id == selectedCustomerId }
                if (cust != null) {
                    custName = cust.name
                    // Update outstanding balance
                    val updatedCust = cust.copy(balance = cust.balance + totalPayable)
                    repository.insertKhataAccount(updatedCust)
                }
            }

            // Deduct stock levels for each product
            cartList.forEach { item ->
                val prod = products.value.find { it.id == item.id }
                if (prod != null) {
                    val updatedStock = maxOf(0.0, prod.stock - item.qty)
                    repository.insertProduct(prod.copy(stock = updatedStock))
                }
            }

            // Log Transaction
            val transaction = TransactionEntity(
                id = "sale_${System.currentTimeMillis()}",
                items = cartList,
                subtotal = subtotal,
                discount = discount,
                totalPayable = totalPayable,
                paymentType = paymentType,
                customerId = selectedCustomerId,
                customerName = custName,
                cashReceived = cashReceived,
                changeReturned = changeReturned,
                timestamp = System.currentTimeMillis()
            )

            repository.insertTransaction(transaction)
            _cart.value = emptyList()
            showToast("बिक्री सफलतापूर्वक संपन्न हुई!")
            onCompleted(transaction)
        }
    }

    // Khata Accounts Management
    fun saveKhataAccount(name: String, phone: String, initialBalance: Double) {
        viewModelScope.launch {
            val account = KhataEntity(
                id = "khata_${System.currentTimeMillis()}",
                name = name,
                phone = phone,
                balance = initialBalance
            )
            repository.insertKhataAccount(account)
            showToast("नया उधारी खाता सफलतापूर्वक खोला गया!")
        }
    }

    fun receiveKhataPayment(accountId: String, payAmount: Double, onCompleted: (TransactionEntity) -> Unit) {
        viewModelScope.launch {
            val account = khataAccounts.value.find { it.id == accountId }
            if (account != null) {
                val updatedAccount = account.copy(balance = maxOf(0.0, account.balance - payAmount))
                repository.insertKhataAccount(updatedAccount)

                // Log a transaction record for this credit repayment
                val payTxn = TransactionEntity(
                    id = "pay_${System.currentTimeMillis()}",
                    items = listOf(CartItem(
                        id = "pay_item",
                        name = "उधारी भुगतान - ${account.name}",
                        price = payAmount,
                        costPrice = 0.0,
                        qty = 1.0,
                        unit = "Trxn"
                    )),
                    subtotal = payAmount,
                    discount = 0.0,
                    totalPayable = payAmount,
                    paymentType = "नकद (उधारी चुकाया)",
                    customerId = account.id,
                    customerName = account.name,
                    cashReceived = payAmount,
                    changeReturned = 0.0,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertTransaction(payTxn)
                showToast("भुगतान जमा कर लिया गया और उधारी कम कर दी गयी।")
                onCompleted(payTxn)
            }
        }
    }

    // Delete Log Transaction
    fun deleteTransactionById(id: String) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
            showToast("ट्रांजेक्शन प्रविष्टि हटा दी गयी।")
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            // Delete all transactions only
            val dbTxns = transactions.value
            dbTxns.forEach { repository.deleteTransactionById(it.id) }
            showToast("सभी ट्रांजेक्शन इतिहास साफ़ किया गया।")
        }
    }

    // Load Demo Data for Quick Onboarding
    fun loadDemoData() {
        viewModelScope.launch {
            repository.clearAllData()

            val calendar = Calendar.getInstance()
            
            // Format dates relative to today
            fun getRelativeDate(days: Int): String {
                val cal = calendar.clone() as Calendar
                cal.add(Calendar.DAY_OF_YEAR, days)
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                return sdf.format(cal.time)
            }

            // Products
            val prod1 = ProductEntity("prod_1", "आशीर्वाद आटा 10 Kg", "Kg", "ग्रॉसरी", 380.0, 440.0, 12.0, 3.0, getRelativeDate(180))
            val prod2 = ProductEntity("prod_2", "सरसों फॉर्च्यून तेल 1 Ltr", "Ltr", "किराना", 135.0, 160.0, 24.0, 5.0, getRelativeDate(200))
            val prod3 = ProductEntity("prod_3", "मैगी नूडल्स पैकेट", "Packet", "ग्रॉसरी", 11.0, 14.0, 40.0, 10.0, getRelativeDate(5)) // soon expiring
            val prod4 = ProductEntity("prod_4", "अमुल ताज़ा दूध (खुला)", "Ltr", "डेयरी", 48.0, 56.0, 3.5, 2.0, getRelativeDate(-2)) // expired 2 days ago
            val prod5 = ProductEntity("prod_5", "खुला चीनी (Sugar)", "Kg", "किराना", 36.0, 42.0, 120.0, 20.0, "")

            repository.insertProduct(prod1)
            repository.insertProduct(prod2)
            repository.insertProduct(prod3)
            repository.insertProduct(prod4)
            repository.insertProduct(prod5)

            // Khata customers
            val k1 = KhataEntity("khata_1", "रवि शर्मा", "9876543211", 450.0)
            val k2 = KhataEntity("khata_2", "दीपक वर्मा", "9012345678", 0.0)
            val k3 = KhataEntity("khata_3", "सुनीता सिंह", "8765432109", 120.0)

            repository.insertKhataAccount(k1)
            repository.insertKhataAccount(k2)
            repository.insertKhataAccount(k3)

            // Sales Transactions logs
            val txn1 = TransactionEntity(
                id = "sale_demo_1",
                items = listOf(
                    CartItem("prod_5", "खुला चीनी (Sugar)", 42.0, 36.0, 1.5, "Kg"),
                    CartItem("prod_3", "मैगी नूडल्स पैकेट", 14.0, 11.0, 3.0, "Packet")
                ),
                subtotal = 105.0,
                discount = 5.0,
                totalPayable = 100.0,
                paymentType = "नकद",
                customerId = "",
                customerName = "Casual Customer",
                cashReceived = 100.0,
                changeReturned = 0.0,
                timestamp = System.currentTimeMillis() - 7200000 // 2 hours ago
            )

            val txn2 = TransactionEntity(
                id = "sale_demo_2",
                items = listOf(
                    CartItem("prod_1", "आशीर्वाद आटा 10 Kg", 440.0, 380.0, 1.0, "Kg")
                ),
                subtotal = 440.0,
                discount = 0.0,
                totalPayable = 440.0,
                paymentType = "UPI",
                customerId = "",
                customerName = "Casual Customer",
                cashReceived = 440.0,
                changeReturned = 0.0,
                timestamp = System.currentTimeMillis() - 3600000 // 1 hour ago
            )

            repository.insertTransaction(txn1)
            repository.insertTransaction(txn2)

            showToast("डेमो डेटा सफलतापूर्वक लोड हो गया है!")
        }
    }

    // App Factory Reset
    fun resetAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            sharedPrefs.edit().clear().apply()
            _isLoggedIn.value = false
            _storeName.value = "Stock Master Store"
            _storeAddress.value = "Main Street, India"
            _storeMobile.value = "+91 XXXXXXXXXX"
            _cart.value = emptyList()
            showToast("ऐप पूरी तरह से रीसेट हो गया है।")
        }
    }
}
