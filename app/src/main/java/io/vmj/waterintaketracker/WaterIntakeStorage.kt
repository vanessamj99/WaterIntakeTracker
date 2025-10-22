package io.vmj.waterintaketracker

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterIntakeStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("water_prefs", Context.MODE_PRIVATE)

    val goal: Int
        get() = prefs.getInt(KEY_GOAL, DEFAULT_GOAL)

    fun today(): Int {
        val map = loadMap()
        return map[todayString()] ?: 0
    }

    fun add(amount: Int) {
        val map = loadMap()
        val d = todayString()
        val updated = (map[d] ?: 0) + amount
        map[d] = updated
        saveMap(map)
    }

    fun allEntries(): List<Pair<String, Int>> {
        val map = loadMap()
        // Sort by date desc (yyyy-MM-dd lex order works)
        return map.entries.sortedByDescending { it.key }.map { it.key to it.value }
    }

    private fun loadMap(): MutableMap<String, Int> {
        val json = prefs.getString(KEY_ENTRIES, null) ?: return mutableMapOf()
        return try {
            val arr = JSONArray(json)
            val map = mutableMapOf<String, Int>();
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val date = obj.getString("date")
                val ml = obj.getInt("ml")
                map[date] = ml
            }
            map
        } catch (e: Exception) {
            mutableMapOf()
        }
    }

    private fun saveMap(map: Map<String, Int>) {
        val arr = JSONArray()
        map.entries.sortedBy { it.key }.forEach { (date, ml) ->
            val obj = JSONObject().apply {
                put("date", date)
                put("ml", ml)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    private fun todayString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    companion object {
        private const val KEY_GOAL = "goal"
        private const val KEY_ENTRIES = "entries"
        private const val DEFAULT_GOAL = 2000 // ml
    }
}
