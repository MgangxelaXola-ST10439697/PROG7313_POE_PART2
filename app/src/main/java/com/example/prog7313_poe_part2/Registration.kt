package com.example.prog7313_poe_part2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class Registration : AppCompatActivity() {

    lateinit var usernameInput: EditText
    lateinit var emailInput: EditText
    lateinit var confirmPasswordInput: EditText
    lateinit var passwordInput: EditText
    lateinit var signupBtn: Button
    lateinit var goToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registration)

        usernameInput = findViewById(R.id.username_signup_input)
        emailInput = findViewById(R.id.email_signup_input)
        passwordInput = findViewById(R.id.password_signup_input)
        confirmPasswordInput = findViewById(R.id.password_confirm_input)
        signupBtn = findViewById(R.id.signup_btn)
        goToLogin = findViewById(R.id.go_to_login)

        signupBtn.setOnClickListener {
            val username = usernameInput.text.toString()
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()
            val user = User(username = username, email = email, password = password)

            if (username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(this@Registration)
                db.userDao().insert(user)
                runOnUiThread {
                    Toast.makeText(this@Registration, "Account created!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        goToLogin.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }
    }
}