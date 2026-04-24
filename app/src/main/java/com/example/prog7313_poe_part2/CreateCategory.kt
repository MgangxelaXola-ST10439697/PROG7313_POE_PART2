package com.example.prog7313_poe_part2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.prog7313_poe_part2.Categories
import kotlinx.coroutines.launch

class CreateCategory : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_category)

        val goToCategoriesBtn = findViewById<Button>(R.id.go_to_categories_btn)
        val addCategoryBtn = findViewById<Button>(R.id.add_category_btn)
        val categoryInput = findViewById<EditText>(R.id.category_input)

        goToCategoriesBtn.setOnClickListener {
            val intent = Intent(this, Categories::class.java)
            startActivity(intent)
        }
        addCategoryBtn.setOnClickListener {
            val categoryName = categoryInput.text.toString()
            if (categoryName.isNotBlank()) {
                val category = Category(name = categoryName)

                lifecycleScope.launch {
                    val db = AppDatabase.getDatabase(this@CreateCategory)
                    db.categoryDao().insert(category)
                    Toast.makeText(this@CreateCategory, "Category added!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}