package com.agcodehers.maternalhealth.chatbot

import android.content.Context
import com.agcodehers.maternalhealth.R
import com.agcodehers.maternalhealth.api.DetectIntentRequest
import com.agcodehers.maternalhealth.api.DialogflowApi
import com.agcodehers.maternalhealth.api.QueryInput
import com.agcodehers.maternalhealth.api.TextInput
import com.google.auth.oauth2.GoogleCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.InputStream
import java.util.UUID

class DialogflowService(private val context: Context) {

    private val api: DialogflowApi
    private val sessionId: String = UUID.randomUUID().toString()
    private var projectId: String = ""

    init {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://dialogflow.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        api = retrofit.create(DialogflowApi::class.java)
        
        // Extract Project ID directly from credentials file to avoid manual configuration
        try {
            val inputStream = context.resources.openRawResource(R.raw.dialogflow_client)
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(jsonString)
            projectId = json.getString("project_id")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun getAccessToken(): String = withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream = context.resources.openRawResource(R.raw.dialogflow_client)
            val credentials = GoogleCredentials.fromStream(inputStream)
                .createScoped(listOf(
                    "https://www.googleapis.com/auth/cloud-platform", 
                    "https://www.googleapis.com/auth/dialogflow"
                ))
            credentials.refreshIfExpired()
            return@withContext credentials.accessToken.tokenValue
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext ""
        }
    }

    suspend fun sendMessage(text: String): String {
        return try {
            val token = getAccessToken()
            if (token.isEmpty() || projectId.isEmpty()) {
                return "System Error: Missing or invalid dialogflow_client.json credentials in res/raw."
            }

            val request = DetectIntentRequest(
                queryInput = QueryInput(
                    text = TextInput(text = text, languageCode = "en-US")
                )
            )

            val response = api.detectIntent(
                projectId = projectId,
                sessionId = sessionId,
                authHeader = "Bearer $token",
                request = request
            )

            response.queryResult?.fulfillmentText ?: "Sorry, I couldn't understand that."
        } catch (e: Exception) {
            e.printStackTrace()
            "Network error: ${e.localizedMessage}"
        }
    }
}
