package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object CloudSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // Default Supabase REST API endpoint provided for Armon Egg Farm cross-device sync
    private const val DEFAULT_SUPABASE_URL = "https://jxyqsmoicvagjfkyqnbs.supabase.co/rest/v1/"
    private const val DEFAULT_KVDB_URL = "https://kvdb.io/AnFvUdfK6mZqPqg4z3aP1o/"

    var customBaseUrl: String? = null
    var apiKey: String? = "sb_publishable_8Nm42oal1yLvKXb7K7bLyg_ISCEeLzX"

    fun getEffectiveBaseUrl(): String {
        val url = customBaseUrl?.trim()
        if (!url.isNullOrEmpty()) {
            return if (url.endsWith("/")) url else "$url/"
        }
        return DEFAULT_SUPABASE_URL
    }

    suspend fun writeKey(
        key: String,
        value: String,
        urlOverride: String? = null,
        keyOverride: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val baseUrl = (urlOverride ?: getEffectiveBaseUrl()).let { if (it.endsWith("/")) it else "$it/" }
        val effectiveKey = keyOverride ?: apiKey

        // Check if using Supabase REST API
        if (baseUrl.contains("supabase.co") || baseUrl.contains("/rest/v1")) {
            // First attempt: Supabase PostgREST table insert/upsert to 'kv_store'
            if (writeSupabaseStore(baseUrl, effectiveKey, key, value)) {
                return@withContext true
            }
            // Fallback attempt: Direct HTTP endpoint with apikey header/param
            if (writeDirectHttp(baseUrl, effectiveKey, key, value)) {
                return@withContext true
            }
            // Final fallback: KVDB endpoint
            return@withContext writeDirectHttp(DEFAULT_KVDB_URL, null, key, value)
        } else {
            // Standard REST/KV endpoint
            val success = writeDirectHttp(baseUrl, effectiveKey, key, value)
            if (!success && baseUrl != DEFAULT_KVDB_URL) {
                return@withContext writeDirectHttp(DEFAULT_KVDB_URL, null, key, value)
            }
            return@withContext success
        }
    }

    suspend fun readKey(
        key: String,
        urlOverride: String? = null,
        keyOverride: String? = null
    ): String? = withContext(Dispatchers.IO) {
        val baseUrl = (urlOverride ?: getEffectiveBaseUrl()).let { if (it.endsWith("/")) it else "$it/" }
        val effectiveKey = keyOverride ?: apiKey

        if (baseUrl.contains("supabase.co") || baseUrl.contains("/rest/v1")) {
            // First attempt: Supabase PostgREST select from 'kv_store'
            val result = readSupabaseStore(baseUrl, effectiveKey, key)
            if (result != null) return@withContext result

            // Fallback attempt: Direct HTTP GET
            val direct = readDirectHttp(baseUrl, effectiveKey, key)
            if (direct != null) return@withContext direct

            // Final fallback: KVDB endpoint
            return@withContext readDirectHttp(DEFAULT_KVDB_URL, null, key)
        } else {
            val result = readDirectHttp(baseUrl, effectiveKey, key)
            if (result == null && baseUrl != DEFAULT_KVDB_URL) {
                return@withContext readDirectHttp(DEFAULT_KVDB_URL, null, key)
            }
            return@withContext result
        }
    }

    private fun writeSupabaseStore(baseUrl: String, keyHeader: String?, key: String, value: String): Boolean {
        try {
            val jsonPayload = JSONObject().apply {
                put("key", key)
                put("value", value)
            }.toString()

            val requestBuilder = Request.Builder()
                .url("${baseUrl}kv_store")
                .post(jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Prefer", "resolution=merge-duplicates,return=minimal")

            if (!keyHeader.isNullOrEmpty()) {
                requestBuilder.header("apikey", keyHeader)
                requestBuilder.header("Authorization", "Bearer $keyHeader")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    return true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    private fun readSupabaseStore(baseUrl: String, keyHeader: String?, key: String): String? {
        try {
            val requestBuilder = Request.Builder()
                .url("${baseUrl}kv_store?key=eq.$key&select=value")
                .get()

            if (!keyHeader.isNullOrEmpty()) {
                requestBuilder.header("apikey", keyHeader)
                requestBuilder.header("Authorization", "Bearer $keyHeader")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (!body.isNullOrEmpty()) {
                        val array = JSONArray(body)
                        if (array.length() > 0) {
                            val obj = array.getJSONObject(0)
                            if (obj.has("value")) {
                                return obj.getString("value")
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun writeDirectHttp(baseUrl: String, keyHeader: String?, key: String, value: String): Boolean {
        try {
            var url = baseUrl + key
            if (!keyHeader.isNullOrEmpty() && !url.contains("apikey=")) {
                url += if (url.contains("?")) "&apikey=$keyHeader" else "?apikey=$keyHeader"
            }
            val body = value.toRequestBody("text/plain; charset=utf-8".toMediaType())
            val requestBuilder = Request.Builder()
                .url(url)
                .post(body)

            if (!keyHeader.isNullOrEmpty()) {
                requestBuilder.header("apikey", keyHeader)
                requestBuilder.header("Authorization", "Bearer $keyHeader")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                return response.isSuccessful
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    private fun readDirectHttp(baseUrl: String, keyHeader: String?, key: String): String? {
        try {
            var url = baseUrl + key
            if (!keyHeader.isNullOrEmpty() && !url.contains("apikey=")) {
                url += if (url.contains("?")) "&apikey=$keyHeader" else "?apikey=$keyHeader"
            }
            val requestBuilder = Request.Builder()
                .url(url)
                .get()

            if (!keyHeader.isNullOrEmpty()) {
                requestBuilder.header("apikey", keyHeader)
                requestBuilder.header("Authorization", "Bearer $keyHeader")
            }

            client.newCall(requestBuilder.build()).execute().use { response ->
                if (response.isSuccessful) {
                    return response.body?.string()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}

