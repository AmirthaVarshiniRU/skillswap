package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val tvProfileName = findViewById<TextView>(R.id.tvProfileName)
        val tvProfessionAge = findViewById<TextView>(R.id.tvProfessionAge)
        val tvProfileEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvBio = findViewById<TextView>(R.id.tvBio)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSkills)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val btnEditProfile = findViewById<MaterialButton>(R.id.btnEditProfile)

        // Load data from DataManager
        val profile = DataManager.userProfile
        
        if (profile.name.isNotEmpty()) {
            tvProfileName.text = profile.name
            tvProfessionAge.text = "${profile.profession}, ${profile.age}"
            // Fixed: Now showing actual email from profile
            tvProfileEmail.text = profile.email
            tvBio.text = profile.bio
            
            // Display interests as chips
            chipGroup.removeAllViews()
            for (interest in profile.interests) {
                val chip = Chip(this)
                chip.text = interest
                chipGroup.addView(chip)
            }
        }

        btnEditProfile.setOnClickListener {
            // Take user back to Setup Activity to edit details
            startActivity(Intent(this, ProfileSetupActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            DataManager.userProfile = UserProfile()
            DataManager.recommendations.clear()
            DataManager.sentRequests.clear()

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
