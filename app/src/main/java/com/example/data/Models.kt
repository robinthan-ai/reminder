package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val language: String = "FR", // "FR" (Français), "TA" (Tamoul), "FR_TA" (Mixte)
    val monthlyAmount: Double,
    val dueDay: Int, // e.g. 5
    val note: String = "",
    val isPaid: Boolean = false,
    val lastPaymentDate: Long? = null,
    val paymentMethod: String = "virement", // "espèces", "virement", "carte", "autre"
    val snoozeCount: Int = 0,
    val lastSnoozedDate: Long? = null
)

@Entity(tableName = "payment_history")
data class PaymentHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int,
    val clientName: String,
    val paymentMonth: String, // e.g., "Mai 2026"
    val amountPaid: Double,
    val paymentDate: Long,
    val paymentMethod: String,
    val delayDays: Int,
    val messageSent: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val alarmHour: Int = 9,
    val alarmMinute: Int = 0,
    val isAlarmSoundEnabled: Boolean = true,
    val geminiApiKeyOverride: String = ""
)
