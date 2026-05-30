package com.example.data

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

object MessageGenerator {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    // Offline dynamic fallback templates
    fun getFallbackMessage(
        clientName: String,
        amount: Double,
        dueDay: Int,
        daysOverdue: Int,
        language: String, // "FR", "TA", "FR_TA"
        type: ReminderType, // BEFORE_5_DAYS, TODAY, OVERDUE
        monthNameFr: String,
        monthNameTa: String
    ): String {
        val amountStr = String.format(Locale.getDefault(), "%.2f", amount)
        val formattedDate = "$dueDay $monthNameFr"
        val formattedDateTa = "$dueDay $monthNameTa"

        return when (language) {
            "TA" -> {
                when (type) {
                    ReminderType.BEFORE_5_DAYS -> 
                        "வணக்கம் $clientName, $monthNameTa மாதத்திற்கான $amountStr€ கட்டணத்தை நினைவூட்டுகிறோம். கடைசி தேதி $formattedDateTa. தயவுசெய்து நேரத்தில் கட்டணம் செலுத்தவும். நன்றி."
                    ReminderType.TODAY -> 
                        "வணக்கம் $clientName, $monthNameTa மாதத்திற்கான $amountStr€ கட்டணம் இன்று செலுத்த வேண்டியுள்ளது. தயவுசெய்து விரைவில் செலுத்தவும். நன்றி."
                    ReminderType.OVERDUE -> 
                        "வணக்கம் $clientName, $monthNameTa மாதத்திற்கான $amountStr€ கட்டணம் இன்னும் கிடைக்கவில்லை. தற்போது $daysOverdue நாள் தாமதமாகியுள்ளது. தயவுசெய்து விரைவில் கட்டணம் செலுத்தவும். நன்றி."
                }
            }
            "FR_TA" -> {
                // Mixed combination
                when (type) {
                    ReminderType.BEFORE_5_DAYS -> 
                        "Bonjour $clientName, petit rappel concernant le paiement mensuel de $amountStr€ pour le mois de $monthNameFr. La date limite est le $formattedDate. (கடைசி தேதி $formattedDateTa). Merci de faire le nécessaire. வணக்கம் & நன்றி!"
                    ReminderType.TODAY -> 
                        "Bonjour $clientName, votre paiement mensuel de $amountStr€ pour le mois de $monthNameFr est prévu aujourd'hui. தயவுசெய்து விரைவில் செலுத்தவும். Merci de régler dès que possible. நன்றி!"
                    ReminderType.OVERDUE -> 
                        "Bonjour $clientName, sauf erreur de ma part, le paiement de $amountStr€ pour le mois de $monthNameFr n’a pas encore été reçu. $daysOverdue நாள் தாமதமாகியுள்ளது (retard de $daysOverdue jours). Merci de régulariser rapidement. நன்றி!"
                }
            }
            else -> { // Default FR
                when (type) {
                    ReminderType.BEFORE_5_DAYS -> 
                        "Bonjour $clientName, petit rappel concernant le paiement mensuel de $amountStr€ pour le mois de $monthNameFr. La date limite est le $formattedDate. Merci de faire le nécessaire. Cordialement."
                    ReminderType.TODAY -> 
                        "Bonjour $clientName, votre paiement de $amountStr€ pour le mois de $monthNameFr est prévu aujourd'hui. Merci de régler dès que possible."
                    ReminderType.OVERDUE -> 
                        "Bonjour $clientName, sauf erreur de ma part, le paiement de $amountStr€ pour le mois de $monthNameFr n’a pas encore été reçu. Il y a actuellement $daysOverdue jour(s) de retard. Merci de régulariser rapidement."
                }
            }
        }
    }

    // Call the official gemini-3.5-flash model via REST directly
    suspend fun generateWithGemini(
        apiKey: String,
        promptInfo: String
    ): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext "Erreur: Clé API manquante"
        
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val systemInstruction = """
            Tu es un assistant IA professionnel pour l'application "Tamil Payment Reminder".
            Rédige un rappel de paiement alternatif, convivial ou direct selon la demande. 
            Écris EXCLUSIVEMENT le message de rappel prêt à être envoyé par WhatsApp/SMS. 
            N'ajoute aucune note, aucune explication, aucune fioriture autour.
        """.trimIndent()

        val rootJson = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(
                    JSONObject().put("text", promptInfo)
                ))
            ))
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(
                JSONObject().put("text", systemInstruction)
            )))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
            })
        }

        val requestBody = rootJson.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        val client = OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("GeminiService", "Response code: ${response.code}")
                    return@withContext "Error_REST_${response.code}"
                }
                val bodyString = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentJson = candidate.optJSONObject("content")
                    val parts = contentJson?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "").trim()
                    }
                }
                "Erreur de contenu de l'IA"
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Execution failure", e)
            "Erreur de connexion: ${e.localizedMessage}"
        }
    }

    enum class ReminderType {
        BEFORE_5_DAYS,
        TODAY,
        OVERDUE
    }

    // Locale Month Mapping Helpers
    fun getFrenchMonthName(monthIndex: Int): String {
        return listOf(
            "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
        ).getOrElse(monthIndex) { "Mois" }
    }

    fun getTamilMonthName(monthIndex: Int): String {
        return listOf(
            "ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்",
            "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்"
        ).getOrElse(monthIndex) { "மாதம்" }
    }
}
