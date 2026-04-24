package com.example.prog7313_poe_part2

import android.R.attr.tag
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    lateinit var loginBtn: Button
    lateinit var signupBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        //Link buttons
        loginBtn = findViewById(R.id.login_Welcome_btn)
        signupBtn = findViewById(R.id.signup_Welcome_btn)

        //Go to login page when login button is clicked
        loginBtn.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }

        //Go to registration page when sign up button is clicked
        signupBtn.setOnClickListener {
            val intent = Intent(this, Registration::class.java)
            startActivity(intent)

        }
    }
}