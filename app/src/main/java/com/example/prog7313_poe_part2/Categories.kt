package com.example.prog7313_poe_part2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class Categories : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_categories)

        val createCategoryBtn = findViewById<Button>(R.id.create_category_btn)
        val categoryListLayout = findViewById<LinearLayout>(R.id.category_list)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        //Navigate to CreateCategory page
        createCategoryBtn.setOnClickListener {
            val intent = Intent(this, CreateCategory::class.java)
            startActivity(intent)
        }

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@Categories)
            val categories = db.categoryDao().getAllCategories()

            runOnUiThread {
                categoryListLayout.removeAllViews()
                for (cat in categories) {
                    val categoryTextView = TextView(this@Categories)
                    categoryTextView.text = cat.name
                    categoryTextView.textSize = 20f
                    categoryTextView.setTextColor(resources.getColor(android.R.color.black))
                    categoryListLayout.addView(categoryTextView)
                }
            }
        }
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    val intent = Intent(this, Dashboard::class.java)
                    startActivity(intent)
                    true
                }

                else -> false
            }
        }
    }
}
