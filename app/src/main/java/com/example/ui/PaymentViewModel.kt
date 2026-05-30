package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PaymentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = PaymentRepository(db)

    // Observable States
    val clients: StateFlow<List<Client>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<PaymentHistory>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = repository.appSettings
        .map { it ?: AppSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    // UI Input Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filterLanguage = MutableStateFlow<String?>(null) // null = All, FR, TA, FR_TA
    val filterLanguage = _filterLanguage.asStateFlow()

    private val _filterStatus = MutableStateFlow<Boolean?>(null) // null = All, true = Paid, false = Unpaid
    val filterStatus = _filterStatus.asStateFlow()

    // Generated Message state
    private val _generatedMessage = MutableStateFlow("")
    val generatedMessage = _generatedMessage.asStateFlow()

    private val _isGeneratingMessage = MutableStateFlow(false)
    val isGeneratingMessage = _isGeneratingMessage.asStateFlow()

    // Tone preference for AI adjustment
    private val _aiTone = MutableStateFlow("Poli") // "Poli", "Direct", "Urgent", "Poétique"
    val aiTone = _aiTone.asStateFlow()

    // Interactive Audio Preview Test
    private var testRingtone: Ringtone? = null
    private val _isAlarmPlaying = MutableStateFlow(false)
    val isAlarmPlaying = _isAlarmPlaying.asStateFlow()

    init {
        // Run monthly rollover check on launch to refresh state if a new month has started
        viewModelScope.launch(Dispatchers.IO) {
            repository.executeMonthlyRolloverIfNeeded()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterLanguage(lang: String?) {
        _filterLanguage.value = lang
    }

    fun setFilterStatus(status: Boolean?) {
        _filterStatus.value = status
    }

    fun setAiTone(tone: String) {
        _aiTone.value = tone
    }

    // Client Add / Update / Delete Actions
    fun saveClient(
        id: Int = 0,
        name: String,
        phone: String,
        email: String,
        language: String,
        monthlyAmount: Double,
        dueDay: Int,
        note: String,
        isPaid: Boolean = false,
        paymentMethod: String = "virement"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val client = Client(
                id = id,
                name = name,
                phone = phone,
                email = email,
                language = language,
                monthlyAmount = monthlyAmount,
                dueDay = dueDay,
                note = note,
                isPaid = isPaid,
                paymentMethod = paymentMethod
            )
            if (id == 0) {
                repository.insertClient(client)
            } else {
                repository.updateClient(client)
            }
        }
    }

    fun deleteClient(client: Client) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteClient(client)
        }
    }

    fun markClientAsPaid(client: Client, customAmount: Double?, paymentMethod: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAsPaid(client, customAmount, paymentMethod)
        }
    }

    fun markClientAsUnpaid(client: Client) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAsUnpaid(client)
        }
    }

    fun snoozeClientAlert(client: Client) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.snoozeClient(client)
        }
    }

    fun resetClientSnooze(client: Client) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetSnooze(client)
        }
    }

    fun updateAlarmPreferences(hour: Int, minute: Int, isSoundEnabled: Boolean, keyOverride: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = repository.getSettings()
            val updated = current.copy(
                alarmHour = hour,
                alarmMinute = minute,
                isAlarmSoundEnabled = isSoundEnabled,
                geminiApiKeyOverride = keyOverride
            )
            repository.saveSettings(updated)
            
            // Re-schedule system alarm
            val context = getApplication<Application>()
            if (isSoundEnabled) {
                NotificationScheduler.scheduleDailyAlarm(context, hour, minute)
            } else {
                NotificationScheduler.cancelDailyAlarm(context)
            }
        }
    }

    fun triggerDynamicMessageGeneration(
        client: Client,
        reminderType: MessageGenerator.ReminderType
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingMessage.value = true
            _generatedMessage.value = ""

            val calendar = Calendar.getInstance()
            val currentMonthIndex = calendar.get(Calendar.MONTH)
            val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

            val monthFr = MessageGenerator.getFrenchMonthName(currentMonthIndex)
            val monthTa = MessageGenerator.getTamilMonthName(currentMonthIndex)

            // Calculate delay days
            val delay = if (currentDay > client.dueDay) {
                currentDay - client.dueDay
            } else {
                0
            }

            // Generate standard localized template first as a highly reliable fallback
            val offlineMsg = MessageGenerator.getFallbackMessage(
                clientName = client.name,
                amount = client.monthlyAmount,
                dueDay = client.dueDay,
                daysOverdue = delay,
                language = client.language,
                type = reminderType,
                monthNameFr = monthFr,
                monthNameTa = monthTa
            )

            // Read API key options
            val configKey = BuildConfig.GEMINI_API_KEY
            val userOverrideKey = settings.value.geminiApiKeyOverride
            val activeApiKey = if (userOverrideKey.isNotBlank()) userOverrideKey else configKey

            // If we have a plausible API Key (and it is not the default env placeholder), invoke Gemini REST
            val hasGenuineKey = activeApiKey.isNotBlank() && !activeApiKey.contains("GEMINI_API_KEY") && !activeApiKey.contains("MY_GEMINI_API_KEY")

            if (hasGenuineKey) {
                try {
                    val prompt = """
                        Génère une variation du rappel de paiement mensuel suivant en français et/ou tamoul.
                        Détails :
                        - Nom du client : ${client.name}
                        - Montant mensuel : ${client.monthlyAmount} €
                        - Mois en cours : $monthFr ($monthTa)
                        - Date limite : le ${client.dueDay} $monthFr
                        - Jours de retard : $delay jours
                        - Langue cible sélectionnée : ${client.language} (FR = Français, TA = Tamoul, FR_TA = Mixte Français/Tamoul)
                        - Type d'alerte : $reminderType (Avant date limite, Jour même, ou En retard)
                        - Message standard initial de référence : "$offlineMsg"
                        - Ton de l'IA demandé : ${_aiTone.value} (choix possibles: Poli, Direct, Urgent, Poétique)

                        Propose un court message d'alternative parfait pour envoyer par WhatsApp, SMS ou courriel en respectant strictement l'association de langues choisie. Ne réponds qu'avec le texte rédigé du rappel de paiement brut, pas de préambule.
                    """.trimIndent()

                    val aiResult = MessageGenerator.generateWithGemini(activeApiKey, prompt)
                    if (aiResult.isNotBlank() && !aiResult.startsWith("Erreur") && !aiResult.startsWith("Error")) {
                        _generatedMessage.value = aiResult
                        _isGeneratingMessage.value = false
                        return@launch
                    } else {
                        Log.e("PaymentVM", "Gemini yielded error/fallback: $aiResult. Using offline template.")
                    }
                } catch (e: Exception) {
                    Log.e("PaymentVM", "Gemini call failed", e)
                }
            }

            // Fallback immediately if key is missing/failed
            _generatedMessage.value = offlineMsg
            _isGeneratingMessage.value = false
        }
    }

    // Direct Quick-Share Helpers
    fun triggerWhatsAppShare(context: Context, phone: String, message: String) {
        try {
            // Unify phone numbers, stripping extraneous space characters
            val cleanPhone = phone.replace("+", "").replace(" ", "").replace("-", "")
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // General share intent in case WhatsApp app is not installed
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(shareIntent, "Envoyer via"))
        }
    }

    fun triggerSmsShare(context: Context, phone: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phone")
                putExtra("sms_body", message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(shareIntent, "Envoyer par SMS"))
        }
    }

    fun triggerEmailShare(context: Context, email: String, clientName: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, "Rappel de paiement mensuel - $clientName")
                putExtra(Intent.EXTRA_TEXT, message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(shareIntent, "Envoyer par Email"))
        }
    }

    // Audible alarm simulator
    fun toggleAlarmTest(context: Context) {
        if (_isAlarmPlaying.value) {
            stopAlarmTest()
        } else {
            try {
                _isAlarmPlaying.value = true
                val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                testRingtone = RingtoneManager.getRingtone(context, defaultSoundUri)
                testRingtone?.play()
            } catch (e: Exception) {
                Log.e("PaymentVM", "Error triggering test sound", e)
                _isAlarmPlaying.value = false
            }
        }
    }

    fun stopAlarmTest() {
        testRingtone?.let {
            if (it.isPlaying) {
                it.stop()
            }
        }
        _isAlarmPlaying.value = false
    }

    // CSV Exports to text chooser trigger
    fun exportToCsv(context: Context) {
        viewModelScope.launch {
            val clientList = clients.value
            val historyList = history.value

            val csvHeader = "Type;Id;Nom;Telephone;Email;MontantMensuel;JourLimite;Note;StatutPaiement;DernierPaiement;MethodePreferee;MoisPaye;DatePaiement;JoursDeRetard\n"
            val csvBuilder = StringBuilder(csvHeader)

            // Append Clients
            for (c in clientList) {
                val lastPayStr = c.lastPaymentDate?.let {
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(it))
                } ?: "N/A"
                val cleanedNote = c.note.replace("\n", " ").replace(";", ",")
                val cleanedName = c.name.replace(";", ",")
                val cleanedEmail = c.email.replace(";", ",")
                csvBuilder.append("CLIENT;${c.id};\"$cleanedName\";\"${c.phone}\";\"$cleanedEmail\";${c.monthlyAmount};${c.dueDay};\"$cleanedNote\";${if (c.isPaid) "Payé" else "Non Payé"};$lastPayStr;\"${c.paymentMethod}\";;;;\n")
            }

            // Append History logs
            for (h in historyList) {
                val payDateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(h.paymentDate))
                val cleanedName = h.clientName.replace(";", ",")
                csvBuilder.append("HISTORIQUE;${h.clientId};\"$cleanedName\";;;${h.amountPaid};;;;\"$payDateStr\";\"${h.paymentMethod}\";\"${h.paymentMonth}\";\"$payDateStr\";${h.delayDays}\n")
            }

            try {
                // Launch Chooser for text sharing
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Export Tamil Payment Reminder - ${SimpleDateFormat("dd_MM_yyyy", Locale.FRANCE).format(Date())}")
                    putExtra(Intent.EXTRA_TEXT, csvBuilder.toString())
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(Intent.createChooser(intent, "Exporter les données (CSV)"))
            } catch (e: Exception) {
                Log.e("PaymentVM", "Sharing failed", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAlarmTest()
    }
}
