package com.opensense.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object VirusTotalApi {

    private const val API_KEY = "a246a17c0cd3654cef7065f84ebd0845af36f9ac67b703ebdf41f09fe0be8488"
    private const val BASE_URL = "https://www.virustotal.com/api/v3"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    data class VtResult(
        val isMalicious: Boolean,
        val detections: Int,
        val totalEngines: Int,
        val maliciousNames: List<String>,
        val categories: List<String>,
        val permalink: String
    )

    suspend fun scanUrl(url: String): VtResult? = withContext(Dispatchers.IO) {
        try {
            val encodedUrl = java.net.URLEncoder.encode(url, "UTF-8")
            val request = Request.Builder()
                .url("$BASE_URL/urls?query=$encodedUrl")
                .addHeader("x-apikey", API_KEY)
                .get()
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext null

            val json = JSONObject(body)
            val data = json.getJSONObject("data")
            val attributes = data.getJSONObject("attributes")
            val stats = attributes.getJSONObject("last_analysis_stats")

            val malicious = stats.getInt("malicious")
            val suspicious = stats.getInt("suspicious")
            val harmless = stats.getInt("harmless")
            val undetected = stats.getInt("undetected")
            val total = malicious + suspicious + harmless + undetected

            val categories = mutableListOf<String>()
            if (attributes.has("categories")) {
                val cats = attributes.getJSONObject("categories")
                cats.keys().forEach { key ->
                    categories.add(cats.getString(key))
                }
            }

            val maliciousNames = mutableListOf<String>()
            if (attributes.has("last_analysis_results")) {
                val results = attributes.getJSONObject("last_analysis_results")
                results.keys().forEach { engine ->
                    val engineResult = results.getJSONObject(engine)
                    if (engineResult.has("category") &&
                        (engineResult.getString("category") == "malicious" ||
                         engineResult.getString("category") == "suspicious")
                    ) {
                        maliciousNames.add(engineResult.optString("result", "Unknown"))
                    }
                }
            }

            VtResult(
                isMalicious = malicious > 0 || suspicious > 0,
                detections = malicious + suspicious,
                totalEngines = total,
                maliciousNames = maliciousNames.distinct().take(5),
                categories = categories.distinct(),
                permalink = "https://www.virustotal.com/gui/url/${getSha256(url)}"
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun scanFile(filePath: String): VtResult? = withContext(Dispatchers.IO) {
        try {
            val file = java.io.File(filePath)
            val hash = calculateSha256(file)

            // Check if file already scanned
            val checkRequest = Request.Builder()
                .url("$BASE_URL/files/$hash")
                .addHeader("x-apikey", API_KEY)
                .get()
                .build()

            val checkResponse = client.newCall(checkRequest).execute()

            if (checkResponse.isSuccessful) {
                val body = checkResponse.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                val data = json.getJSONObject("data")
                val attributes = data.getJSONObject("attributes")
                val stats = attributes.getJSONObject("last_analysis_stats")

                val malicious = stats.getInt("malicious")
                val suspicious = stats.getInt("suspicious")
                val harmless = stats.getInt("harmless")
                val undetected = stats.getInt("undetected")
                val total = malicious + suspicious + harmless + undetected

                val maliciousNames = mutableListOf<String>()
                if (attributes.has("last_analysis_results")) {
                    val results = attributes.getJSONObject("last_analysis_results")
                    results.keys().forEach { engine ->
                        val engineResult = results.getJSONObject(engine)
                        if (engineResult.has("category") &&
                            (engineResult.getString("category") == "malicious" ||
                             engineResult.getString("category") == "suspicious")
                        ) {
                            maliciousNames.add(engineResult.optString("result", "Unknown"))
                        }
                    }
                }

                val categories = mutableListOf<String>()
                if (attributes.has("categories")) {
                    val cats = attributes.getJSONObject("categories")
                    cats.keys().forEach { key ->
                        categories.add(cats.getString(key))
                    }
                }

                VtResult(
                    isMalicious = malicious > 0 || suspicious > 0,
                    detections = malicious + suspicious,
                    totalEngines = total,
                    maliciousNames = maliciousNames.distinct().take(5),
                    categories = categories.distinct(),
                    permalink = "https://www.virustotal.com/gui/file/$hash"
                )
            } else {
                // File not found, upload it
                uploadFile(file)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun uploadFile(file: java.io.File): VtResult? {
        return try {
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    file.name,
                    file.asRequestBody("application/octet-stream".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("$BASE_URL/files")
                .addHeader("x-apikey", API_KEY)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return null
            val json = JSONObject(body)

            if (json.has("data")) {
                val data = json.getJSONObject("data")
                val id = data.getString("id")
                return VtResult(
                    isMalicious = false,
                    detections = 0,
                    totalEngines = 0,
                    maliciousNames = emptyList(),
                    categories = listOf("Analysis pending"),
                    permalink = "https://www.virustotal.com/gui/file/$id"
                )
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateSha256(file: java.io.File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = file.readBytes()
        val hash = digest.digest(bytes)
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun getSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}
