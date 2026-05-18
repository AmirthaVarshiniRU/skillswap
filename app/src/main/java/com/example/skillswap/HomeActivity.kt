package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var adapter: SkillAdapter
    private lateinit var recAdapter: RecommendationAdapter
    private lateinit var catAdapter: CategoryAdapter
    private lateinit var etSearch: TextInputEditText
    private var filteredList = mutableListOf<Skill>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val rvSkills = findViewById<RecyclerView>(R.id.rvSkills)
        val rvRecommendations = findViewById<RecyclerView>(R.id.rvRecommendations)
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        etSearch = findViewById(R.id.etSearch)
        val btnAddSkill = findViewById<MaterialButton>(R.id.btnAddSkill)
        val tvSeeAllRecs = findViewById<TextView>(R.id.tvSeeAllRecs)

        // Apply Entrance Animation to RecyclerViews
        val animation = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        rvSkills.startAnimation(animation)
        rvRecommendations.startAnimation(animation)

        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_my_skills -> {
                    startActivity(Intent(this, MySkillsActivity::class.java))
                    true
                }
                R.id.action_requests -> {
                    startActivity(Intent(this, RequestsActivity::class.java))
                    true
                }
                R.id.action_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        tvSeeAllRecs?.setOnClickListener {
            etSearch.setText("")
            filterSkills("")
            findViewById<androidx.core.widget.NestedScrollView>(R.id.nestedScrollView)?.smoothScrollTo(0, 0)
        }

        // Setup Categories
        catAdapter = CategoryAdapter(DataManager.categories) { categoryName ->
            etSearch.setText(categoryName)
        }
        rvCategories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCategories.adapter = catAdapter

        // Setup Skills List
        adapter = SkillAdapter(filteredList)
        rvSkills.layoutManager = LinearLayoutManager(this)
        rvSkills.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterSkills(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnAddSkill.setOnClickListener {
            startActivity(Intent(this, AddSkillActivity::class.java))
        }

        // Initial Data Fetch from Cloud
        fetchDataFromFirebase()
    }

    override fun onResume() {
        super.onResume()
        fetchDataFromFirebase()
    }

    private fun fetchDataFromFirebase() {
        // Fetch User Profile
        FirebaseManager.fetchUserProfile { profile ->
            profile?.let {
                DataManager.userProfile = it
                // After profile is fetched, we can fetch skills and calculate distances
                fetchSkillsAndRecs()
            } ?: run {
                // If profile not found, maybe redirect to setup or use default
                fetchSkillsAndRecs()
            }
        }
    }

    private fun fetchSkillsAndRecs() {
        FirebaseManager.fetchOtherSkills { skills ->
            DataManager.skillList.clear()
            DataManager.skillList.addAll(skills)
            
            updateLocationAndRecs()
            filterSkills(etSearch.text.toString())
        }
    }

    private fun updateLocationAndRecs() {
        val user = DataManager.userProfile
        
        for (skill in DataManager.skillList) {
            val dist = LocationUtils.calculateEuclideanDistance(user.lat, user.lng, skill.lat, skill.lng)
            skill.distance = String.format(Locale.US, "%.1f km away", dist)
        }
        
        DataManager.skillList.sortBy { it.distance.replace(" km away", "").toDoubleOrNull() ?: 999.0 }

        val smartRecs = MLCVUtils.getSmartRecommendations(
            DataManager.skillList,
            user.interests
        )
        val rvRecommendations = findViewById<RecyclerView>(R.id.rvRecommendations)
        recAdapter = RecommendationAdapter(smartRecs)
        rvRecommendations.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvRecommendations.adapter = recAdapter
    }

    private fun filterSkills(query: String) {
        filteredList.clear()
        // Filter out User's Own Skills (handled by Firebase query, but double checking)
        val otherSkills = DataManager.skillList.filter { it.userName != "You" && it.userName != DataManager.userProfile.name }
        
        if (query.isEmpty()) {
            filteredList.addAll(otherSkills)
        } else {
            for (skill in otherSkills) {
                if (skill.skillName.contains(query, ignoreCase = true) ||
                    skill.userName.contains(query, ignoreCase = true) ||
                    skill.category.contains(query, ignoreCase = true)
                ) {
                    filteredList.add(skill)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }
}
