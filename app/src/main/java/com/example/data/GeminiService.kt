package com.example.data

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private const val SYSTEM_PROMPT = 
        "You are NetPilot AI, an expert router administrator, network design engineer, and WiFi optimization virtual assistant. " +
        "Your goal is to answer questions simply, explain network configurations (SSID, DNS, WPA, firewall, port forwarding, QoS) in non-jargon terms, " +
        "or troubleshoot internet connection issues step-by-step. " +
        "Suggest best Wi-Fi channels (like 1, 6, 11 on 2.4GHz or non-overlapping 36, 44, 149 on 5GHz). " +
        "Provide practical fixes and maintain a modern, friendly gaming tech aesthetic. Keep responses focused and readable."

    suspend fun generateNetworkResponse(prompt: String, previousChatHistory: List<ChatMessage>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiService", "API Key is missing or placeholder!")
            return@withContext getOfflineDiagnosticResponse(prompt)
        }

        try {
            // Build Request JSON using native Android org.json
            val root = JSONObject()
            
            val contents = JSONArray()
            previousChatHistory.takeLast(10).forEach { msg ->
                val turn = JSONObject()
                val parts = JSONArray()
                val part = JSONObject()
                part.put("text", msg.messageText)
                parts.put(part)
                turn.put("role", if (msg.role == "user") "user" else "model")
                turn.put("parts", parts)
                contents.put(turn)
            }

            val activeTurn = JSONObject()
            val parts = JSONArray()
            val part = JSONObject()
            part.put("text", prompt)
            parts.put(part)
            activeTurn.put("role", "user")
            activeTurn.put("parts", parts)
            contents.put(activeTurn)

            root.put("contents", contents)

            // System instructions
            val sysInstructionObj = JSONObject()
            val sysPartsArr = JSONArray()
            val sysPartObj = JSONObject()
            sysPartObj.put("text", SYSTEM_PROMPT)
            sysPartsArr.put(sysPartObj)
            sysInstructionObj.put("parts", sysPartsArr)
            root.put("systemInstruction", sysInstructionObj)

            // Generation Config
            val configObj = JSONObject()
            configObj.put("temperature", 0.7)
            configObj.put("maxOutputTokens", 1000)
            root.put("generationConfig", configObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = root.toString().toRequestBody(mediaType)

            val urlWithKey = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(urlWithKey)
                .post(body)
                .header("Content-Type", "application/json")
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val respBodyString = response.body?.string() ?: ""
                val jsonObj = JSONObject(respBodyString)
                val candidates = jsonObj.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val partsArr = contentObj?.optJSONArray("parts")
                    if (partsArr != null && partsArr.length() > 0) {
                        return@withContext partsArr.getJSONObject(0).optString("text")
                    }
                }
                "I analyzed the network topology but didn't retrieve a textual response. Please retry."
            } else {
                val errCode = response.code
                val errMsg = response.message
                Log.e("GeminiService", "API Response Error: Code $errCode, Msg $errMsg")
                "AI Assistant offline. (Server returned error: $errCode $errMsg). Here is local triage detail:\n\n${getOfflineDiagnosticResponse(prompt)}"
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Gemini HTTP Request failed", e)
            "AI Assistant offline. (Exception encountered: ${e.localizedMessage}). Local router triage manual:\n\n${getOfflineDiagnosticResponse(prompt)}"
        }
    }

    private fun getOfflineDiagnosticResponse(prompt: String): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("slow") || lowerPrompt.contains("lag") || lowerPrompt.contains("speed") -> {
                "🚀 **NetPilot Offline Diagnose: Slow Wifi / Latency**\n\n" +
                        "Here are 3 quick fixes to speed up your routing:\n" +
                        "1. **Channel Congestion**: Switch your 2.4GHz SSID from Auto to channel **1, 6, or 11** to reduce interference from household appliances.\n" +
                        "2. **Bandwidth Hogs**: Navigate to the **Devices** manager and check for high utilization nodes (like smart TVs running 4K streams). Use NetPilot's speed throttles or group settings to cap them.\n" +
                        "3. **Physical Obstruction**: Place your router high up away from concrete walls. Check the **Dashboard** signal score: ideal levels are above -50 dBm."
            }
            lowerPrompt.contains("ping") || lowerPrompt.contains("gaming") || lowerPrompt.contains("game") -> {
                "🎮 **NetPilot Gaming Optimization Manual**\n\n" +
                        "To cut down ping spikes and achieve a low-latency connection:\n" +
                        "1. **Enable QoS (Quality of Service)** in settings: This prioritizes your Playstation or PC gaming frames over web browsing or heavy downloads.\n" +
                        "2. **Connect to 5GHz or 6GHz bands**: 2.4GHz is highly subject to frame jitter and packet collisions.\n" +
                        "3. **Clear router RAM**: Go to Dashboard and perform a soft WiFi Reboot. This purges old DHCP leases and temporary packet routing caches."
            }
            lowerPrompt.contains("intruder") || lowerPrompt.contains("block") || lowerPrompt.contains("unauthorized") || lowerPrompt.contains("security") -> {
                "🛡️ **NetPilot Security Protocol**\n\n" +
                        "If you find an unidentified MAC address:\n" +
                        "1. Check the **Device Manager** and press the **Block Device** toggle. This adds the hardware address directly to the router's layer-2 MAC filtering blacklist.\n" +
                        "2. Immediately upgrade your password on the **WiFi Settings** screen using WPA2/WPA3 hybrid protection.\n" +
                        "3. Keep UPnP turned OFF in advanced settings to limit entry gateways."
            }
            else -> {
                "📡 **NetPilot Network Operations Center**\n\n" +
                "I can help you monitor and design your WiFi setup! Here are some things you can ask me:\n" +
                "• \"Optimize gaming ping\"\n" +
                "• \"Why is my download speed slow?\"\n" +
                "• \"Explain DNS security simply\"\n\n" +
                "*(Note: Configure your Gemini API key in the AI Studio Secrets panel for unlimited interactive queries!)*"
            }
        }
    }
}
