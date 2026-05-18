package com.example.skillswap

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MySkillsActivity : AppCompatActivity() {

    private lateinit var adapter: MySkillsAdapter
    private lateinit var rvMySkills: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_skills)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        rvMySkills = findViewById(R.id.rvMySkills)
        rvMySkills.layoutManager = LinearLayoutManager(this)

        fetchMySkills()
    }

    private fun fetchMySkills() {
        FirebaseManager.fetchMySkills { skills ->
            DataManager.mySkills.clear()
            DataManager.mySkills.addAll(skills)
            setupAdapter()
        }
    }

    private fun setupAdapter() {
        adapter = MySkillsAdapter(
            mySkills = DataManager.mySkills, 
            onEdit = { position: Int ->
                showEditDialog(position)
            },
            onDelete = { position: Int ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Skill")
                    .setMessage("Are you sure you want to remove this skill from your profile?")
                    .setPositiveButton("Delete") { _, _ ->
                        val skillId = DataManager.mySkills[position].id
                        FirebaseManager.deleteSkill(skillId) { success ->
                            if (success) {
                                DataManager.deleteMySkill(position)
                                adapter.notifyDataSetChanged()
                                Toast.makeText(this, "Skill deleted from Cloud", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        rvMySkills.adapter = adapter
    }

    private fun showEditDialog(position: Int) {
        val skill = DataManager.mySkills[position]
        val input = EditText(this)
        input.setText(skill.description)
        input.setPadding(50, 40, 50, 40)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Description: ${skill.skillName}")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val newDesc = input.text.toString().trim()
                if (newDesc.isNotEmpty()) {
                    val updatedSkill = skill.copy(description = newDesc)
                    FirebaseManager.updateSkill(updatedSkill) { success ->
                        if (success) {
                            DataManager.updateMySkill(position, updatedSkill)
                            adapter.notifyItemChanged(position)
                            Toast.makeText(this, "Skill updated in Cloud!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
