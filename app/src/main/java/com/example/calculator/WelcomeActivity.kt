package com.example.calculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val welcomeText: TextView = findViewById(R.id.tvWelcome)
        val btnOpenCalculator: Button = findViewById(R.id.btnOpenCalculator)

        welcomeText.text = "Welcome, Learner!\nReady to build your skills?"

        btnOpenCalculator.setOnClickListener {
            startActivity(Intent(this, CalculatorActivity::class.java))
        }
    }
}