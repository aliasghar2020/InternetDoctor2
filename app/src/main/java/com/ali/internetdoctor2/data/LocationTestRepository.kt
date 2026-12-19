package com.ali.internetdoctor2.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class LocationTestResult(
    val id: Long,
    val latitude: Double,
    val longitude: Double,
    val pingMs: Long,
    val downloadSpeed: Double,
    val uploadSpeed: Double,
    val signalDbm: Int,
    val isHealthy: Boolean,
    val timestamp: Long,
    val locationName: String = "نامشخص"
)

class LocationTestRepository(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "location_tests_prefs"
        private const val KEY_TESTS = "location_tests_json"
        private const val MAX_ITEMS = 50
    }

    private val _locationTests = MutableStateFlow<List<LocationTestResult>>(emptyList())
    val locationTestsFlow: Flow<List<LocationTestResult>> = _locationTests.asStateFlow()

    init {
        loadTests()
    }

    private fun loadTests() {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_TESTS, "[]") ?: "[]"
            _locationTests.value = parseLocationTests(json)
        } catch (e: Exception) {
            _locationTests.value = emptyList()
        }
    }

    suspend fun addTest(test: LocationTestResult) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_TESTS, "[]") ?: "[]"
            val array = JSONArray(json)
            array.put(testToJson(test))
            if (array.length() > MAX_ITEMS) {
                array.remove(0)
            }
            prefs.edit().putString(KEY_TESTS, array.toString()).apply()
            _locationTests.value = parseLocationTests(array.toString())
        } catch (e: Exception) {
            // خطا را نادیده بگیر
        }
    }

    suspend fun clearTests() {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().remove(KEY_TESTS).apply()
            _locationTests.value = emptyList()
        } catch (e: Exception) { }
    }

    private fun testToJson(test: LocationTestResult): JSONObject {
        return JSONObject().apply {
            put("id", test.id)
            put("lat", test.latitude)
            put("lng", test.longitude)
            put("ping", test.pingMs)
            put("dl", test.downloadSpeed)
            put("ul", test.uploadSpeed)
            put("signal", test.signalDbm)
            put("healthy", test.isHealthy)
            put("ts", test.timestamp)
            put("name", test.locationName)
        }
    }

    private fun parseLocationTests(json: String): List<LocationTestResult> {
        return try {
            val array = JSONArray(json)
            val list = mutableListOf<LocationTestResult>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    LocationTestResult(
                        id = obj.getLong("id"),
                        latitude = obj.getDouble("lat"),
                        longitude = obj.getDouble("lng"),
                        pingMs = obj.getLong("ping"),
                        downloadSpeed = obj.getDouble("dl"),
                        uploadSpeed = obj.getDouble("ul"),
                        signalDbm = obj.optInt("signal", -127),
                        isHealthy = obj.optBoolean("healthy", false),
                        timestamp = obj.getLong("ts"),
                        locationName = obj.optString("name", "نامشخص")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }
}
