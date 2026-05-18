package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class LandingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landing)

        val btnGetStarted = findViewById<MaterialButton>(R.id.btnGetStarted)

        btnGetStarted.setOnClickListener {
            val auth = FirebaseAuth.getInstance()
            // If user is already logged in, go to Home, otherwise to Login
            val nextActivity = if (auth.currentUser != null) {
                HomeActivity::class.java
            } else {
                MainActivity::class.java
            }
            
            startActivity(Intent(this, nextActivity))
            finish()
        }
    }
}
