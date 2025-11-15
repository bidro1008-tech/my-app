package com.badro.hayatiai.api

import com.badro.hayatiai.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

object OpenAIService {

    // ✅ نجيب المفتاح من BuildConfig بدل ما نكتبه مباشرة
    private val API_KEY = BuildConfig.OPENAI_API_KEY
    private const val ENDPOINT = "https://api.openai.com/v1/chat/completions"

    fun generateRoutineFromInterest(interests: String, callback: (String) -> Unit) {
        val client = OkHttpClient()

        val requestBodyJson = JSONObject().apply {
            put("models", "gpt-3.5-turbo")
            put("messages", listOf(
                mapOf("role" to "system", "content" to "أنت مساعد ذكي يولد روتين يومي وأسبوعي وشهري حسب اهتمامات المستخدم."),
                mapOf("role" to "user", "content" to "اهتماماتي هي: $interests. الرجاء إنشاء روتين لي.")
            ))
        }

        val mediaType = "application/json".toMediaType()
        val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(ENDPOINT)
            .post(requestBody)
            .addHeader("Authorization", "Bearer $API_KEY")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("فشل الاتصال: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    try {
                        val result = JSONObject(responseBody)
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")

                        callback(result)
                    } catch (e: Exception) {
                        callback("خطأ في تحليل البيانات: ${e.message}")
                    }
                } else {
                    callback("فشل في الاستجابة: ${response.message}")
                }
            }
        })
    }
}

