package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private lateinit var historyManager: HistoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Enable action bar back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Calculation History"

        historyManager = HistoryManager(this)

        recyclerView = findViewById(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val clearButton: Button = findViewById(R.id.btnClearHistory)
        clearButton.setOnClickListener {
            historyManager.clearHistory()
            loadHistory()
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
        }

        val backButton: Button = findViewById(R.id.btnBackToCalculator)
        backButton.setOnClickListener {
            finish() // Go back to calculator
        }

        loadHistory()
    }

    private fun loadHistory() {
        val history = historyManager.loadHistory()
        adapter = HistoryAdapter(history) { item ->
            Toast.makeText(this, "${item.expression} = ${item.result}", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = adapter
    }

    // Handle action bar back button press
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}