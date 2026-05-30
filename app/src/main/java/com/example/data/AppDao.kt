package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAllClients(): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClientById(id: Int): Client?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: Client): Long

    @Update
    suspend fun updateClient(client: Client)

    @Delete
    suspend fun deleteClient(client: Client)

    @Query("UPDATE clients SET isPaid = :isPaid, lastPaymentDate = :lastPaymentDate WHERE id = :id")
    suspend fun updatePaymentStatus(id: Int, isPaid: Boolean, lastPaymentDate: Long?)

    @Query("UPDATE clients SET snoozeCount = :snoozeCount, lastSnoozedDate = :lastSnoozedDate WHERE id = :id")
    suspend fun updateSnoozeState(id: Int, snoozeCount: Int, lastSnoozedDate: Long?)
    
    @Query("UPDATE clients SET isPaid = 0")
    suspend fun resetAllPaymentsForNewMonth()
}

@Dao
interface PaymentHistoryDao {
    @Query("SELECT * FROM payment_history ORDER BY paymentDate DESC")
    fun getAllHistory(): Flow<List<PaymentHistory>>

    @Query("SELECT * FROM payment_history WHERE clientId = :clientId ORDER BY paymentDate DESC")
    fun getHistoryForClient(clientId: Int): Flow<List<PaymentHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: PaymentHistory)

    @Query("DELETE FROM payment_history WHERE clientId = :clientId")
    suspend fun deleteHistoryForClient(clientId: Int)
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<AppSettings?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: AppSettings)
}
