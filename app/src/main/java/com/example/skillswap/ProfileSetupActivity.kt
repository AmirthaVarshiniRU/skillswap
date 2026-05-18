package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class ProfileSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etAge = findViewById<TextInputEditText>(R.id.etAge)
        val etProfession = findViewById<TextInputEditText>(R.id.etProfession)
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val etBio = findViewById<TextInputEditText>(R.id.etBio)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupInterests)
        val btnFinish = findViewById<MaterialButton>(R.id.btnFinishSetup)

        // Get data from Intent (if coming from Signup)
        val signupName = intent.getStringExtra("user_name")
        val signupEmail = intent.getStringExtra("user_email")

        // PRE-FILL LOGIC: Show previously entered details including Location and Interests
        val profile = DataManager.userProfile
        
        if (profile.name.isNotEmpty() || signupName != null) {
            etName.setText(signupName ?: profile.name)
            etAge.setText(profile.age)
            etProfession.setText(profile.profession)
            etLocation.setText(profile.locationString)
            etBio.setText(profile.bio)
            
            // Pre-select interest chips
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (profile.interests.contains(chip.text.toString())) {
                    chip.isChecked = true
                }
            }
        }

        btnFinish.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val profession = etProfession.text.toString().trim()
            val locationStr = etLocation.text.toString().trim()
            val bio = etBio.text.toString().trim()
            
            val selectedInterests = mutableListOf<String>()
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (chip.isChecked) {
                    selectedInterests.add(chip.text.toString())
                }
            }

            if (name.isEmpty() || age.isEmpty() || profession.isEmpty() || locationStr.isEmpty() || selectedInterests.isEmpty()) {
                Toast.makeText(this, "Please fill all details and select at least one interest", Toast.LENGTH_SHORT).show()
            } else {
                val coords = LocationUtils.getCoordinates(locationStr)
                val finalEmail = signupEmail ?: profile.email ?: FirebaseAuth.getInstance().currentUser?.email ?: "user@example.com"
                
                val updatedProfile = UserProfile(
                    name = name,
                    email = finalEmail,
                    age = age,
                    profession = profession,
                    locationString = locationStr,
                    bio = bio,
                    interests = selectedInterests,
                    lat = coords.first,
                    lng = coords.second
                )

                btnFinish.text = "AI Optimizing Profile..."
                btnFinish.isEnabled = false

                FirebaseManager.saveUserProfile(updatedProfile) { success ->
                    if (success) {
                        DataManager.userProfile = updatedProfile
                        Toast.makeText(this, "Cloud Sync Successful!", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        btnFinish.text = "Try Again"
                        btnFinish.isEnabled = true
                        Toast.makeText(this, "Error saving to cloud", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
