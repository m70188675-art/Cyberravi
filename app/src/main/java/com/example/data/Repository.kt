package com.example.data

import kotlinx.coroutines.flow.Flow

class StockMasterRepository(
    private val productDao: ProductDao,
    private val khataDao: KhataDao,
    private val transactionDao: TransactionDao
) {
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val allKhataAccounts: Flow<List<KhataEntity>> = khataDao.getAllKhataAccounts()
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insertProduct(product: ProductEntity) {
        productDao.insertProduct(product)
    }

    suspend fun deleteProductById(id: String) {
        productDao.deleteProductById(id)
    }

    suspend fun insertKhataAccount(account: KhataEntity) {
        khataDao.insertKhataAccount(account)
    }

    suspend fun deleteKhataAccountById(id: String) {
        khataDao.deleteKhataAccountById(id)
    }

    suspend fun insertTransaction(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: String) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun clearAllData() {
        productDao.deleteAllProducts()
        khataDao.deleteAllKhataAccounts()
        transactionDao.deleteAllTransactions()
    }
}
