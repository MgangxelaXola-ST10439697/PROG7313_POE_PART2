package com.example.prog7313_poe_part2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import org.w3c.dom.Text
import kotlin.jvm.java

class Dashboard : AppCompatActivity() {

    private lateinit var currentSpendingText: TextView
    private lateinit var minGoalText: TextView
    private lateinit var maxGoalText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        currentSpendingText=findViewById<TextView>(R.id.currentSpending_value)
        minGoalText=findViewById<TextView>(R.id.minGoal_value)
        maxGoalText=findViewById<TextView>(R.id.maxGoal_value)
        progressBar=findViewById<ProgressBar>(R.id.monthProgressBar)
        progressText=findViewById<TextView>(R.id.monthProgressText)

        val minGoalText = findViewById<TextView>(R.id.minGoal_value)
        val maxGoalText = findViewById<TextView>(R.id.maxGoal_value)
        val setBudgetBtn = findViewById<Button>(R.id.set_monthly_budget_btn)
        val categoriesCard = findViewById<CardView>(R.id.categoriesCard)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        val prefs = getSharedPreferences("BudgetPrefs", MODE_PRIVATE)
        val minGoal = prefs.getFloat("minGoal", 0.0f)
        val maxGoal = prefs.getFloat("maxGoal", 0.0f)

        minGoalText.text = "R${String.format("%.2f", minGoal)}"
        maxGoalText.text = "R${String.format("%.2f", maxGoal)}"

        setBudgetBtn.setOnClickListener {
            val intent = Intent(this, MonthlyBudget::class.java)
            startActivity(intent)
        }

        //Load total spending from RoomDb and update progress
        lifecycleScope.launch{
            val db = AppDatabase.getDatabase(this@Dashboard)
            val total = db.expenseDao().getTotalSpending() ?: 0.0

        runOnUiThread {
            currentSpendingText.text = "R${String.format("%.2f",total)}"

            if (maxGoal > 0) {
                val pct = ((total / maxGoal) * 100).toInt().coerceAtMost(100)
                progressBar.progress = pct
                progressText.text = "$pct% of budget used"
            }
          }
        }

        setBudgetBtn.setOnClickListener {
            val intent = Intent(this, MonthlyBudget::class.java)
            startActivity(intent)
        }

        categoriesCard.setOnClickListener {
            val intent = Intent(this, Categories::class.java)
            startActivity(intent)
        }

        val addExpenseCard = findViewById<CardView>(R.id.addExpenseCard)

        addExpenseCard.setOnClickListener {
            val intent = Intent(this, AddExpense::class.java)
            startActivity(intent)
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    // Already in Dashboard, but if you want to reload:
                    val intent = Intent(this, Dashboard::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }
}
