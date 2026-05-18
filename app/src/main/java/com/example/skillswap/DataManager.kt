package com.example.skillswap

data class Recommendation(
    val userId: String = "",
    val userName: String = "",
    val skillName: String = "",
    val matchScore: String = "",
    val reason: String = "Matched based on your interests"
)

data class UserProfile(
    var name: String = "",
    var email: String = "",
    var age: String = "",
    var profession: String = "",
    var locationString: String = "",
    var bio: String = "",
    var interests: List<String> = emptyList(),
    var points: Int = 150,
    var badges: List<String> = listOf("Fast Learner", "Community Star"),
    var lat: Double = 13.0827,
    var lng: Double = 80.2707
)

data class Category(
    val name: String,
    val iconRes: Int
)

object DataManager {
    var userProfile: UserProfile = UserProfile()

    val categories = listOf(
        Category("Tech", android.R.drawable.ic_menu_gallery),
        Category("Design", android.R.drawable.ic_menu_edit),
        Category("Music", android.R.drawable.ic_lock_power_off), 
        Category("Cooking", android.R.drawable.ic_menu_set_as),
        Category("Business", android.R.drawable.ic_menu_agenda),
        Category("Art", android.R.drawable.ic_menu_compass)
    )

    val skillList: MutableList<Skill> = mutableListOf()
    val mySkills: MutableList<Skill> = mutableListOf()
    val recommendations: MutableList<Recommendation> = mutableListOf()
    val sentRequests: MutableList<RequestItem> = mutableListOf()
    val requestList: MutableList<RequestItem> = mutableListOf()

    // Global session state to ensure verification persists correctly during AddSkill process
    var isCurrentSkillVerified: Boolean = false

    fun addMySkill(skill: Skill) {
        mySkills.add(0, skill)
    }

    fun deleteMySkill(position: Int) {
        if (position in mySkills.indices) {
            mySkills.removeAt(position)
        }
    }

    fun updateMySkill(position: Int, updatedSkill: Skill) {
        if (position in mySkills.indices) {
            mySkills[position] = updatedSkill
        }
    }

    fun updateRequestStatus(position: Int, status: String) {
        if (position in requestList.indices) {
            val item = requestList[position]
            requestList[position] = item.copy(status = status)
        }
    }
}
