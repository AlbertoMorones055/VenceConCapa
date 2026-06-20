package com.example.venceconcapa

import java.net.HttpURLConnection
import java.net.URL

object ApiClient {
    fun get(endpoint: String): String {
        val connection = URL(ApiConfig.BASE_URL + endpoint).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        return connection.inputStream.bufferedReader().use { it.readText() }
    }
}
