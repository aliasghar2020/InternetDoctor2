package com.ali.internetdoctor2.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.locationTestStore by preferencesDataStore(name = "location_tests")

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
        private val KEY_LOCATION_TESTS = stringPreferencesKey("location_tests_json")
        private const val MAX_ITEMS = 50
    }

    val locationTestsFlow: Flow<List<LocationTestResult>> = context.locationTestStore.data.map { prefs ->
        val json = prefs[KEY_LOCATION_TESTS] ?: "[]"
        parseLocationTests(json)
    }

    suspend fun addTest(test: LocationTestResult) {
        context.locationTestStore.edit { prefs ->
            val json = prefs[KEY_LOCATION_TESTS] ?: "[]"
            val array = JSONArray(json)
            array.put(testToJson(test))
            if (array.length() > MAX_ITEMS) array.remove(0)
            prefs[KEY_LOCATION_TESTS] = array.toString()
        }
    }

    suspend fun clearTests() {
        context.locationTestStore.edit { it.remove(KEY_LOCATION_TESTS) }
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
                        signalDbm = obj.getInt("signal"),
                        isHealthy = obj.getBoolean("healthy"),
                        timestamp = obj.getLong("ts"),
                        locationName = obj.optString("name", "نامشخص")
                    )
                )
            }
            list
        } catch (e: Exception) { emptyList() }
    }
}
