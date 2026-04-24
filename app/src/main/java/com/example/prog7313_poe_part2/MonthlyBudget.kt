package com.example.prog7313_poe_part2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MonthlyBudget : AppCompatActivity() {

    lateinit var minInput: EditText
    lateinit var maxInput: EditText
    lateinit var minBtn: Button
    lateinit var maxBtn: Button
    lateinit var setBudgetBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_monthly_budget)

        val minInput = findViewById<EditText>(R.id.minGoal_input)
        val maxInput = findViewById<EditText>(R.id.maxGoal_input)
        val minBtn = findViewById<Button>(R.id.set_minGoal_btn)
        val maxBtn = findViewById<Button>(R.id.set_maxGoal_btn)
        val goToDashboardBtn = findViewById<Button>(R.id.go_to_dashboard_btn)

        val prefs = getSharedPreferences("BudgetPrefs", Context.MODE_PRIVATE)

        minBtn.setOnClickListener {
            val minValue = minInput.text.toString().toDoubleOrNull() ?: 0.0
            prefs.edit().putFloat("minGoal", minValue.toFloat()).apply()
            Toast.makeText(this, "Min Goal saved!", Toast.LENGTH_SHORT).show()
        }

        maxBtn.setOnClickListener {
            val maxValue = maxInput.text.toString().toDoubleOrNull() ?: 0.0
            prefs.edit().putFloat("maxGoal", maxValue.toFloat()).apply()
            Toast.makeText(this, "Max Goal saved!", Toast.LENGTH_SHORT).show()
        }
        goToDashboardBtn.setOnClickListener {
            startActivity(Intent(this, Dashboard::class.java))
            finish()
        }

    }
}
