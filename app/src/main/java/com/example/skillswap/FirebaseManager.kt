package com.example.skillswap

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object FirebaseManager {

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    /**
     * User Profile Operations
     */
    fun saveUserProfile(profile: UserProfile, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(false); return }
        db.collection("users").document(uid).set(profile, SetOptions.merge())
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun fetchUserProfile(onComplete: (UserProfile?) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(null); return }
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val profile = document.toObject(UserProfile::class.java)
                    onComplete(profile)
                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener { onComplete(null) }
    }

    /**
     * Skill Operations
     */
    fun addSkill(skill: Skill, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(false); return }
        val skillRef = db.collection("skills").document()
        val newSkill = skill.copy(id = skillRef.id, userId = uid)
        
        skillRef.set(newSkill)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteSkill(skillId: String, onComplete: (Boolean) -> Unit) {
        if (skillId.isEmpty()) { onComplete(false); return }
        db.collection("skills").document(skillId).delete()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateSkill(skill: Skill, onComplete: (Boolean) -> Unit) {
        if (skill.id.isEmpty()) { onComplete(false); return }
        db.collection("skills").document(skill.id).set(skill)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun fetchOtherSkills(onComplete: (List<Skill>) -> Unit) {
        val uid = auth.currentUser?.uid ?: ""
        db.collection("skills")
            .whereNotEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                val skills = result.toObjects(Skill::class.java)
                onComplete(skills)
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }

    fun fetchMySkills(onComplete: (List<Skill>) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(emptyList()); return }
        db.collection("skills")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { result ->
                val skills = result.toObjects(Skill::class.java)
                onComplete(skills)
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }

    /**
     * Request Operations
     */
    fun sendRequest(receiverName: String, receiverId: String, requestText: String, onComplete: (Boolean) -> Unit) {
        val senderId = auth.currentUser?.uid ?: run { onComplete(false); return }
        val senderName = DataManager.userProfile.name
        
        val requestId = db.collection("requests").document().id
        val request = mapOf(
            "id" to requestId,
            "senderId" to senderId,
            "senderName" to senderName,
            "receiverId" to receiverId,
            "receiverName" to receiverName,
            "requestText" to requestText,
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("requests").document(requestId).set(request)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateRequestStatus(requestId: String, status: String, onComplete: (Boolean) -> Unit) {
        if (requestId.isEmpty()) { onComplete(false); return }
        db.collection("requests").document(requestId).update("status", status)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun fetchReceivedRequests(onComplete: (List<RequestItem>) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(emptyList()); return }
        db.collection("requests")
            .whereEqualTo("receiverId", uid)
            .get()
            .addOnSuccessListener { result ->
                val requests = result.documents.map { doc ->
                    RequestItem(
                        id = doc.id,
                        userName = doc.getString("senderName") ?: "",
                        requestText = doc.getString("requestText") ?: "",
                        status = doc.getString("status") ?: "Pending"
                    )
                }
                onComplete(requests)
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }

    fun fetchSentRequests(onComplete: (List<RequestItem>) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { onComplete(emptyList()); return }
        db.collection("requests")
            .whereEqualTo("senderId", uid)
            .get()
            .addOnSuccessListener { result ->
                val requests = result.documents.map { doc ->
                    RequestItem(
                        id = doc.id,
                        userName = doc.getString("receiverName") ?: "",
                        requestText = doc.getString("requestText") ?: "",
                        status = doc.getString("status") ?: "Pending"
                    )
                }
                onComplete(requests)
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }
}
