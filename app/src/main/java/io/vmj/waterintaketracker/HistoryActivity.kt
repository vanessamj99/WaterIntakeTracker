package io.vmj.waterintaketracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var storage: WaterIntakeStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        storage = WaterIntakeStorage(this)

        val listView: ListView = findViewById(R.id.historyList)
        val backButton: Button = findViewById(R.id.backButton)

        val items = storage.allEntries()
        val display = items.map { (date, ml) -> "$date — ${ml} ml" }

        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, display)

        // 🆕 Handle back button click
        backButton.setOnClickListener { finish() }
    }
}
