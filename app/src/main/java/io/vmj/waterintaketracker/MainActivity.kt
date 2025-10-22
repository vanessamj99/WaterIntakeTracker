package io.vmj.waterintaketracker

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.text.compareTo

class MainActivity : AppCompatActivity() {

    private lateinit var storage: WaterIntakeStorage
    private lateinit var goalText: TextView
    private lateinit var progressText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var add250Btn: Button
    private lateinit var add500Btn: Button
    private lateinit var addCustomBtn: Button
    private lateinit var customInput: EditText
    private lateinit var historyBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storage = WaterIntakeStorage(this)

        goalText = findViewById(R.id.goalText)
        progressText = findViewById(R.id.progressText)
        progressBar = findViewById(R.id.progressBar)
        add250Btn = findViewById(R.id.add250Btn)
        add500Btn = findViewById(R.id.add500Btn)
        addCustomBtn = findViewById(R.id.addCustomBtn)
        customInput = findViewById(R.id.customInput)
        historyBtn = findViewById(R.id.historyBtn)

        progressBar.max = storage.goal
        goalText.text = getString(R.string.goal_format, storage.goal)

        updateUi()

        add250Btn.setOnClickListener { addWater(250) }
        add500Btn.setOnClickListener { addWater(500) }
        addCustomBtn.setOnClickListener {
            val amount = customInput.text.toString().toIntOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Enter a valid number", Toast.LENGTH_SHORT).show()
            } else {
                addWater(amount)
                customInput.text.clear()
            }
        }

        historyBtn.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun addWater(amount: Int) {
        storage.add(amount)
        updateUi()

        if (storage.today() >= storage.goal) {
            Toast.makeText(this, "Goal reached for today! 🎉", Toast.LENGTH_LONG).show()
        }
    }

    private fun updateUi() {
        val today = storage.today()
        progressBar.progress = today
        progressText.text = getString(R.string.progress_format, today, storage.goal)
    }
}
