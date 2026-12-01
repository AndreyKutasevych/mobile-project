package com.example.price_comparer.models

import android.os.Handler
import android.os.Looper
import com.google.gson.Gson
import timber.log.Timber
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Shop(val name: String, val latitude: Double, val longitude: Double)
private data class OverpassResponse(val elements: List<OverpassElement> = emptyList())
private data class OverpassElement(
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenter? = null,
    val tags: Map<String, String>? = null
)
private data class OverpassCenter(val lat: Double, val lon: Double)

object ShopFinder {
    private val ENDPOINTS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )
    private val RETRY_DELAYS_MS = listOf(0L, 2000L, 4000L)

    private const val USER_AGENT =
        "PriceComparer/1.0 (SETU student project; github.com/AndreyKutasevych/mobile-project)"

    fun findSupermarkets(latitude: Double, longitude: Double, radiusMetres: Int = 1500,
                         onDone: (List<Shop>?) -> Unit) {
        val query = """
            [out:json][timeout:60];
            (
              node["shop"="supermarket"](around:$radiusMetres,$latitude,$longitude);
              way["shop"="supermarket"](around:$radiusMetres,$latitude,$longitude);
            );
            out center 30;
        """.trimIndent()

        val mainThread = Handler(Looper.getMainLooper())

        Thread {
            var shops: List<Shop>? = null
            attempts@ for (delay in RETRY_DELAYS_MS) {
                if (delay > 0) Thread.sleep(delay)
                for (endpoint in ENDPOINTS) {
                    try {
                        shops = request(endpoint, query)
                        break@attempts
                    } catch (e: Exception) {
                        Timber.w("Overpass failed at $endpoint: ${e.message}")
                    }
                }
            }
            if (shops == null) Timber.e("Overpass: all attempts failed")
            mainThread.post { onDone(shops) }
        }.start()
    }
    private fun request(endpoint: String, query: String): List<Shop> {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        connection.outputStream.use {
            it.write("data=${URLEncoder.encode(query, "UTF-8")}".toByteArray())
        }

        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            val error = connection.errorStream?.bufferedReader()?.use { it.readText() }
            throw java.io.IOException("HTTP $code: ${error?.take(200)}")
        }

        val json = connection.inputStream.bufferedReader().use { it.readText() }
        val response = Gson().fromJson(json, OverpassResponse::class.java)
        return response.elements.mapNotNull { e ->
            val lat = e.lat ?: e.center?.lat ?: return@mapNotNull null
            val lon = e.lon ?: e.center?.lon ?: return@mapNotNull null
            val name = e.tags?.get("name") ?: e.tags?.get("brand") ?: "Supermarket"
            Shop(name, lat, lon)
        }
    }
}