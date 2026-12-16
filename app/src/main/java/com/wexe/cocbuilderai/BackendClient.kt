package com.wexe.cocbuilderai

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object BackendClient {
    private val client = OkHttpClient.Builder()
        .callTimeout(120, TimeUnit.SECONDS)
        .build()

    fun analyze(context: Context, baseUrl: String, uri: Uri, question: String): String {
        val temp = File.createTempFile("wexe_base_", ".img", context.cacheDir)
        try {
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Cannot open selected image." }.use { source ->
                    temp.outputStream().use { target -> source.copyTo(target) }
                }
            }
            val imageBody = temp.asRequestBody("application/octet-stream".toMediaType())
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("question", question)
                .addFormDataPart("image", "base-screenshot.jpg", imageBody)
                .build()
            val request = Request.Builder()
                .url("$baseUrl/api/analyze")
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = runCatching { JSONObject(raw).optString("error") }.getOrNull()
                    throw IllegalStateException(message?.takeIf { it.isNotBlank() } ?: "Backend error ${response.code}")
                }
                val json = JSONObject(raw)
                if (!json.optBoolean("ok")) throw IllegalStateException(json.optString("error", "Analysis unavailable"))
                return json.optString("analysis", "No analysis returned.")
            }
        } finally {
            temp.delete()
        }
    }
}
