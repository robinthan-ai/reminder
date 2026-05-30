package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class PaymentRepository(private val db: AppDatabase) {

    private val clientDao = db.clientDao()
    private val historyDao = db.paymentHistoryDao()
    private val settingsDao = db.appSettingsDao()

    val allClients: Flow<List<Client>> = clientDao.getAllClients()
    val allHistory: Flow<List<PaymentHistory>> = historyDao.getAllHistory()
    val appSettings: Flow<AppSettings?> = settingsDao.getSettingsFlow()

    suspend fun getClientById(id: Int): Client? {
        return clientDao.getClientById(id)
    }

    suspend fun insertClient(client: Client): Long {
        return clientDao.insertClient(client)
    }

    suspend fun updateClient(client: Client) {
        clientDao.updateClient(client)
    }

    suspend fun deleteClient(client: Client) {
        // Also clear history associated with client to remain clean
        historyDao.deleteHistoryForClient(client.id)
        clientDao.deleteClient(client)
    }

    // Explicitly record payment and update client status
    suspend fun markAsPaid(client: Client, customPaidAmount: Double?, paymentMethod: String) {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonthIndex = calendar.get(Calendar.MONTH)
        
        // Month name in French, e.g., "Mai 2026"
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.FRENCH)
        val monthStr = sdf.format(calendar.time).replaceFirstChar { it.uppercase() }

        // Compute late days
        val dueDay = client.dueDay
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        val delayDays = if (currentDay > dueDay) {
            currentDay - dueDay
        } else {
            0
        }

        val amountToRecord = customPaidAmount ?: client.monthlyAmount

        // 1. Create history item
        val logItem = PaymentHistory(
            clientId = client.id,
            clientName = client.name,
            paymentMonth = monthStr,
            amountPaid = amountToRecord,
            paymentDate = now,
            paymentMethod = paymentMethod,
            delayDays = delayDays,
            messageSent = "Enregistré avec succès"
        )
        historyDao.insertHistory(logItem)

        // 2. Update Client in DB
        val updatedClient = client.copy(
            isPaid = true,
            lastPaymentDate = now,
            paymentMethod = paymentMethod,
            snoozeCount = 0 // Clear duplicate alerts
        )
        clientDao.updateClient(updatedClient)
    }

    // Mark client as Unpaid manually
    suspend fun markAsUnpaid(client: Client) {
        val updatedClient = client.copy(
            isPaid = false,
            snoozeCount = 0
        )
        clientDao.updateClient(updatedClient)
    }

    suspend fun snoozeClient(client: Client) {
        val now = System.currentTimeMillis()
        clientDao.updateSnoozeState(client.id, client.snoozeCount + 1, now)
    }

    suspend fun resetSnooze(client: Client) {
        clientDao.updateSnoozeState(client.id, 0, null)
    }

    suspend fun getSettings(): AppSettings {
        var settings = settingsDao.getSettings()
        if (settings == null) {
            settings = AppSettings()
            settingsDao.insertOrUpdateSettings(settings)
        }
        return settings
    }

    suspend fun saveSettings(settings: AppSettings) {
        settingsDao.insertOrUpdateSettings(settings)
    }

    // Roll over check: On app open / VM startup, check if month changed.
    // If client's lastPaymentDate was in a different month, reset isPaid to false!
    suspend fun executeMonthlyRolloverIfNeeded() {
        try {
            val clients = clientDao.getAllClients().firstOrNull() ?: return
            val calendar = Calendar.getInstance()
            val currentYear = calendar.get(Calendar.YEAR)
            val currentMonth = calendar.get(Calendar.MONTH)

            for (client in clients) {
                if (client.isPaid && client.lastPaymentDate != null) {
                    val payCalendar = Calendar.getInstance().apply {
                        timeInMillis = client.lastPaymentDate
                    }
                    val payYear = payCalendar.get(Calendar.YEAR)
                    val payMonth = payCalendar.get(Calendar.MONTH)

                    // If pay date is in a previous month, reset client's isPaid status for the current month!
                    if (payYear < currentYear || (payYear == currentYear && payMonth < currentMonth)) {
                        val resetClient = client.copy(
                            isPaid = false,
                            snoozeCount = 0,
                            lastSnoozedDate = null
                        )
                        clientDao.updateClient(resetClient)
                        Log.d("MonthlyRollover", "Reset payment state for client: ${client.name} due to month rollover.")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MonthlyRollover", "Error doing rollover check", e)
        }
    }
}
