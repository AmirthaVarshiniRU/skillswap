package com.example.skillswap

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddSkillActivity : AppCompatActivity() {

    private lateinit var etSkillName: TextInputEditText
    private lateinit var etSkillDesc: TextInputEditText
    private lateinit var tilSkillName: TextInputLayout
    private lateinit var btnScan: MaterialButton
    private lateinit var btnSaveSkill: MaterialButton
    private lateinit var ivCertPreview: ImageView
    private lateinit var autoCategory: AutoCompleteTextView
    private lateinit var autoLevel: AutoCompleteTextView
    
    // Verification State
    private var isCertificateVerified = false 

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) openCamera()
            else Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
        }

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val bitmap = result.data?.extras?.get("data") as? Bitmap
                bitmap?.let { processCertificateWithCV(it) } ?: resetScanButton()
            } else resetScanButton()
        }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val bitmap = uriToBitmap(it)
            bitmap?.let { b -> processCertificateWithCV(b) } ?: resetScanButton()
        } ?: resetScanButton()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_skill)

        // Reset global verification on entry
        DataManager.isCurrentSkillVerified = false

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etSkillName = findViewById(R.id.etSkillName)
        etSkillDesc = findViewById(R.id.etSkillDesc)
        tilSkillName = findViewById(R.id.tilSkillName)
        ivCertPreview = findViewById(R.id.ivCertPreview)
        btnSaveSkill = findViewById(R.id.btnSaveSkill)
        btnScan = findViewById(R.id.btnScanCertificate)
        autoCategory = findViewById(R.id.autoCompleteCategory)
        autoLevel = findViewById(R.id.autoCompleteLevel)

        setupDropdowns()

        if (savedInstanceState != null) {
            isCertificateVerified = savedInstanceState.getBoolean("isVerified", false)
            if (isCertificateVerified || DataManager.isCurrentSkillVerified) {
                setUIAsVerified()
            }
        }

        btnScan.setOnClickListener {
            if (isCertificateVerified) {
                Toast.makeText(this, "Certificate already verified!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (etSkillName.text.toString().trim().isEmpty()) {
                Toast.makeText(this, "Please enter skill name first", Toast.LENGTH_SHORT).show()
            } else if (DataManager.userProfile.name.isBlank()) {
                Toast.makeText(this, "Please set your name in Profile first", Toast.LENGTH_LONG).show()
            } else {
                showScanOptions()
            }
        }

        btnSaveSkill.setOnClickListener {
            val skillName = etSkillName.text.toString().trim()
            val category = autoCategory.text.toString()
            val level = autoLevel.text.toString()

            // Bulletproof verification check
            val isActuallyVerified = isCertificateVerified || 
                                   DataManager.isCurrentSkillVerified || 
                                   btnScan.text.toString().contains("VERIFIED")

            if (!isActuallyVerified) {
                Toast.makeText(this, "AI verification is required. Please scan your certificate.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (skillName.isEmpty() || category.isEmpty() || level.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSaveSkill.isEnabled = false
            btnSaveSkill.text = "Publishing..."
            
            val skill = Skill(
                userName = DataManager.userProfile.name,
                skillName = skillName,
                description = etSkillDesc.text.toString().trim(),
                category = category,
                level = level,
                isVerified = true
            )

            FirebaseManager.addSkill(skill) { success ->
                runOnUiThread {
                    if (success) {
                        DataManager.addMySkill(skill)
                        Toast.makeText(this, "Skill published successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        btnSaveSkill.isEnabled = true
                        btnSaveSkill.text = "Publish Skill"
                        Toast.makeText(this, "Upload failed. Try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun processCertificateWithCV(bitmap: Bitmap) {
        btnScan.text = "AI Validating..."
        btnScan.isEnabled = false
        btnSaveSkill.isEnabled = false
        
        ivCertPreview.visibility = View.VISIBLE
        ivCertPreview.setImageBitmap(bitmap)

        MLCVUtils.verifySkillFromImage(bitmap, etSkillName.text.toString().trim(), DataManager.userProfile.name) { result ->
            runOnUiThread {
                btnScan.isEnabled = true
                btnSaveSkill.isEnabled = true
                if (result.isVerified) {
                    isCertificateVerified = true
                    DataManager.isCurrentSkillVerified = true
                    setUIAsVerified()
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                } else {
                    isCertificateVerified = false
                    DataManager.isCurrentSkillVerified = false
                    resetScanButton()
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setUIAsVerified() {
        isCertificateVerified = true
        DataManager.isCurrentSkillVerified = true

        btnScan.text = "AI VERIFIED ✓"
        
        // Make the button GREEN when verified, even when disabled
        val greenColor = ContextCompat.getColor(this, R.color.success)
        val whiteColor = ContextCompat.getColor(this, R.color.white)
        
        val states = arrayOf(
            intArrayOf(android.R.attr.state_enabled),
            intArrayOf(-android.R.attr.state_enabled)
        )
        val colors = intArrayOf(greenColor, greenColor)
        
        btnScan.backgroundTintList = ColorStateList(states, colors)
        btnScan.setTextColor(whiteColor)
        btnScan.iconTint = ColorStateList.valueOf(whiteColor)
        btnScan.setIconResource(android.R.drawable.checkbox_on_background)
        
        btnScan.isEnabled = false 
        
        etSkillName.isEnabled = false
        tilSkillName.isEndIconVisible = true
        tilSkillName.setEndIconDrawable(android.R.drawable.checkbox_on_background)
    }

    private fun resetScanButton() {
        if (!isCertificateVerified) {
            btnScan.text = "AI Scan Certificate"
            btnScan.isEnabled = true
            
            // Revert colors to default theme behavior
            btnScan.backgroundTintList = null
            btnScan.setTextColor(null)
            btnScan.iconTint = null
            btnScan.setIconResource(android.R.drawable.ic_menu_camera)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("isVerified", isCertificateVerified)
    }

    private fun setupDropdowns() {
        val categories = arrayOf("Tech", "Design", "Music", "Cooking", "Business", "Art", "General")
        val levels = arrayOf("Beginner", "Intermediate", "Expert")
        autoCategory.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, categories))
        autoLevel.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, levels))
    }

    private fun showScanOptions() {
        val options = arrayOf("Take Photo", "Upload Proof")
        MaterialAlertDialogBuilder(this)
            .setTitle("Verify Identity & Skill")
            .setItems(options) { _, which ->
                if (which == 0) checkPermissionAndOpenCamera() else openGallery()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun openCamera() {
        try {
            takePictureLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
        } catch (e: Exception) { resetScanButton() }
    }

    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT < 28) {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            } else {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri))
            }
        } catch (e: Exception) { null }
    }
}
